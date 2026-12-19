package com.artesao.app.domain.repository

import com.artesao.app.domain.model.Cliente
import kotlinx.coroutines.flow.Flow

interface ClienteRepository {
    fun observarTodos(): Flow<List<Cliente>>
    suspend fun buscarPorId(id: Long): Cliente?
    suspend fun salvar(cliente: Cliente): Long
    suspend fun excluir(cliente: Cliente)
}
