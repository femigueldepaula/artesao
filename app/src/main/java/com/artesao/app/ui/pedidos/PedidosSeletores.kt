package com.artesao.app.ui.pedidos

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.artesao.app.domain.model.Cliente
import com.artesao.app.domain.model.Produto
import com.artesao.app.ui.components.CampoBusca
import com.artesao.app.ui.components.TelefoneVisualTransformation
import com.artesao.app.ui.components.extrairCategorias
import com.artesao.app.ui.components.extrairDigitosTelefone
import com.artesao.app.ui.components.extrairIniciais
import com.artesao.app.ui.components.formatarMoeda
import com.artesao.app.ui.components.formatarPrecoParaInput
import com.artesao.app.ui.components.formatarQuantidade
import com.artesao.app.ui.components.formatarTelefone
import com.artesao.app.ui.components.parsePreco

/**
 * Botão de stepper com alvo clicável acessível de 48.dp
 * e círculo visual interno leve de 36.dp.
 */
@Composable
fun StepperBotaoLeve(
    icone: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    corFundoAtivo: Color = MaterialTheme.colorScheme.tertiaryContainer,
    corIconeAtivo: Color = MaterialTheme.colorScheme.onTertiaryContainer
) {
    val corFundo = if (enabled) {
        corFundoAtivo
    } else {
        MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f)
    }
    val corIcone = if (enabled) {
        corIconeAtivo
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
    }

    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(48.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(corFundo),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icone,
                contentDescription = contentDescription,
                modifier = Modifier.size(18.dp),
                tint = corIcone
            )
        }
    }
}

