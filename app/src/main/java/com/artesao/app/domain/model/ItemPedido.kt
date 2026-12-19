package com.artesao.app.domain.model

data class ItemPedido(
    val id: Long = 0L,
    val produto: Produto,
    val quantidade: Int = 1,
    val precoUnitarioRegistrado: Double
) {
    val subtotal: Double
        get() = quantidade * precoUnitarioRegistrado
}

data class NovoItemPedido(
    val produtoId: Long,
    val quantidade: Int,
    val precoUnitario: Double
)
