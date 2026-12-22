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
import kotlinx.coroutines.flow.map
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

    override fun observarUsuarioLogadoId(): Flow<Long?> = logado.map { it?.id }

    override fun obterUsuarioLogadoIdAtual(): Long? = logado.value?.id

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

    override suspend fun redefinirSenha(email: String, novaSenha: String): AuthResult {
        val emailNorm = email.trim().lowercase()
        if (!emailNorm.contains("@")) return AuthResult.Erro("Informe um e-mail válido")
        if (novaSenha.length < 6) return AuthResult.Erro("A nova senha deve ter pelo menos 6 caracteres")
        val idx = usuarios.indexOfFirst { it.first.email == emailNorm }
        if (idx < 0) return AuthResult.Erro("Nenhuma conta encontrada com este e-mail neste aparelho")
        val usuario = usuarios[idx].first
        usuarios[idx] = usuario to novaSenha
        return AuthResult.Sucesso(usuario)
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

    @Test
    fun `permite redefinir senha localmente validando email e confirmacao sem apagar conta`() = runTest {
        val repo = FakeAuthRepository()
        repo.cadastrar("Ateliê da Vivi", "vivi@atelie.com", "123456")
        repo.sair()

        val viewModel = AuthViewModel(repo)
        assertFalse(viewModel.uiState.value.modoCadastro)

        viewModel.aoAlterarEmail("vivi@atelie.com")
        viewModel.abrirRedefinirSenha()
        assertTrue(viewModel.uiState.value.dialogoRedefinirSenhaAberto)
        assertEquals("vivi@atelie.com", viewModel.uiState.value.emailRedefinicao)

        // Senhas não conferem
        viewModel.aoAlterarNovaSenhaRedefinicao("nova123")
        viewModel.aoAlterarConfirmarNovaSenhaRedefinicao("outra123")
        viewModel.confirmarRedefinirSenha()
        assertNotNull(viewModel.uiState.value.erroRedefinicao)
        assertTrue(viewModel.uiState.value.dialogoRedefinirSenhaAberto)

        // E-mail não encontrado
        viewModel.aoAlterarEmailRedefinicao("desconhecido@atelie.com")
        viewModel.aoAlterarConfirmarNovaSenhaRedefinicao("nova123")
        viewModel.confirmarRedefinirSenha()
        assertNotNull(viewModel.uiState.value.erroRedefinicao)
        assertTrue(viewModel.uiState.value.dialogoRedefinirSenhaAberto)

        // Redefinição válida
        viewModel.aoAlterarEmailRedefinicao("vivi@atelie.com")
        viewModel.confirmarRedefinirSenha()
        assertFalse(viewModel.uiState.value.dialogoRedefinirSenhaAberto)
        assertNull(viewModel.uiState.value.erroRedefinicao)
        assertNotNull(viewModel.uiState.value.sucessoMensagem)
        assertEquals("vivi@atelie.com", viewModel.uiState.value.email)

        // Senha antiga não entra mais
        viewModel.aoAlterarSenha("123456")
        viewModel.enviarFormulario()
        assertNotNull(viewModel.uiState.value.erroMensagem)
        assertNull(viewModel.uiState.value.usuarioLogado)

        // Nova senha autentica corretamente
        viewModel.aoAlterarSenha("nova123")
        viewModel.enviarFormulario()
        assertNull(viewModel.uiState.value.erroMensagem)
        assertEquals("Ateliê da Vivi", viewModel.uiState.value.usuarioLogado?.nome)
    }

    @Test
    fun `limpa formulario e retorna para modo login ao encerrar sessao externamente`() = runTest {
        val repo = FakeAuthRepository()
        val viewModel = AuthViewModel(repo)

        viewModel.aoAlterarNome("Ateliê A")
        viewModel.aoAlterarEmail("a@atelie.com")
        viewModel.aoAlterarSenha("123456")
        viewModel.aoAlterarConfirmarSenha("123456")
        viewModel.enviarFormulario()
        assertEquals("a@atelie.com", viewModel.uiState.value.usuarioLogado?.email)

        // Simula saída via ContaBackupViewModel (authRepository.sair())
        repo.sair()

        assertNull(viewModel.uiState.value.usuarioLogado)
        assertFalse(viewModel.uiState.value.modoCadastro)
        assertEquals("", viewModel.uiState.value.nome)
        assertEquals("", viewModel.uiState.value.email)
        assertEquals("", viewModel.uiState.value.senha)
    }
}
