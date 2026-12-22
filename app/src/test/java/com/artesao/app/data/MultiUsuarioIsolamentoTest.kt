package com.artesao.app.data

import com.artesao.app.data.local.dao.BackupDao
import com.artesao.app.data.local.dao.BancoCompletoSnapshot
import com.artesao.app.data.local.dao.ClienteDao
import com.artesao.app.data.local.dao.PedidoDao
import com.artesao.app.data.local.dao.ProdutoDao
import com.artesao.app.data.local.entity.ClienteEntity
import com.artesao.app.data.local.entity.ItemPedidoComProduto
import com.artesao.app.data.local.entity.ItemPedidoEntity
import com.artesao.app.data.local.entity.PedidoComDetalhes
import com.artesao.app.data.local.entity.PedidoEntity
import com.artesao.app.data.local.entity.ProdutoEntity
import com.artesao.app.data.repository.ClienteRepositoryImpl
import com.artesao.app.data.repository.PedidoRepositoryImpl
import com.artesao.app.data.repository.ProdutoRepositoryImpl
import com.artesao.app.domain.model.Cliente
import com.artesao.app.domain.model.NovoItemPedido
import com.artesao.app.domain.model.Produto
import com.artesao.app.domain.model.StatusPedido
import com.artesao.app.domain.model.Usuario
import com.artesao.app.domain.repository.AuthRepository
import com.artesao.app.domain.repository.AuthResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

private class InMemoryBancoMultiUsuario {
    private val clientes = MutableStateFlow<List<ClienteEntity>>(emptyList())
    private val produtos = MutableStateFlow<List<ProdutoEntity>>(emptyList())
    private val pedidos = MutableStateFlow<List<PedidoEntity>>(emptyList())
    private val itens = MutableStateFlow<List<ItemPedidoEntity>>(emptyList())

    private var nextClienteId = 1L
    private var nextProdutoId = 1L
    private var nextPedidoId = 1L
    private var nextItemId = 1L

    val clienteDao: ClienteDao = object : ClienteDao {
        override fun observarPorUsuario(usuarioId: Long): Flow<List<ClienteEntity>> =
            clientes.map { list -> list.filter { it.usuarioId == usuarioId }.sortedBy { it.nome.lowercase() } }

        override suspend fun buscarPorId(id: Long, usuarioId: Long): ClienteEntity? =
            clientes.value.firstOrNull { it.id == id && it.usuarioId == usuarioId }

        override suspend fun salvar(cliente: ClienteEntity): Long {
            val id = if (cliente.id == 0L) nextClienteId++ else cliente.id
            val salvo = cliente.copy(id = id)
            clientes.update { list -> list.filterNot { it.id == id } + salvo }
            return id
        }

        override suspend fun excluirPorId(id: Long, usuarioId: Long) {
            val removido = clientes.value.any { it.id == id && it.usuarioId == usuarioId }
            if (!removido) return
            clientes.update { list -> list.filterNot { it.id == id && it.usuarioId == usuarioId } }
            val pedidosDoCliente = pedidos.value.filter { it.clienteId == id }.map { it.id }.toSet()
            pedidos.update { list -> list.filterNot { it.clienteId == id } }
            itens.update { list -> list.filterNot { it.pedidoId in pedidosDoCliente } }
        }
    }

    val produtoDao: ProdutoDao = object : ProdutoDao {
        override fun observarPorUsuario(usuarioId: Long): Flow<List<ProdutoEntity>> =
            produtos.map { list -> list.filter { it.usuarioId == usuarioId }.sortedBy { it.nome.lowercase() } }

        override suspend fun buscarPorId(id: Long, usuarioId: Long): ProdutoEntity? =
            produtos.value.firstOrNull { it.id == id && it.usuarioId == usuarioId }

        override suspend fun salvar(produto: ProdutoEntity): Long {
            val id = if (produto.id == 0L) nextProdutoId++ else produto.id
            val salvo = produto.copy(id = id)
            produtos.update { list -> list.filterNot { it.id == id } + salvo }
            return id
        }

        override suspend fun excluirPorId(id: Long, usuarioId: Long) {
            val removido = produtos.value.any { it.id == id && it.usuarioId == usuarioId }
            if (!removido) return
            produtos.update { list -> list.filterNot { it.id == id && it.usuarioId == usuarioId } }
            itens.update { list -> list.filterNot { it.produtoId == id } }
        }
    }

