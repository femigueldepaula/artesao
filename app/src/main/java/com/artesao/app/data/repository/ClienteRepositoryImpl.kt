package com.artesao.app.data.repository

import com.artesao.app.data.local.dao.ClienteDao
import com.artesao.app.data.mapper.toDomain
import com.artesao.app.data.mapper.toEntity
import com.artesao.app.domain.model.Cliente
import com.artesao.app.domain.repository.ClienteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ClienteRepositoryImpl(
    private val clienteDao: ClienteDao
) : ClienteRepository {

    override fun observarTodos(): Flow<List<Cliente>> =
        clienteDao.observarTodos().map { entities -> entities.map { it.toDomain() } }

    override suspend fun buscarPorId(id: Long): Cliente? =
        clienteDao.buscarPorId(id)?.toDomain()

    override suspend fun salvar(cliente: Cliente): Long =
        clienteDao.salvar(cliente.toEntity())

    override suspend fun excluir(cliente: Cliente) {
        clienteDao.excluir(cliente.toEntity())
    }
}
