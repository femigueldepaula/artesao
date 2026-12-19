package com.artesao.app.domain.model

data class Pedido(
    val id: Long = 0L,
    val cliente: Cliente,
    val itens: List<ItemPedido> = emptyList(),
    val observacoes: String = "",
    val status: StatusPedido = StatusPedido.PENDENTE,
    val dataEntregaPrevistaMillis: Long? = null,
    val dataCriacaoMillis: Long = System.currentTimeMillis()
) {
    val valorTotal: Double
        get() = itens.sumOf { it.subtotal }

    val totalPecas: Int
        get() = itens.sumOf { it.quantidade }
}
