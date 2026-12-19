package com.artesao.app.data.repository

import com.artesao.app.data.local.dao.ProdutoDao
import com.artesao.app.data.mapper.toDomain
import com.artesao.app.data.mapper.toEntity
import com.artesao.app.domain.model.Produto
import com.artesao.app.domain.repository.ProdutoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProdutoRepositoryImpl(
    private val produtoDao: ProdutoDao
) : ProdutoRepository {

    override fun observarTodos(): Flow<List<Produto>> =
        produtoDao.observarTodos().map { entities -> entities.map { it.toDomain() } }

    override suspend fun buscarPorId(id: Long): Produto? =
        produtoDao.buscarPorId(id)?.toDomain()

    override suspend fun salvar(produto: Produto): Long =
        produtoDao.salvar(produto.toEntity())

    override suspend fun excluir(produto: Produto) {
        produtoDao.excluir(produto.toEntity())
    }
}
