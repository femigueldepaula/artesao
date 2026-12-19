package com.artesao.app.data.local

import androidx.room.TypeConverter
import com.artesao.app.domain.model.StatusPedido

class Converters {

    @TypeConverter
    fun fromStatusPedido(status: StatusPedido): String = status.name

    @TypeConverter
    fun toStatusPedido(value: String): StatusPedido = when (value) {
        "EM_PRODUCAO" -> StatusPedido.EM_PREPARACAO
        else -> runCatching { StatusPedido.valueOf(value) }.getOrDefault(StatusPedido.PENDENTE)
    }
}
