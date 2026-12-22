package com.artesao.app.data.mapper

import com.artesao.app.data.local.entity.ClienteEntity
import com.artesao.app.domain.model.Cliente

fun ClienteEntity.toDomain(): Cliente = Cliente(
    id = id,
    nome = nome,
    endereco = endereco,
    telefone = telefone
)

fun Cliente.toEntity(usuarioId: Long): ClienteEntity = ClienteEntity(
    id = id,
    usuarioId = usuarioId,
    nome = nome.trim(),
    endereco = endereco.trim(),
    telefone = telefone.trim()
)
