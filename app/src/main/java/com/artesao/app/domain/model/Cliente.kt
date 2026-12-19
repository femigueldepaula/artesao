package com.artesao.app.domain.model

data class Cliente(
    val id: Long = 0L,
    val nome: String,
    val endereco: String = "",
    val telefone: String
)
