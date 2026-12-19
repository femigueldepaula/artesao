package com.artesao.app.ui.auth

import com.artesao.app.domain.model.Usuario

data class AuthUiState(
    val carregandoSessao: Boolean = true,
    val usuarioLogado: Usuario? = null,
    val modoCadastro: Boolean = false,
    val nome: String = "",
    val email: String = "",
    val senha: String = "",
    val confirmarSenha: String = "",
    val erroMensagem: String? = null,
    val sucessoMensagem: String? = null,
    val processando: Boolean = false,
    val dialogoRedefinirSenhaAberto: Boolean = false,
    val emailRedefinicao: String = "",
    val novaSenhaRedefinicao: String = "",
    val confirmarNovaSenhaRedefinicao: String = "",
    val erroRedefinicao: String? = null,
    val processandoRedefinicao: Boolean = false
)
