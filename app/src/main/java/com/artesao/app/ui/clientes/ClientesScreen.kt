package com.artesao.app.ui.clientes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.artesao.app.domain.model.Cliente
import com.artesao.app.ui.components.CampoBusca
import com.artesao.app.ui.components.DialogoConfirmacaoExclusao
import com.artesao.app.ui.components.EstadoVazio
import com.artesao.app.ui.components.TelefoneVisualTransformation
import com.artesao.app.ui.components.abrirWhatsApp
import com.artesao.app.ui.components.extrairIniciais
import com.artesao.app.ui.components.formatarQuantidade
import com.artesao.app.ui.components.formatarTelefone
import com.artesao.app.ui.theme.ArtesaoTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientesScreen(
    viewModel: ClientesViewModel,
    aoAbrirContaBackup: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    fun exibirMensagem(mensagem: String) {
        scope.launch {
            snackbarHostState.showSnackbar(mensagem)
        }
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Clientes",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = formatarQuantidade(
                                uiState.clientes.size,
                                "cliente cadastrado",
                                "clientes cadastrados"
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = aoAbrirContaBackup) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Configurações",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = viewModel::abrirNovoCliente,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Novo cliente"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.clientes.isNotEmpty()) {
                CampoBusca(
                    valor = uiState.termoBusca,
                    aoAlterarValor = viewModel::aoAlterarBusca,
                    placeholder = "Buscar cliente...",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            if (uiState.clientes.isEmpty()) {
                EstadoVazio(
                    icone = Icons.Default.People,
                    titulo = "Nenhum cliente cadastrado",
                    descricao = "Cadastre seus clientes com nome, telefone e endereço para agilizar seus pedidos.",
                    textoAcao = "Cadastrar cliente",
                    aoClicarAcao = viewModel::abrirNovoCliente
                )
            } else if (uiState.clientesFiltrados.isEmpty()) {
                EstadoVazio(
                    icone = Icons.Default.People,
                    titulo = "Nenhum cliente encontrado",
                    descricao = "Tente buscar por outro termo."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = 96.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = uiState.clientesFiltrados,
                        key = { it.id }
                    ) { cliente ->
                        ClienteCard(
                            cliente = cliente,
                            aoEditar = { viewModel.abrirEdicaoCliente(cliente) },
                            aoAbrirWhatsApp = {
                                val abriu = abrirWhatsApp(context, cliente.telefone)
                                if (!abriu) {
                                    exibirMensagem("Não foi possível abrir o WhatsApp para este número")
                                }
                            },
                            aoExcluir = { viewModel.solicitarExclusao(cliente) }
                        )
                    }
                }
            }
        }
    }

    if (uiState.exibirFormulario) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = viewModel::fecharFormulario,
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            FormularioClienteContent(
                formState = uiState.formulario,
                aoAlterarNome = viewModel::aoAlterarNome,
                aoAlterarTelefone = viewModel::aoAlterarTelefone,
                aoAlterarEndereco = viewModel::aoAlterarEndereco,
                aoSalvar = { viewModel.salvarCliente(::exibirMensagem) },
                aoCancelar = viewModel::fecharFormulario
            )
        }
    }

    uiState.clienteParaExcluir?.let { cliente ->
        DialogoConfirmacaoExclusao(
            titulo = "Excluir cliente?",
            mensagem = "Deseja excluir \"${cliente.nome}\"? Os pedidos vinculados a este cliente também serão removidos.",
            aoConfirmar = { viewModel.confirmarExclusao(::exibirMensagem) },
            aoCancelar = viewModel::cancelarExclusao
        )
    }
}

@Composable
private fun ClienteCard(
    cliente: Cliente,
    aoEditar: () -> Unit,
    aoAbrirWhatsApp: () -> Unit,
    aoExcluir: () -> Unit
) {
    var menuAberto by remember { mutableStateOf(false) }
    val avatarAmeixa = cliente.id % 2L == 1L

    OutlinedCard(
        onClick = aoEditar,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(ArtesaoTheme.extended.cardCornerRadius),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (avatarAmeixa) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.secondaryContainer
                },
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = extrairIniciais(cliente.nome),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (avatarAmeixa) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = cliente.nome,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = formatarTelefone(cliente.telefone),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (cliente.endereco.isNotBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(15.dp),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = cliente.endereco,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            IconButton(onClick = aoAbrirWhatsApp) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Chat,
                    contentDescription = "Conversar no WhatsApp",
                    tint = MaterialTheme.colorScheme.tertiary
                )
            }

            Box {
                IconButton(onClick = { menuAberto = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Opções do cliente",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                DropdownMenu(
                    expanded = menuAberto,
                    onDismissRequest = { menuAberto = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Editar") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null
                            )
                        },
                        onClick = {
                            menuAberto = false
                            aoEditar()
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Excluir",
                                color = MaterialTheme.colorScheme.error
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = {
                            menuAberto = false
                            aoExcluir()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun FormularioClienteContent(
    formState: ClienteFormState,
    aoAlterarNome: (String) -> Unit,
    aoAlterarTelefone: (String) -> Unit,
    aoAlterarEndereco: (String) -> Unit,
    aoSalvar: () -> Unit,
    aoCancelar: () -> Unit
) {
    val telefoneTransformation = remember { TelefoneVisualTransformation() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (formState.emEdicao) "Editar Cliente" else "Novo Cliente",
            style = MaterialTheme.typography.titleLarge
        )

        OutlinedTextField(
            value = formState.nome,
            onValueChange = aoAlterarNome,
            label = { Text("Nome completo *") },
            placeholder = { Text("Ex.: Maria Silva") },
            isError = formState.erroNome != null,
            supportingText = formState.erroNome?.let { erro -> { Text(erro) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = formState.telefone,
            onValueChange = aoAlterarTelefone,
            label = { Text("Telefone / WhatsApp *") },
            placeholder = { Text("(11) 99999-9999") },
            visualTransformation = telefoneTransformation,
            isError = formState.erroTelefone != null,
            supportingText = formState.erroTelefone?.let { erro -> { Text(erro) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = formState.endereco,
            onValueChange = aoAlterarEndereco,
            label = { Text("Endereço (opcional)") },
            placeholder = { Text("Ex.: Rua das Flores, 123 - Centro") },
            minLines = 2,
            maxLines = 3,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = aoCancelar,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.weight(1f)
            ) {
                Text("Cancelar")
            }
            Button(
                onClick = aoSalvar,
                modifier = Modifier.weight(1.2f)
            ) {
                Text(if (formState.emEdicao) "Atualizar" else "Salvar")
            }
        }
    }
}
