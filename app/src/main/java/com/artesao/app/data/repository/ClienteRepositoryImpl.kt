package com.artesao.app.data.repository

import com.artesao.app.data.local.dao.ClienteDao
import com.artesao.app.data.mapper.toDomain
import com.artesao.app.data.mapper.toEntity
import com.artesao.app.domain.model.Cliente
import com.artesao.app.domain.repository.AuthRepository
import com.artesao.app.domain.repository.ClienteRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class ClienteRepositoryImpl(
    private val clienteDao: ClienteDao,
    private val authRepository: AuthRepository
) : ClienteRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observarTodos(): Flow<List<Cliente>> =
        authRepository.observarUsuarioLogadoId().flatMapLatest { usuarioId ->
            if (usuarioId == null) {
                flowOf(emptyList())
            } else {
                clienteDao.observarPorUsuario(usuarioId).map { entities ->
                    entities.map { it.toDomain() }
                }
            }
        }

    override suspend fun buscarPorId(id: Long): Cliente? {
        val usuarioId = authRepository.obterUsuarioLogadoIdAtual() ?: return null
        return clienteDao.buscarPorId(id, usuarioId)?.toDomain()
    }

    override suspend fun salvar(cliente: Cliente): Long {
        val usuarioId = exigirUsuarioLogadoId()
        if (cliente.id > 0L) {
            val existente = clienteDao.buscarPorId(cliente.id, usuarioId)
            requireNotNull(existente) { "Cliente não encontrado para o usuário autenticado." }
        }
        return clienteDao.salvar(cliente.toEntity(usuarioId = usuarioId))
    }

    override suspend fun excluir(cliente: Cliente) {
        val usuarioId = exigirUsuarioLogadoId()
        clienteDao.excluirPorId(cliente.id, usuarioId)
    }

    private fun exigirUsuarioLogadoId(): Long =
        authRepository.obterUsuarioLogadoIdAtual()
            ?: throw IllegalStateException("Nenhum usuário autenticado.")
}
