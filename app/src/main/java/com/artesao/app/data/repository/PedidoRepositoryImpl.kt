package com.artesao.app.data.repository

import com.artesao.app.data.local.dao.PedidoDao
import com.artesao.app.data.local.entity.ItemPedidoEntity
import com.artesao.app.data.local.entity.PedidoEntity
import com.artesao.app.data.mapper.toDomain
import com.artesao.app.domain.model.NovoItemPedido
import com.artesao.app.domain.model.Pedido
import com.artesao.app.domain.model.StatusPedido
import com.artesao.app.domain.repository.PedidoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PedidoRepositoryImpl(
    private val pedidoDao: PedidoDao
) : PedidoRepository {

    override fun observarTodos(): Flow<List<Pedido>> =
        pedidoDao.observarTodosComDetalhes().map { lista -> lista.map { it.toDomain() } }

    override suspend fun criarPedido(
        clienteId: Long,
        itens: List<NovoItemPedido>,
        observacoes: String,
        dataEntregaPrevistaMillis: Long?
    ): Long {
        require(itens.isNotEmpty()) { "Um pedido precisa ter pelo menos um item." }

        val pedidoEntity = PedidoEntity(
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
            clienteId = clienteId,
            observacoes = observacoes.trim(),
            status = status,
            dataEntregaPrevistaMillis = dataEntregaPrevistaMillis,
            itens = itensEntities
        )
    }

    override suspend fun atualizarStatus(pedidoId: Long, novoStatus: StatusPedido) {
        pedidoDao.atualizarStatus(pedidoId, novoStatus)
    }

    override suspend fun excluir(pedidoId: Long) {
        pedidoDao.excluirPorId(pedidoId)
    }
}
