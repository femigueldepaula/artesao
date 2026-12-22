package com.artesao.app.di

import android.content.Context
import com.artesao.app.data.backup.BackupManager
import com.artesao.app.data.local.ArtesaoDatabase
import com.artesao.app.data.preferences.SharedPreferencesThemePreferences
import com.artesao.app.data.preferences.ThemePreferences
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
    val themePreferences: ThemePreferences
}

class DefaultAppContainer(context: Context) : AppContainer {

    private val appContext = context.applicationContext

    private val database: ArtesaoDatabase by lazy {
        ArtesaoDatabase.getInstance(appContext)
    }

    override val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(
            context = appContext,
            usuarioDao = database.usuarioDao(),
            vincularDadosOrfaosAoUsuario = { usuarioId ->
                database.backupDao().vincularDadosOrfaosAoUsuario(usuarioId)
            }
        )
    }

    override val clienteRepository: ClienteRepository by lazy {
        ClienteRepositoryImpl(
            clienteDao = database.clienteDao(),
            authRepository = authRepository
        )
    }

    override val produtoRepository: ProdutoRepository by lazy {
        ProdutoRepositoryImpl(
            produtoDao = database.produtoDao(),
            authRepository = authRepository
        )
    }

    override val pedidoRepository: PedidoRepository by lazy {
        PedidoRepositoryImpl(
            pedidoDao = database.pedidoDao(),
            clienteDao = database.clienteDao(),
            produtoDao = database.produtoDao(),
            authRepository = authRepository
        )
    }

    override val backupManager: BackupManager by lazy {
        BackupManager(
            context = appContext,
            database = database,
            authRepository = authRepository
        )
    }

    override val themePreferences: ThemePreferences by lazy {
        SharedPreferencesThemePreferences(
            context = appContext,
            authRepository = authRepository
        )
    }
}
