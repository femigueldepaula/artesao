package com.artesao.app.data.preferences

import android.content.Context
import android.content.SharedPreferences
import com.artesao.app.ui.theme.AppLayoutTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface ThemePreferences {
    val temaAtual: StateFlow<AppLayoutTheme>
    fun selecionarTema(tema: AppLayoutTheme)
}

class SharedPreferencesThemePreferences(
    private val prefs: SharedPreferences
) : ThemePreferences {

    constructor(context: Context) : this(
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    )

    private val _temaAtual = MutableStateFlow(lerTemaSalvo())
    override val temaAtual: StateFlow<AppLayoutTheme> = _temaAtual.asStateFlow()

    override fun selecionarTema(tema: AppLayoutTheme) {
        prefs.edit().putString(KEY_LAYOUT_THEME, tema.id).apply()
        _temaAtual.value = tema
    }

    private fun lerTemaSalvo(): AppLayoutTheme =
        AppLayoutTheme.fromId(prefs.getString(KEY_LAYOUT_THEME, null))

    companion object {
        const val PREFS_NAME = "artesao_theme_prefs"
        const val KEY_LAYOUT_THEME = "app_layout_theme"
    }
}
