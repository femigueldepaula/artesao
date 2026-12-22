package com.artesao.app.data.mapper

import com.artesao.app.data.local.entity.ProdutoEntity
import com.artesao.app.domain.model.Produto

fun ProdutoEntity.toDomain(): Produto = Produto(
    id = id,
    nome = nome,
    categoria = categoria,
    precoUnitario = precoUnitario,
    descricao = descricao
)

fun Produto.toEntity(usuarioId: Long): ProdutoEntity = ProdutoEntity(
    id = id,
    usuarioId = usuarioId,
    nome = nome.trim(),
    categoria = categoria.trim(),
    precoUnitario = precoUnitario,
    descricao = descricao.trim()
)
