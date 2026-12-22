package com.artesao.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.artesao.app.data.local.entity.ItemPedidoEntity
import com.artesao.app.data.local.entity.PedidoComDetalhes
import com.artesao.app.data.local.entity.PedidoEntity
import com.artesao.app.domain.model.StatusPedido
import kotlinx.coroutines.flow.Flow

@Dao
interface PedidoDao {

    @Transaction
    @Query("SELECT * FROM pedidos WHERE usuario_id = :usuarioId ORDER BY data_criacao_millis DESC")
    fun observarTodosComDetalhesPorUsuario(usuarioId: Long): Flow<List<PedidoComDetalhes>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserirPedido(pedido: PedidoEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserirItens(itens: List<ItemPedidoEntity>)

    @Query(
        """
        UPDATE pedidos
        SET cliente_id = :clienteId,
            observacoes = :observacoes,
            status = :status,
            data_entrega_prevista_millis = :dataEntregaPrevistaMillis
        WHERE id = :pedidoId AND usuario_id = :usuarioId
        """
    )
    suspend fun atualizarDadosPedido(
        pedidoId: Long,
        usuarioId: Long,
        clienteId: Long,
        observacoes: String,
        status: StatusPedido,
        dataEntregaPrevistaMillis: Long?
    ): Int

    @Query("DELETE FROM itens_pedido WHERE pedido_id = :pedidoId")
    suspend fun excluirItensPorPedido(pedidoId: Long)

    @Transaction
    suspend fun inserirPedidoComItens(
        pedido: PedidoEntity,
        itens: List<ItemPedidoEntity>
    ): Long {
        val pedidoId = inserirPedido(pedido)
        val itensVinculados = itens.map { it.copy(pedidoId = pedidoId) }
        inserirItens(itensVinculados)
        return pedidoId
    }

    @Transaction
    suspend fun atualizarPedidoComItens(
        pedidoId: Long,
        usuarioId: Long,
        clienteId: Long,
        observacoes: String,
        status: StatusPedido,
        dataEntregaPrevistaMillis: Long?,
        itens: List<ItemPedidoEntity>
    ) {
        val atualizados = atualizarDadosPedido(
            pedidoId = pedidoId,
            usuarioId = usuarioId,
            clienteId = clienteId,
            observacoes = observacoes,
            status = status,
            dataEntregaPrevistaMillis = dataEntregaPrevistaMillis
        )
        if (atualizados <= 0) {
            throw IllegalStateException("Pedido não encontrado para o usuário autenticado.")
        }
        excluirItensPorPedido(pedidoId)
        val itensVinculados = itens.map { it.copy(id = 0L, pedidoId = pedidoId) }
        inserirItens(itensVinculados)
    }

    @Query("UPDATE pedidos SET status = :novoStatus WHERE id = :pedidoId AND usuario_id = :usuarioId")
    suspend fun atualizarStatus(pedidoId: Long, usuarioId: Long, novoStatus: StatusPedido)

    @Query("DELETE FROM pedidos WHERE id = :pedidoId AND usuario_id = :usuarioId")
    suspend fun excluirPorId(pedidoId: Long, usuarioId: Long)
}
