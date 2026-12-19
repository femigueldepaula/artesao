package com.artesao.app.domain.model

enum class StatusPedido(val rotulo: String) {
    PENDENTE("Pendente"),
    EM_PREPARACAO("Em preparação"),
    PRONTO("Pronto"),
    ENTREGUE("Entregue"),
    CANCELADO("Cancelado");

    fun proximo(): StatusPedido = when (this) {
        PENDENTE -> EM_PREPARACAO
        EM_PREPARACAO -> PRONTO
        PRONTO -> ENTREGUE
        ENTREGUE -> PENDENTE
        CANCELADO -> PENDENTE
    }
}
