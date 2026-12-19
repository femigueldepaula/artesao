package com.artesao.app.ui

import com.artesao.app.testing.FakeClienteRepository
import com.artesao.app.testing.MainDispatcherRule
import com.artesao.app.ui.clientes.ClientesViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ClientesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `nao salva cliente quando campos obrigatorios estao vazios`() = runTest {
        val repository = FakeClienteRepository()
        val viewModel = ClientesViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        viewModel.abrirNovoCliente()
        viewModel.salvarCliente()

        val form = viewModel.uiState.value.formulario
        assertNotNull(form.erroNome)
        assertNotNull(form.erroTelefone)
        assertTrue(viewModel.uiState.value.exibirFormulario)
        assertTrue(viewModel.uiState.value.clientes.isEmpty())
    }

    @Test
    fun `permite salvar cliente sem endereco`() = runTest {
        val repository = FakeClienteRepository()
        val viewModel = ClientesViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        viewModel.abrirNovoCliente()
        viewModel.aoAlterarNome("Joana Souza")
        viewModel.aoAlterarTelefone("(11) 97777-6666")
        viewModel.salvarCliente()

        assertFalse(viewModel.uiState.value.exibirFormulario)
        assertEquals(1, viewModel.uiState.value.clientes.size)
        assertEquals("", viewModel.uiState.value.clientes.first().endereco)
    }

    @Test
    fun `salva e filtra cliente corretamente`() = runTest {
        val repository = FakeClienteRepository()
        val viewModel = ClientesViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        viewModel.abrirNovoCliente()
        viewModel.aoAlterarNome("Maria Oliveira")
        viewModel.aoAlterarTelefone("(11) 98888-7777")
        viewModel.aoAlterarEndereco("Rua das Flores, 123")
        viewModel.salvarCliente()

        assertFalse(viewModel.uiState.value.exibirFormulario)
        assertEquals(1, viewModel.uiState.value.clientes.size)
        assertEquals("Maria Oliveira", viewModel.uiState.value.clientes.first().nome)

        viewModel.aoAlterarBusca("Flores")
        assertEquals(1, viewModel.uiState.value.clientesFiltrados.size)

        viewModel.aoAlterarBusca("Inexistente")
        assertTrue(viewModel.uiState.value.clientesFiltrados.isEmpty())
    }
}
