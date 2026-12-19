package com.artesao.app.ui.pedidos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.artesao.app.domain.model.Cliente
import com.artesao.app.domain.model.NovoItemPedido
import com.artesao.app.domain.model.Pedido
import com.artesao.app.domain.model.Produto
import com.artesao.app.domain.model.StatusPedido
import com.artesao.app.domain.repository.ClienteRepository
import com.artesao.app.domain.repository.PedidoRepository
import com.artesao.app.domain.repository.ProdutoRepository
import com.artesao.app.ui.components.extrairDigitosTelefone
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PedidosViewModel(
    private val pedidoRepository: PedidoRepository,
    private val clienteRepository: ClienteRepository,
    produtoRepository: ProdutoRepository
) : ViewModel() {

    private data class FiltroOrdenacaoState(
        val filtroStatus: StatusPedido? = null,
        val termoBusca: String = "",
        val buscaAberta: Boolean = false,
        val ordenacao: OrdenacaoPedido = OrdenacaoPedido.ENTREGA_PROXIMA
    )

    private data class InteracaoState(
        val exibirFormulario: Boolean = false,
        val formulario: PedidoFormState = PedidoFormState(),
        val pedidoParaExcluir: Pedido? = null
    )

    private val _filtroOrdenacao = MutableStateFlow(FiltroOrdenacaoState())
    private val _interacao = MutableStateFlow(InteracaoState())

    val uiState: StateFlow<PedidosUiState> = combine(
        pedidoRepository.observarTodos(),
        clienteRepository.observarTodos(),
        produtoRepository.observarTodos(),
        _filtroOrdenacao,
        _interacao
    ) { pedidos, clientes, produtos, filtroOrdenacao, interacao ->
        PedidosUiState(
            pedidos = pedidos,
            clientesDisponiveis = clientes,
            produtosDisponiveis = produtos,
            filtroStatus = filtroOrdenacao.filtroStatus,
            termoBusca = filtroOrdenacao.termoBusca,
            buscaAberta = filtroOrdenacao.buscaAberta,
            ordenacao = filtroOrdenacao.ordenacao,
            exibirFormulario = interacao.exibirFormulario,
            formulario = interacao.formulario,
            pedidoParaExcluir = interacao.pedidoParaExcluir
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = PedidosUiState()
    )

    fun aoSelecionarFiltro(status: StatusPedido?) {
        _filtroOrdenacao.update { it.copy(filtroStatus = status) }
    }

    fun aoAlternarBusca(aberta: Boolean) {
        _filtroOrdenacao.update {
            it.copy(
                buscaAberta = aberta,
                termoBusca = if (aberta) it.termoBusca else ""
            )
        }
    }

    fun aoAlterarBusca(termo: String) {
        _filtroOrdenacao.update { it.copy(termoBusca = termo) }
    }

    fun aoSelecionarOrdenacao(ordenacao: OrdenacaoPedido) {
        _filtroOrdenacao.update { it.copy(ordenacao = ordenacao) }
    }

    fun abrirNovoPedido() {
        _interacao.update {
            it.copy(
                exibirFormulario = true,
                formulario = PedidoFormState()
            )
        }
    }

    fun abrirEdicaoPedido(pedido: Pedido) {
        val itensRascunho = pedido.itens.map { item ->
            ItemPedidoRascunho(
                produto = item.produto,
                quantidade = item.quantidade,
                precoUnitarioEditado = item.precoUnitarioRegistrado
            )
        }
        _interacao.update {
            it.copy(
                exibirFormulario = true,
                formulario = PedidoFormState(
                    pedidoId = pedido.id,
                    clienteSelecionado = pedido.cliente,
                    itens = itensRascunho,
                    status = pedido.status,
                    dataEntregaPrevistaMillis = pedido.dataEntregaPrevistaMillis,
                    observacoes = pedido.observacoes
                )
            )
        }
    }

    fun fecharFormulario() {
        _interacao.update { it.copy(exibirFormulario = false) }
    }

    fun aoSelecionarCliente(cliente: Cliente) {
        _interacao.update { estado ->
            estado.copy(
                formulario = estado.formulario.copy(
                    clienteSelecionado = cliente,
                    erroCliente = null
                )
            )
        }
    }

    fun criarESelecionarCliente(
        nome: String,
        telefone: String,
        endereco: String,
        aoConcluir: () -> Unit = {}
    ) {
        val nomeLimpo = nome.trim()
        val telefoneLimpo = extrairDigitosTelefone(telefone)
        if (nomeLimpo.isBlank() || telefoneLimpo.isBlank()) return

        viewModelScope.launch {
            val novoCliente = Cliente(
                nome = nomeLimpo,
                telefone = telefoneLimpo,
                endereco = endereco.trim()
            )
            val novoId = clienteRepository.salvar(novoCliente)
            val clienteSalvo = novoCliente.copy(id = novoId)
            _interacao.update { estado ->
                estado.copy(
                    formulario = estado.formulario.copy(
                        clienteSelecionado = clienteSalvo,
                        erroCliente = null
                    )
                )
            }
            aoConcluir()
        }
    }

    fun adicionarProduto(produto: Produto) {
        _interacao.update { estado ->
            val itensAtuais = estado.formulario.itens
            val existente = itensAtuais.firstOrNull { it.produto.id == produto.id }
            val novosItens = if (existente != null) {
                itensAtuais.map { item ->
                    if (item.produto.id == produto.id) {
                        item.copy(quantidade = (item.quantidade + 1).coerceAtMost(999))
                    } else {
                        item
                    }
                }
            } else {
                itensAtuais + ItemPedidoRascunho(
                    produto = produto,
                    quantidade = 1,
                    precoUnitarioEditado = produto.precoUnitario
                )
            }
            estado.copy(
                formulario = estado.formulario.copy(
                    itens = novosItens,
                    erroItens = null
                )
            )
        }
    }

    fun incrementarQuantidadeItem(produtoId: Long) {
        _interacao.update { estado ->
            estado.copy(
                formulario = estado.formulario.copy(
                    itens = estado.formulario.itens.map { item ->
                        if (item.produto.id == produtoId) {
                            item.copy(quantidade = (item.quantidade + 1).coerceAtMost(999))
                        } else {
                            item
                        }
                    }
                )
            )
        }
    }

    fun decrementarQuantidadeItem(produtoId: Long) {
        _interacao.update { estado ->
            estado.copy(
                formulario = estado.formulario.copy(
                    itens = estado.formulario.itens.map { item ->
                        if (item.produto.id == produtoId) {
                            item.copy(quantidade = (item.quantidade - 1).coerceAtLeast(1))
                        } else {
                            item
                        }
                    }
                )
            )
        }
    }

    fun decrementarOuRemoverProduto(produtoId: Long) {
        _interacao.update { estado ->
            val novosItens = estado.formulario.itens.mapNotNull { item ->
                if (item.produto.id != produtoId) {
                    item
                } else if (item.quantidade > 1) {
                    item.copy(quantidade = item.quantidade - 1)
                } else {
                    null
                }
            }
            estado.copy(
                formulario = estado.formulario.copy(itens = novosItens)
            )
        }
    }

    fun removerItem(produtoId: Long) {
        _interacao.update { estado ->
            estado.copy(
                formulario = estado.formulario.copy(
                    itens = estado.formulario.itens.filterNot { it.produto.id == produtoId }
                )
            )
        }
    }

    fun aoAlterarPrecoUnitarioItem(produtoId: Long, novoPreco: Double) {
        val precoValido = novoPreco.coerceAtLeast(0.0)
        _interacao.update { estado ->
            estado.copy(
                formulario = estado.formulario.copy(
                    itens = estado.formulario.itens.map { item ->
                        if (item.produto.id == produtoId) {
                            item.copy(precoUnitarioEditado = precoValido)
                        } else {
                            item
                        }
                    }
                )
            )
        }
    }

    fun aoAlterarStatusFormulario(status: StatusPedido) {
        _interacao.update { estado ->
            estado.copy(
                formulario = estado.formulario.copy(status = status)
            )
        }
    }

    fun aoAlterarDataEntrega(dataMillis: Long?) {
        _interacao.update { estado ->
            estado.copy(
                formulario = estado.formulario.copy(dataEntregaPrevistaMillis = dataMillis)
            )
        }
    }

    fun aoAlterarObservacoes(observacoes: String) {
        _interacao.update { estado ->
            estado.copy(
                formulario = estado.formulario.copy(observacoes = observacoes)
            )
        }
    }

    fun salvarPedido(aoConcluir: (String) -> Unit = {}) {
        val form = _interacao.value.formulario
        val erroCliente = if (form.clienteSelecionado == null) "Selecione um cliente" else null
        val erroItens = if (form.itens.isEmpty()) "Adicione pelo menos um produto" else null

        if (erroCliente != null || erroItens != null) {
            _interacao.update { estado ->
                estado.copy(
                    formulario = estado.formulario.copy(
                        erroCliente = erroCliente,
                        erroItens = erroItens
                    )
                )
            }
            return
        }

        val cliente = form.clienteSelecionado ?: return
        val novosItens = form.itens.map { item ->
            NovoItemPedido(
                produtoId = item.produto.id,
                quantidade = item.quantidade,
                precoUnitario = item.precoUnitarioEditado
            )
        }

        val mensagem = if (form.emEdicao) "Pedido atualizado" else "Pedido criado"
        viewModelScope.launch {
            if (form.emEdicao) {
                pedidoRepository.atualizarPedido(
                    pedidoId = form.pedidoId,
                    clienteId = cliente.id,
                    itens = novosItens,
                    observacoes = form.observacoes,
                    status = form.status,
                    dataEntregaPrevistaMillis = form.dataEntregaPrevistaMillis
                )
            } else {
                pedidoRepository.criarPedido(
                    clienteId = cliente.id,
                    itens = novosItens,
                    observacoes = form.observacoes,
                    dataEntregaPrevistaMillis = form.dataEntregaPrevistaMillis
                )
            }
            _interacao.update {
                it.copy(
                    exibirFormulario = false,
                    formulario = PedidoFormState()
                )
            }
            aoConcluir(mensagem)
        }
    }

    fun atualizarStatus(
        pedidoId: Long,
        novoStatus: StatusPedido,
        aoConcluir: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            pedidoRepository.atualizarStatus(pedidoId, novoStatus)
            aoConcluir("Status atualizado para ${novoStatus.rotulo}")
        }
    }

    fun solicitarExclusao(pedido: Pedido) {
        _interacao.update { it.copy(pedidoParaExcluir = pedido) }
    }

    fun cancelarExclusao() {
        _interacao.update { it.copy(pedidoParaExcluir = null) }
    }

    fun confirmarExclusao(aoConcluir: (String) -> Unit = {}) {
        val pedido = _interacao.value.pedidoParaExcluir ?: return
        viewModelScope.launch {
            pedidoRepository.excluir(pedido.id)
            _interacao.update { it.copy(pedidoParaExcluir = null) }
            aoConcluir("Pedido excluído")
        }
    }
}
