package com.artesao.app.domain.repository

import com.artesao.app.domain.model.NovoItemPedido
import com.artesao.app.domain.model.Pedido
import com.artesao.app.domain.model.StatusPedido
import kotlinx.coroutines.flow.Flow

interface PedidoRepository {
    fun observarTodos(): Flow<List<Pedido>>
    suspend fun criarPedido(
        clienteId: Long,
        itens: List<NovoItemPedido>,
        observacoes: String,
        dataEntregaPrevistaMillis: Long?
    ): Long
    suspend fun atualizarPedido(
        pedidoId: Long,
        clienteId: Long,
        itens: List<NovoItemPedido>,
        observacoes: String,
        status: StatusPedido,
        dataEntregaPrevistaMillis: Long?
    )
    suspend fun atualizarStatus(pedidoId: Long, novoStatus: StatusPedido)
    suspend fun excluir(pedidoId: Long)
}
