package com.artesao.app.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.artesao.app.di.ArtesaoViewModelProvider
import com.artesao.app.ui.auth.AuthScreen
import com.artesao.app.ui.auth.AuthViewModel
import com.artesao.app.ui.clientes.ClientesScreen
import com.artesao.app.ui.clientes.ClientesViewModel
import com.artesao.app.ui.conta.ContaBackupSheet
import com.artesao.app.ui.conta.ContaBackupViewModel
import com.artesao.app.ui.pedidos.PedidosScreen
import com.artesao.app.ui.pedidos.PedidosViewModel
import com.artesao.app.ui.produtos.ProdutosScreen
import com.artesao.app.ui.produtos.ProdutosViewModel
import kotlinx.coroutines.launch

@Composable
fun ArtesaoApp(
    navController: NavHostController? = null
) {
    val authViewModel: AuthViewModel = viewModel(factory = ArtesaoViewModelProvider.Factory)
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()

    if (authState.carregandoSessao) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        )
        return
    }

    val usuarioLogado = authState.usuarioLogado
    if (usuarioLogado == null) {
        AuthScreen(
            uiState = authState,
            aoAlternarModo = authViewModel::alternarModo,
            aoAlterarNome = authViewModel::aoAlterarNome,
            aoAlterarEmail = authViewModel::aoAlterarEmail,
            aoAlterarSenha = authViewModel::aoAlterarSenha,
            aoAlterarConfirmarSenha = authViewModel::aoAlterarConfirmarSenha,
            aoEnviar = authViewModel::enviarFormulario,
            aoAbrirRedefinirSenha = authViewModel::abrirRedefinirSenha,
            aoFecharRedefinirSenha = authViewModel::fecharRedefinirSenha,
            aoAlterarEmailRedefinicao = authViewModel::aoAlterarEmailRedefinicao,
            aoAlterarNovaSenhaRedefinicao = authViewModel::aoAlterarNovaSenhaRedefinicao,
            aoAlterarConfirmarNovaSenhaRedefinicao = authViewModel::aoAlterarConfirmarNovaSenhaRedefinicao,
            aoConfirmarRedefinirSenha = authViewModel::confirmarRedefinirSenha
        )
        return
    }

    key(usuarioLogado.id) {
        val activeNavController = navController ?: rememberNavController()
        val navBackStackEntry by activeNavController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination
        val isDark = isSystemInDarkTheme()
        var exibirContaBackup by remember { mutableStateOf(false) }
        val globalSnackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()

        fun navegarPara(destino: ArtesaoDestination) {
            activeNavController.navigate(destino.route) {
                popUpTo(activeNavController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = globalSnackbarHostState) },
            bottomBar = {
                Column {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    NavigationBar(
                        containerColor = if (isDark) {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLowest
                        },
                        tonalElevation = 0.dp
                    ) {
                        ArtesaoDestination.entries.forEach { destination ->
                            val selected = currentDestination
                                ?.hierarchy
                                ?.any { it.route == destination.route } == true

                            NavigationBarItem(
                                selected = selected,
                                onClick = { navegarPara(destination) },
                                icon = {
                                    Icon(
                                        imageVector = destination.icon,
                                        contentDescription = destination.label
                                    )
                                },
                                label = { Text(destination.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = activeNavController,
                startDestination = ArtesaoDestination.PEDIDOS.route,
                modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                composable(ArtesaoDestination.PEDIDOS.route) {
                    val viewModel: PedidosViewModel = viewModel(
                        factory = ArtesaoViewModelProvider.Factory
                    )
                    PedidosScreen(
                        viewModel = viewModel,
                        nomeUsuario = usuarioLogado.nome,
                        aoAbrirContaBackup = { exibirContaBackup = true },
                        aoIrParaClientes = { navegarPara(ArtesaoDestination.CLIENTES) },
                        aoIrParaProdutos = { navegarPara(ArtesaoDestination.PRODUTOS) }
                    )
                }

                composable(ArtesaoDestination.CLIENTES.route) {
                    val viewModel: ClientesViewModel = viewModel(
                        factory = ArtesaoViewModelProvider.Factory
                    )
                    ClientesScreen(
                        viewModel = viewModel,
                        aoAbrirContaBackup = { exibirContaBackup = true }
                    )
                }

                composable(ArtesaoDestination.PRODUTOS.route) {
                    val viewModel: ProdutosViewModel = viewModel(
                        factory = ArtesaoViewModelProvider.Factory
                    )
                    ProdutosScreen(
                        viewModel = viewModel,
                        aoAbrirContaBackup = { exibirContaBackup = true }
                    )
                }
            }
        }

        if (exibirContaBackup) {
            val contaViewModel: ContaBackupViewModel = viewModel(
                key = "conta_backup_${usuarioLogado.id}",
                factory = ArtesaoViewModelProvider.Factory
            )
            ContaBackupSheet(
                viewModel = contaViewModel,
                aoFechar = { exibirContaBackup = false },
                aoExibirMensagem = { mensagem ->
                    scope.launch {
                        globalSnackbarHostState.showSnackbar(mensagem)
                    }
                }
            )
        }
    }
}
