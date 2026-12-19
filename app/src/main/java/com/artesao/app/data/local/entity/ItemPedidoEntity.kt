package com.artesao.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "itens_pedido",
    foreignKeys = [
        ForeignKey(
            entity = PedidoEntity::class,
            parentColumns = ["id"],
            childColumns = ["pedido_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ProdutoEntity::class,
            parentColumns = ["id"],
            childColumns = ["produto_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["pedido_id"]),
        Index(value = ["produto_id"])
    ]
)
data class ItemPedidoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "pedido_id")
    val pedidoId: Long,
    @ColumnInfo(name = "produto_id")
    val produtoId: Long,
    val quantidade: Int,
    @ColumnInfo(name = "preco_unitario_registrado")
    val precoUnitarioRegistrado: Double
)
