package com.artesao.app.ui

import com.artesao.app.domain.model.Usuario
import com.artesao.app.domain.repository.AuthRepository
import com.artesao.app.domain.repository.AuthResult
import com.artesao.app.testing.MainDispatcherRule
import com.artesao.app.ui.auth.AuthViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private class FakeAuthRepository : AuthRepository {
    private val usuarios = mutableListOf<Pair<Usuario, String>>()
    private val logado = MutableStateFlow<Usuario?>(null)
    private var nextId = 1L

    override fun observarUsuarioLogado(): Flow<Usuario?> = logado.asStateFlow()

    override suspend fun temUsuarioCadastrado(): Boolean = usuarios.isNotEmpty()

    override suspend fun cadastrar(nome: String, email: String, senha: String): AuthResult {
        val emailNorm = email.trim().lowercase()
        if (nome.trim().length < 2) return AuthResult.Erro("Nome inválido")
        if (!emailNorm.contains("@")) return AuthResult.Erro("E-mail inválido")
        if (senha.length < 6) return AuthResult.Erro("Senha curta")
        if (usuarios.any { it.first.email == emailNorm }) return AuthResult.Erro("E-mail duplicado")

        val usuario = Usuario(id = nextId++, nome = nome.trim(), email = emailNorm)
        usuarios.add(usuario to senha)
        logado.value = usuario
        return AuthResult.Sucesso(usuario)
    }

    override suspend fun entrar(email: String, senha: String): AuthResult {
        val emailNorm = email.trim().lowercase()
        val match = usuarios.firstOrNull { it.first.email == emailNorm && it.second == senha }
            ?: return AuthResult.Erro("E-mail ou senha inválidos")
        logado.value = match.first
        return AuthResult.Sucesso(match.first)
    }

    override suspend fun sair() {
        logado.value = null
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `inicia em cadastro sem usuarios, valida confirmacao de senha, autentica e permite sair`() = runTest {
        val repo = FakeAuthRepository()
        val viewModel = AuthViewModel(repo)

        assertTrue(viewModel.uiState.value.modoCadastro)
        assertNull(viewModel.uiState.value.usuarioLogado)

        // Senhas diferentes
        viewModel.aoAlterarNome("Ateliê da Vivi")
        viewModel.aoAlterarEmail("vivi@atelie.com")
        viewModel.aoAlterarSenha("123456")
        viewModel.aoAlterarConfirmarSenha("654321")
        viewModel.enviarFormulario()
        assertNotNull(viewModel.uiState.value.erroMensagem)
        assertNull(viewModel.uiState.value.usuarioLogado)

        // Cadastro válido
        viewModel.aoAlterarConfirmarSenha("123456")
        viewModel.enviarFormulario()
        assertNull(viewModel.uiState.value.erroMensagem)
        assertEquals("Ateliê da Vivi", viewModel.uiState.value.usuarioLogado?.nome)

        // Sair -> vai para tela de login
        viewModel.sair()
        assertNull(viewModel.uiState.value.usuarioLogado)
        assertFalse(viewModel.uiState.value.modoCadastro)

        // Login com senha errada
        viewModel.aoAlterarEmail("vivi@atelie.com")
        viewModel.aoAlterarSenha("errada")
        viewModel.enviarFormulario()
        assertNotNull(viewModel.uiState.value.erroMensagem)
        assertNull(viewModel.uiState.value.usuarioLogado)

        // Login com senha correta
        viewModel.aoAlterarSenha("123456")
        viewModel.enviarFormulario()
        assertNull(viewModel.uiState.value.erroMensagem)
        assertEquals("vivi@atelie.com", viewModel.uiState.value.usuarioLogado?.email)
    }
}
