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
    @Query("SELECT * FROM pedidos ORDER BY data_criacao_millis DESC")
    fun observarTodosComDetalhes(): Flow<List<PedidoComDetalhes>>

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
        WHERE id = :pedidoId
        """
    )
    suspend fun atualizarDadosPedido(
        pedidoId: Long,
        clienteId: Long,
        observacoes: String,
        status: StatusPedido,
        dataEntregaPrevistaMillis: Long?
    )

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
        clienteId: Long,
        observacoes: String,
        status: StatusPedido,
        dataEntregaPrevistaMillis: Long?,
        itens: List<ItemPedidoEntity>
    ) {
        atualizarDadosPedido(
            pedidoId = pedidoId,
            clienteId = clienteId,
            observacoes = observacoes,
            status = status,
            dataEntregaPrevistaMillis = dataEntregaPrevistaMillis
        )
        excluirItensPorPedido(pedidoId)
        val itensVinculados = itens.map { it.copy(id = 0L, pedidoId = pedidoId) }
        inserirItens(itensVinculados)
    }

    @Query("UPDATE pedidos SET status = :novoStatus WHERE id = :pedidoId")
    suspend fun atualizarStatus(pedidoId: Long, novoStatus: StatusPedido)

    @Query("DELETE FROM pedidos WHERE id = :pedidoId")
    suspend fun excluirPorId(pedidoId: Long)
}