@Composable
fun SeletorClienteDialog(
    clientes: List<Cliente>,
    clienteSelecionado: Cliente?,
    aoSelecionarCliente: (Cliente) -> Unit,
    aoCriarClienteInline: (nome: String, telefone: String, endereco: String, aoConcluir: () -> Unit) -> Unit,
    aoFechar: () -> Unit
) {
    var termoBusca by remember { mutableStateOf("") }
    var modoNovoCliente by remember { mutableStateOf(clientes.isEmpty()) }

    var novoNome by remember { mutableStateOf("") }
    var novoTelefone by remember { mutableStateOf("") }
    var novoEndereco by remember { mutableStateOf("") }
    var erroNome by remember { mutableStateOf<String?>(null) }
    var erroTelefone by remember { mutableStateOf<String?>(null) }
    val telefoneTransformation = remember { TelefoneVisualTransformation() }

    val clientesFiltrados = remember(clientes, termoBusca) {
        val busca = termoBusca.trim()
        if (busca.isEmpty()) {
            clientes
        } else {
            clientes.filter { cliente ->
                cliente.nome.contains(busca, ignoreCase = true) ||
                    cliente.telefone.contains(busca, ignoreCase = true) ||
                    cliente.endereco.contains(busca, ignoreCase = true)
            }
        }
    }

    Dialog(
        onDismissRequest = aoFechar,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .then(
                    if (modoNovoCliente) {
                        Modifier
                            .wrapContentHeight()
                            .heightIn(max = 580.dp)
                    } else {
                        Modifier.fillMaxHeight(0.80f)
                    }
                )
                .animateContentSize()
                .imePadding()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, top = 12.dp, end = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (modoNovoCliente && clientes.isNotEmpty()) {
                        IconButton(onClick = { modoNovoCliente = false }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Voltar para lista"
                            )
                        }
                    }
                    Text(
                        text = if (modoNovoCliente) "Novo Cliente" else "Selecionar Cliente",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 4.dp)
                    )
                    IconButton(onClick = aoFechar) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fechar"
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                if (modoNovoCliente) {
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Cadastre rapidamente sem perder os dados do pedido atual.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = novoNome,
                            onValueChange = {
                                novoNome = it
                                erroNome = null
                            },
                            label = { Text("Nome completo *") },
                            placeholder = { Text("Ex.: Maria Silva") },
                            isError = erroNome != null,
                            supportingText = erroNome?.let { erro -> { Text(erro) } },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = novoTelefone,
                            onValueChange = {
                                novoTelefone = extrairDigitosTelefone(it)
                                erroTelefone = null
                            },
                            label = { Text("Telefone / WhatsApp *") },
                            placeholder = { Text("(11) 99999-9999") },
                            visualTransformation = telefoneTransformation,
                            isError = erroTelefone != null,
                            supportingText = erroTelefone?.let { erro -> { Text(erro) } },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = novoEndereco,
                            onValueChange = { novoEndereco = it },
                            label = { Text("Endereço (opcional)") },
                            placeholder = { Text("Ex.: Rua das Flores, 123") },
                            minLines = 2,
                            maxLines = 3,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                                imeAction = ImeAction.Done
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (clientes.isNotEmpty()) modoNovoCliente = false else aoFechar()
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier.weight(0.85f)
                        ) {
                            Text(
                                text = if (clientes.isNotEmpty()) "Voltar" else "Cancelar",
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Button(
                            onClick = {
                                val errN = if (novoNome.isBlank()) "Informe o nome" else null
                                val errT = if (novoTelefone.isBlank()) "Informe o telefone" else null
                                erroNome = errN
                                erroTelefone = errT
                                if (errN == null && errT == null) {
                                    aoCriarClienteInline(novoNome, novoTelefone, novoEndereco) {
                                        aoFechar()
                                    }
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1.35f)
                        ) {
                            Text(
                                text = "Salvar e selecionar",
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FilledTonalButton(
                                onClick = { modoNovoCliente = true },
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PersonAdd,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Novo cliente")
                            }

                            CampoBusca(
                                valor = termoBusca,
                                aoAlterarValor = { termoBusca = it },
                                placeholder = "Buscar cliente..."
                            )
                        }

                        if (clientesFiltrados.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Nenhum cliente encontrado para \"$termoBusca\".",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(
                                    start = 16.dp,
                                    end = 16.dp,
                                    bottom = 16.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(
                                    items = clientesFiltrados,
                                    key = { it.id }
                                ) { cliente ->
                                    val selecionado = clienteSelecionado?.id == cliente.id
                                    OutlinedCard(
                                        onClick = {
                                            aoSelecionarCliente(cliente)
                                            aoFechar()
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.outlinedCardColors(
                                            containerColor = if (selecionado) {
                                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                            } else {
                                                MaterialTheme.colorScheme.surfaceContainerLowest
                                            }
                                        ),
                                        border = BorderStroke(
                                            width = if (selecionado) 1.5.dp else 1.dp,
                                            color = if (selecionado) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.outlineVariant
                                            }
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            val avatarAmeixa = cliente.id % 2L == 1L
                                            Surface(
                                                shape = CircleShape,
                                                color = if (avatarAmeixa) {
                                                    MaterialTheme.colorScheme.primaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.secondaryContainer
                                                },
                                                modifier = Modifier.size(40.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = extrairIniciais(cliente.nome),
                                                        style = MaterialTheme.typography.labelLarge,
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
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = formatarTelefone(cliente.telefone),
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        fontFeatureSettings = "tnum"
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }

                                            if (selecionado) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = "Selecionado",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SeletorProdutosDialog(
    produtos: List<Produto>,
    categoriasDisponiveis: List<String>,
    itensSelecionados: List<ItemPedidoRascunho>,
    aoAdicionarProduto: (Produto) -> Unit,
    aoDecrementarOuRemover: (Long) -> Unit,
    aoFechar: () -> Unit
) {
    var termoBusca by remember { mutableStateOf("") }
    var categoriaSelecionada by remember { mutableStateOf<String?>(null) }

    val quantidadesPorId = remember(itensSelecionados) {
        itensSelecionados.associate { it.produto.id to it.quantidade }
    }
    val totalPecas = remember(itensSelecionados) {
        itensSelecionados.sumOf { it.quantidade }
    }
    val valorTotal = remember(itensSelecionados) {
        itensSelecionados.sumOf { it.subtotal }
    }

    val produtosFiltrados = remember(produtos, termoBusca, categoriaSelecionada) {
        val busca = termoBusca.trim()
        produtos.filter { produto ->
            val correspondeCategoria = categoriaSelecionada == null ||
                extrairCategorias(produto.categoria).any {
                    it.equals(categoriaSelecionada, ignoreCase = true)
                }
            val correspondeBusca = busca.isEmpty() ||
                produto.nome.contains(busca, ignoreCase = true) ||
                produto.categoria.contains(busca, ignoreCase = true) ||
                produto.descricao.contains(busca, ignoreCase = true)
            correspondeCategoria && correspondeBusca
        }
    }

    Dialog(
        onDismissRequest = aoFechar,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.86f)
                .imePadding()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, top = 12.dp, end = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Selecionar Produtos",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = aoFechar) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fechar"
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CampoBusca(
                        valor = termoBusca,
                        aoAlterarValor = { termoBusca = it },
                        placeholder = "Buscar produto...",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    if (categoriasDisponiveis.isNotEmpty()) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                FilterChip(
                                    selected = categoriaSelecionada == null,
                                    onClick = { categoriaSelecionada = null },
                                    label = { Text("Todas") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                )
                            }
                            items(categoriasDisponiveis) { categoria ->
                                FilterChip(
                                    selected = categoriaSelecionada.equals(categoria, ignoreCase = true),
                                    onClick = { categoriaSelecionada = categoria },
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

                Spacer(modifier = Modifier.height(6.dp))

                if (produtosFiltrados.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Nenhum produto encontrado.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 4.dp,
                            bottom = 12.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = produtosFiltrados,
                            key = { it.id }
                        ) { produto ->
                            val quantidade = quantidadesPorId[produto.id] ?: 0
                            val selecionado = quantidade > 0
                            val categorias = remember(produto.categoria) {
                                extrairCategorias(produto.categoria)
                            }

                            OutlinedCard(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.outlinedCardColors(
                                    containerColor = if (selecionado) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLowest
                                    }
                                ),
                                border = BorderStroke(
                                    width = if (selecionado) 1.5.dp else 1.dp,
                                    color = if (selecionado) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    }
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = produto.nome,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (categorias.isNotEmpty()) {
                                            Text(
                                                text = categorias.joinToString(" • "),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = formatarMoeda(produto.precoUnitario),
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFeatureSettings = "tnum"
                                            ),
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (quantidade > 0) {
                                            StepperBotaoLeve(
                                                icone = Icons.Default.Remove,
                                                contentDescription = "Diminuir quantidade",
                                                onClick = { aoDecrementarOuRemover(produto.id) },
                                                corFundoAtivo = MaterialTheme.colorScheme.surfaceContainerHighest,
                                                corIconeAtivo = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = quantidade.toString(),
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFeatureSettings = "tnum"
                                                ),
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 4.dp)
                                            )
                                        }
                                        StepperBotaoLeve(
                                            icone = Icons.Default.Add,
                                            contentDescription = "Adicionar produto",
                                            onClick = { aoAdicionarProduto(produto) },
                                            corFundoAtivo = MaterialTheme.colorScheme.tertiaryContainer,
                                            corIconeAtivo = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Rodapé fixo do seletor
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = formatarQuantidade(totalPecas, "peça selecionada", "peças selecionadas"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = formatarMoeda(valorTotal),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Button(onClick = aoFechar) {
                        Text("Concluir")
                    }
                }
            }
        }
    }
}

@Composable
fun DialogoEditarPrecoItem(
    item: ItemPedidoRascunho,
    aoConfirmar: (Double) -> Unit,
    aoCancelar: () -> Unit
) {
    var precoTexto by remember(item.produto.id, item.precoUnitarioEditado) {
        mutableStateOf(formatarPrecoParaInput(item.precoUnitarioEditado))
    }
    var erroPreco by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = aoCancelar,
        title = {
            Text(
                text = "Personalizar preço",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = item.produto.nome,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Preço padrão no catálogo: ${formatarMoeda(item.produto.precoUnitario)}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = precoTexto,
                    onValueChange = { novoValor ->
                        precoTexto = novoValor.replace("R$", "").trimStart()
                        erroPreco = null
                    },
                    label = { Text("Preço unitário neste pedido") },
                    placeholder = { Text("0,00") },
                    prefix = {
                        Text(
                            text = "R$ ",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    },
                    isError = erroPreco != null,
                    supportingText = {
                        Text(
                            text = erroPreco ?: "Altera o preço apenas neste pedido (o catálogo não muda)."
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (item.precoPersonalizado) {
                    TextButton(
                        onClick = {
                            aoConfirmar(item.produto.precoUnitario)
                        },
                        contentPadding = PaddingValues(horizontal = 4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Restaurar preço padrão (${formatarMoeda(item.produto.precoUnitario)})",
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val convertido = parsePreco(precoTexto)
                    if (convertido == null) {
                        erroPreco = "Informe um preço válido (ex.: 45,00)"
                    } else {
                        aoConfirmar(convertido)
                    }
                }
            ) {
                Text("Aplicar")
            }
        },
        dismissButton = {
            TextButton(onClick = aoCancelar) {
                Text("Cancelar")
            }
        }
    )
}
