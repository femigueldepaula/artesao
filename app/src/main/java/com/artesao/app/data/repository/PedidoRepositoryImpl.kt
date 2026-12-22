package com.artesao.app.data.repository

import com.artesao.app.data.local.dao.ClienteDao
import com.artesao.app.data.local.dao.PedidoDao
import com.artesao.app.data.local.dao.ProdutoDao
import com.artesao.app.data.local.entity.ItemPedidoEntity
import com.artesao.app.data.local.entity.PedidoEntity
import com.artesao.app.data.mapper.toDomain
import com.artesao.app.domain.model.NovoItemPedido
import com.artesao.app.domain.model.Pedido
import com.artesao.app.domain.model.StatusPedido
import com.artesao.app.domain.repository.AuthRepository
import com.artesao.app.domain.repository.PedidoRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class PedidoRepositoryImpl(
    private val pedidoDao: PedidoDao,
    private val clienteDao: ClienteDao,
    private val produtoDao: ProdutoDao,
    private val authRepository: AuthRepository
) : PedidoRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observarTodos(): Flow<List<Pedido>> =
        authRepository.observarUsuarioLogadoId().flatMapLatest { usuarioId ->
            if (usuarioId == null) {
                flowOf(emptyList())
            } else {
                pedidoDao.observarTodosComDetalhesPorUsuario(usuarioId).map { lista ->
                    lista.map { it.toDomain() }
                }
            }
        }

    override suspend fun criarPedido(
        clienteId: Long,
        itens: List<NovoItemPedido>,
        observacoes: String,
        dataEntregaPrevistaMillis: Long?
    ): Long {
        require(itens.isNotEmpty()) { "Um pedido precisa ter pelo menos um item." }
        val usuarioId = exigirUsuarioLogadoId()
        validarPertencimento(usuarioId, clienteId, itens)

        val pedidoEntity = PedidoEntity(
            usuarioId = usuarioId,
            clienteId = clienteId,
            observacoes = observacoes.trim(),
            status = StatusPedido.PENDENTE,
            dataEntregaPrevistaMillis = dataEntregaPrevistaMillis,
            dataCriacaoMillis = System.currentTimeMillis()
        )
        val itensEntities = itens.map { item ->
            ItemPedidoEntity(
                pedidoId = 0L,
                produtoId = item.produtoId,
                quantidade = item.quantidade.coerceAtLeast(1),
                precoUnitarioRegistrado = item.precoUnitario.coerceAtLeast(0.0)
            )
        }
        return pedidoDao.inserirPedidoComItens(pedidoEntity, itensEntities)
    }

    override suspend fun atualizarPedido(
        pedidoId: Long,
        clienteId: Long,
        itens: List<NovoItemPedido>,
        observacoes: String,
        status: StatusPedido,
        dataEntregaPrevistaMillis: Long?
    ) {
        require(itens.isNotEmpty()) { "Um pedido precisa ter pelo menos um item." }
        val usuarioId = exigirUsuarioLogadoId()
        validarPertencimento(usuarioId, clienteId, itens)

        val itensEntities = itens.map { item ->
            ItemPedidoEntity(
                pedidoId = pedidoId,
                produtoId = item.produtoId,
                quantidade = item.quantidade.coerceAtLeast(1),
                precoUnitarioRegistrado = item.precoUnitario.coerceAtLeast(0.0)
            )
        }
        pedidoDao.atualizarPedidoComItens(
            pedidoId = pedidoId,
            usuarioId = usuarioId,
            clienteId = clienteId,
            observacoes = observacoes.trim(),
            status = status,
            dataEntregaPrevistaMillis = dataEntregaPrevistaMillis,
            itens = itensEntities
        )
    }

    override suspend fun atualizarStatus(pedidoId: Long, novoStatus: StatusPedido) {
        val usuarioId = exigirUsuarioLogadoId()
        pedidoDao.atualizarStatus(pedidoId, usuarioId, novoStatus)
    }

    override suspend fun excluir(pedidoId: Long) {
        val usuarioId = exigirUsuarioLogadoId()
        pedidoDao.excluirPorId(pedidoId, usuarioId)
    }

    private suspend fun validarPertencimento(
        usuarioId: Long,
        clienteId: Long,
        itens: List<NovoItemPedido>
    ) {
        requireNotNull(clienteDao.buscarPorId(clienteId, usuarioId)) {
            "Cliente não pertence ao usuário autenticado."
        }
        val produtosDistintos = itens.map { it.produtoId }.distinct()
        for (produtoId in produtosDistintos) {
            requireNotNull(produtoDao.buscarPorId(produtoId, usuarioId)) {
                "Produto não pertence ao usuário autenticado."
            }
        }
    }

    private fun exigirUsuarioLogadoId(): Long =
        authRepository.obterUsuarioLogadoIdAtual()
            ?: throw IllegalStateException("Nenhum usuário autenticado.")
}
