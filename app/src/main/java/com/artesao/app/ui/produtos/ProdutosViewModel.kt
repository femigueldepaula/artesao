package com.artesao.app.ui.produtos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.artesao.app.domain.model.Produto
import com.artesao.app.domain.repository.ProdutoRepository
import com.artesao.app.ui.components.formatarPrecoParaInput
import com.artesao.app.ui.components.parsePreco
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProdutosViewModel(
    private val produtoRepository: ProdutoRepository
) : ViewModel() {

    private data class FiltroProdutosState(
        val termoBusca: String = "",
        val categoriaSelecionada: String? = null
    )

    private val _filtro = MutableStateFlow(FiltroProdutosState())
    private val _exibirFormulario = MutableStateFlow(false)
    private val _formulario = MutableStateFlow(ProdutoFormState())
    private val _produtoParaExcluir = MutableStateFlow<Produto?>(null)

    val uiState: StateFlow<ProdutosUiState> = combine(
        produtoRepository.observarTodos(),
        _filtro,
        _exibirFormulario,
        _formulario,
        _produtoParaExcluir
    ) { produtos, filtro, exibirFormulario, formulario, produtoParaExcluir ->
        ProdutosUiState(
            produtos = produtos,
            termoBusca = filtro.termoBusca,
            categoriaSelecionada = filtro.categoriaSelecionada,
            exibirFormulario = exibirFormulario,
            formulario = formulario,
            produtoParaExcluir = produtoParaExcluir
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = ProdutosUiState()
    )

    fun aoAlterarBusca(termo: String) {
        _filtro.update { it.copy(termoBusca = termo) }
    }

    fun aoSelecionarCategoria(categoria: String?) {
        _filtro.update { it.copy(categoriaSelecionada = categoria) }
    }

    fun abrirNovoProduto() {
        _formulario.value = ProdutoFormState()
        _exibirFormulario.value = true
    }

    fun abrirEdicaoProduto(produto: Produto) {
        _formulario.value = ProdutoFormState(
            id = produto.id,
            nome = produto.nome,
            categoria = produto.categoria,
            precoTexto = formatarPrecoParaInput(produto.precoUnitario),
            descricao = produto.descricao
        )
        _exibirFormulario.value = true
    }

    fun fecharFormulario() {
        _exibirFormulario.value = false
    }

    fun aoAlterarNome(nome: String) {
        _formulario.update { it.copy(nome = nome, erroNome = null) }
    }

    fun aoAlterarCategoria(categoria: String) {
        _formulario.update { it.copy(categoria = categoria) }
    }

    fun aoAlterarPreco(preco: String) {
        _formulario.update { it.copy(precoTexto = preco, erroPreco = null) }
    }

    fun aoAlterarDescricao(descricao: String) {
        _formulario.update { it.copy(descricao = descricao) }
    }

    fun salvarProduto(aoConcluir: (String) -> Unit = {}) {
        val form = _formulario.value
        val erroNome = if (form.nome.isBlank()) "Informe o nome do produto" else null
        val precoConvertido = parsePreco(form.precoTexto)
        val erroPreco = if (precoConvertido == null) "Informe um preço válido (ex.: 45,00)" else null

        if (erroNome != null || erroPreco != null) {
            _formulario.update {
                it.copy(
                    erroNome = erroNome,
                    erroPreco = erroPreco
                )
            }
            return
        }

        val mensagem = if (form.emEdicao) "Produto atualizado" else "Produto cadastrado"
        viewModelScope.launch {
            produtoRepository.salvar(
                Produto(
                    id = form.id,
                    nome = form.nome.trim(),
                    categoria = form.categoria.trim(),
                    precoUnitario = precoConvertido ?: 0.0,
                    descricao = form.descricao.trim()
                )
            )
            _exibirFormulario.value = false
            _formulario.value = ProdutoFormState()
            aoConcluir(mensagem)
        }
    }

    fun solicitarExclusao(produto: Produto) {
        _produtoParaExcluir.value = produto
    }

    fun cancelarExclusao() {
        _produtoParaExcluir.value = null
    }

    fun confirmarExclusao(aoConcluir: (String) -> Unit = {}) {
        val produto = _produtoParaExcluir.value ?: return
        viewModelScope.launch {
            produtoRepository.excluir(produto)
            _produtoParaExcluir.value = null
            aoConcluir("Produto excluído")
        }
    }
}
