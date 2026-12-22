package com.artesao.app.data.backup

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import androidx.room.InvalidationTracker
import com.artesao.app.data.local.ArtesaoDatabase
import com.artesao.app.domain.model.BackupResumo
import com.artesao.app.domain.model.BackupSnapshotInfo
import com.artesao.app.domain.model.Usuario
import com.artesao.app.domain.repository.AuthRepository
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Motor de backup completo automático isolado por usuário.
 * Observa todas as tabelas de negócio via Room InvalidationTracker e,
 * a cada atualização, gera um snapshot JSON exclusivo do usuário autenticado:
 * 1) Arquivo principal local + histórico dos últimos 5 snapshots na pasta do usuário.
 * 2) Gravação automática na pasta SAF configurada por aquele usuário (ex.: Google Drive / Documentos).
 */
class BackupManager(
    private val context: Context,
    private val database: ArtesaoDatabase,
    private val authRepository: AuthRepository
) : BackupService {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val backupMutex = Mutex()

    @Volatile
    private var restaurando = false

    @Volatile
    private var usuarioAtualId: Long? = null

    private var debounceJob: Job? = null

    private val pastaBackupsRaiz: File
        get() = File(context.filesDir, "backups").apply { mkdirs() }

    private fun pastaBackupsUsuario(usuarioId: Long): File =
        File(pastaBackupsRaiz, "user_$usuarioId").apply { mkdirs() }

    private fun pastaHistoricoUsuario(usuarioId: Long): File =
        File(pastaBackupsUsuario(usuarioId), "historico").apply { mkdirs() }

    private val _resumo = MutableStateFlow(BackupResumo())
    override val resumo: StateFlow<BackupResumo> = _resumo.asStateFlow()

    private val _historicoLocal = MutableStateFlow<List<BackupSnapshotInfo>>(emptyList())
    override val historicoLocal: StateFlow<List<BackupSnapshotInfo>> = _historicoLocal.asStateFlow()

    private val tableObserver = object : InvalidationTracker.Observer(
        arrayOf("clientes", "produtos", "pedidos", "itens_pedido")
    ) {
        override fun onInvalidated(tables: Set<String>) {
            if (restaurando) return
            agendarBackupAutomatico()
        }
    }

    fun iniciarMonitoramentoAutomatico() {
        database.invalidationTracker.addObserver(tableObserver)
        scope.launch {
            authRepository.observarUsuarioLogado()
                .distinctUntilChangedBy { it?.id }
                .collect { usuario ->
                    debounceJob?.cancel()
                    usuarioAtualId = usuario?.id

                    if (usuario == null) {
                        _resumo.value = BackupResumo()
                        _historicoLocal.value = emptyList()
                        return@collect
                    }

                    carregarEstadoDoUsuario(usuario)
                }
        }
    }

    private suspend fun carregarEstadoDoUsuario(usuario: Usuario) {
        var precisaBackupInicial = false
        backupMutex.withLock {
            migrarConfiguracaoLegadaSeNecessario()
            if (usuarioAtualId != usuario.id) return

            val historico = listarHistoricoLocal(usuario.id)
            val resumoSalvo = carregarResumoSalvo(usuario.id, historico.size)
            val snap = database.backupDao().capturarSnapshotDoUsuario(usuario.id)

            if (usuarioAtualId != usuario.id) return

            _historicoLocal.value = historico
            val temDados = snap.clientes.isNotEmpty() || snap.produtos.isNotEmpty() || snap.pedidos.isNotEmpty()
            if (temDados && obterArquivoBackupMaisRecente(usuario.id) == null) {
                precisaBackupInicial = true
            } else {
                _resumo.value = resumoSalvo.copy(
                    totalClientes = snap.clientes.size,
                    totalProdutos = snap.produtos.size,
                    totalPedidos = snap.pedidos.size,
                    quantidadeHistoricoLocal = historico.size
                )
            }
        }

        if (precisaBackupInicial && usuarioAtualId == usuario.id) {
            executarBackupAgora()
        }
    }

    private fun agendarBackupAutomatico() {
        val usuarioAlvoId = usuarioAtualId ?: return
        debounceJob?.cancel()
        debounceJob = scope.launch {
            delay(DEBOUNCE_MILLIS)
            if (usuarioAtualId == usuarioAlvoId) {
                executarBackupAgora()
            }
        }
    }

    override suspend fun executarBackupAgora(): Result<BackupResumo> = withContext(Dispatchers.IO) {
        backupMutex.withLock {
            runCatching {
                val usuario = authRepository.observarUsuarioLogado().firstOrNull()
                    ?: throw IllegalStateException("Nenhum usuário autenticado")
                migrarConfiguracaoLegadaSeNecessario()
                executarBackupParaUsuarioLocked(usuario)
            }
        }
    }

    private suspend fun executarBackupParaUsuarioLocked(usuario: Usuario): BackupResumo {
        val usuarioId = usuario.id
        val snapshot = database.backupDao().capturarSnapshotDoUsuario(usuarioId)
        val agora = System.currentTimeMillis()

        val payload = BackupPayload(
            geradoEmMillis = agora,
            usuarioNome = usuario.nome,
            usuarioEmail = usuario.email,
            snapshot = snapshot
        )
        val json = BackupJsonCodec.encode(payload)

        // 1. Grava arquivo principal local na pasta exclusiva do usuário
        val arquivoPrincipal = File(pastaBackupsUsuario(usuarioId), NOME_ARQUIVO_BACKUP)
        arquivoPrincipal.writeText(json, Charsets.UTF_8)

        // 2. Grava cópia no histórico rotativo do usuário (últimos 5 snapshots)
        val sufixoData = Instant.ofEpochMilli(agora)
            .atZone(ZoneId.systemDefault())
            .format(HISTORICO_FORMATTER)
        val arquivoHistorico = File(pastaHistoricoUsuario(usuarioId), "artesao_backup_$sufixoData.json")
        arquivoHistorico.writeText(json, Charsets.UTF_8)
        limparHistoricoAntigo(usuarioId)
        val historicoAtualizado = listarHistoricoLocal(usuarioId)

        // 3. Se houver pasta externa SAF configurada para este usuário, grava nela também
        var erroPastaExterna: String? = null
        val treeUriStr = prefs.getString(keyTreeUri(usuarioId), null)
        if (!treeUriStr.isNullOrBlank()) {
            try {
                gravarNaPastaSaf(
                    treeUri = Uri.parse(treeUriStr),
                    nomeArquivo = nomeArquivoBackupExterno(usuario),
                    json = json
                )
            } catch (e: Exception) {
                erroPastaExterna = "Não foi possível gravar na pasta externa (${e.message ?: "erro de acesso"})"
            }
        }

        prefs.edit()
            .putLong(keyUltimoBackupMillis(usuarioId), agora)
            .putInt(keyTotalClientes(usuarioId), snapshot.clientes.size)
            .putInt(keyTotalProdutos(usuarioId), snapshot.produtos.size)
            .putInt(keyTotalPedidos(usuarioId), snapshot.pedidos.size)
            .putString(keyUltimoErroSaf(usuarioId), erroPastaExterna)
            .apply()

        val novoResumo = BackupResumo(
            ultimaAtualizacaoMillis = agora,
            totalClientes = snapshot.clientes.size,
            totalProdutos = snapshot.produtos.size,
            totalPedidos = snapshot.pedidos.size,
            pastaExternaConfigurada = !treeUriStr.isNullOrBlank(),
            nomePastaExterna = extrairNomePasta(treeUriStr),
            ultimoErroPastaExterna = erroPastaExterna,
            emailBackupConfigurado = prefs.getString(keyEmailBackup(usuarioId), "").orEmpty(),
            quantidadeHistoricoLocal = historicoAtualizado.size
        )

        if (usuarioAtualId == usuarioId) {
            _historicoLocal.value = historicoAtualizado
            _resumo.value = novoResumo
        }
        return novoResumo
    }

    override fun salvarEmailBackup(email: String): Result<String> {
        val usuarioId = authRepository.obterUsuarioLogadoIdAtual()
            ?: return Result.failure(IllegalStateException("Nenhum usuário autenticado"))
        val limpo = email.trim().lowercase()
        if (limpo.isNotEmpty() && !EMAIL_REGEX.matches(limpo)) {
            return Result.failure(IllegalArgumentException("Informe um e-mail válido"))
        }
        prefs.edit().putString(keyEmailBackup(usuarioId), limpo).apply()
        if (authRepository.obterUsuarioLogadoIdAtual() == usuarioId) {
            _resumo.value = _resumo.value.copy(emailBackupConfigurado = limpo)
        }
        return Result.success(limpo)
    }

    override suspend fun configurarPastaExterna(treeUri: Uri): Result<BackupResumo> = withContext(Dispatchers.IO) {
        runCatching {
            val usuarioId = authRepository.obterUsuarioLogadoIdAtual()
                ?: throw IllegalStateException("Nenhum usuário autenticado")
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            runCatching {
                context.contentResolver.takePersistableUriPermission(treeUri, flags)
            }
            prefs.edit()
                .putString(keyTreeUri(usuarioId), treeUri.toString())
                .remove(keyUltimoErroSaf(usuarioId))
                .apply()
            executarBackupAgora().getOrThrow()
        }
    }

    override fun removerPastaExterna() {
        val usuarioId = authRepository.obterUsuarioLogadoIdAtual() ?: return
        prefs.edit()
            .remove(keyTreeUri(usuarioId))
            .remove(keyUltimoErroSaf(usuarioId))
            .apply()
        if (authRepository.obterUsuarioLogadoIdAtual() == usuarioId) {
            _resumo.value = _resumo.value.copy(
                pastaExternaConfigurada = false,
                nomePastaExterna = null,
                ultimoErroPastaExterna = null
            )
        }
    }

    override suspend fun restaurarDeUri(uri: Uri): Result<BackupResumo> = withContext(Dispatchers.IO) {
        runCatching {
            val json = context.contentResolver.openInputStream(uri)?.use { stream ->
                stream.bufferedReader(Charsets.UTF_8).readText()
            } ?: throw IllegalStateException("Não foi possível ler o arquivo selecionado")
            restaurarJson(json)
        }
    }

    override suspend fun restaurarDeArquivoLocal(caminho: String): Result<BackupResumo> = withContext(Dispatchers.IO) {
        runCatching {
            val usuarioId = authRepository.obterUsuarioLogadoIdAtual()
                ?: throw IllegalStateException("Nenhum usuário autenticado")
            val file = File(caminho).canonicalFile
            val pastaPermitida = pastaBackupsUsuario(usuarioId).canonicalFile
            val pertenceAoUsuario = file.path.startsWith(pastaPermitida.path + File.separator)
            if (!pertenceAoUsuario || !file.exists()) {
                throw IllegalStateException("Arquivo de backup não encontrado para esta conta")
            }
            val json = file.readText(Charsets.UTF_8)
            restaurarJson(json)
        }
    }

    override fun obterArquivoBackupMaisRecente(): File? {
        val usuarioId = authRepository.obterUsuarioLogadoIdAtual() ?: return null
        return obterArquivoBackupMaisRecente(usuarioId)
    }

    private fun obterArquivoBackupMaisRecente(usuarioId: Long): File? {
        val arquivo = File(pastaBackupsUsuario(usuarioId), NOME_ARQUIVO_BACKUP)
        return if (arquivo.exists() && arquivo.length() > 0L) arquivo else null
    }

    private suspend fun restaurarJson(json: String): BackupResumo {
        val payload = BackupJsonCodec.decode(json)
        return backupMutex.withLock {
            val usuario = authRepository.observarUsuarioLogado().firstOrNull()
                ?: throw IllegalStateException("Nenhum usuário autenticado")
            val usuarioId = usuario.id
            migrarConfiguracaoLegadaSeNecessario()

            restaurando = true
            val snapshotRestaurado = try {
                database.backupDao().restaurarSnapshotDoUsuario(usuarioId, payload.snapshot)
            } finally {
                restaurando = false
            }

            // Atualiza o snapshot principal e resumo do usuário após restaurar
            val agora = System.currentTimeMillis()
            val payloadAtualizado = BackupPayload(
                geradoEmMillis = agora,
                usuarioNome = usuario.nome,
                usuarioEmail = usuario.email,
                snapshot = snapshotRestaurado
            )
            val jsonAtualizado = BackupJsonCodec.encode(payloadAtualizado)
            val arquivoPrincipal = File(pastaBackupsUsuario(usuarioId), NOME_ARQUIVO_BACKUP)
            arquivoPrincipal.writeText(jsonAtualizado, Charsets.UTF_8)

            val historicoAtualizado = listarHistoricoLocal(usuarioId)
            val treeUriStr = prefs.getString(keyTreeUri(usuarioId), null)
            prefs.edit()
                .putLong(keyUltimoBackupMillis(usuarioId), agora)
                .putInt(keyTotalClientes(usuarioId), snapshotRestaurado.clientes.size)
                .putInt(keyTotalProdutos(usuarioId), snapshotRestaurado.produtos.size)
                .putInt(keyTotalPedidos(usuarioId), snapshotRestaurado.pedidos.size)
                .apply()

            val novoResumo = BackupResumo(
                ultimaAtualizacaoMillis = agora,
                totalClientes = snapshotRestaurado.clientes.size,
                totalProdutos = snapshotRestaurado.produtos.size,
                totalPedidos = snapshotRestaurado.pedidos.size,
                pastaExternaConfigurada = !treeUriStr.isNullOrBlank(),
                nomePastaExterna = extrairNomePasta(treeUriStr),
                ultimoErroPastaExterna = prefs.getString(keyUltimoErroSaf(usuarioId), null),
                emailBackupConfigurado = prefs.getString(keyEmailBackup(usuarioId), "").orEmpty(),
                quantidadeHistoricoLocal = historicoAtualizado.size
            )
            if (usuarioAtualId == usuarioId) {
                _historicoLocal.value = historicoAtualizado
                _resumo.value = novoResumo
            }
            novoResumo
        }
    }

    /**
     * Migra uma única vez as configurações e arquivos de backup do modelo antigo (global)
     * para o primeiro usuário cadastrado, preservando a configuração da conta original
     * sem vazar preferências ou arquivos para novos usuários.
     */
    private suspend fun migrarConfiguracaoLegadaSeNecessario() {
        if (prefs.getBoolean(KEY_LEGACY_MIGRATED, false)) return

        val primeiroUsuarioId = database.usuarioDao().buscarPrimeiroUsuarioId() ?: return
        val editor = prefs.edit()

        val legacyTreeUri = prefs.getString(LEGACY_KEY_TREE_URI, null)
        if (!legacyTreeUri.isNullOrBlank() && prefs.getString(keyTreeUri(primeiroUsuarioId), null).isNullOrBlank()) {
            editor.putString(keyTreeUri(primeiroUsuarioId), legacyTreeUri)
        }
        val legacyUltimoBackup = prefs.getLong(LEGACY_KEY_ULTIMO_BACKUP_MILLIS, -1L)
        if (legacyUltimoBackup > 0L && prefs.getLong(keyUltimoBackupMillis(primeiroUsuarioId), -1L) <= 0L) {
            editor.putLong(keyUltimoBackupMillis(primeiroUsuarioId), legacyUltimoBackup)
            editor.putInt(keyTotalClientes(primeiroUsuarioId), prefs.getInt(LEGACY_KEY_TOTAL_CLIENTES, 0))
            editor.putInt(keyTotalProdutos(primeiroUsuarioId), prefs.getInt(LEGACY_KEY_TOTAL_PRODUTOS, 0))
            editor.putInt(keyTotalPedidos(primeiroUsuarioId), prefs.getInt(LEGACY_KEY_TOTAL_PEDIDOS, 0))
        }
        val legacyErroSaf = prefs.getString(LEGACY_KEY_ULTIMO_ERRO_SAF, null)
        if (!legacyErroSaf.isNullOrBlank() && prefs.getString(keyUltimoErroSaf(primeiroUsuarioId), null).isNullOrBlank()) {
            editor.putString(keyUltimoErroSaf(primeiroUsuarioId), legacyErroSaf)
        }
        val legacyEmailBackup = prefs.getString(LEGACY_KEY_EMAIL_BACKUP, null)
        if (!legacyEmailBackup.isNullOrBlank() && prefs.getString(keyEmailBackup(primeiroUsuarioId), null).isNullOrBlank()) {
            editor.putString(keyEmailBackup(primeiroUsuarioId), legacyEmailBackup)
        }

        editor
            .remove(LEGACY_KEY_TREE_URI)
            .remove(LEGACY_KEY_ULTIMO_BACKUP_MILLIS)
            .remove(LEGACY_KEY_TOTAL_CLIENTES)
            .remove(LEGACY_KEY_TOTAL_PRODUTOS)
            .remove(LEGACY_KEY_TOTAL_PEDIDOS)
            .remove(LEGACY_KEY_ULTIMO_ERRO_SAF)
            .remove(LEGACY_KEY_EMAIL_BACKUP)
            .putBoolean(KEY_LEGACY_MIGRATED, true)
            .apply()

        // Move arquivos legados da raiz de backups para a pasta do primeiro usuário
        val arquivoLegado = File(pastaBackupsRaiz, NOME_ARQUIVO_BACKUP)
        if (arquivoLegado.exists() && arquivoLegado.isFile) {
            val destino = File(pastaBackupsUsuario(primeiroUsuarioId), NOME_ARQUIVO_BACKUP)
            if (!destino.exists()) {
                moverArquivo(arquivoLegado, destino)
            } else {
                arquivoLegado.delete()
            }
        }

        val historicoLegado = File(pastaBackupsRaiz, "historico")
        if (historicoLegado.exists() && historicoLegado.isDirectory) {
            val destinoHistorico = pastaHistoricoUsuario(primeiroUsuarioId)
            historicoLegado.listFiles()?.forEach { arquivo ->
                if (arquivo.isFile && arquivo.name.endsWith(".json")) {
                    val destino = File(destinoHistorico, arquivo.name)
                    if (!destino.exists()) {
                        moverArquivo(arquivo, destino)
                    } else {
                        arquivo.delete()
                    }
                }
            }
            if (historicoLegado.listFiles().isNullOrEmpty()) {
                historicoLegado.delete()
            }
        }
    }

    private fun moverArquivo(origem: File, destino: File) {
        if (!origem.renameTo(destino)) {
            runCatching {
                origem.copyTo(destino, overwrite = true)
                origem.delete()
            }
        }
    }

    private fun gravarNaPastaSaf(treeUri: Uri, nomeArquivo: String, json: String) {
        val resolver = context.contentResolver
        val treeDocId = DocumentsContract.getTreeDocumentId(treeUri)
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, treeDocId)

        var existingDocUri: Uri? = null
        resolver.query(
            childrenUri,
            arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME
            ),
            null,
            null,
            null
        )?.use { cursor ->
            val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            while (cursor.moveToNext()) {
                val name = cursor.getString(nameIdx)
                if (name == nomeArquivo) {
                    val docId = cursor.getString(idIdx)
                    existingDocUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                    break
                }
            }
        }

        val targetUri = existingDocUri ?: run {
            val parentDocUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, treeDocId)
            DocumentsContract.createDocument(
                resolver,
                parentDocUri,
                "application/json",
                nomeArquivo
            ) ?: throw IllegalStateException("Falha ao criar arquivo na pasta selecionada")
        }

        resolver.openOutputStream(targetUri, "wt")?.use { out ->
            out.write(json.toByteArray(Charsets.UTF_8))
            out.flush()
        } ?: throw IllegalStateException("Falha ao abrir arquivo para escrita")
    }

    private fun limparHistoricoAntigo(usuarioId: Long) {
        val arquivos = pastaHistoricoUsuario(usuarioId).listFiles()
            ?.filter { it.isFile && it.name.endsWith(".json") }
            ?.sortedByDescending { it.lastModified() }
            .orEmpty()

        arquivos.drop(MAX_HISTORICO).forEach { it.delete() }
    }

    private fun listarHistoricoLocal(usuarioId: Long): List<BackupSnapshotInfo> =
        pastaHistoricoUsuario(usuarioId).listFiles()
            ?.filter { it.isFile && it.name.endsWith(".json") }
            ?.sortedByDescending { it.lastModified() }
            ?.map { file ->
                BackupSnapshotInfo(
                    nomeArquivo = file.name,
                    caminhoAbsoluto = file.absolutePath,
                    dataMillis = file.lastModified(),
                    tamanhoBytes = file.length()
                )
            }
            .orEmpty()

    private fun carregarResumoSalvo(usuarioId: Long, quantidadeHistorico: Int): BackupResumo {
        val ultima = prefs.getLong(keyUltimoBackupMillis(usuarioId), -1L)
        val treeUriStr = prefs.getString(keyTreeUri(usuarioId), null)
        return BackupResumo(
            ultimaAtualizacaoMillis = if (ultima > 0L) ultima else null,
            totalClientes = prefs.getInt(keyTotalClientes(usuarioId), 0),
            totalProdutos = prefs.getInt(keyTotalProdutos(usuarioId), 0),
            totalPedidos = prefs.getInt(keyTotalPedidos(usuarioId), 0),
            pastaExternaConfigurada = !treeUriStr.isNullOrBlank(),
            nomePastaExterna = extrairNomePasta(treeUriStr),
            ultimoErroPastaExterna = prefs.getString(keyUltimoErroSaf(usuarioId), null),
            emailBackupConfigurado = prefs.getString(keyEmailBackup(usuarioId), "").orEmpty(),
            quantidadeHistoricoLocal = quantidadeHistorico
        )
    }

    private fun nomeArquivoBackupExterno(usuario: Usuario): String {
        val slug = usuario.email
            .trim()
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .take(40)
        return if (slug.isNotBlank()) {
            "artesao_backup_$slug.json"
        } else {
            "artesao_backup_conta_${usuario.id}.json"
        }
    }

    private fun extrairNomePasta(treeUriStr: String?): String? {
        if (treeUriStr.isNullOrBlank()) return null
        return runCatching {
            val decoded = Uri.decode(treeUriStr)
            decoded.substringAfterLast(":").substringAfterLast("/").ifBlank { "Pasta selecionada" }
        }.getOrDefault("Pasta selecionada")
    }

    private fun keyTreeUri(usuarioId: Long) = "u_${usuarioId}_backup_tree_uri"
    private fun keyUltimoBackupMillis(usuarioId: Long) = "u_${usuarioId}_ultimo_backup_millis"
    private fun keyTotalClientes(usuarioId: Long) = "u_${usuarioId}_total_clientes"
    private fun keyTotalProdutos(usuarioId: Long) = "u_${usuarioId}_total_produtos"
    private fun keyTotalPedidos(usuarioId: Long) = "u_${usuarioId}_total_pedidos"
    private fun keyUltimoErroSaf(usuarioId: Long) = "u_${usuarioId}_ultimo_erro_saf"
    private fun keyEmailBackup(usuarioId: Long) = "u_${usuarioId}_email_backup"

    companion object {
        const val NOME_ARQUIVO_BACKUP = "artesao_backup_completo.json"
        private const val DEBOUNCE_MILLIS = 1_500L
        private const val MAX_HISTORICO = 5
        private const val PREFS_NAME = "artesao_backup_prefs"
        private const val KEY_LEGACY_MIGRATED = "multiuser_backup_migrated_v1"
        private const val LEGACY_KEY_TREE_URI = "backup_tree_uri"
        private const val LEGACY_KEY_ULTIMO_BACKUP_MILLIS = "ultimo_backup_millis"
        private const val LEGACY_KEY_TOTAL_CLIENTES = "total_clientes"
        private const val LEGACY_KEY_TOTAL_PRODUTOS = "total_produtos"
        private const val LEGACY_KEY_TOTAL_PEDIDOS = "total_pedidos"
        private const val LEGACY_KEY_ULTIMO_ERRO_SAF = "ultimo_erro_saf"
        private const val LEGACY_KEY_EMAIL_BACKUP = "email_backup"
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        private val HISTORICO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss", Locale.US)
    }
}
