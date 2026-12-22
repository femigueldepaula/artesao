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
    fun `ThemePreferences inicia com Ameixa e Rose e persiste tema selecionado entre reinicios`() {
        val sharedPrefs = InMemorySharedPreferences()

        // Instalação limpa -> padrão Ameixa & Rosé
        val prefs1 = SharedPreferencesThemePreferences(sharedPrefs)
        assertEquals(AppLayoutTheme.AMEIXA_ROSE, prefs1.temaAtual.value)

        // Altera para Botânico Esmeralda
        prefs1.selecionarTema(AppLayoutTheme.BOTANICO_ESMERALDA)
        assertEquals(AppLayoutTheme.BOTANICO_ESMERALDA, prefs1.temaAtual.value)

        // Nova instância simulando reinício do app -> mantém Botânico Esmeralda
        val prefs2 = SharedPreferencesThemePreferences(sharedPrefs)
        assertEquals(AppLayoutTheme.BOTANICO_ESMERALDA, prefs2.temaAtual.value)

        // Altera para Índigo Minimalista -> persiste
        prefs2.selecionarTema(AppLayoutTheme.INDIGO_MINIMALISTA)
        val prefs3 = SharedPreferencesThemePreferences(sharedPrefs)
        assertEquals(AppLayoutTheme.INDIGO_MINIMALISTA, prefs3.temaAtual.value)

        // Valor corrompido nas preferências -> fallback seguro para Ameixa & Rosé
        sharedPrefs.edit()
            .putString(SharedPreferencesThemePreferences.KEY_LAYOUT_THEME, "corrompido")
            .apply()
        val prefs4 = SharedPreferencesThemePreferences(sharedPrefs)
        assertEquals(AppLayoutTheme.AMEIXA_ROSE, prefs4.temaAtual.value)
    }

    @Test
    fun `ContaBackupViewModel reflete tema salvo e atualiza estado imediatamente ao trocar`() = runTest {
        val sharedPrefs = InMemorySharedPreferences()
        val themePreferences = SharedPreferencesThemePreferences(sharedPrefs)
        val viewModel = ContaBackupViewModel(
            authRepository = StubAuthRepository(
                Usuario(id = 1L, nome = "Ateliê da Vivi", email = "vivi@atelie.com")
            ),
            backupService = FakeBackupService(),
            themePreferences = themePreferences
        )

        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        // Padrão inicial
        assertEquals(AppLayoutTheme.AMEIXA_ROSE, viewModel.uiState.value.temaAtual)

        // Seleciona Botânico Esmeralda
        viewModel.selecionarTema(AppLayoutTheme.BOTANICO_ESMERALDA)
        assertEquals(AppLayoutTheme.BOTANICO_ESMERALDA, viewModel.uiState.value.temaAtual)
        assertEquals(AppLayoutTheme.BOTANICO_ESMERALDA, themePreferences.temaAtual.value)

        // Seleciona Índigo Minimalista
        viewModel.selecionarTema(AppLayoutTheme.INDIGO_MINIMALISTA)
        assertEquals(AppLayoutTheme.INDIGO_MINIMALISTA, viewModel.uiState.value.temaAtual)
        assertEquals(AppLayoutTheme.INDIGO_MINIMALISTA, themePreferences.temaAtual.value)

        // Volta para Ameixa & Rosé
        viewModel.selecionarTema(AppLayoutTheme.AMEIXA_ROSE)
        assertEquals(AppLayoutTheme.AMEIXA_ROSE, viewModel.uiState.value.temaAtual)

        collectJob.cancel()
    }
}
