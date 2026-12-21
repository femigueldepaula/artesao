package com.artesao.app.ui

import com.artesao.app.domain.model.Cliente
import com.artesao.app.domain.model.Produto
import com.artesao.app.domain.model.StatusPedido
import com.artesao.app.testing.FakeClienteRepository
import com.artesao.app.testing.FakePedidoRepository
import com.artesao.app.testing.FakeProdutoRepository
import com.artesao.app.testing.MainDispatcherRule
import com.artesao.app.ui.pedidos.PedidosViewModel
import java.time.LocalDate
import java.time.ZoneOffset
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
class PedidosViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `cria e edita pedido com multiplos produtos, status e data prevista de entrega`() = runTest {
        val clienteRepo = FakeClienteRepository()
        val produtoRepo = FakeProdutoRepository()
        val pedidoRepo = FakePedidoRepository(clienteRepo, produtoRepo)

        val cliente1Id = clienteRepo.salvar(
            Cliente(nome = "Carla Mendes", telefone = "(21) 97777-1234")
        )
        val cliente2Id = clienteRepo.salvar(
            Cliente(nome = "Juliana Costa", telefone = "(21) 96666-4321")
        )
        val pingenteId = produtoRepo.salvar(
            Produto(nome = "Pingente de Natal", categoria = "Natal", precoUnitario = 25.0)
        )
        val toalhaId = produtoRepo.salvar(
            Produto(nome = "Toalha Bordada", categoria = "Toalhas", precoUnitario = 60.0)
        )

        val cliente1 = requireNotNull(clienteRepo.buscarPorId(cliente1Id))
        val cliente2 = requireNotNull(clienteRepo.buscarPorId(cliente2Id))
        val pingente = requireNotNull(produtoRepo.buscarPorId(pingenteId))
        val toalha = requireNotNull(produtoRepo.buscarPorId(toalhaId))

        val dataEntregaInicial = LocalDate.of(2026, 12, 22)
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
        val dataEntregaAtualizada = LocalDate.of(2026, 12, 24)
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()

        val viewModel = PedidosViewModel(pedidoRepo, clienteRepo, produtoRepo)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        // 1. Criar pedido
        viewModel.abrirNovoPedido()
        viewModel.aoSelecionarCliente(cliente1)
        viewModel.adicionarProduto(pingente)
        viewModel.adicionarProduto(pingente)
        viewModel.incrementarQuantidadeItem(pingente.id) // 3 pingentes
        viewModel.adicionarProduto(toalha) // 1 toalha
        viewModel.aoAlterarDataEntrega(dataEntregaInicial)
        viewModel.aoAlterarObservacoes("Com laço dourado")
        viewModel.salvarPedido()

        val pedidoCriado = viewModel.uiState.value.pedidos.first()
        assertFalse(viewModel.uiState.value.exibirFormulario)
        assertEquals("Carla Mendes", pedidoCriado.cliente.nome)
        assertEquals(4, pedidoCriado.totalPecas)
        assertEquals(135.0, pedidoCriado.valorTotal, 0.001)
        assertEquals(dataEntregaInicial, pedidoCriado.dataEntregaPrevistaMillis)
        assertEquals(StatusPedido.PENDENTE, pedidoCriado.status)

        // 2. Editar pedido (troca cliente, remove pingente, muda status e data)
        viewModel.abrirEdicaoPedido(pedidoCriado)
        assertTrue(viewModel.uiState.value.formulario.emEdicao)
        viewModel.aoSelecionarCliente(cliente2)
        viewModel.removerItem(pingente.id)
        viewModel.incrementarQuantidadeItem(toalha.id) // 2 toalhas
        viewModel.aoAlterarStatusFormulario(StatusPedido.EM_PREPARACAO)
        viewModel.aoAlterarDataEntrega(dataEntregaAtualizada)
        viewModel.aoAlterarObservacoes("Bordar iniciais JC")
        viewModel.salvarPedido()

