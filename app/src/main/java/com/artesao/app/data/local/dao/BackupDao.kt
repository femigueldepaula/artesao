package com.artesao.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.artesao.app.data.local.entity.ClienteEntity
import com.artesao.app.data.local.entity.ItemPedidoEntity
import com.artesao.app.data.local.entity.PedidoEntity
import com.artesao.app.data.local.entity.ProdutoEntity

data class BancoCompletoSnapshot(
    val clientes: List<ClienteEntity>,
    val produtos: List<ProdutoEntity>,
    val pedidos: List<PedidoEntity>,
    val itensPedido: List<ItemPedidoEntity>
)

@Dao
interface BackupDao {

    @Query("SELECT * FROM clientes WHERE usuario_id = :usuarioId ORDER BY id ASC")
    suspend fun listarClientesPorUsuario(usuarioId: Long): List<ClienteEntity>

    @Query("SELECT * FROM produtos WHERE usuario_id = :usuarioId ORDER BY id ASC")
    suspend fun listarProdutosPorUsuario(usuarioId: Long): List<ProdutoEntity>

    @Query("SELECT * FROM pedidos WHERE usuario_id = :usuarioId ORDER BY id ASC")
    suspend fun listarPedidosPorUsuario(usuarioId: Long): List<PedidoEntity>

    @Query(
        """
        SELECT i.* FROM itens_pedido i
        INNER JOIN pedidos p ON p.id = i.pedido_id
        WHERE p.usuario_id = :usuarioId
        ORDER BY i.id ASC
        """
    )
    suspend fun listarItensPedidoPorUsuario(usuarioId: Long): List<ItemPedidoEntity>

    @Transaction
    suspend fun capturarSnapshotDoUsuario(usuarioId: Long): BancoCompletoSnapshot {
        return BancoCompletoSnapshot(
            clientes = listarClientesPorUsuario(usuarioId),
            produtos = listarProdutosPorUsuario(usuarioId),
            pedidos = listarPedidosPorUsuario(usuarioId),
            itensPedido = listarItensPedidoPorUsuario(usuarioId)
        )
    }

    @Query(
        """
        DELETE FROM itens_pedido
        WHERE pedido_id IN (SELECT id FROM pedidos WHERE usuario_id = :usuarioId)
        """
    )
    suspend fun limparItensPedidoDoUsuario(usuarioId: Long)

    @Query("DELETE FROM pedidos WHERE usuario_id = :usuarioId")
    suspend fun limparPedidosDoUsuario(usuarioId: Long)

    @Query("DELETE FROM produtos WHERE usuario_id = :usuarioId")
    suspend fun limparProdutosDoUsuario(usuarioId: Long)

    @Query("DELETE FROM clientes WHERE usuario_id = :usuarioId")
    suspend fun limparClientesDoUsuario(usuarioId: Long)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun inserirCliente(cliente: ClienteEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun inserirProduto(produto: ProdutoEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun inserirPedido(pedido: PedidoEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun inserirItensPedido(itens: List<ItemPedidoEntity>)

    @Query("UPDATE clientes SET usuario_id = :usuarioId WHERE usuario_id IS NULL")
    suspend fun vincularClientesOrfaos(usuarioId: Long)

    @Query("UPDATE produtos SET usuario_id = :usuarioId WHERE usuario_id IS NULL")
    suspend fun vincularProdutosOrfaos(usuarioId: Long)

    @Query("UPDATE pedidos SET usuario_id = :usuarioId WHERE usuario_id IS NULL")
    suspend fun vincularPedidosOrfaos(usuarioId: Long)

    @Transaction
    suspend fun vincularDadosOrfaosAoUsuario(usuarioId: Long) {
        vincularClientesOrfaos(usuarioId)
        vincularProdutosOrfaos(usuarioId)
        vincularPedidosOrfaos(usuarioId)
    }

    /**
     * Restaura o snapshot exclusivamente para [usuarioId], sem afetar dados de outros usuários.
     * Gera novos IDs internos e remapeia todas as referências (cliente_id, produto_id, pedido_id)
     * para evitar qualquer colisão de chaves primárias entre usuários ou backups de outros aparelhos.
     */
    @Transaction
    suspend fun restaurarSnapshotDoUsuario(
        usuarioId: Long,
        snapshot: BancoCompletoSnapshot
    ): BancoCompletoSnapshot {
        limparItensPedidoDoUsuario(usuarioId)
        limparPedidosDoUsuario(usuarioId)
        limparProdutosDoUsuario(usuarioId)
        limparClientesDoUsuario(usuarioId)

        val mapaClienteIds = HashMap<Long, Long>(snapshot.clientes.size)
        for (cliente in snapshot.clientes) {
            val novoId = inserirCliente(
                cliente.copy(id = 0L, usuarioId = usuarioId)
            )
            mapaClienteIds[cliente.id] = novoId
        }

        val mapaProdutoIds = HashMap<Long, Long>(snapshot.produtos.size)
        for (produto in snapshot.produtos) {
            val novoId = inserirProduto(
                produto.copy(id = 0L, usuarioId = usuarioId)
            )
            mapaProdutoIds[produto.id] = novoId
        }

        val mapaPedidoIds = HashMap<Long, Long>(snapshot.pedidos.size)
        for (pedido in snapshot.pedidos) {
            val novoClienteId = mapaClienteIds[pedido.clienteId] ?: continue
            val novoId = inserirPedido(
                pedido.copy(
                    id = 0L,
                    usuarioId = usuarioId,
                    clienteId = novoClienteId
                )
            )
            mapaPedidoIds[pedido.id] = novoId
        }

        val itensRemapeados = snapshot.itensPedido.mapNotNull { item ->
            val novoPedidoId = mapaPedidoIds[item.pedidoId] ?: return@mapNotNull null
            val novoProdutoId = mapaProdutoIds[item.produtoId] ?: return@mapNotNull null
            item.copy(
                id = 0L,
                pedidoId = novoPedidoId,
                produtoId = novoProdutoId
            )
        }
        if (itensRemapeados.isNotEmpty()) {
            inserirItensPedido(itensRemapeados)
        }

        return capturarSnapshotDoUsuario(usuarioId)
    }
}
