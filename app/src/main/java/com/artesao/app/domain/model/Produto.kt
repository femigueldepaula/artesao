package com.artesao.app.domain.model

data class Produto(
    val id: Long = 0L,
    val nome: String,
    val categoria: String = "",
    val precoUnitario: Double = 0.0,
    val descricao: String = ""
)
