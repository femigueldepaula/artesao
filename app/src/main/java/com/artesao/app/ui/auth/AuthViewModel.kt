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
                    atual.copy(
                        carregandoSessao = false,
                        usuarioLogado = usuario,
                        processando = false
                    )
                }
            }
        }
    }

    fun alternarModo(modoCadastro: Boolean) {
        _uiState.update {
            it.copy(
                modoCadastro = modoCadastro,
                erroMensagem = null,
                senha = "",
                confirmarSenha = ""
            )
        }
    }

    fun aoAlterarNome(nome: String) {
        _uiState.update { it.copy(nome = nome, erroMensagem = null) }
    }

    fun aoAlterarEmail(email: String) {
        _uiState.update { it.copy(email = email, erroMensagem = null) }
    }

    fun aoAlterarSenha(senha: String) {
        _uiState.update { it.copy(senha = senha, erroMensagem = null) }
    }

    fun aoAlterarConfirmarSenha(confirmarSenha: String) {
        _uiState.update { it.copy(confirmarSenha = confirmarSenha, erroMensagem = null) }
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
                    erroMensagem = null
                )
            }
        }
    }
}
