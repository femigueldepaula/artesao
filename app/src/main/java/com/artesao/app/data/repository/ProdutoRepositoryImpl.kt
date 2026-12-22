package com.artesao.app.data.repository

import com.artesao.app.data.local.dao.ProdutoDao
import com.artesao.app.data.mapper.toDomain
import com.artesao.app.data.mapper.toEntity
import com.artesao.app.domain.model.Produto
import com.artesao.app.domain.repository.AuthRepository
import com.artesao.app.domain.repository.ProdutoRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class ProdutoRepositoryImpl(
    private val produtoDao: ProdutoDao,
    private val authRepository: AuthRepository
) : ProdutoRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observarTodos(): Flow<List<Produto>> =
        authRepository.observarUsuarioLogadoId().flatMapLatest { usuarioId ->
            if (usuarioId == null) {
                flowOf(emptyList())
            } else {
                produtoDao.observarPorUsuario(usuarioId).map { entities ->
                    entities.map { it.toDomain() }
                }
            }
        }

    override suspend fun buscarPorId(id: Long): Produto? {
        val usuarioId = authRepository.obterUsuarioLogadoIdAtual() ?: return null
        return produtoDao.buscarPorId(id, usuarioId)?.toDomain()
    }

    override suspend fun salvar(produto: Produto): Long {
        val usuarioId = exigirUsuarioLogadoId()
        if (produto.id > 0L) {
            val existente = produtoDao.buscarPorId(produto.id, usuarioId)
            requireNotNull(existente) { "Produto não encontrado para o usuário autenticado." }
        }
        return produtoDao.salvar(produto.toEntity(usuarioId = usuarioId))
    }

    override suspend fun excluir(produto: Produto) {
        val usuarioId = exigirUsuarioLogadoId()
        produtoDao.excluirPorId(produto.id, usuarioId)
    }

    private fun exigirUsuarioLogadoId(): Long =
        authRepository.obterUsuarioLogadoIdAtual()
            ?: throw IllegalStateException("Nenhum usuário autenticado.")
}
