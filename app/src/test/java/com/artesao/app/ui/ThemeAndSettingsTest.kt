package com.artesao.app.ui

import android.content.SharedPreferences
import android.net.Uri
import com.artesao.app.data.backup.BackupService
import com.artesao.app.data.preferences.SharedPreferencesThemePreferences
import com.artesao.app.domain.model.BackupResumo
import com.artesao.app.domain.model.BackupSnapshotInfo
import com.artesao.app.domain.model.Usuario
import com.artesao.app.domain.repository.AuthRepository
import com.artesao.app.domain.repository.AuthResult
import com.artesao.app.testing.MainDispatcherRule
import com.artesao.app.ui.conta.ContaBackupViewModel
import com.artesao.app.ui.theme.AppLayoutTheme
import java.io.File
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

private class InMemorySharedPreferences : SharedPreferences {
    private val values = mutableMapOf<String, Any?>()

    override fun getAll(): MutableMap<String, *> = values.toMutableMap()

    override fun getString(key: String?, defValue: String?): String? =
        (values[key] as? String) ?: defValue

    @Suppress("UNCHECKED_CAST")
    override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? =
        (values[key] as? MutableSet<String>) ?: defValues

    override fun getInt(key: String?, defValue: Int): Int =
        (values[key] as? Int) ?: defValue

    override fun getLong(key: String?, defValue: Long): Long =
        (values[key] as? Long) ?: defValue

    override fun getFloat(key: String?, defValue: Float): Float =
        (values[key] as? Float) ?: defValue

    override fun getBoolean(key: String?, defValue: Boolean): Boolean =
        (values[key] as? Boolean) ?: defValue

    override fun contains(key: String?): Boolean = values.containsKey(key)

    override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
        private val pending = mutableMapOf<String, Any?>()
        private var clearAll = false

        override fun putString(key: String?, value: String?): SharedPreferences.Editor = apply {
            if (key != null) pending[key] = value
        }

        override fun putStringSet(
            key: String?,
            values: MutableSet<String>?
        ): SharedPreferences.Editor = apply {
            if (key != null) pending[key] = values
        }

        override fun putInt(key: String?, value: Int): SharedPreferences.Editor = apply {
            if (key != null) pending[key] = value
        }

        override fun putLong(key: String?, value: Long): SharedPreferences.Editor = apply {
            if (key != null) pending[key] = value
        }

        override fun putFloat(key: String?, value: Float): SharedPreferences.Editor = apply {
            if (key != null) pending[key] = value
        }

        override fun putBoolean(key: String?, value: Boolean): SharedPreferences.Editor = apply {
            if (key != null) pending[key] = value
        }

        override fun remove(key: String?): SharedPreferences.Editor = apply {
            if (key != null) pending[key] = null
        }

        override fun clear(): SharedPreferences.Editor = apply {
            clearAll = true
        }

        override fun commit(): Boolean {
            apply()
            return true
        }

        override fun apply() {
            if (clearAll) values.clear()
            pending.forEach { (k, v) ->
                if (v == null) values.remove(k) else values[k] = v
            }
        }
    }

    override fun registerOnSharedPreferenceChangeListener(
        listener: SharedPreferences.OnSharedPreferenceChangeListener?
    ) = Unit

    override fun unregisterOnSharedPreferenceChangeListener(
        listener: SharedPreferences.OnSharedPreferenceChangeListener?
    ) = Unit
}

private class StubAuthRepository(usuarioInicial: Usuario? = null) : AuthRepository {
    private val logado = MutableStateFlow(usuarioInicial)

    fun definirUsuario(usuario: Usuario?) {
        logado.value = usuario
    }

    override fun observarUsuarioLogado(): Flow<Usuario?> = logado.asStateFlow()
    override fun observarUsuarioLogadoId(): Flow<Long?> = logado.map { it?.id }
    override fun obterUsuarioLogadoIdAtual(): Long? = logado.value?.id
    override suspend fun temUsuarioCadastrado(): Boolean = logado.value != null
    override suspend fun cadastrar(nome: String, email: String, senha: String): AuthResult =
        AuthResult.Erro("Não utilizado no teste")
    override suspend fun entrar(email: String, senha: String): AuthResult =
        AuthResult.Erro("Não utilizado no teste")
    override suspend fun redefinirSenha(email: String, novaSenha: String): AuthResult =
        AuthResult.Erro("Não utilizado no teste")
    override suspend fun sair() {
        logado.value = null
    }
}

