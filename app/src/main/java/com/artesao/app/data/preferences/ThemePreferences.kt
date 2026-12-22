package com.artesao.app.data.preferences

import android.content.Context
import android.content.SharedPreferences
import com.artesao.app.domain.repository.AuthRepository
import com.artesao.app.ui.theme.AppLayoutTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

interface ThemePreferences {
    val temaAtual: StateFlow<AppLayoutTheme>
    fun selecionarTema(tema: AppLayoutTheme)
}

class SharedPreferencesThemePreferences(
    private val prefs: SharedPreferences,
    private val authRepository: AuthRepository,
    scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
) : ThemePreferences {

    constructor(
        context: Context,
        authRepository: AuthRepository
    ) : this(
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE),
        authRepository = authRepository
    )

    private val _temaAtual = MutableStateFlow(
        lerTemaDoUsuario(authRepository.obterUsuarioLogadoIdAtual())
    )
    override val temaAtual: StateFlow<AppLayoutTheme> = _temaAtual.asStateFlow()

    init {
        scope.launch {
            authRepository.observarUsuarioLogadoId()
                .distinctUntilChanged()
                .collect { usuarioId ->
                    _temaAtual.value = lerTemaDoUsuario(usuarioId)
                }
        }
    }

    override fun selecionarTema(tema: AppLayoutTheme) {
        val usuarioId = authRepository.obterUsuarioLogadoIdAtual() ?: return
        prefs.edit().putString(chaveDoUsuario(usuarioId), tema.id).apply()
        _temaAtual.value = tema
    }

    private fun lerTemaDoUsuario(usuarioId: Long?): AppLayoutTheme {
        if (usuarioId == null || usuarioId <= 0L) {
            return AppLayoutTheme.PADRAO
        }
        return AppLayoutTheme.fromId(prefs.getString(chaveDoUsuario(usuarioId), null))
    }

    companion object {
        const val PREFS_NAME = "artesao_theme_prefs"

        fun chaveDoUsuario(usuarioId: Long): String = "u_${usuarioId}_app_layout_theme"
    }
}
