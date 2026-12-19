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

    @Query("SELECT * FROM clientes ORDER BY id ASC")
    suspend fun listarTodosClientes(): List<ClienteEntity>

    @Query("SELECT * FROM produtos ORDER BY id ASC")
    suspend fun listarTodosProdutos(): List<ProdutoEntity>

    @Query("SELECT * FROM pedidos ORDER BY id ASC")
    suspend fun listarTodosPedidos(): List<PedidoEntity>

    @Query("SELECT * FROM itens_pedido ORDER BY id ASC")
    suspend fun listarTodosItensPedido(): List<ItemPedidoEntity>

    @Transaction
    suspend fun capturarSnapshotCompleto(): BancoCompletoSnapshot {
        return BancoCompletoSnapshot(
            clientes = listarTodosClientes(),
            produtos = listarTodosProdutos(),
            pedidos = listarTodosPedidos(),
            itensPedido = listarTodosItensPedido()
        )
    }

    @Query("DELETE FROM itens_pedido")
    suspend fun limparItensPedido()

    @Query("DELETE FROM pedidos")
    suspend fun limparPedidos()

    @Query("DELETE FROM produtos")
    suspend fun limparProdutos()

    @Query("DELETE FROM clientes")
    suspend fun limparClientes()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserirClientes(clientes: List<ClienteEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserirProdutos(produtos: List<ProdutoEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserirPedidos(pedidos: List<PedidoEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserirItensPedido(itens: List<ItemPedidoEntity>)

    @Transaction
    suspend fun restaurarSnapshotCompleto(snapshot: BancoCompletoSnapshot) {
        limparItensPedido()
        limparPedidos()
        limparProdutos()
        limparClientes()

        if (snapshot.clientes.isNotEmpty()) inserirClientes(snapshot.clientes)
        if (snapshot.produtos.isNotEmpty()) inserirProdutos(snapshot.produtos)
        if (snapshot.pedidos.isNotEmpty()) inserirPedidos(snapshot.pedidos)
        if (snapshot.itensPedido.isNotEmpty()) inserirItensPedido(snapshot.itensPedido)
    }
}