    val pedidoDao: PedidoDao = object : PedidoDao {
        override fun observarTodosComDetalhesPorUsuario(usuarioId: Long): Flow<List<PedidoComDetalhes>> =
            combine(pedidos, clientes, produtos, itens) { peds, clis, prods, its ->
                peds.filter { it.usuarioId == usuarioId }
                    .sortedByDescending { it.dataCriacaoMillis }
                    .mapNotNull { ped ->
                        val cli = clis.firstOrNull { it.id == ped.clienteId } ?: return@mapNotNull null
                        val itensPed = its.filter { it.pedidoId == ped.id }.mapNotNull { item ->
                            val prod = prods.firstOrNull { it.id == item.produtoId } ?: return@mapNotNull null
                            ItemPedidoComProduto(item = item, produto = prod)
                        }
                        PedidoComDetalhes(pedido = ped, cliente = cli, itens = itensPed)
                    }
            }

        override suspend fun inserirPedido(pedido: PedidoEntity): Long {
            val id = if (pedido.id == 0L) nextPedidoId++ else pedido.id
            val salvo = pedido.copy(id = id)
            pedidos.update { list -> list.filterNot { it.id == id } + salvo }
            return id
        }

        override suspend fun inserirItens(itens: List<ItemPedidoEntity>) {
            val salvos = itens.map { item ->
                val id = if (item.id == 0L) nextItemId++ else item.id
                item.copy(id = id)
            }
            this@InMemoryBancoMultiUsuario.itens.update { list -> list + salvos }
        }

        override suspend fun atualizarDadosPedido(
            pedidoId: Long,
            usuarioId: Long,
            clienteId: Long,
            observacoes: String,
            status: StatusPedido,
            dataEntregaPrevistaMillis: Long?
        ): Int {
            var count = 0
            pedidos.update { list ->
                list.map { ped ->
                    if (ped.id == pedidoId && ped.usuarioId == usuarioId) {
                        count++
                        ped.copy(
                            clienteId = clienteId,
                            observacoes = observacoes,
                            status = status,
                            dataEntregaPrevistaMillis = dataEntregaPrevistaMillis
                        )
                    } else {
                        ped
                    }
                }
            }
            return count
        }

        override suspend fun excluirItensPorPedido(pedidoId: Long) {
            itens.update { list -> list.filterNot { it.pedidoId == pedidoId } }
        }

        override suspend fun atualizarStatus(pedidoId: Long, usuarioId: Long, novoStatus: StatusPedido) {
            pedidos.update { list ->
                list.map { ped ->
                    if (ped.id == pedidoId && ped.usuarioId == usuarioId) ped.copy(status = novoStatus) else ped
                }
            }
        }

        override suspend fun excluirPorId(pedidoId: Long, usuarioId: Long) {
            val removido = pedidos.value.any { it.id == pedidoId && it.usuarioId == usuarioId }
            if (!removido) return
            pedidos.update { list -> list.filterNot { it.id == pedidoId && it.usuarioId == usuarioId } }
            itens.update { list -> list.filterNot { it.pedidoId == pedidoId } }
        }
    }

