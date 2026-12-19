package com.artesao.app.testing

import com.artesao.app.domain.model.Cliente
import com.artesao.app.domain.model.ItemPedido
import com.artesao.app.domain.model.NovoItemPedido
import com.artesao.app.domain.model.Pedido
import com.artesao.app.domain.model.Produto
import com.artesao.app.domain.model.StatusPedido
import com.artesao.app.domain.repository.ClienteRepository
import com.artesao.app.domain.repository.PedidoRepository
import com.artesao.app.domain.repository.ProdutoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FakeClienteRepository : ClienteRepository {
    private val clientes = MutableStateFlow<List<Cliente>>(emptyList())
    private var proximoId = 1L

    override fun observarTodos(): Flow<List<Cliente>> = clientes.asStateFlow()

    override suspend fun buscarPorId(id: Long): Cliente? =
        clientes.value.firstOrNull { it.id == id }

    override suspend fun salvar(cliente: Cliente): Long {
        val id = if (cliente.id == 0L) proximoId++ else cliente.id
        val salvo = cliente.copy(id = id)
        clientes.update { lista ->
            lista.filterNot { it.id == id } + salvo
        }
        return id
    }

    override suspend fun excluir(cliente: Cliente) {
        clientes.update { lista -> lista.filterNot { it.id == cliente.id } }
    }
}

class FakeProdutoRepository : ProdutoRepository {
    private val produtos = MutableStateFlow<List<Produto>>(emptyList())
    private var proximoId = 1L

    override fun observarTodos(): Flow<List<Produto>> = produtos.asStateFlow()

    override suspend fun buscarPorId(id: Long): Produto? =
        produtos.value.firstOrNull { it.id == id }

    override suspend fun salvar(produto: Produto): Long {
        val id = if (produto.id == 0L) proximoId++ else produto.id
        val salvo = produto.copy(id = id)
        produtos.update { lista ->
            lista.filterNot { it.id == id } + salvo
        }
        return id
    }

    override suspend fun excluir(produto: Produto) {
        produtos.update { lista -> lista.filterNot { it.id == produto.id } }
    }
}

class FakePedidoRepository(
    private val clienteRepository: FakeClienteRepository,
    private val produtoRepository: FakeProdutoRepository
) : PedidoRepository {
    private val pedidos = MutableStateFlow<List<Pedido>>(emptyList())
    private var proximoId = 1L
    private var proximoItemId = 1L

    override fun observarTodos(): Flow<List<Pedido>> = pedidos.asStateFlow()

    override suspend fun criarPedido(
        clienteId: Long,
        itens: List<NovoItemPedido>,
        observacoes: String,
        dataEntregaPrevistaMillis: Long?
    ): Long {
        val cliente = requireNotNull(clienteRepository.buscarPorId(clienteId))
        val itensDominio = itens.map { item ->
            val produto = requireNotNull(produtoRepository.buscarPorId(item.produtoId))
            ItemPedido(
                id = proximoItemId++,
                produto = produto,
                quantidade = item.quantidade,
                precoUnitarioRegistrado = item.precoUnitario
            )
        }
        val id = proximoId++
        val pedido = Pedido(
            id = id,
            cliente = cliente,
            itens = itensDominio,
            observacoes = observacoes.trim(),
            status = StatusPedido.PENDENTE,
            dataEntregaPrevistaMillis = dataEntregaPrevistaMillis
        )
        pedidos.update { lista -> listOf(pedido) + lista }
        return id
    }

    override suspend fun atualizarPedido(
        pedidoId: Long,
        clienteId: Long,
        itens: List<NovoItemPedido>,
        observacoes: String,
        status: StatusPedido,
        dataEntregaPrevistaMillis: Long?
    ) {
        val cliente = requireNotNull(clienteRepository.buscarPorId(clienteId))
        val itensDominio = itens.map { item ->
            val produto = requireNotNull(produtoRepository.buscarPorId(item.produtoId))
            ItemPedido(
                id = proximoItemId++,
                produto = produto,
                quantidade = item.quantidade,
                precoUnitarioRegistrado = item.precoUnitario
            )
        }
        pedidos.update { lista ->
            lista.map { pedido ->
                if (pedido.id == pedidoId) {
                    pedido.copy(
                        cliente = cliente,
                        itens = itensDominio,
                        observacoes = observacoes.trim(),
                        status = status,
                        dataEntregaPrevistaMillis = dataEntregaPrevistaMillis
                    )
                } else {
                    pedido
                }
            }
        }
    }

    override suspend fun atualizarStatus(pedidoId: Long, novoStatus: StatusPedido) {
        pedidos.update { lista ->
            lista.map { pedido ->
                if (pedido.id == pedidoId) pedido.copy(status = novoStatus) else pedido
            }
        }
    }

    override suspend fun excluir(pedidoId: Long) {
        pedidos.update { lista -> lista.filterNot { it.id == pedidoId } }
    }
}