private class FakeBackupService : BackupService {
    private val _resumo = MutableStateFlow(BackupResumo())
    override val resumo: StateFlow<BackupResumo> = _resumo.asStateFlow()

    private val _historico = MutableStateFlow<List<BackupSnapshotInfo>>(emptyList())
    override val historicoLocal: StateFlow<List<BackupSnapshotInfo>> = _historico.asStateFlow()

    override suspend fun executarBackupAgora(): Result<BackupResumo> = Result.success(_resumo.value)
    override fun salvarEmailBackup(email: String): Result<String> = Result.success(email.trim())
    override suspend fun configurarPastaExterna(treeUri: Uri): Result<BackupResumo> =
        Result.success(_resumo.value)
    override fun removerPastaExterna() = Unit
    override suspend fun restaurarDeUri(uri: Uri): Result<BackupResumo> =
        Result.success(_resumo.value)
    override suspend fun restaurarDeArquivoLocal(caminho: String): Result<BackupResumo> =
        Result.success(_resumo.value)
    override fun obterArquivoBackupMaisRecente(): File? = null
}

@OptIn(ExperimentalCoroutinesApi::class)
class ThemeAndSettingsTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val usuarioA = Usuario(id = 1L, nome = "Ateliê A", email = "a@atelie.com")
    private val usuarioB = Usuario(id = 2L, nome = "Ateliê B", email = "b@atelie.com")

    @Test
    fun `AppLayoutTheme fromId resolve todos os ids e retorna Ameixa e Rose como padrao`() {
        assertEquals(
            AppLayoutTheme.BOTANICO_ESMERALDA,
            AppLayoutTheme.fromId("botanico_esmeralda")
        )
        assertEquals(
            AppLayoutTheme.AMEIXA_ROSE,
            AppLayoutTheme.fromId("ameixa_rose")
        )
        assertEquals(
            AppLayoutTheme.INDIGO_MINIMALISTA,
            AppLayoutTheme.fromId("indigo_minimalista")
        )
        assertEquals(AppLayoutTheme.AMEIXA_ROSE, AppLayoutTheme.fromId(null))
        assertEquals(AppLayoutTheme.AMEIXA_ROSE, AppLayoutTheme.fromId(""))
        assertEquals(AppLayoutTheme.AMEIXA_ROSE, AppLayoutTheme.fromId("tema_inexistente"))
    }

    @Test
    fun `ThemePreferences isola tema por sessao de usuario e persiste entre reinicios`() =
        runTest(UnconfinedTestDispatcher()) {
            val sharedPrefs = InMemorySharedPreferences()
            val authRepository = StubAuthRepository(usuarioInicial = null)

            val prefs = SharedPreferencesThemePreferences(
                prefs = sharedPrefs,
                authRepository = authRepository,
                scope = backgroundScope
            )

            // Sem usuário autenticado -> padrão Ameixa & Rosé, seleção ignorada
            assertEquals(AppLayoutTheme.AMEIXA_ROSE, prefs.temaAtual.value)
            prefs.selecionarTema(AppLayoutTheme.BOTANICO_ESMERALDA)
            assertEquals(AppLayoutTheme.AMEIXA_ROSE, prefs.temaAtual.value)

            // Usuário A entra -> inicia no padrão e escolhe Botânico Esmeralda
            authRepository.definirUsuario(usuarioA)
            assertEquals(AppLayoutTheme.AMEIXA_ROSE, prefs.temaAtual.value)
            prefs.selecionarTema(AppLayoutTheme.BOTANICO_ESMERALDA)
            assertEquals(AppLayoutTheme.BOTANICO_ESMERALDA, prefs.temaAtual.value)

            // Logout -> volta para padrão Ameixa & Rosé na tela de login
            authRepository.sair()
            assertEquals(AppLayoutTheme.AMEIXA_ROSE, prefs.temaAtual.value)

            // Usuário B entra -> inicia no padrão (não herda tema do Usuário A) e escolhe Índigo
            authRepository.definirUsuario(usuarioB)
            assertEquals(AppLayoutTheme.AMEIXA_ROSE, prefs.temaAtual.value)
            prefs.selecionarTema(AppLayoutTheme.INDIGO_MINIMALISTA)
            assertEquals(AppLayoutTheme.INDIGO_MINIMALISTA, prefs.temaAtual.value)

            // Volta para Usuário A -> restaura Botânico Esmeralda
            authRepository.definirUsuario(usuarioA)
            assertEquals(AppLayoutTheme.BOTANICO_ESMERALDA, prefs.temaAtual.value)

            // Nova instância simulando reinício do app com Usuário A logado -> mantém Botânico Esmeralda
            val prefsAposReinicio = SharedPreferencesThemePreferences(
                prefs = sharedPrefs,
                authRepository = authRepository,
                scope = backgroundScope
            )
            assertEquals(AppLayoutTheme.BOTANICO_ESMERALDA, prefsAposReinicio.temaAtual.value)

            // Valor corrompido para Usuário A -> fallback para Ameixa & Rosé sem afetar Usuário B
            sharedPrefs.edit()
                .putString(SharedPreferencesThemePreferences.chaveDoUsuario(usuarioA.id), "corrompido")
                .apply()
            val prefsComCorrupcao = SharedPreferencesThemePreferences(
                prefs = sharedPrefs,
                authRepository = authRepository,
                scope = backgroundScope
            )
            assertEquals(AppLayoutTheme.AMEIXA_ROSE, prefsComCorrupcao.temaAtual.value)

            authRepository.definirUsuario(usuarioB)
            assertEquals(AppLayoutTheme.INDIGO_MINIMALISTA, prefsComCorrupcao.temaAtual.value)
        }

    @Test
    fun `ContaBackupViewModel reflete tema da sessao e atualiza estado imediatamente ao trocar`() =
        runTest(UnconfinedTestDispatcher()) {
            val sharedPrefs = InMemorySharedPreferences()
            val authRepository = StubAuthRepository(usuarioInicial = usuarioA)
            val themePreferences = SharedPreferencesThemePreferences(
                prefs = sharedPrefs,
                authRepository = authRepository,
                scope = backgroundScope
            )
            val viewModel = ContaBackupViewModel(
                authRepository = authRepository,
                backupService = FakeBackupService(),
                themePreferences = themePreferences
            )

            val collectJob = backgroundScope.launch {
                viewModel.uiState.collect()
            }

            // Padrão inicial da sessão do Usuário A
            assertEquals(AppLayoutTheme.AMEIXA_ROSE, viewModel.uiState.value.temaAtual)

            // Seleciona Botânico Esmeralda
            viewModel.selecionarTema(AppLayoutTheme.BOTANICO_ESMERALDA)
            assertEquals(AppLayoutTheme.BOTANICO_ESMERALDA, viewModel.uiState.value.temaAtual)
            assertEquals(AppLayoutTheme.BOTANICO_ESMERALDA, themePreferences.temaAtual.value)

            // Troca de sessão para Usuário B -> UI reflete padrão Ameixa & Rosé do Usuário B
            authRepository.definirUsuario(usuarioB)
            assertEquals(AppLayoutTheme.AMEIXA_ROSE, viewModel.uiState.value.temaAtual)

            // Usuário B seleciona Índigo Minimalista
            viewModel.selecionarTema(AppLayoutTheme.INDIGO_MINIMALISTA)
            assertEquals(AppLayoutTheme.INDIGO_MINIMALISTA, viewModel.uiState.value.temaAtual)

            // Volta para Usuário A -> UI volta para Botânico Esmeralda
            authRepository.definirUsuario(usuarioA)
            assertEquals(AppLayoutTheme.BOTANICO_ESMERALDA, viewModel.uiState.value.temaAtual)

            collectJob.cancel()
        }
}