    val backupDao: BackupDao = object : BackupDao {
        override suspend fun listarClientesPorUsuario(usuarioId: Long): List<ClienteEntity> =
            clientes.value.filter { it.usuarioId == usuarioId }.sortedBy { it.id }

        override suspend fun listarProdutosPorUsuario(usuarioId: Long): List<ProdutoEntity> =
            produtos.value.filter { it.usuarioId == usuarioId }.sortedBy { it.id }

        override suspend fun listarPedidosPorUsuario(usuarioId: Long): List<PedidoEntity> =
            pedidos.value.filter { it.usuarioId == usuarioId }.sortedBy { it.id }

        override suspend fun listarItensPedidoPorUsuario(usuarioId: Long): List<ItemPedidoEntity> {
            val pedidoIds = pedidos.value.filter { it.usuarioId == usuarioId }.map { it.id }.toSet()
            return itens.value.filter { it.pedidoId in pedidoIds }.sortedBy { it.id }
        }

        override suspend fun limparItensPedidoDoUsuario(usuarioId: Long) {
            val pedidoIds = pedidos.value.filter { it.usuarioId == usuarioId }.map { it.id }.toSet()
            itens.update { list -> list.filterNot { it.pedidoId in pedidoIds } }
        }

        override suspend fun limparPedidosDoUsuario(usuarioId: Long) {
            pedidos.update { list -> list.filterNot { it.usuarioId == usuarioId } }
        }

        override suspend fun limparProdutosDoUsuario(usuarioId: Long) {
            produtos.update { list -> list.filterNot { it.usuarioId == usuarioId } }
        }

        override suspend fun limparClientesDoUsuario(usuarioId: Long) {
            clientes.update { list -> list.filterNot { it.usuarioId == usuarioId } }
        }

        override suspend fun inserirCliente(cliente: ClienteEntity): Long = clienteDao.salvar(cliente)

        override suspend fun inserirProduto(produto: ProdutoEntity): Long = produtoDao.salvar(produto)

        override suspend fun inserirPedido(pedido: PedidoEntity): Long = pedidoDao.inserirPedido(pedido)

        override suspend fun inserirItensPedido(itens: List<ItemPedidoEntity>) = pedidoDao.inserirItens(itens)

        override suspend fun vincularClientesOrfaos(usuarioId: Long) {
            clientes.update { list -> list.map { if (it.usuarioId == null) it.copy(usuarioId = usuarioId) else it } }
        }

        override suspend fun vincularProdutosOrfaos(usuarioId: Long) {
            produtos.update { list -> list.map { if (it.usuarioId == null) it.copy(usuarioId = usuarioId) else it } }
        }

        override suspend fun vincularPedidosOrfaos(usuarioId: Long) {
            pedidos.update { list -> list.map { if (it.usuarioId == null) it.copy(usuarioId = usuarioId) else it } }
        }
    }
}

private class SessaoMultiUsuarioFake : AuthRepository {
    private val usuarioAtual = MutableStateFlow<Usuario?>(null)

    fun definirUsuario(usuario: Usuario?) {
        usuarioAtual.value = usuario
    }

    override fun observarUsuarioLogado(): Flow<Usuario?> = usuarioAtual
    override fun observarUsuarioLogadoId(): Flow<Long?> = usuarioAtual.map { it?.id }
    override fun obterUsuarioLogadoIdAtual(): Long? = usuarioAtual.value?.id
    override suspend fun temUsuarioCadastrado(): Boolean = true
    override suspend fun cadastrar(nome: String, email: String, senha: String): AuthResult =
        AuthResult.Erro("Não usado neste teste")
    override suspend fun entrar(email: String, senha: String): AuthResult =
        AuthResult.Erro("Não usado neste teste")
    override suspend fun redefinirSenha(email: String, novaSenha: String): AuthResult =
        AuthResult.Erro("Não usado neste teste")
    override suspend fun sair() {
        usuarioAtual.value = null
    }
}

class MultiUsuarioIsolamentoTest {

    private val usuarioA = Usuario(id = 1L, nome = "Ateliê A", email = "a@atelie.com")
    private val usuarioB = Usuario(id = 2L, nome = "Ateliê B", email = "b@atelie.com")

