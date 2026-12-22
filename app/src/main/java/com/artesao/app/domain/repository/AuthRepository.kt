package com.artesao.app.domain.repository

import com.artesao.app.domain.model.Usuario
import kotlinx.coroutines.flow.Flow

sealed interface AuthResult {
    data class Sucesso(val usuario: Usuario) : AuthResult
    data class Erro(val mensagem: String) : AuthResult
}

interface AuthRepository {
    fun observarUsuarioLogado(): Flow<Usuario?>
    fun observarUsuarioLogadoId(): Flow<Long?>
    fun obterUsuarioLogadoIdAtual(): Long?
    suspend fun temUsuarioCadastrado(): Boolean
    suspend fun cadastrar(nome: String, email: String, senha: String): AuthResult
    suspend fun entrar(email: String, senha: String): AuthResult
    suspend fun redefinirSenha(email: String, novaSenha: String): AuthResult
    suspend fun sair()
}
