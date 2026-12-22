package com.artesao.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.artesao.app.domain.model.StatusPedido

@Entity(
    tableName = "pedidos",
    foreignKeys = [
        ForeignKey(
            entity = ClienteEntity::class,
            parentColumns = ["id"],
            childColumns = ["cliente_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["id"],
            childColumns = ["usuario_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["cliente_id"]),
        Index(value = ["usuario_id"])
    ]
)
data class PedidoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "usuario_id")
    val usuarioId: Long? = null,
    @ColumnInfo(name = "cliente_id")
    val clienteId: Long,
    val observacoes: String,
    val status: StatusPedido,
    @ColumnInfo(name = "data_entrega_prevista_millis")
    val dataEntregaPrevistaMillis: Long? = null,
    @ColumnInfo(name = "data_criacao_millis")
    val dataCriacaoMillis: Long
)
