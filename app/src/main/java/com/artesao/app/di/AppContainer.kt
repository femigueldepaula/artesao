package com.artesao.app.di

import android.content.Context
import com.artesao.app.data.backup.BackupManager
import com.artesao.app.data.local.ArtesaoDatabase
import com.artesao.app.data.repository.AuthRepositoryImpl
import com.artesao.app.data.repository.ClienteRepositoryImpl
import com.artesao.app.data.repository.PedidoRepositoryImpl
import com.artesao.app.data.repository.ProdutoRepositoryImpl
import com.artesao.app.domain.repository.AuthRepository
import com.artesao.app.domain.repository.ClienteRepository
import com.artesao.app.domain.repository.PedidoRepository
import com.artesao.app.domain.repository.ProdutoRepository

interface AppContainer {
    val clienteRepository: ClienteRepository
    val produtoRepository: ProdutoRepository
    val pedidoRepository: PedidoRepository
    val authRepository: AuthRepository
    val backupManager: BackupManager
}

class DefaultAppContainer(context: Context) : AppContainer {

    private val appContext = context.applicationContext

    private val database: ArtesaoDatabase by lazy {
        ArtesaoDatabase.getInstance(appContext)
    }

    override val clienteRepository: ClienteRepository by lazy {
        ClienteRepositoryImpl(database.clienteDao())
    }

    override val produtoRepository: ProdutoRepository by lazy {
        ProdutoRepositoryImpl(database.produtoDao())
    }

    override val pedidoRepository: PedidoRepository by lazy {
        PedidoRepositoryImpl(database.pedidoDao())
    }

    override val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(appContext, database.usuarioDao())
    }

    override val backupManager: BackupManager by lazy {
        BackupManager(
            context = appContext,
            database = database,
            authRepository = authRepository
        )
    }
}
