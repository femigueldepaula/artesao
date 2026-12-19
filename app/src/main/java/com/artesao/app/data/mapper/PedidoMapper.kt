package com.artesao.app.data.mapper

import com.artesao.app.data.local.entity.ItemPedidoComProduto
import com.artesao.app.data.local.entity.PedidoComDetalhes
import com.artesao.app.domain.model.ItemPedido
import com.artesao.app.domain.model.Pedido

fun ItemPedidoComProduto.toDomain(): ItemPedido = ItemPedido(
    id = item.id,
    produto = produto.toDomain(),
    quantidade = item.quantidade,
    precoUnitarioRegistrado = item.precoUnitarioRegistrado
)

fun PedidoComDetalhes.toDomain(): Pedido = Pedido(
    id = pedido.id,
    cliente = cliente.toDomain(),
    itens = itens.map { it.toDomain() },
    observacoes = pedido.observacoes,
    status = pedido.status,
    dataEntregaPrevistaMillis = pedido.dataEntregaPrevistaMillis,
    dataCriacaoMillis = pedido.dataCriacaoMillis
)
