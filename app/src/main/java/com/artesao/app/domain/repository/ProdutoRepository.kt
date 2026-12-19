package com.artesao.app.domain.repository

import com.artesao.app.domain.model.Produto
import kotlinx.coroutines.flow.Flow

interface ProdutoRepository {
    fun observarTodos(): Flow<List<Produto>>
    suspend fun buscarPorId(id: Long): Produto?
    suspend fun salvar(produto: Produto): Long
    suspend fun excluir(produto: Produto)
}
