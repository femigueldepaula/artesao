package com.artesao.app.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class PedidoComDetalhes(
    @Embedded
    val pedido: PedidoEntity,
    @Relation(
        parentColumn = "cliente_id",
        entityColumn = "id"
    )
    val cliente: ClienteEntity,
    @Relation(
        entity = ItemPedidoEntity::class,
        parentColumn = "id",
        entityColumn = "pedido_id"
    )
    val itens: List<ItemPedidoComProduto>
)