    @Test
    fun `clientes, produtos e pedidos ficam estritamente isolados entre usuarios`() = runTest {
        val banco = InMemoryBancoMultiUsuario()
        val auth = SessaoMultiUsuarioFake()

        val clienteRepo = ClienteRepositoryImpl(banco.clienteDao, auth)
        val produtoRepo = ProdutoRepositoryImpl(banco.produtoDao, auth)
        val pedidoRepo = PedidoRepositoryImpl(banco.pedidoDao, banco.clienteDao, banco.produtoDao, auth)

        // Usuário A cadastra cliente, produto e pedido
        auth.definirUsuario(usuarioA)
        val clienteAId = clienteRepo.salvar(Cliente(nome = "Maria A", telefone = "11999990001"))
        val produtoAId = produtoRepo.salvar(Produto(nome = "Guirlanda A", precoUnitario = 150.0))
        val pedidoAId = pedidoRepo.criarPedido(
            clienteId = clienteAId,
            itens = listOf(NovoItemPedido(produtoId = produtoAId, quantidade = 2, precoUnitario = 150.0)),
            observacoes = "Pedido exclusivo da conta A",
            dataEntregaPrevistaMillis = null
        )

        assertEquals(1, clienteRepo.observarTodos().first().size)
        assertEquals(1, produtoRepo.observarTodos().first().size)
        assertEquals(1, pedidoRepo.observarTodos().first().size)

        // Logout -> nada visível
        auth.sair()
        assertTrue(clienteRepo.observarTodos().first().isEmpty())
        assertTrue(produtoRepo.observarTodos().first().isEmpty())
        assertTrue(pedidoRepo.observarTodos().first().isEmpty())

        // Usuário B loga -> conta vazia, não enxerga nem consegue alterar dados do Usuário A
        auth.definirUsuario(usuarioB)
        assertTrue(clienteRepo.observarTodos().first().isEmpty())
        assertTrue(produtoRepo.observarTodos().first().isEmpty())
        assertTrue(pedidoRepo.observarTodos().first().isEmpty())
        assertNull(clienteRepo.buscarPorId(clienteAId))
        assertNull(produtoRepo.buscarPorId(produtoAId))

        // Tentativa do Usuário B de sobrescrever cliente/produto ou criar pedido com dados do Usuário A falha
        try {
            clienteRepo.salvar(Cliente(id = clienteAId, nome = "Hack", telefone = "000"))
            fail("Deveria rejeitar edição de cliente de outro usuário")
        } catch (_: IllegalArgumentException) {
            // esperado
        }
        try {
            pedidoRepo.criarPedido(
                clienteId = clienteAId,
                itens = listOf(NovoItemPedido(produtoId = produtoAId, quantidade = 1, precoUnitario = 150.0)),
                observacoes = "",
                dataEntregaPrevistaMillis = null
            )
            fail("Deveria rejeitar pedido com cliente/produto de outro usuário")
        } catch (_: IllegalArgumentException) {
            // esperado
        }

        // Tentativa do Usuário B de excluir/alterar registros do Usuário A não tem efeito
        clienteRepo.excluir(Cliente(id = clienteAId, nome = "Maria A", telefone = "11999990001"))
        produtoRepo.excluir(Produto(id = produtoAId, nome = "Guirlanda A", precoUnitario = 150.0))
        pedidoRepo.atualizarStatus(pedidoAId, StatusPedido.CANCELADO)
        pedidoRepo.excluir(pedidoAId)

        // Usuário B cria seus próprios registros
        val clienteBId = clienteRepo.salvar(Cliente(nome = "João B", telefone = "21988880002"))
        val produtoBId = produtoRepo.salvar(Produto(nome = "Toalha B", precoUnitario = 75.0))
        pedidoRepo.criarPedido(
            clienteId = clienteBId,
            itens = listOf(NovoItemPedido(produtoId = produtoBId, quantidade = 1, precoUnitario = 75.0)),
            observacoes = "Pedido da conta B",
            dataEntregaPrevistaMillis = null
        )

        assertEquals(listOf("João B"), clienteRepo.observarTodos().first().map { it.nome })
        assertEquals(listOf("Toalha B"), produtoRepo.observarTodos().first().map { it.nome })
        assertEquals(listOf("Pedido da conta B"), pedidoRepo.observarTodos().first().map { it.observacoes })

        // Volta para Usuário A -> dados originais 100% preservados
        auth.definirUsuario(usuarioA)
        assertEquals(listOf("Maria A"), clienteRepo.observarTodos().first().map { it.nome })
        assertEquals(listOf("Guirlanda A"), produtoRepo.observarTodos().first().map { it.nome })
        val pedidosA = pedidoRepo.observarTodos().first()
        assertEquals(1, pedidosA.size)
        assertEquals(StatusPedido.PENDENTE, pedidosA.first().status)
        assertEquals("Pedido exclusivo da conta A", pedidosA.first().observacoes)
    }

