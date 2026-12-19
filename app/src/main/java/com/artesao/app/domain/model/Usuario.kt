package com.artesao.app.domain.model

data class Usuario(
    val id: Long = 0L,
    val nome: String,
    val email: String,
    val dataCriacaoMillis: Long = System.currentTimeMillis()
)
