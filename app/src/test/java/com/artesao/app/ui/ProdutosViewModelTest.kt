package com.artesao.app.ui

import com.artesao.app.testing.FakeProdutoRepository
import com.artesao.app.testing.MainDispatcherRule
import com.artesao.app.ui.produtos.ProdutosViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProdutosViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `valida nome obrigatorio e preco invalido ao salvar produto`() = runTest {
        val repository = FakeProdutoRepository()
        val viewModel = ProdutosViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        viewModel.abrirNovoProduto()
        viewModel.aoAlterarPreco("valor_invalido")
        viewModel.salvarProduto()

        val form = viewModel.uiState.value.formulario
        assertNotNull(form.erroNome)
        assertNotNull(form.erroPreco)
    }

    @Test
    fun `salva produto com preco em formato brasileiro`() = runTest {
        val repository = FakeProdutoRepository()
        val viewModel = ProdutosViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        viewModel.abrirNovoProduto()
        viewModel.aoAlterarNome("Toalha de Lavabo Bordada")
        viewModel.aoAlterarCategoria("Toalhas")
        viewModel.aoAlterarPreco("59,90")
        viewModel.aoAlterarDescricao("Algodão egípcio com ponto cruz")
        viewModel.salvarProduto()

        assertFalse(viewModel.uiState.value.exibirFormulario)
        assertEquals(1, viewModel.uiState.value.produtos.size)
        val produto = viewModel.uiState.value.produtos.first()
        assertEquals("Toalha de Lavabo Bordada", produto.nome)
        assertEquals(59.90, produto.precoUnitario, 0.001)
    }

    @Test
    fun `filtra produtos por categoria individual separada por virgula`() = runTest {
        val repository = FakeProdutoRepository()
        val viewModel = ProdutosViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        viewModel.abrirNovoProduto()
        viewModel.aoAlterarNome("Guirlanda Papai Noel")
        viewModel.aoAlterarCategoria("Natal, Feltro")
        viewModel.aoAlterarPreco("250,00")
        viewModel.salvarProduto()

        viewModel.abrirNovoProduto()
        viewModel.aoAlterarNome("Toalha de Banho")
        viewModel.aoAlterarCategoria("Toalhas")
        viewModel.aoAlterarPreco("80,00")
        viewModel.salvarProduto()

        assertEquals(listOf("Feltro", "Natal", "Toalhas"), viewModel.uiState.value.categoriasDisponiveis)

        viewModel.aoSelecionarCategoria("Feltro")
        assertEquals(1, viewModel.uiState.value.produtosFiltrados.size)
        assertEquals("Guirlanda Papai Noel", viewModel.uiState.value.produtosFiltrados.first().nome)
    }
}
