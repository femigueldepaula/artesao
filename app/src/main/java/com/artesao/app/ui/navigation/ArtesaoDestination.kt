package com.artesao.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.People
import androidx.compose.ui.graphics.vector.ImageVector

enum class ArtesaoDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    PEDIDOS(
        route = "pedidos",
        label = "Pedidos",
        icon = Icons.AutoMirrored.Filled.ReceiptLong
    ),
    CLIENTES(
        route = "clientes",
        label = "Clientes",
        icon = Icons.Default.People
    ),
    PRODUTOS(
        route = "produtos",
        label = "Produtos",
        icon = Icons.Default.Inventory2
    )
}
