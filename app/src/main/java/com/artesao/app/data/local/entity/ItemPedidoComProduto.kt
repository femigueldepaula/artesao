package com.artesao.app.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class ItemPedidoComProduto(
    @Embedded
    val item: ItemPedidoEntity,
    @Relation(
        parentColumn = "produto_id",
        entityColumn = "id"
    )
    val produto: ProdutoEntity
)
