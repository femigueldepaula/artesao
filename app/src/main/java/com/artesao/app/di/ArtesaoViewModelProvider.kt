package com.artesao.app.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.artesao.app.ArtesaoApplication
import com.artesao.app.ui.auth.AuthViewModel
import com.artesao.app.ui.clientes.ClientesViewModel
import com.artesao.app.ui.conta.ContaBackupViewModel
import com.artesao.app.ui.pedidos.PedidosViewModel
import com.artesao.app.ui.produtos.ProdutosViewModel

object ArtesaoViewModelProvider {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            val container = artesaoApplication().container
            AuthViewModel(authRepository = container.authRepository)
        }
        initializer {
            val container = artesaoApplication().container
            ContaBackupViewModel(
                authRepository = container.authRepository,
                backupService = container.backupManager,
                themePreferences = container.themePreferences
            )
        }
        initializer {
            val container = artesaoApplication().container
            ClientesViewModel(clienteRepository = container.clienteRepository)
        }
        initializer {
            val container = artesaoApplication().container
            ProdutosViewModel(produtoRepository = container.produtoRepository)
        }
        initializer {
            val container = artesaoApplication().container
            PedidosViewModel(
                pedidoRepository = container.pedidoRepository,
                clienteRepository = container.clienteRepository,
                produtoRepository = container.produtoRepository
            )
        }
    }
}

fun CreationExtras.artesaoApplication(): ArtesaoApplication =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as ArtesaoApplication