    @Test
    fun `restauracao de backup do usuario B nao apaga nem colide com IDs do usuario A`() = runTest {
        val banco = InMemoryBancoMultiUsuario()

        // Dados já existentes do Usuário A com ID = 1 em todas as tabelas
        val clienteAId = banco.clienteDao.salvar(
            ClienteEntity(usuarioId = usuarioA.id, nome = "Cliente A", endereco = "", telefone = "111")
        )
        val produtoAId = banco.produtoDao.salvar(
            ProdutoEntity(usuarioId = usuarioA.id, nome = "Produto A", categoria = "", precoUnitario = 100.0, descricao = "")
        )
        val pedidoAId = banco.pedidoDao.inserirPedido(
            PedidoEntity(
                usuarioId = usuarioA.id,
                clienteId = clienteAId,
                observacoes = "Obs A",
                status = StatusPedido.PENDENTE,
                dataCriacaoMillis = 1000L
            )
        )
        banco.pedidoDao.inserirItens(
            listOf(ItemPedidoEntity(pedidoId = pedidoAId, produtoId = produtoAId, quantidade = 1, precoUnitarioRegistrado = 100.0))
        )

        // Usuário B importa um backup vindo de outro aparelho cujos IDs também começam em 1
        val snapshotExterno = BancoCompletoSnapshot(
            clientes = listOf(ClienteEntity(id = 1L, nome = "Cliente B Restaurado", endereco = "", telefone = "222")),
            produtos = listOf(ProdutoEntity(id = 1L, nome = "Produto B Restaurado", categoria = "", precoUnitario = 80.0, descricao = "")),
            pedidos = listOf(
                PedidoEntity(
                    id = 1L,
                    clienteId = 1L,
                    observacoes = "Pedido B Restaurado",
                    status = StatusPedido.EM_PREPARACAO,
                    dataCriacaoMillis = 2000L
                )
            ),
            itensPedido = listOf(
                ItemPedidoEntity(id = 1L, pedidoId = 1L, produtoId = 1L, quantidade = 3, precoUnitarioRegistrado = 80.0)
            )
        )

        val restauradoB = banco.backupDao.restaurarSnapshotDoUsuario(usuarioB.id, snapshotExterno)

        // Backup do Usuário B restaurado com IDs remapeados e usuarioId = B
        assertEquals(1, restauradoB.clientes.size)
        assertEquals(usuarioB.id, restauradoB.clientes.first().usuarioId)
        assertNotEquals(clienteAId, restauradoB.clientes.first().id)
        assertEquals(restauradoB.clientes.first().id, restauradoB.pedidos.first().clienteId)
        assertEquals(restauradoB.pedidos.first().id, restauradoB.itensPedido.first().pedidoId)
        assertEquals(restauradoB.produtos.first().id, restauradoB.itensPedido.first().produtoId)

        // Dados do Usuário A permanecem intactos
        val snapshotA = banco.backupDao.capturarSnapshotDoUsuario(usuarioA.id)
        assertEquals(1, snapshotA.clientes.size)
        assertEquals("Cliente A", snapshotA.clientes.first().nome)
        assertEquals(1, snapshotA.produtos.size)
        assertEquals("Produto A", snapshotA.produtos.first().nome)
        assertEquals(1, snapshotA.pedidos.size)
        assertEquals("Obs A", snapshotA.pedidos.first().observacoes)
        assertEquals(1, snapshotA.itensPedido.size)
    }
}
