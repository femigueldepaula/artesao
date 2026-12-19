package com.artesao.app.domain

import com.artesao.app.data.local.Converters
import com.artesao.app.domain.model.Cliente
import com.artesao.app.domain.model.ItemPedido
import com.artesao.app.domain.model.Pedido
import com.artesao.app.domain.model.Produto
import com.artesao.app.domain.model.StatusPedido
import com.artesao.app.ui.components.PrazoEntrega
import com.artesao.app.ui.components.classificarPrazoEntrega
import com.artesao.app.ui.components.extrairCategorias
import com.artesao.app.ui.components.extrairIniciais
import com.artesao.app.ui.components.formatarDataUtc
import com.artesao.app.ui.components.formatarQuantidade
import com.artesao.app.ui.components.formatarTelefone
import com.artesao.app.ui.components.montarMensagemResumoPedido
import com.artesao.app.ui.components.normalizarTelefoneParaWhatsApp
import com.artesao.app.ui.components.parsePreco
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PedidoTest {

    @Test
    fun `valorTotal e totalPecas somam todos os itens do pedido`() {
        val cliente = Cliente(1L, "Ana Paula", "Rua A, 10", "(11) 99999-0000")
        val guirlanda = Produto(1L, "Guirlanda de Natal", "Natal", 85.50, "Com laço vermelho")
        val pingente = Produto(2L, "Pingente de Natal", "Natal", 15.00, "Bordado à mão")

        val pedido = Pedido(
            id = 1L,
            cliente = cliente,
            itens = listOf(
                ItemPedido(1L, guirlanda, quantidade = 2, precoUnitarioRegistrado = 85.50),
                ItemPedido(2L, pingente, quantidade = 4, precoUnitarioRegistrado = 15.00)
            )
        )

        assertEquals(6, pedido.totalPecas)
        assertEquals(231.00, pedido.valorTotal, 0.001)
    }

    @Test
    fun `proximo status e converter mantem compatibilidade com EM_PRODUCAO`() {
        assertEquals(StatusPedido.EM_PREPARACAO, StatusPedido.PENDENTE.proximo())
        assertEquals(StatusPedido.PRONTO, StatusPedido.EM_PREPARACAO.proximo())
        assertEquals(StatusPedido.ENTREGUE, StatusPedido.PRONTO.proximo())
        assertEquals(StatusPedido.PENDENTE, StatusPedido.ENTREGUE.proximo())
        assertEquals(StatusPedido.PENDENTE, StatusPedido.CANCELADO.proximo())

        val converters = Converters()
        assertEquals(StatusPedido.EM_PREPARACAO, converters.toStatusPedido("EM_PRODUCAO"))
        assertEquals(StatusPedido.CANCELADO, converters.toStatusPedido("CANCELADO"))
    }

    @Test
    fun `formatarDataUtc e classificarPrazoEntrega respeitam data sem deslocamento de fuso`() {
        val natalUtcMillis = LocalDate.of(2026, 12, 25)
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()

        assertEquals("25/12/2026", formatarDataUtc(natalUtcMillis))
        assertEquals(
            PrazoEntrega.FUTURO,
            classificarPrazoEntrega(natalUtcMillis, StatusPedido.EM_PREPARACAO, LocalDate.of(2026, 12, 20))
        )
        assertEquals(
            PrazoEntrega.HOJE,
            classificarPrazoEntrega(natalUtcMillis, StatusPedido.PENDENTE, LocalDate.of(2026, 12, 25))
        )
        assertEquals(
            PrazoEntrega.ATRASADO,
            classificarPrazoEntrega(natalUtcMillis, StatusPedido.PRONTO, LocalDate.of(2026, 12, 26))
        )
        assertEquals(
            PrazoEntrega.CONCLUIDO,
            classificarPrazoEntrega(natalUtcMillis, StatusPedido.ENTREGUE, LocalDate.of(2026, 12, 26))
        )
        assertEquals(
            PrazoEntrega.CONCLUIDO,
            classificarPrazoEntrega(natalUtcMillis, StatusPedido.CANCELADO, LocalDate.of(2026, 12, 26))
        )
    }

    @Test
    fun `formatadores de pluralizacao, telefone, iniciais, categorias e whatsapp funcionam`() {
        assertEquals("1 pedido", formatarQuantidade(1, "pedido", "pedidos"))
        assertEquals("3 pedidos", formatarQuantidade(3, "pedido", "pedidos"))
        assertEquals("0 peças", formatarQuantidade(0, "peça", "peças"))

        assertEquals("(11) 96210-6385", formatarTelefone("11962106385"))
        assertEquals("(11) 3456-7890", formatarTelefone("1134567890"))
        assertEquals("5511962106385", normalizarTelefoneParaWhatsApp("(11) 96210-6385"))
        assertNull(normalizarTelefoneParaWhatsApp("12345"))

        assertEquals("FE", extrairIniciais("Felipe"))
        assertEquals("AP", extrairIniciais("Ana Paula"))
        assertEquals("AS", extrairIniciais("Ana Paula Silva"))
        assertEquals("?", extrairIniciais("   "))

        assertEquals(listOf("Natal", "Feltro"), extrairCategorias("Natal, Feltro, natal"))

        val cliente = Cliente(1L, "Felipe", "", "11962106385")
        val produto = Produto(1L, "Guirlanda Papai Noel", "Natal", 250.0)
        val entregaMillis = LocalDate.of(2026, 12, 30)
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
        val pedido = Pedido(
            id = 1L,
            cliente = cliente,
            itens = listOf(ItemPedido(1L, produto, 1, 250.0)),
            status = StatusPedido.EM_PREPARACAO,
            dataEntregaPrevistaMillis = entregaMillis
        )
        val msg = montarMensagemResumoPedido(pedido)
        assertTrue(msg.contains("Olá, Felipe!"))
        assertTrue(msg.contains("1x Guirlanda Papai Noel"))
        assertTrue(msg.contains("Status: Em preparação"))
        assertTrue(msg.contains("Previsão de entrega: 30/12/2026"))
    }

    @Test
    fun `parsePreco aceita formato brasileiro, decimal com ponto e rejeita invalido`() {
        assertEquals(45.90, parsePreco("45,90")!!, 0.001)
        assertEquals(1250.50, parsePreco("1.250,50")!!, 0.001)
        assertEquals(30.0, parsePreco("30.00")!!, 0.001)
        assertEquals(0.0, parsePreco("")!!, 0.001)
        assertNull(parsePreco("abc"))
        assertNull(parsePreco("-10,00"))
    }
}
