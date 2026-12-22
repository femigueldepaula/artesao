package com.artesao.app.ui.produtos

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.artesao.app.domain.model.Produto
import com.artesao.app.ui.components.CampoBusca
import com.artesao.app.ui.components.DialogoConfirmacaoExclusao
import com.artesao.app.ui.components.EstadoVazio
import com.artesao.app.ui.components.extrairCategorias
import com.artesao.app.ui.components.formatarMoeda
import com.artesao.app.ui.components.formatarQuantidade
import com.artesao.app.ui.theme.ArtesaoTheme
import kotlinx.coroutines.launch

private val categoriasSugeridas = listOf(
    "Toalhas",
    "Guirlandas",
    "Natal",
    "Bordados",
    "Decoração",
    "Presentes"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProdutosScreen(
    viewModel: ProdutosViewModel,
    aoAbrirContaBackup: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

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
                            text = "Produtos",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = formatarQuantidade(
                                uiState.produtos.size,
                                "item no catálogo",
                                "itens no catálogo"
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
                onClick = viewModel::abrirNovoProduto,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Novo produto"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.produtos.isNotEmpty()) {
                CampoBusca(
                    valor = uiState.termoBusca,
                    aoAlterarValor = viewModel::aoAlterarBusca,
                    placeholder = "Buscar produto...",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                if (uiState.categoriasDisponiveis.isNotEmpty()) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = uiState.categoriaSelecionada == null,
                                onClick = { viewModel.aoSelecionarCategoria(null) },
                                label = { Text("Todas") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                        items(uiState.categoriasDisponiveis) { categoria ->
                            FilterChip(
                                selected = uiState.categoriaSelecionada.equals(categoria, ignoreCase = true),
                                onClick = { viewModel.aoSelecionarCategoria(categoria) },
                                label = { Text(categoria) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }
                }
            }

            if (uiState.produtos.isEmpty()) {
                EstadoVazio(
                    icone = Icons.Default.Inventory2,
                    titulo = "Nenhum produto cadastrado",
                    descricao = "Adicione suas peças artesanais como toalhas, guirlandas e pingentes de Natal.",
                    textoAcao = "Cadastrar produto",
                    aoClicarAcao = viewModel::abrirNovoProduto
                )
            } else if (uiState.produtosFiltrados.isEmpty()) {
                EstadoVazio(
                    icone = Icons.Default.Inventory2,
                    titulo = "Nenhum produto encontrado",
                    descricao = "Tente buscar por outro nome ou limpar o filtro de categoria."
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
                        items = uiState.produtosFiltrados,
                        key = { it.id }
                    ) { produto ->
                        ProdutoCard(
                            produto = produto,
                            aoEditar = { viewModel.abrirEdicaoProduto(produto) },
                            aoExcluir = { viewModel.solicitarExclusao(produto) }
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
            FormularioProdutoContent(
                formState = uiState.formulario,
                aoAlterarNome = viewModel::aoAlterarNome,
                aoAlterarCategoria = viewModel::aoAlterarCategoria,
                aoAlterarPreco = viewModel::aoAlterarPreco,
                aoAlterarDescricao = viewModel::aoAlterarDescricao,
                aoSalvar = { viewModel.salvarProduto(::exibirMensagem) },
                aoCancelar = viewModel::fecharFormulario
            )
        }
    }

    uiState.produtoParaExcluir?.let { produto ->
        DialogoConfirmacaoExclusao(
            titulo = "Excluir produto?",
            mensagem = "Deseja excluir \"${produto.nome}\"? Os itens vinculados a este produto em pedidos também serão removidos.",
            aoConfirmar = { viewModel.confirmarExclusao(::exibirMensagem) },
            aoCancelar = viewModel::cancelarExclusao
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProdutoCard(
    produto: Produto,
    aoEditar: () -> Unit,
    aoExcluir: () -> Unit
) {
    var menuAberto by remember { mutableStateOf(false) }
    val categorias = remember(produto.categoria) { extrairCategorias(produto.categoria) }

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
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Inventory2,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = produto.nome,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (categorias.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        categorias.forEach { cat ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = formatarMoeda(produto.precoUnitario),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                if (produto.descricao.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = produto.descricao,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box {
                IconButton(onClick = { menuAberto = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Opções do produto",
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
private fun FormularioProdutoContent(
    formState: ProdutoFormState,
    aoAlterarNome: (String) -> Unit,
    aoAlterarCategoria: (String) -> Unit,
    aoAlterarPreco: (String) -> Unit,
    aoAlterarDescricao: (String) -> Unit,
    aoSalvar: () -> Unit,
    aoCancelar: () -> Unit
) {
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
            text = if (formState.emEdicao) "Editar Produto" else "Novo Produto",
            style = MaterialTheme.typography.titleLarge
        )

        OutlinedTextField(
            value = formState.nome,
            onValueChange = aoAlterarNome,
            label = { Text("Nome do produto *") },
            placeholder = { Text("Ex.: Toalha bordada, Guirlanda") },
            isError = formState.erroNome != null,
            supportingText = formState.erroNome?.let { erro -> { Text(erro) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = formState.precoTexto,
            onValueChange = aoAlterarPreco,
            label = { Text("Preço unitário (R$)") },
            placeholder = { Text("45,00") },
            prefix = { Text("R$ ") },
            isError = formState.erroPreco != null,
            supportingText = formState.erroPreco?.let { erro -> { Text(erro) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
                value = formState.categoria,
                onValueChange = aoAlterarCategoria,
                label = { Text("Categorias (opcional, separe por vírgula)") },
                placeholder = { Text("Ex.: Natal, Feltro") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categoriasSugeridas) { sugestao ->
                    val selecionada = extrairCategorias(formState.categoria)
                        .any { it.equals(sugestao, ignoreCase = true) }
                    FilterChip(
                        selected = selecionada,
                        onClick = {
                            val atuais = extrairCategorias(formState.categoria)
                            val novas = if (selecionada) {
                                atuais.filterNot { it.equals(sugestao, ignoreCase = true) }
                            } else {
                                atuais + sugestao
                            }
                            aoAlterarCategoria(novas.joinToString(", "))
                        },
                        label = { Text(sugestao) }
                    )
                }
            }
        }

        OutlinedTextField(
            value = formState.descricao,
            onValueChange = aoAlterarDescricao,
            label = { Text("Descrição / detalhes (opcional)") },
            placeholder = { Text("Ex.: Algodão 100%, bordado à mão, 30x50cm") },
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
