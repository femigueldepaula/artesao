package com.artesao.app.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.artesao.app.data.local.dao.UsuarioDao
import com.artesao.app.data.local.entity.UsuarioEntity
import com.artesao.app.data.security.PasswordHasher
import com.artesao.app.domain.model.Usuario
import com.artesao.app.domain.repository.AuthRepository
import com.artesao.app.domain.repository.AuthResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class AuthRepositoryImpl(
    context: Context,
    private val usuarioDao: UsuarioDao,
    private val vincularDadosOrfaosAoUsuario: suspend (Long) -> Unit = {}
) : AuthRepository {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val usuarioLogadoId = MutableStateFlow(lerSessaoAtual())

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observarUsuarioLogado(): Flow<Usuario?> =
        usuarioLogadoId.flatMapLatest { id ->
            if (id <= 0L) {
                flowOf(null)
            } else {
                usuarioDao.observarPorId(id).map { it?.toDomain() }
            }
        }

    override fun observarUsuarioLogadoId(): Flow<Long?> =
        observarUsuarioLogado()
            .map { it?.id }
            .distinctUntilChanged()

    override fun obterUsuarioLogadoIdAtual(): Long? =
        usuarioLogadoId.value.takeIf { it > 0L }

    override suspend fun temUsuarioCadastrado(): Boolean =
        usuarioDao.contarUsuarios() > 0

    override suspend fun cadastrar(nome: String, email: String, senha: String): AuthResult {
        val nomeLimpo = nome.trim()
        val emailNormalizado = email.trim().lowercase()

        if (nomeLimpo.length < 2) {
            return AuthResult.Erro("Informe seu nome ou o nome do ateliê")
        }
        if (!EMAIL_REGEX.matches(emailNormalizado)) {
            return AuthResult.Erro("Informe um e-mail válido")
        }
        if (senha.length < 6) {
            return AuthResult.Erro("A senha deve ter pelo menos 6 caracteres")
        }

        val existente = usuarioDao.buscarPorEmail(emailNormalizado)
        if (existente != null) {
            return AuthResult.Erro("Já existe uma conta cadastrada com este e-mail")
        }

        val salt = PasswordHasher.gerarSalt()
        val hash = PasswordHasher.gerarHash(senha, salt)
        val agora = System.currentTimeMillis()
        val entity = UsuarioEntity(
            nome = nomeLimpo,
            email = emailNormalizado,
            senhaHash = hash,
            senhaSalt = salt,
            dataCriacaoMillis = agora
        )
        val eraPrimeiroUsuario = usuarioDao.contarUsuarios() == 0
        val novoId = usuarioDao.inserir(entity)
        if (eraPrimeiroUsuario) {
            vincularDadosOrfaosAoUsuario(novoId)
        }
        salvarSessao(novoId)
        return AuthResult.Sucesso(entity.copy(id = novoId).toDomain())
    }

    override suspend fun entrar(email: String, senha: String): AuthResult {
        val emailNormalizado = email.trim().lowercase()
        if (emailNormalizado.isBlank() || senha.isBlank()) {
            return AuthResult.Erro("Informe e-mail e senha")
        }

        val usuario = usuarioDao.buscarPorEmail(emailNormalizado)
            ?: return AuthResult.Erro("E-mail ou senha inválidos")

        val senhaValida = PasswordHasher.verificar(
            senha = senha,
            saltBase64 = usuario.senhaSalt,
            hashEsperadoBase64 = usuario.senhaHash
        )
        if (!senhaValida) {
            return AuthResult.Erro("E-mail ou senha inválidos")
        }

        salvarSessao(usuario.id)
        return AuthResult.Sucesso(usuario.toDomain())
    }

    override suspend fun redefinirSenha(email: String, novaSenha: String): AuthResult {
        val emailNormalizado = email.trim().lowercase()
        if (!EMAIL_REGEX.matches(emailNormalizado)) {
            return AuthResult.Erro("Informe um e-mail válido")
        }
        if (novaSenha.length < 6) {
            return AuthResult.Erro("A nova senha deve ter pelo menos 6 caracteres")
        }

        val usuario = usuarioDao.buscarPorEmail(emailNormalizado)
            ?: return AuthResult.Erro("Nenhuma conta encontrada com este e-mail neste aparelho")

        val salt = PasswordHasher.gerarSalt()
        val hash = PasswordHasher.gerarHash(novaSenha, salt)
        usuarioDao.atualizarSenha(
            id = usuario.id,
            senhaHash = hash,
            senhaSalt = salt
        )
        return AuthResult.Sucesso(usuario.toDomain())
    }

    override suspend fun sair() {
        prefs.edit().remove(KEY_USER_ID).apply()
        usuarioLogadoId.value = -1L
    }

    private fun lerSessaoAtual(): Long = prefs.getLong(KEY_USER_ID, -1L)

    private fun salvarSessao(userId: Long) {
        prefs.edit().putLong(KEY_USER_ID, userId).apply()
        usuarioLogadoId.value = userId
    }

    private fun UsuarioEntity.toDomain(): Usuario = Usuario(
        id = id,
        nome = nome,
        email = email,
        dataCriacaoMillis = dataCriacaoMillis
    )

    companion object {
        private const val PREFS_NAME = "artesao_auth_prefs"
        private const val KEY_USER_ID = "usuario_logado_id"
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
