package com.artesao.app.data.backup

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import androidx.room.InvalidationTracker
import com.artesao.app.data.local.ArtesaoDatabase
import com.artesao.app.domain.model.BackupResumo
import com.artesao.app.domain.model.BackupSnapshotInfo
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
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Motor de backup completo automático.
 * Observa todas as tabelas de negócio via Room InvalidationTracker e,
 * a cada atualização, gera um snapshot JSON completo de tudo em segundo plano:
 * 1) Arquivo principal local + histórico dos últimos 5 snapshots.
 * 2) Gravação automática na pasta SAF escolhida pela artesã (ex.: Google Drive / Documentos).
 */
class BackupManager(
    private val context: Context,
    private val database: ArtesaoDatabase,
    private val authRepository: AuthRepository
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val backupMutex = Mutex()

    @Volatile
    private var restaurando = false
    private var debounceJob: Job? = null

    private val pastaBackups: File
        get() = File(context.filesDir, "backups").apply { mkdirs() }

    private val pastaHistorico: File
        get() = File(pastaBackups, "historico").apply { mkdirs() }

    private val _resumo = MutableStateFlow(carregarResumoSalvo())
    val resumo: StateFlow<BackupResumo> = _resumo.asStateFlow()

    private val _historicoLocal = MutableStateFlow<List<BackupSnapshotInfo>>(emptyList())
    val historicoLocal: StateFlow<List<BackupSnapshotInfo>> = _historicoLocal.asStateFlow()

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
            atualizarHistoricoLocal()
            // Garante que exista ao menos um backup inicial se já houver dados cadastrados
            val snap = database.backupDao().capturarSnapshotCompleto()
            val temDados = snap.clientes.isNotEmpty() || snap.produtos.isNotEmpty() || snap.pedidos.isNotEmpty()
            if (temDados && obterArquivoBackupMaisRecente() == null) {
                executarBackupAgora()
            } else {
                _resumo.value = _resumo.value.copy(
                    totalClientes = snap.clientes.size,
                    totalProdutos = snap.produtos.size,
                    totalPedidos = snap.pedidos.size,
                    quantidadeHistoricoLocal = _historicoLocal.value.size
                )
            }
        }
    }

    private fun agendarBackupAutomatico() {
        debounceJob?.cancel()
        debounceJob = scope.launch {
            delay(DEBOUNCE_MILLIS)
            executarBackupAgora()
        }
    }

    suspend fun executarBackupAgora(): Result<BackupResumo> = withContext(Dispatchers.IO) {
        backupMutex.withLock {
            runCatching {
                val snapshot = database.backupDao().capturarSnapshotCompleto()
                val usuario = authRepository.observarUsuarioLogado().firstOrNull()
                val agora = System.currentTimeMillis()

                val payload = BackupPayload(
                    geradoEmMillis = agora,
                    usuarioNome = usuario?.nome.orEmpty(),
                    usuarioEmail = usuario?.email.orEmpty(),
                    snapshot = snapshot
                )
                val json = BackupJsonCodec.encode(payload)

                // 1. Grava arquivo principal local (sempre o estado completo mais recente)
                val arquivoPrincipal = File(pastaBackups, NOME_ARQUIVO_BACKUP)
                arquivoPrincipal.writeText(json, Charsets.UTF_8)

                // 2. Grava cópia no histórico rotativo (últimos 5 snapshots)
                val sufixoData = Instant.ofEpochMilli(agora)
                    .atZone(ZoneId.systemDefault())
                    .format(HISTORICO_FORMATTER)
                val arquivoHistorico = File(pastaHistorico, "artesao_backup_$sufixoData.json")
                arquivoHistorico.writeText(json, Charsets.UTF_8)
                limparHistoricoAntigo()
                atualizarHistoricoLocal()

                // 3. Se houver pasta externa SAF (Drive / Documentos), grava automaticamente nela também
                var erroPastaExterna: String? = null
                val treeUriStr = prefs.getString(KEY_TREE_URI, null)
                if (!treeUriStr.isNullOrBlank()) {
                    try {
                        gravarNaPastaSaf(Uri.parse(treeUriStr), json)
                    } catch (e: Exception) {
                        erroPastaExterna = "Não foi possível gravar na pasta externa (${e.message ?: "erro de acesso"})"
                    }
                }

                prefs.edit()
                    .putLong(KEY_ULTIMO_BACKUP_MILLIS, agora)
                    .putInt(KEY_TOTAL_CLIENTES, snapshot.clientes.size)
                    .putInt(KEY_TOTAL_PRODUTOS, snapshot.produtos.size)
                    .putInt(KEY_TOTAL_PEDIDOS, snapshot.pedidos.size)
                    .putString(KEY_ULTIMO_ERRO_SAF, erroPastaExterna)
                    .apply()

                val novoResumo = BackupResumo(
                    ultimaAtualizacaoMillis = agora,
                    totalClientes = snapshot.clientes.size,
                    totalProdutos = snapshot.produtos.size,
                    totalPedidos = snapshot.pedidos.size,
                    pastaExternaConfigurada = !treeUriStr.isNullOrBlank(),
                    nomePastaExterna = extrairNomePasta(treeUriStr),
                    ultimoErroPastaExterna = erroPastaExterna,
                    emailBackupConfigurado = prefs.getString(KEY_EMAIL_BACKUP, "").orEmpty(),
                    quantidadeHistoricoLocal = _historicoLocal.value.size
                )
                _resumo.value = novoResumo
                novoResumo
            }
        }
    }

    fun salvarEmailBackup(email: String): Result<String> {
        val limpo = email.trim().lowercase()
        if (limpo.isNotEmpty() && !EMAIL_REGEX.matches(limpo)) {
            return Result.failure(IllegalArgumentException("Informe um e-mail válido"))
        }
        prefs.edit().putString(KEY_EMAIL_BACKUP, limpo).apply()
        _resumo.value = _resumo.value.copy(emailBackupConfigurado = limpo)
        return Result.success(limpo)
    }

    suspend fun configurarPastaExterna(treeUri: Uri): Result<BackupResumo> = withContext(Dispatchers.IO) {
        runCatching {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            runCatching {
                context.contentResolver.takePersistableUriPermission(treeUri, flags)
            }
            prefs.edit()
                .putString(KEY_TREE_URI, treeUri.toString())
                .remove(KEY_ULTIMO_ERRO_SAF)
                .apply()
            executarBackupAgora().getOrThrow()
        }
    }

    fun removerPastaExterna() {
        prefs.edit()
            .remove(KEY_TREE_URI)
            .remove(KEY_ULTIMO_ERRO_SAF)
            .apply()
        _resumo.value = _resumo.value.copy(
            pastaExternaConfigurada = false,
            nomePastaExterna = null,
            ultimoErroPastaExterna = null
        )
    }

    suspend fun restaurarDeUri(uri: Uri): Result<BackupResumo> = withContext(Dispatchers.IO) {
        runCatching {
            val json = context.contentResolver.openInputStream(uri)?.use { stream ->
                stream.bufferedReader(Charsets.UTF_8).readText()
            } ?: throw IllegalStateException("Não foi possível ler o arquivo selecionado")
            restaurarJson(json)
        }
    }

    suspend fun restaurarDeArquivoLocal(caminho: String): Result<BackupResumo> = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(caminho)
            if (!file.exists()) throw IllegalStateException("Arquivo de backup não encontrado")
            val json = file.readText(Charsets.UTF_8)
            restaurarJson(json)
        }
    }

    fun obterArquivoBackupMaisRecente(): File? {
        val arquivo = File(pastaBackups, NOME_ARQUIVO_BACKUP)
        return if (arquivo.exists() && arquivo.length() > 0L) arquivo else null
    }

    private suspend fun restaurarJson(json: String): BackupResumo {
        val payload = BackupJsonCodec.decode(json)
        return backupMutex.withLock {
            restaurando = true
            try {
                database.backupDao().restaurarSnapshotCompleto(payload.snapshot)
            } finally {
                restaurando = false
            }
            // Atualiza o snapshot principal e resumo após restaurar
            val agora = System.currentTimeMillis()
            val arquivoPrincipal = File(pastaBackups, NOME_ARQUIVO_BACKUP)
            arquivoPrincipal.writeText(json, Charsets.UTF_8)

            val treeUriStr = prefs.getString(KEY_TREE_URI, null)
            prefs.edit()
                .putLong(KEY_ULTIMO_BACKUP_MILLIS, agora)
                .putInt(KEY_TOTAL_CLIENTES, payload.snapshot.clientes.size)
                .putInt(KEY_TOTAL_PRODUTOS, payload.snapshot.produtos.size)
                .putInt(KEY_TOTAL_PEDIDOS, payload.snapshot.pedidos.size)
                .apply()

            val novoResumo = BackupResumo(
                ultimaAtualizacaoMillis = agora,
                totalClientes = payload.snapshot.clientes.size,
                totalProdutos = payload.snapshot.produtos.size,
                totalPedidos = payload.snapshot.pedidos.size,
                pastaExternaConfigurada = !treeUriStr.isNullOrBlank(),
                nomePastaExterna = extrairNomePasta(treeUriStr),
                ultimoErroPastaExterna = prefs.getString(KEY_ULTIMO_ERRO_SAF, null),
                emailBackupConfigurado = prefs.getString(KEY_EMAIL_BACKUP, "").orEmpty(),
                quantidadeHistoricoLocal = _historicoLocal.value.size
            )
            _resumo.value = novoResumo
            novoResumo
        }
    }

    private fun gravarNaPastaSaf(treeUri: Uri, json: String) {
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
                if (name == NOME_ARQUIVO_BACKUP) {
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
                NOME_ARQUIVO_BACKUP
            ) ?: throw IllegalStateException("Falha ao criar arquivo na pasta selecionada")
        }

        resolver.openOutputStream(targetUri, "wt")?.use { out ->
            out.write(json.toByteArray(Charsets.UTF_8))
            out.flush()
        } ?: throw IllegalStateException("Falha ao abrir arquivo para escrita")
    }

    private fun limparHistoricoAntigo() {
        val arquivos = pastaHistorico.listFiles()
            ?.filter { it.isFile && it.name.endsWith(".json") }
            ?.sortedByDescending { it.lastModified() }
            .orEmpty()

        arquivos.drop(MAX_HISTORICO).forEach { it.delete() }
    }

    private fun atualizarHistoricoLocal() {
        val lista = pastaHistorico.listFiles()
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
        _historicoLocal.value = lista
    }

    private fun carregarResumoSalvo(): BackupResumo {
        val ultima = prefs.getLong(KEY_ULTIMO_BACKUP_MILLIS, -1L)
        val treeUriStr = prefs.getString(KEY_TREE_URI, null)
        return BackupResumo(
            ultimaAtualizacaoMillis = if (ultima > 0L) ultima else null,
            totalClientes = prefs.getInt(KEY_TOTAL_CLIENTES, 0),
            totalProdutos = prefs.getInt(KEY_TOTAL_PRODUTOS, 0),
            totalPedidos = prefs.getInt(KEY_TOTAL_PEDIDOS, 0),
            pastaExternaConfigurada = !treeUriStr.isNullOrBlank(),
            nomePastaExterna = extrairNomePasta(treeUriStr),
            ultimoErroPastaExterna = prefs.getString(KEY_ULTIMO_ERRO_SAF, null),
            emailBackupConfigurado = prefs.getString(KEY_EMAIL_BACKUP, "").orEmpty(),
            quantidadeHistoricoLocal = 0
        )
    }

    private fun extrairNomePasta(treeUriStr: String?): String? {
        if (treeUriStr.isNullOrBlank()) return null
        return runCatching {
            val decoded = Uri.decode(treeUriStr)
            decoded.substringAfterLast(":").substringAfterLast("/").ifBlank { "Pasta selecionada" }
        }.getOrDefault("Pasta selecionada")
    }

    companion object {
        const val NOME_ARQUIVO_BACKUP = "artesao_backup_completo.json"
        private const val DEBOUNCE_MILLIS = 1_500L
        private const val MAX_HISTORICO = 5
        private const val PREFS_NAME = "artesao_backup_prefs"
        private const val KEY_TREE_URI = "backup_tree_uri"
        private const val KEY_ULTIMO_BACKUP_MILLIS = "ultimo_backup_millis"
        private const val KEY_TOTAL_CLIENTES = "total_clientes"
        private const val KEY_TOTAL_PRODUTOS = "total_produtos"
        private const val KEY_TOTAL_PEDIDOS = "total_pedidos"
        private const val KEY_ULTIMO_ERRO_SAF = "ultimo_erro_saf"
        private const val KEY_EMAIL_BACKUP = "email_backup"
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        private val HISTORICO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss", Locale.US)
    }
}
