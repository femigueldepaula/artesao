package com.artesao.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.artesao.app.domain.repository.AuthRepository
import com.artesao.app.domain.repository.AuthResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val jaPossuiUsuario = authRepository.temUsuarioCadastrado()
            _uiState.update { it.copy(modoCadastro = !jaPossuiUsuario) }

            authRepository.observarUsuarioLogado().collect { usuario ->
                _uiState.update { atual ->
                    val acabouDeSair = usuario == null && atual.usuarioLogado != null
                    if (acabouDeSair) {
                        atual.copy(
                            carregandoSessao = false,
                            usuarioLogado = null,
                            modoCadastro = false,
                            nome = "",
                            email = "",
                            senha = "",
                            confirmarSenha = "",
                            erroMensagem = null,
                            sucessoMensagem = null,
                            processando = false
                        )
                    } else {
                        atual.copy(
                            carregandoSessao = false,
                            usuarioLogado = usuario,
                            processando = false
                        )
                    }
                }
            }
        }
    }

    fun alternarModo(modoCadastro: Boolean) {
        _uiState.update {
            it.copy(
                modoCadastro = modoCadastro,
                erroMensagem = null,
                sucessoMensagem = null,
                senha = "",
                confirmarSenha = ""
            )
        }
    }

    fun aoAlterarNome(nome: String) {
        _uiState.update { it.copy(nome = nome, erroMensagem = null, sucessoMensagem = null) }
    }

    fun aoAlterarEmail(email: String) {
        _uiState.update { it.copy(email = email, erroMensagem = null, sucessoMensagem = null) }
    }

    fun aoAlterarSenha(senha: String) {
        _uiState.update { it.copy(senha = senha, erroMensagem = null, sucessoMensagem = null) }
    }

    fun aoAlterarConfirmarSenha(confirmarSenha: String) {
        _uiState.update { it.copy(confirmarSenha = confirmarSenha, erroMensagem = null, sucessoMensagem = null) }
    }

    fun abrirRedefinirSenha() {
        _uiState.update {
            it.copy(
                dialogoRedefinirSenhaAberto = true,
                emailRedefinicao = it.email,
                novaSenhaRedefinicao = "",
                confirmarNovaSenhaRedefinicao = "",
                erroRedefinicao = null,
                processandoRedefinicao = false,
                sucessoMensagem = null
            )
        }
    }

    fun fecharRedefinirSenha() {
        _uiState.update {
            it.copy(
                dialogoRedefinirSenhaAberto = false,
                novaSenhaRedefinicao = "",
                confirmarNovaSenhaRedefinicao = "",
                erroRedefinicao = null,
                processandoRedefinicao = false
            )
        }
    }

    fun aoAlterarEmailRedefinicao(email: String) {
        _uiState.update { it.copy(emailRedefinicao = email, erroRedefinicao = null) }
    }

    fun aoAlterarNovaSenhaRedefinicao(senha: String) {
        _uiState.update { it.copy(novaSenhaRedefinicao = senha, erroRedefinicao = null) }
    }

    fun aoAlterarConfirmarNovaSenhaRedefinicao(confirmarSenha: String) {
        _uiState.update { it.copy(confirmarNovaSenhaRedefinicao = confirmarSenha, erroRedefinicao = null) }
    }

    fun confirmarRedefinirSenha() {
        val state = _uiState.value
        if (state.processandoRedefinicao) return

        if (state.novaSenhaRedefinicao != state.confirmarNovaSenhaRedefinicao) {
            _uiState.update { it.copy(erroRedefinicao = "As senhas não conferem") }
            return
        }

        _uiState.update { it.copy(processandoRedefinicao = true, erroRedefinicao = null) }
        viewModelScope.launch {
            when (val resultado = authRepository.redefinirSenha(state.emailRedefinicao, state.novaSenhaRedefinicao)) {
                is AuthResult.Sucesso -> {
                    _uiState.update {
                        it.copy(
                            dialogoRedefinirSenhaAberto = false,
                            processandoRedefinicao = false,
                            email = resultado.usuario.email,
                            senha = "",
                            confirmarSenha = "",
                            novaSenhaRedefinicao = "",
                            confirmarNovaSenhaRedefinicao = "",
                            erroRedefinicao = null,
                            erroMensagem = null,
                            sucessoMensagem = "Senha redefinida com sucesso! Entre com sua nova senha."
                        )
                    }
                }
                is AuthResult.Erro -> {
                    _uiState.update {
                        it.copy(
                            processandoRedefinicao = false,
                            erroRedefinicao = resultado.mensagem
                        )
                    }
                }
            }
        }
    }

    fun enviarFormulario() {
        val state = _uiState.value
        if (state.processando) return

        if (state.modoCadastro) {
            if (state.senha != state.confirmarSenha) {
                _uiState.update { it.copy(erroMensagem = "As senhas não conferem") }
                return
            }
            _uiState.update { it.copy(processando = true, erroMensagem = null) }
            viewModelScope.launch {
                when (val resultado = authRepository.cadastrar(state.nome, state.email, state.senha)) {
                    is AuthResult.Sucesso -> {
                        _uiState.update {
                            it.copy(
                                processando = false,
                                senha = "",
                                confirmarSenha = "",
                                erroMensagem = null
                            )
                        }
                    }
                    is AuthResult.Erro -> {
                        _uiState.update {
                            it.copy(
                                processando = false,
                                erroMensagem = resultado.mensagem
                            )
                        }
                    }
                }
            }
        } else {
            _uiState.update { it.copy(processando = true, erroMensagem = null) }
            viewModelScope.launch {
                when (val resultado = authRepository.entrar(state.email, state.senha)) {
                    is AuthResult.Sucesso -> {
                        _uiState.update {
                            it.copy(
                                processando = false,
                                senha = "",
                                confirmarSenha = "",
                                erroMensagem = null
                            )
                        }
                    }
                    is AuthResult.Erro -> {
                        _uiState.update {
                            it.copy(
                                processando = false,
                                erroMensagem = resultado.mensagem
                            )
                        }
                    }
                }
            }
        }
    }

    fun sair() {
        viewModelScope.launch {
            authRepository.sair()
            _uiState.update {
                it.copy(
                    modoCadastro = false,
                    senha = "",
                    confirmarSenha = "",
                    erroMensagem = null,
                    sucessoMensagem = null
                )
            }
        }
    }
}
