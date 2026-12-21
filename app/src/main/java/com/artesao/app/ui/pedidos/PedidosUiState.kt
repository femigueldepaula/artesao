package com.artesao.app.ui.pedidos

import com.artesao.app.domain.model.Cliente
import com.artesao.app.domain.model.Pedido
import com.artesao.app.domain.model.Produto
import com.artesao.app.domain.model.StatusPedido
import com.artesao.app.ui.components.extrairCategorias
import kotlin.math.abs

enum class OrdenacaoPedido(val rotulo: String) {
    ENTREGA_PROXIMA("Entrega mais próxima"),
    MAIS_RECENTES("Mais recentes"),
    MAIOR_VALOR("Maior valor")
}

data class ItemPedidoRascunho(
    val produto: Produto,
    val quantidade: Int = 1,
    val precoUnitarioEditado: Double = produto.precoUnitario
) {
    val subtotal: Double
        get() = precoUnitarioEditado * quantidade

    val precoPersonalizado: Boolean
        get() = abs(precoUnitarioEditado - produto.precoUnitario) > 0.001
}

data class PedidoFormState(
    val pedidoId: Long = 0L,
    val clienteSelecionado: Cliente? = null,
    val itens: List<ItemPedidoRascunho> = emptyList(),
    val status: StatusPedido = StatusPedido.PENDENTE,
    val dataEntregaPrevistaMillis: Long? = null,
    val observacoes: String = "",
    val erroCliente: String? = null,
    val erroItens: String? = null
) {
    val emEdicao: Boolean
        get() = pedidoId != 0L

    val valorTotalEstimado: Double
        get() = itens.sumOf { it.subtotal }

    val totalPecas: Int
        get() = itens.sumOf { it.quantidade }
}

data class PedidosUiState(
    val pedidos: List<Pedido> = emptyList(),
    val clientesDisponiveis: List<Cliente> = emptyList(),
    val produtosDisponiveis: List<Produto> = emptyList(),
    val filtroStatus: StatusPedido? = null,
    val termoBusca: String = "",
    val buscaAberta: Boolean = false,
    val ordenacao: OrdenacaoPedido = OrdenacaoPedido.ENTREGA_PROXIMA,
    val exibirFormulario: Boolean = false,
    val formulario: PedidoFormState = PedidoFormState(),
    val pedidoParaExcluir: Pedido? = null
) {
    val contagemPorStatus: Map<StatusPedido, Int>
        get() = pedidos.groupingBy { it.status }.eachCount()

    val categoriasProdutosDisponiveis: List<String>
        get() = produtosDisponiveis
            .flatMap { extrairCategorias(it.categoria) }
            .distinctBy { it.lowercase() }
            .sortedBy { it.lowercase() }

    val pedidosFiltrados: List<Pedido>
        get() {
            val busca = termoBusca.trim()
            val filtrados = pedidos.filter { pedido ->
                val correspondeStatus = filtroStatus == null || pedido.status == filtroStatus
                val correspondeBusca = busca.isEmpty() ||
                    pedido.cliente.nome.contains(busca, ignoreCase = true) ||
                    pedido.cliente.telefone.contains(busca, ignoreCase = true) ||
                    pedido.observacoes.contains(busca, ignoreCase = true) ||
                    pedido.itens.any { it.produto.nome.contains(busca, ignoreCase = true) }

                correspondeStatus && correspondeBusca
            }

            return when (ordenacao) {
                OrdenacaoPedido.ENTREGA_PROXIMA -> filtrados.sortedWith(
                    compareBy<Pedido>(
                        { pedido ->
                            val encerrado = pedido.status == StatusPedido.ENTREGUE ||
                                pedido.status == StatusPedido.CANCELADO
                            when {
                                !encerrado && pedido.dataEntregaPrevistaMillis != null -> 0
                                !encerrado -> 1
                                else -> 2
                            }
                        },
                        { pedido -> pedido.dataEntregaPrevistaMillis ?: Long.MAX_VALUE },
                        { pedido -> -pedido.dataCriacaoMillis }
                    )
                )
                OrdenacaoPedido.MAIS_RECENTES -> filtrados.sortedByDescending { it.dataCriacaoMillis }
                OrdenacaoPedido.MAIOR_VALOR -> filtrados.sortedWith(
                    compareByDescending<Pedido> { it.valorTotal }
                        .thenByDescending { it.dataCriacaoMillis }
                )
            }
        }

    val totalEmAberto: Int
        get() = pedidos.count {
            it.status != StatusPedido.ENTREGUE && it.status != StatusPedido.CANCELADO
        }

    val quantidadePedidosResumo: Int
        get() = if (filtroStatus == null && termoBusca.isBlank()) {
            totalEmAberto
        } else {
            pedidosFiltrados.size
        }

    val valorTotalPedidos: Double
        get() = if (filtroStatus == StatusPedido.CANCELADO) {
            pedidosFiltrados.sumOf { it.valorTotal }
        } else {
            pedidosFiltrados
                .filter { it.status != StatusPedido.CANCELADO }
                .sumOf { it.valorTotal }
        }
}