        val pedidoEditado = viewModel.uiState.value.pedidos.first()
        assertEquals(1, viewModel.uiState.value.pedidos.size)
        assertEquals(pedidoCriado.id, pedidoEditado.id)
        assertEquals("Juliana Costa", pedidoEditado.cliente.nome)
        assertEquals(1, pedidoEditado.itens.size)
        assertEquals(2, pedidoEditado.totalPecas)
        assertEquals(120.0, pedidoEditado.valorTotal, 0.001)
        assertEquals(StatusPedido.EM_PREPARACAO, pedidoEditado.status)
        assertEquals(dataEntregaAtualizada, pedidoEditado.dataEntregaPrevistaMillis)
        assertEquals("Bordar iniciais JC", pedidoEditado.observacoes)
    }

    @Test
    fun `pedidos cancelados nao entram no total em aberto nem no faturamento ativo`() = runTest {
        val clienteRepo = FakeClienteRepository()
        val produtoRepo = FakeProdutoRepository()
        val pedidoRepo = FakePedidoRepository(clienteRepo, produtoRepo)

        val clienteId = clienteRepo.salvar(Cliente(nome = "Ana", telefone = "11999999999"))
        val produtoId = produtoRepo.salvar(Produto(nome = "Guirlanda", precoUnitario = 100.0))
        val cliente = requireNotNull(clienteRepo.buscarPorId(clienteId))
        val produto = requireNotNull(produtoRepo.buscarPorId(produtoId))

        val viewModel = PedidosViewModel(pedidoRepo, clienteRepo, produtoRepo)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        viewModel.abrirNovoPedido()
        viewModel.aoSelecionarCliente(cliente)
        viewModel.adicionarProduto(produto)
        viewModel.salvarPedido()

        val pedidoId = viewModel.uiState.value.pedidos.first().id
        assertEquals(1, viewModel.uiState.value.totalEmAberto)
        assertEquals(100.0, viewModel.uiState.value.valorTotalPedidos, 0.001)

        viewModel.atualizarStatus(pedidoId, StatusPedido.CANCELADO)
        assertEquals(0, viewModel.uiState.value.totalEmAberto)
        assertEquals(0.0, viewModel.uiState.value.valorTotalPedidos, 0.001)

        viewModel.aoSelecionarFiltro(StatusPedido.CANCELADO)
        assertEquals(100.0, viewModel.uiState.value.valorTotalPedidos, 0.001)
    }

    @Test
    fun `exibe erro de validacao quando cliente ou itens nao forem informados`() = runTest {
        val clienteRepo = FakeClienteRepository()
        val produtoRepo = FakeProdutoRepository()
        val pedidoRepo = FakePedidoRepository(clienteRepo, produtoRepo)

        val viewModel = PedidosViewModel(pedidoRepo, clienteRepo, produtoRepo)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        viewModel.abrirNovoPedido()
        viewModel.salvarPedido()

        val form = viewModel.uiState.value.formulario
        assertNotNull(form.erroCliente)
        assertNotNull(form.erroItens)
    }

    @Test
    fun `ordena por entrega mais proxima e por maior valor alem de filtrar por busca`() = runTest {
        val clienteRepo = FakeClienteRepository()
        val produtoRepo = FakeProdutoRepository()
        val pedidoRepo = FakePedidoRepository(clienteRepo, produtoRepo)

        val c1 = requireNotNull(clienteRepo.buscarPorId(clienteRepo.salvar(Cliente(nome = "Felipe", telefone = "11999990001"))))
        val c2 = requireNotNull(clienteRepo.buscarPorId(clienteRepo.salvar(Cliente(nome = "Maria", telefone = "11999990002"))))
        val pCaro = requireNotNull(produtoRepo.buscarPorId(produtoRepo.salvar(Produto(nome = "Guirlanda", precoUnitario = 250.0))))
        val pBarato = requireNotNull(produtoRepo.buscarPorId(produtoRepo.salvar(Produto(nome = "Toalha", precoUnitario = 80.0))))

        val dataMaisProxima = LocalDate.of(2026, 12, 20).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val dataMaisDistante = LocalDate.of(2026, 12, 30).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

        val viewModel = PedidosViewModel(pedidoRepo, clienteRepo, produtoRepo)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        // Pedido 1: Maria, R$ 250, entrega 30/12
        viewModel.abrirNovoPedido()
        viewModel.aoSelecionarCliente(c2)
        viewModel.adicionarProduto(pCaro)
        viewModel.aoAlterarDataEntrega(dataMaisDistante)
        viewModel.salvarPedido()

        // Pedido 2: Felipe, R$ 80, entrega 20/12 (mais próxima)
        viewModel.abrirNovoPedido()
        viewModel.aoSelecionarCliente(c1)
        viewModel.adicionarProduto(pBarato)
        viewModel.aoAlterarDataEntrega(dataMaisProxima)
        viewModel.salvarPedido()

        // Padrão: entrega mais próxima -> Felipe primeiro
        assertEquals("Felipe", viewModel.uiState.value.pedidosFiltrados.first().cliente.nome)

        // Ordenar por maior valor -> Maria primeiro
        viewModel.aoSelecionarOrdenacao(com.artesao.app.ui.pedidos.OrdenacaoPedido.MAIOR_VALOR)
        assertEquals("Maria", viewModel.uiState.value.pedidosFiltrados.first().cliente.nome)

        // Busca por produto
        viewModel.aoAlterarBusca("Toalha")
        assertEquals(1, viewModel.uiState.value.pedidosFiltrados.size)
        assertEquals("Felipe", viewModel.uiState.value.pedidosFiltrados.first().cliente.nome)
    }

    @Test
    fun `cria cliente inline sem perder rascunho e personaliza preco unitario sem alterar catalogo`() = runTest {
        val clienteRepo = FakeClienteRepository()
        val produtoRepo = FakeProdutoRepository()
        val pedidoRepo = FakePedidoRepository(clienteRepo, produtoRepo)

        val toalhaId = produtoRepo.salvar(Produto(nome = "Toalha Bordada", precoUnitario = 80.0))
        val toalha = requireNotNull(produtoRepo.buscarPorId(toalhaId))

        val viewModel = PedidosViewModel(pedidoRepo, clienteRepo, produtoRepo)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        // Começa rascunho com produto e observação antes de cadastrar cliente
        viewModel.abrirNovoPedido()
        viewModel.adicionarProduto(toalha)
        viewModel.adicionarProduto(toalha) // 2 unidades
        viewModel.aoAlterarObservacoes("Bordado especial dourado")

        // Personaliza preço unitário apenas neste pedido (80 -> 95)
        viewModel.aoAlterarPrecoUnitarioItem(toalha.id, 95.0)
        assertEquals(190.0, viewModel.uiState.value.formulario.valorTotalEstimado, 0.001)
        assertTrue(viewModel.uiState.value.formulario.itens.first().precoPersonalizado)

        // Cadastra cliente inline sem perder itens/observações
        viewModel.criarESelecionarCliente("Beatriz Lima", "(11) 98888-5555", "")
        assertEquals("Beatriz Lima", viewModel.uiState.value.formulario.clienteSelecionado?.nome)
        assertEquals(1, viewModel.uiState.value.formulario.itens.size)
        assertEquals("Bordado especial dourado", viewModel.uiState.value.formulario.observacoes)

        // Salva pedido e verifica que catálogo continua com preço base 80.0
        viewModel.salvarPedido()
        val pedidoSalvo = viewModel.uiState.value.pedidos.first()
        assertEquals("Beatriz Lima", pedidoSalvo.cliente.nome)
        assertEquals(95.0, pedidoSalvo.itens.first().precoUnitarioRegistrado, 0.001)
        assertEquals(190.0, pedidoSalvo.valorTotal, 0.001)
        assertEquals(80.0, requireNotNull(produtoRepo.buscarPorId(toalhaId)).precoUnitario, 0.001)

        // Testa decrementarOuRemoverProduto no seletor
        viewModel.abrirNovoPedido()
        viewModel.adicionarProduto(toalha)
        viewModel.adicionarProduto(toalha)
        assertEquals(2, viewModel.uiState.value.formulario.itens.first().quantidade)
        viewModel.decrementarOuRemoverProduto(toalha.id)
        assertEquals(1, viewModel.uiState.value.formulario.itens.first().quantidade)
        viewModel.decrementarOuRemoverProduto(toalha.id)
        assertTrue(viewModel.uiState.value.formulario.itens.isEmpty())
    }

    @Test
    fun `resumo acompanha filtro de status e busca selecionados`() = runTest {
        val clienteRepo = FakeClienteRepository()
        val produtoRepo = FakeProdutoRepository()
        val pedidoRepo = FakePedidoRepository(clienteRepo, produtoRepo)

        val c1 = requireNotNull(clienteRepo.buscarPorId(clienteRepo.salvar(Cliente(nome = "Ana", telefone = "11999990001"))))
        val c2 = requireNotNull(clienteRepo.buscarPorId(clienteRepo.salvar(Cliente(nome = "Bruno", telefone = "11999990002"))))
        val p1 = requireNotNull(produtoRepo.buscarPorId(produtoRepo.salvar(Produto(nome = "Guirlanda", precoUnitario = 100.0))))
        val p2 = requireNotNull(produtoRepo.buscarPorId(produtoRepo.salvar(Produto(nome = "Toalha", precoUnitario = 60.0))))

        val viewModel = PedidosViewModel(pedidoRepo, clienteRepo, produtoRepo)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        // 2 Pendente (R$ 100 e R$ 60), 1 Em preparação (R$ 100), 1 Entregue (R$ 60), 1 Cancelado (R$ 100)
        fun criarPedido(cliente: Cliente, produto: Produto, status: StatusPedido) {
            viewModel.abrirNovoPedido()
            viewModel.aoSelecionarCliente(cliente)
            viewModel.adicionarProduto(produto)
            viewModel.salvarPedido()
            val id = viewModel.uiState.value.pedidos.maxBy { it.id }.id
            if (status != StatusPedido.PENDENTE) {
                viewModel.atualizarStatus(id, status)
            }
        }

        criarPedido(c1, p1, StatusPedido.PENDENTE)
        criarPedido(c2, p2, StatusPedido.PENDENTE)
        criarPedido(c1, p1, StatusPedido.EM_PREPARACAO)
        criarPedido(c2, p2, StatusPedido.ENTREGUE)
        criarPedido(c1, p1, StatusPedido.CANCELADO)

        // Todos (sem busca): 3 em aberto, total ativo R$ 320,00 (exclui cancelado)
        assertEquals(3, viewModel.uiState.value.quantidadePedidosResumo)
        assertEquals(320.0, viewModel.uiState.value.valorTotalPedidos, 0.001)

        // Pendente: 2 pedidos, R$ 160,00
        viewModel.aoSelecionarFiltro(StatusPedido.PENDENTE)
        assertEquals(2, viewModel.uiState.value.quantidadePedidosResumo)
        assertEquals(160.0, viewModel.uiState.value.valorTotalPedidos, 0.001)

        // Em preparação: 1 pedido, R$ 100,00
        viewModel.aoSelecionarFiltro(StatusPedido.EM_PREPARACAO)
        assertEquals(1, viewModel.uiState.value.quantidadePedidosResumo)
        assertEquals(100.0, viewModel.uiState.value.valorTotalPedidos, 0.001)

        // Pronto: 0 pedidos, R$ 0,00
        viewModel.aoSelecionarFiltro(StatusPedido.PRONTO)
        assertEquals(0, viewModel.uiState.value.quantidadePedidosResumo)
        assertEquals(0.0, viewModel.uiState.value.valorTotalPedidos, 0.001)

        // Entregue: 1 pedido, R$ 60,00
        viewModel.aoSelecionarFiltro(StatusPedido.ENTREGUE)
        assertEquals(1, viewModel.uiState.value.quantidadePedidosResumo)
        assertEquals(60.0, viewModel.uiState.value.valorTotalPedidos, 0.001)

        // Cancelado: 1 pedido, R$ 100,00
        viewModel.aoSelecionarFiltro(StatusPedido.CANCELADO)
        assertEquals(1, viewModel.uiState.value.quantidadePedidosResumo)
        assertEquals(100.0, viewModel.uiState.value.valorTotalPedidos, 0.001)

        // Todos + busca por "Bruno": 2 pedidos (1 Pendente + 1 Entregue), R$ 120,00
        viewModel.aoSelecionarFiltro(null)
        viewModel.aoAlterarBusca("Bruno")
        assertEquals(2, viewModel.uiState.value.quantidadePedidosResumo)
        assertEquals(120.0, viewModel.uiState.value.valorTotalPedidos, 0.001)
    }
}
