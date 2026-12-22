package com.artesao.app.ui.pedidos

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.artesao.app.domain.model.Cliente
import com.artesao.app.domain.model.Pedido
import com.artesao.app.domain.model.Produto
import com.artesao.app.domain.model.StatusPedido
import com.artesao.app.ui.components.CampoBusca
import com.artesao.app.ui.components.DialogoConfirmacaoExclusao
import com.artesao.app.ui.components.EstadoVazio
import com.artesao.app.ui.components.PrazoEntrega
import com.artesao.app.ui.components.abrirWhatsApp
import com.artesao.app.ui.components.classificarPrazoEntrega
import com.artesao.app.ui.components.diasAteEntrega
import com.artesao.app.ui.components.formatarDataCurtaUtc
import com.artesao.app.ui.components.formatarDataUtc
import com.artesao.app.ui.components.formatarMoeda
import com.artesao.app.ui.components.formatarQuantidade
import com.artesao.app.ui.components.formatarTelefone
import com.artesao.app.ui.components.montarMensagemResumoPedido
import com.artesao.app.ui.theme.ArtesaoTheme
import com.artesao.app.ui.theme.ResumoCardStyle
import com.artesao.app.ui.theme.WhatsAppButtonStyle
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PedidosScreen(
    viewModel: PedidosViewModel,
    aoAbrirContaBackup: () -> Unit = {},
    aoIrParaClientes: () -> Unit,
    aoIrParaProdutos: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var menuOrdenacaoAberto by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val fabExpandido by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
        }
    }

    fun exibirMensagem(mensagem: String) {
        scope.launch {
            snackbarHostState.showSnackbar(mensagem)
        }
    }

    fun enviarResumoWhatsApp(pedido: Pedido) {
        val mensagem = montarMensagemResumoPedido(pedido)
        val abriu = abrirWhatsApp(context, pedido.cliente.telefone, mensagem)
        if (!abriu) {
            exibirMensagem("Não foi possível abrir o WhatsApp para este número")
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
                            text = "Artesão",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = " Meus Pedidos",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    if (uiState.pedidos.isNotEmpty()) {
                        IconButton(
                            onClick = { viewModel.aoAlternarBusca(!uiState.buscaAberta) }
                        ) {
                            Icon(
                                imageVector = if (uiState.buscaAberta) Icons.Default.Close else Icons.Default.Search,
                                contentDescription = if (uiState.buscaAberta) "Fechar busca" else "Buscar pedidos"
                            )
                        }
                        Box {
                            IconButton(onClick = { menuOrdenacaoAberto = true }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Sort,
                                    contentDescription = "Ordenar pedidos"
                                )
                            }
                            DropdownMenu(
                                expanded = menuOrdenacaoAberto,
                                onDismissRequest = { menuOrdenacaoAberto = false }
                            ) {
                                OrdenacaoPedido.entries.forEach { criterio ->
                                    DropdownMenuItem(
                                        text = { Text(criterio.rotulo) },
                                        trailingIcon = {
                                            if (uiState.ordenacao == criterio) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        },
                                        onClick = {
                                            menuOrdenacaoAberto = false
                                            viewModel.aoSelecionarOrdenacao(criterio)
                                        }
                                    )
                                }
                            }
                        }
                    }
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
            ExtendedFloatingActionButton(
                onClick = viewModel::abrirNovoPedido,
                expanded = fabExpandido,
                icon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Novo Pedido"
                    )
                },
                text = { Text("Novo Pedido") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.pedidos.isNotEmpty()) {
                if (uiState.buscaAberta) {
                    CampoBusca(
                        valor = uiState.termoBusca,
                        aoAlterarValor = viewModel::aoAlterarBusca,
                        placeholder = "Buscar por cliente, produto ou obs...",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }

                ResumoPedidosCard(
                    quantidadePedidos = uiState.quantidadePedidosResumo,
                    valorTotal = uiState.valorTotalPedidos,
                    filtroStatus = uiState.filtroStatus,
                    possuiBusca = uiState.termoBusca.isNotBlank(),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = uiState.filtroStatus == null,
                            onClick = { viewModel.aoSelecionarFiltro(null) },
                            label = {
                                Text(
                                    text = "Todos (${uiState.pedidos.size})",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFeatureSettings = "tnum"
                                    )
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                    items(StatusPedido.entries) { status ->
                        val quantidade = uiState.contagemPorStatus[status] ?: 0
                        val rotulo = if (quantidade > 0) "${status.rotulo} ($quantidade)" else status.rotulo
                        val statusCores = ArtesaoTheme.extended.coresStatus(status)
                        FilterChip(
                            selected = uiState.filtroStatus == status,
                            onClick = { viewModel.aoSelecionarFiltro(status) },
                            label = {
                                Text(
                                    text = rotulo,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFeatureSettings = "tnum"
                                    )
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = statusCores.container,
                                selectedLabelColor = statusCores.content
                            )
                        )
                    }
                }
            }

            if (uiState.pedidos.isEmpty()) {
                EstadoVazio(
                    icone = Icons.AutoMirrored.Filled.ReceiptLong,
                    titulo = "Nenhum pedido registrado",
                    descricao = "Crie seu primeiro pedido escolhendo um cliente e um ou mais produtos do seu catálogo.",
                    textoAcao = "Fazer pedido",
                    aoClicarAcao = viewModel::abrirNovoPedido
                )
            } else if (uiState.pedidosFiltrados.isEmpty()) {
                EstadoVazio(
                    icone = Icons.AutoMirrored.Filled.ReceiptLong,
                    titulo = "Nenhum pedido encontrado",
                    descricao = if (uiState.termoBusca.isNotBlank()) {
                        "Tente buscar por outro cliente ou produto."
                    } else {
                        "Toque em \"Todos\" para visualizar todos os seus pedidos."
                    }
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 6.dp,
                        bottom = 104.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = uiState.pedidosFiltrados,
                        key = { it.id }
                    ) { pedido ->
                        PedidoCard(
                            pedido = pedido,
                            aoAlterarStatus = { novoStatus ->
                                viewModel.atualizarStatus(pedido.id, novoStatus, ::exibirMensagem)
                            },
                            aoEditar = { viewModel.abrirEdicaoPedido(pedido) },
                            aoEnviarWhatsApp = { enviarResumoWhatsApp(pedido) },
                            aoExcluir = { viewModel.solicitarExclusao(pedido) }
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
            FormularioPedidoContent(
                formState = uiState.formulario,
                clientesDisponiveis = uiState.clientesDisponiveis,
                produtosDisponiveis = uiState.produtosDisponiveis,
                categoriasProdutosDisponiveis = uiState.categoriasProdutosDisponiveis,
                aoSelecionarCliente = viewModel::aoSelecionarCliente,
                aoCriarClienteInline = viewModel::criarESelecionarCliente,
                aoAdicionarProduto = viewModel::adicionarProduto,
                aoDecrementarOuRemoverProduto = viewModel::decrementarOuRemoverProduto,
                aoIncrementarItem = viewModel::incrementarQuantidadeItem,
                aoDecrementarItem = viewModel::decrementarQuantidadeItem,
                aoRemoverItem = viewModel::removerItem,
                aoAlterarPrecoItem = viewModel::aoAlterarPrecoUnitarioItem,
                aoAlterarStatus = viewModel::aoAlterarStatusFormulario,
                aoAlterarDataEntrega = viewModel::aoAlterarDataEntrega,
                aoAlterarObservacoes = viewModel::aoAlterarObservacoes,
                aoSalvar = { viewModel.salvarPedido(::exibirMensagem) },
                aoCancelar = viewModel::fecharFormulario,
                aoCadastrarProduto = {
                    viewModel.fecharFormulario()
                    aoIrParaProdutos()
                }
            )
        }
    }

    uiState.pedidoParaExcluir?.let { pedido ->
        val pecasTexto = formatarQuantidade(pedido.totalPecas, "peça", "peças")
        DialogoConfirmacaoExclusao(
            titulo = "Excluir pedido?",
            mensagem = "Deseja excluir o pedido de \"${pedido.cliente.nome}\" ($pecasTexto)?",
            aoConfirmar = { viewModel.confirmarExclusao(::exibirMensagem) },
            aoCancelar = viewModel::cancelarExclusao
        )
    }
}

@Composable
private fun ResumoPedidosCard(
    quantidadePedidos: Int,
    valorTotal: Double,
    filtroStatus: StatusPedido?,
    possuiBusca: Boolean,
    modifier: Modifier = Modifier
) {
    val extended = ArtesaoTheme.extended
    val rotuloQuantidade = when {
        filtroStatus != null -> filtroStatus.rotulo
        possuiBusca -> "Encontrados"
        else -> "Em aberto"
    }
    val rotuloValor = when {
        filtroStatus == StatusPedido.CANCELADO -> "Total cancelado"
        filtroStatus != null || possuiBusca -> "Total do filtro"
        else -> "Total"
    }

    when (extended.resumoStyle) {
        ResumoCardStyle.BANNER_SOLIDO_PRIMARIO -> {
            val gradientColors = listOf(extended.resumoGradientStart, extended.resumoGradientEnd)
            Surface(
                modifier = modifier.fillMaxWidth(),
                shape = RoundedCornerShape(extended.cardCornerRadius),
                color = Color.Transparent
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(gradientColors))
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = rotuloQuantidade,
                            style = MaterialTheme.typography.labelMedium,
                            color = extended.resumoOnBackgroundLabel
                        )
                        Text(
                            text = formatarQuantidade(quantidadePedidos, "pedido", "pedidos"),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            fontWeight = FontWeight.Bold,
                            color = extended.resumoOnBackgroundPrimary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = rotuloValor,
                            style = MaterialTheme.typography.labelMedium,
                            color = extended.resumoOnBackgroundLabel
                        )
                        Text(
                            text = formatarMoeda(valorTotal),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            fontWeight = FontWeight.Bold,
                            color = extended.resumoOnBackgroundValue
                        )
                    }
                }
            }
        }

        ResumoCardStyle.GRADIENTE_SUAVE -> {
            val gradientColors = listOf(extended.resumoGradientStart, extended.resumoGradientEnd)
            OutlinedCard(
                modifier = modifier.fillMaxWidth(),
                shape = RoundedCornerShape(extended.cardCornerRadius),
                colors = CardDefaults.outlinedCardColors(
                    containerColor = Color.Transparent
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(gradientColors))
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = rotuloQuantidade,
                            style = MaterialTheme.typography.labelMedium,
                            color = extended.resumoOnBackgroundLabel
                        )
                        Text(
                            text = formatarQuantidade(quantidadePedidos, "pedido", "pedidos"),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            fontWeight = FontWeight.Bold,
                            color = extended.resumoOnBackgroundPrimary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = rotuloValor,
                            style = MaterialTheme.typography.labelMedium,
                            color = extended.resumoOnBackgroundLabel
                        )
                        Text(
                            text = formatarMoeda(valorTotal),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            fontWeight = FontWeight.Bold,
                            color = extended.resumoOnBackgroundValue
                        )
                    }
                }
            }
        }

        ResumoCardStyle.CARDS_BIPARTIDOS -> {
            Row(
                modifier = modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedCard(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(extended.cardCornerRadius),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = rotuloQuantidade,
                            style = MaterialTheme.typography.labelMedium,
                            color = extended.resumoOnBackgroundLabel
                        )
                        Text(
                            text = formatarQuantidade(quantidadePedidos, "pedido", "pedidos"),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            fontWeight = FontWeight.Bold,
                            color = extended.resumoOnBackgroundPrimary
                        )
                    }
                }

                OutlinedCard(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(extended.cardCornerRadius),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = rotuloValor,
                            style = MaterialTheme.typography.labelMedium,
                            color = extended.resumoOnBackgroundLabel
                        )
                        Text(
                            text = formatarMoeda(valorTotal),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            fontWeight = FontWeight.Bold,
                            color = extended.resumoOnBackgroundValue
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PedidoCard(
    pedido: Pedido,
    aoAlterarStatus: (StatusPedido) -> Unit,
    aoEditar: () -> Unit,
    aoEnviarWhatsApp: () -> Unit,
    aoExcluir: () -> Unit
) {
    var menuStatusAberto by remember { mutableStateOf(false) }
    var menuAcoesAberto by remember { mutableStateOf(false) }
    val extended = ArtesaoTheme.extended
    val statusCores = extended.coresStatus(pedido.status)

    OutlinedCard(
        onClick = aoEditar,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(extended.cardCornerRadius),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawWithContent {
                    drawContent()
                    if (extended.mostrarFaixaLateralStatus) {
                        drawRect(
                            color = statusCores.accentBar,
                            topLeft = Offset.Zero,
                            size = Size(width = 4.dp.toPx(), height = size.height)
                        )
                    }
                }
                .padding(
                    start = if (extended.mostrarFaixaLateralStatus) 18.dp else 16.dp,
                    top = 12.dp,
                    end = 8.dp,
                    bottom = 14.dp
                ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 1. Topo: Nome do cliente + Status clicável + Menu ⋮
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = pedido.cliente.nome,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Box {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = statusCores.container,
                        modifier = Modifier.clickable { menuStatusAberto = true }
                    ) {
                        Text(
                            text = "${pedido.status.rotulo} ▾",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = statusCores.content,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = menuStatusAberto,
                        onDismissRequest = { menuStatusAberto = false }
                    ) {
                        StatusPedido.entries.forEach { status ->
                            DropdownMenuItem(
                                text = { Text(status.rotulo) },
                                trailingIcon = {
                                    if (pedido.status == status) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                },
                                onClick = {
                                    menuStatusAberto = false
                                    aoAlterarStatus(status)
                                }
                            )
                        }
                    }
                }

                Box {
                    IconButton(onClick = { menuAcoesAberto = true }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Opções do pedido",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    DropdownMenu(
                        expanded = menuAcoesAberto,
                        onDismissRequest = { menuAcoesAberto = false }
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
                                menuAcoesAberto = false
                                aoEditar()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Enviar no WhatsApp") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Chat,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                            },
                            onClick = {
                                menuAcoesAberto = false
                                aoEnviarWhatsApp()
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
                                menuAcoesAberto = false
                                aoExcluir()
                            }
                        )
                    }
                }
            }

            // 2. Faixa de Prazo de Entrega + Contato
            Column(
                modifier = Modifier.padding(end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                pedido.dataEntregaPrevistaMillis?.let { dataEntregaMillis ->
                    BadgePrazoEntrega(
                        dataEntregaMillis = dataEntregaMillis,
                        status = pedido.status
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = formatarTelefone(pedido.cliente.telefone),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (pedido.cliente.endereco.isNotBlank()) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = pedido.cliente.endereco,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (pedido.observacoes.isNotBlank()) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Notes,
                            contentDescription = null,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(14.dp),
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = pedido.observacoes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(end = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            // 3. Itens do Pedido
            if (pedido.itens.isEmpty()) {
                Text(
                    text = "Nenhum produto vinculado",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(
                    modifier = Modifier.padding(end = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pedido.itens.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                val usarTomPendente = extended.pilulaQuantidadeAcompanhaPendente &&
                                    pedido.status == StatusPedido.PENDENTE
                                val corFundoPilula = if (usarTomPendente) {
                                    statusCores.container
                                } else {
                                    MaterialTheme.colorScheme.secondaryContainer
                                }
                                val corTextoPilula = if (usarTomPendente) {
                                    statusCores.content
                                } else {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = corFundoPilula
                                ) {
                                    Text(
                                        text = "${item.quantidade}x",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFeatureSettings = "tnum"
                                        ),
                                        fontWeight = FontWeight.Bold,
                                        color = corTextoPilula,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = item.produto.nome,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (item.quantidade > 1) {
                                        Text(
                                            text = "${formatarMoeda(item.precoUnitarioRegistrado)} un.",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = formatarMoeda(item.subtotal),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFeatureSettings = "tnum"
                                ),
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(end = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            // 4. Rodapé: Total de peças + Valor total | Botão WhatsApp
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = formatarQuantidade(pedido.totalPecas, "peça", "peças"),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatarMoeda(pedido.valorTotal),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        fontWeight = FontWeight.Bold,
                        color = if (pedido.status == StatusPedido.CANCELADO) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                }

                when (extended.whatsappButtonStyle) {
                    WhatsAppButtonStyle.OUTLINED_PILL -> {
                        OutlinedButton(
                            onClick = aoEnviarWhatsApp,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.Transparent,
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "WhatsApp",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    WhatsAppButtonStyle.TONAL_PILL -> {
                        FilledTonalButton(
                            onClick = aoEnviarWhatsApp,
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "WhatsApp",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BadgePrazoEntrega(
    dataEntregaMillis: Long,
    status: StatusPedido
) {
    val prazo = classificarPrazoEntrega(dataEntregaMillis, status)
    val dias = diasAteEntrega(dataEntregaMillis)

    when (prazo) {
        PrazoEntrega.ATRASADO -> {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.errorContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Entrega atrasada (${formatarDataCurtaUtc(dataEntregaMillis)})",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
        PrazoEntrega.HOJE -> {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Entrega hoje",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }
        PrazoEntrega.FUTURO -> {
            val detalheDias = when (dias) {
                1L -> " (amanhã)"
                in 2L..14L -> " (em $dias dias)"
                else -> ""
            }
            val corPrazoFuturo = if (ArtesaoTheme.extended.prazoFuturoDestacado) {
                MaterialTheme.colorScheme.tertiary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = corPrazoFuturo
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Entrega em ${formatarDataUtc(dataEntregaMillis)}$detalheDias",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    fontWeight = FontWeight.Medium,
                    color = corPrazoFuturo
                )
            }
        }
        PrazoEntrega.CONCLUIDO -> {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Entrega: ${formatarDataUtc(dataEntregaMillis)}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormularioPedidoContent(
    formState: PedidoFormState,
    clientesDisponiveis: List<Cliente>,
    produtosDisponiveis: List<Produto>,
    categoriasProdutosDisponiveis: List<String>,
    aoSelecionarCliente: (Cliente) -> Unit,
    aoCriarClienteInline: (String, String, String, () -> Unit) -> Unit,
    aoAdicionarProduto: (Produto) -> Unit,
    aoDecrementarOuRemoverProduto: (Long) -> Unit,
    aoIncrementarItem: (Long) -> Unit,
    aoDecrementarItem: (Long) -> Unit,
    aoRemoverItem: (Long) -> Unit,
    aoAlterarPrecoItem: (Long, Double) -> Unit,
    aoAlterarStatus: (StatusPedido) -> Unit,
    aoAlterarDataEntrega: (Long?) -> Unit,
    aoAlterarObservacoes: (String) -> Unit,
    aoSalvar: () -> Unit,
    aoCancelar: () -> Unit,
    aoCadastrarProduto: () -> Unit
) {
    var exibirSeletorCliente by remember { mutableStateOf(false) }
    var exibirSeletorProdutos by remember { mutableStateOf(false) }
    var exibirSeletorData by remember { mutableStateOf(false) }
    var itemEditandoPreco by remember { mutableStateOf<ItemPedidoRascunho?>(null) }

    val clienteInteractionSource = remember { MutableInteractionSource() }
    val produtoInteractionSource = remember { MutableInteractionSource() }
    val dataInteractionSource = remember { MutableInteractionSource() }

    LaunchedEffect(clienteInteractionSource) {
        clienteInteractionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Release) {
                exibirSeletorCliente = true
            }
        }
    }
    LaunchedEffect(produtoInteractionSource) {
        produtoInteractionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Release) {
                exibirSeletorProdutos = true
            }
        }
    }
    LaunchedEffect(dataInteractionSource) {
        dataInteractionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Release) {
                exibirSeletorData = true
            }
        }
    }

    val hojeUtcMillis = remember {
        LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }
    val amanhaUtcMillis = remember {
        LocalDate.now().plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }
    val seteDiasUtcMillis = remember {
        LocalDate.now().plusDays(7).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.90f)
            .imePadding()
            .navigationBarsPadding()
    ) {
        // 1. Header fixo
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 8.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (formState.emEdicao) "Editar Pedido" else "Fazer Pedido",
                style = MaterialTheme.typography.titleLarge
            )
            IconButton(onClick = aoCancelar) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Fechar"
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // 2. Corpo rolável
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (formState.emEdicao) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Status do pedido",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(StatusPedido.entries) { status ->
                            val statusCores = ArtesaoTheme.extended.coresStatus(status)
                            FilterChip(
                                selected = formState.status == status,
                                onClick = { aoAlterarStatus(status) },
                                label = { Text(status.rotulo) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = statusCores.container,
                                    selectedLabelColor = statusCores.content
                                )
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Seletor pesquisável de Cliente (inclui "+ Novo cliente" inline!)
                OutlinedTextField(
                    value = formState.clienteSelecionado?.let { cliente ->
                        "${cliente.nome} • ${formatarTelefone(cliente.telefone)}"
                    }.orEmpty(),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Cliente *") },
                    placeholder = { Text("Toque para buscar ou cadastrar cliente") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null
                        )
                    },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.ExpandMore,
                            contentDescription = "Selecionar cliente"
                        )
                    },
                    isError = formState.erroCliente != null,
                    supportingText = formState.erroCliente?.let { erro -> { Text(erro) } },
                    interactionSource = clienteInteractionSource,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Seletor pesquisável de Produtos
                if (produtosDisponiveis.isEmpty()) {
                    AvisoCadastroPendente(
                        mensagem = "Você ainda não cadastrou nenhum produto.",
                        textoBotao = "Ir para Produtos",
                        aoClicar = aoCadastrarProduto
                    )
                } else {
                    OutlinedTextField(
                        value = if (formState.itens.isEmpty()) {
                            ""
                        } else {
                            "${formatarQuantidade(formState.itens.size, "produto", "produtos")} (${formatarQuantidade(formState.totalPecas, "peça", "peças")})"
                        },
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Produtos do pedido *") },
                        placeholder = { Text("Toque para buscar e adicionar produtos...") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null
                            )
                        },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Adicionar produtos"
                            )
                        },
                        isError = formState.erroItens != null,
                        supportingText = formState.erroItens?.let { erro -> { Text(erro) } },
                        interactionSource = produtoInteractionSource,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (formState.itens.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Itens selecionados (${formState.itens.size})",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        formState.itens.forEach { item ->
                            ItemRascunhoCard(
                                item = item,
                                aoIncrementar = { aoIncrementarItem(item.produto.id) },
                                aoDecrementar = { aoDecrementarItem(item.produto.id) },
                                aoEditarPreco = { itemEditandoPreco = item },
                                aoRemover = { aoRemoverItem(item.produto.id) }
                            )
                        }
                    }
                }

                // Data prevista de entrega + atalhos rápidos (Hoje, Amanhã, +7 dias)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = formState.dataEntregaPrevistaMillis?.let { formatarDataUtc(it) }.orEmpty(),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Data prevista de entrega (opcional)") },
                        placeholder = { Text("Toque para escolher uma data") },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null
                            )
                        },
                        trailingIcon = {
                            if (formState.dataEntregaPrevistaMillis != null) {
                                IconButton(onClick = { aoAlterarDataEntrega(null) }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Limpar data de entrega"
                                    )
                                }
                            }
                        },
                        interactionSource = dataInteractionSource,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            val selecionado = formState.dataEntregaPrevistaMillis == hojeUtcMillis
                            FilterChip(
                                selected = selecionado,
                                onClick = {
                                    aoAlterarDataEntrega(if (selecionado) null else hojeUtcMillis)
                                },
                                label = { Text("Hoje") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                        item {
                            val selecionado = formState.dataEntregaPrevistaMillis == amanhaUtcMillis
                            FilterChip(
                                selected = selecionado,
                                onClick = {
                                    aoAlterarDataEntrega(if (selecionado) null else amanhaUtcMillis)
                                },
                                label = { Text("Amanhã") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                        item {
                            val selecionado = formState.dataEntregaPrevistaMillis == seteDiasUtcMillis
                            FilterChip(
                                selected = selecionado,
                                onClick = {
                                    aoAlterarDataEntrega(if (selecionado) null else seteDiasUtcMillis)
                                },
                                label = { Text("+7 dias") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = formState.observacoes,
                    onValueChange = aoAlterarObservacoes,
                    label = { Text("Observações (opcional)") },
                    placeholder = { Text("Ex.: Cor vermelha, bordar nome...") },
                    minLines = 2,
                    maxLines = 3,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 3. Footer fixo (Valor total + Botões sempre visíveis acima da barra do sistema)
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val rotuloTotal = if (formState.totalPecas > 0) {
                        "Valor total (${formatarQuantidade(formState.totalPecas, "peça", "peças")})"
                    } else {
                        "Valor total"
                    }
                    Text(
                        text = rotuloTotal,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatarMoeda(formState.valorTotalEstimado),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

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
                        enabled = produtosDisponiveis.isNotEmpty(),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Text(if (formState.emEdicao) "Salvar Alterações" else "Confirmar Pedido")
                    }
                }
            }
        }
    }

    if (exibirSeletorCliente) {
        SeletorClienteDialog(
            clientes = clientesDisponiveis,
            clienteSelecionado = formState.clienteSelecionado,
            aoSelecionarCliente = aoSelecionarCliente,
            aoCriarClienteInline = aoCriarClienteInline,
            aoFechar = { exibirSeletorCliente = false }
        )
    }

    if (exibirSeletorProdutos) {
        SeletorProdutosDialog(
            produtos = produtosDisponiveis,
            categoriasDisponiveis = categoriasProdutosDisponiveis,
            itensSelecionados = formState.itens,
            aoAdicionarProduto = aoAdicionarProduto,
            aoDecrementarOuRemover = aoDecrementarOuRemoverProduto,
            aoFechar = { exibirSeletorProdutos = false }
        )
    }

    itemEditandoPreco?.let { item ->
        DialogoEditarPrecoItem(
            item = item,
            aoConfirmar = { novoPreco ->
                aoAlterarPrecoItem(item.produto.id, novoPreco)
                itemEditandoPreco = null
            },
            aoCancelar = { itemEditandoPreco = null }
        )
    }

    if (exibirSeletorData) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = formState.dataEntregaPrevistaMillis
        )
        DatePickerDialog(
            onDismissRequest = { exibirSeletorData = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        aoAlterarDataEntrega(datePickerState.selectedDateMillis)
                        exibirSeletorData = false
                    }
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(onClick = { exibirSeletorData = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun ItemRascunhoCard(
    item: ItemPedidoRascunho,
    aoIncrementar: () -> Unit,
    aoDecrementar: () -> Unit,
    aoEditarPreco: () -> Unit,
    aoRemover: () -> Unit
) {
    OutlinedCard(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 6.dp, end = 4.dp, bottom = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.produto.nome,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (item.precoPersonalizado) {
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
                        } else {
                            Color.Transparent
                        },
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .clickable(onClick = aoEditarPreco)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(
                                horizontal = if (item.precoPersonalizado) 6.dp else 0.dp,
                                vertical = 2.dp
                            )
                        ) {
                            Text(
                                text = "${formatarMoeda(item.precoUnitarioEditado)} un." +
                                    if (item.precoPersonalizado) " (personalizado)" else "",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFeatureSettings = "tnum"
                                ),
                                color = if (item.precoPersonalizado) {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Editar preço unitário",
                                modifier = Modifier.size(13.dp),
                                tint = if (item.precoPersonalizado) {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            )
                        }
                    }
                }
                IconButton(
                    onClick = aoRemover,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Remover produto",
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StepperBotaoLeve(
                        icone = Icons.Default.Remove,
                        contentDescription = "Diminuir quantidade",
                        onClick = aoDecrementar,
                        enabled = item.quantidade > 1,
                        corFundoAtivo = MaterialTheme.colorScheme.surfaceContainerHighest,
                        corIconeAtivo = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = item.quantidade.toString(),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                    StepperBotaoLeve(
                        icone = Icons.Default.Add,
                        contentDescription = "Aumentar quantidade",
                        onClick = aoIncrementar,
                        corFundoAtivo = MaterialTheme.colorScheme.tertiaryContainer,
                        corIconeAtivo = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }

                Text(
                    text = formatarMoeda(item.subtotal),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun AvisoCadastroPendente(
    mensagem: String,
    textoBotao: String,
    aoClicar: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = mensagem,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = aoClicar) {
                Text(textoBotao)
            }
        }
    }
}
