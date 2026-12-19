package com.artesao.app.ui.produtos

import com.artesao.app.domain.model.Produto
import com.artesao.app.ui.components.extrairCategorias

data class ProdutoFormState(
    val id: Long = 0L,
    val nome: String = "",
    val categoria: String = "",
    val precoTexto: String = "",
    val descricao: String = "",
    val erroNome: String? = null,
    val erroPreco: String? = null
) {
    val emEdicao: Boolean get() = id != 0L
}

data class ProdutosUiState(
    val produtos: List<Produto> = emptyList(),
    val termoBusca: String = "",
    val categoriaSelecionada: String? = null,
    val exibirFormulario: Boolean = false,
    val formulario: ProdutoFormState = ProdutoFormState(),
    val produtoParaExcluir: Produto? = null
) {
    val categoriasDisponiveis: List<String>
        get() = produtos
            .flatMap { extrairCategorias(it.categoria) }
            .distinctBy { it.lowercase() }
            .sortedBy { it.lowercase() }

    val produtosFiltrados: List<Produto>
        get() {
            val busca = termoBusca.trim()
            return produtos.filter { produto ->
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
}
