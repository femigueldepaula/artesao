package com.artesao.app.data

import com.artesao.app.data.backup.BackupJsonCodec
import com.artesao.app.data.backup.BackupPayload
import com.artesao.app.data.local.dao.BancoCompletoSnapshot
import com.artesao.app.data.local.entity.ClienteEntity
import com.artesao.app.data.local.entity.ItemPedidoEntity
import com.artesao.app.data.local.entity.PedidoEntity
import com.artesao.app.data.local.entity.ProdutoEntity
import com.artesao.app.data.security.PasswordHasher
import com.artesao.app.domain.model.StatusPedido
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupAndSecurityTest {

    @Test
    fun `passwordHasher gera salts unicos e valida senhas corretamente`() {
        val salt1 = PasswordHasher.gerarSalt()
        val salt2 = PasswordHasher.gerarSalt()
        assertNotEquals(salt1, salt2)

        val hash = PasswordHasher.gerarHash("Atelie@2026", salt1)
        assertNotEquals("Atelie@2026", hash)
        assertTrue(PasswordHasher.verificar("Atelie@2026", salt1, hash))
        assertFalse(PasswordHasher.verificar("senha_errada", salt1, hash))
    }

    @Test
    fun `backupJsonCodec preserva todas as tabelas, acentos, quebras de linha e nulls`() {
        val original = BackupPayload(
            schemaVersion = 4,
            geradoEmMillis = 1_766_100_000_000L,
            usuarioNome = "Ateliê da Vivi",
            usuarioEmail = "vivi@atelie.com",
            snapshot = BancoCompletoSnapshot(
                clientes = listOf(
                    ClienteEntity(1L, "Maria \"Mari\" Silva", "Rua das Flores, 123\nApto 4", "11999998888"),
                    ClienteEntity(2L, "João", "", "11988887777")
                ),
                produtos = listOf(
                    ProdutoEntity(10L, "Guirlanda Papai Noel", "Natal, Feltro", 250.5, "Bordada à mão"),
                    ProdutoEntity(11L, "Toalha de banho", "Toalhas", 80.0, "")
                ),
                pedidos = listOf(
                    PedidoEntity(
                        id = 100L,
                        clienteId = 1L,
                        observacoes = "Entregar embrulhado\nCom cartão \"Feliz Natal\"",
                        status = StatusPedido.EM_PREPARACAO,
                        dataEntregaPrevistaMillis = 1_798_588_800_000L,
                        dataCriacaoMillis = 1_766_090_000_000L
                    ),
                    PedidoEntity(
                        id = 101L,
                        clienteId = 2L,
                        observacoes = "",
                        status = StatusPedido.PENDENTE,
                        dataEntregaPrevistaMillis = null,
                        dataCriacaoMillis = 1_766_095_000_000L
                    )
                ),
                itensPedido = listOf(
                    ItemPedidoEntity(1000L, 100L, 10L, 1, 250.5),
                    ItemPedidoEntity(1001L, 100L, 11L, 2, 75.0),
                    ItemPedidoEntity(1002L, 101L, 11L, 1, 80.0)
                )
            )
        )

        val json = BackupJsonCodec.encode(original)
        val decoded = BackupJsonCodec.decode(json)

        assertEquals(original.schemaVersion, decoded.schemaVersion)
        assertEquals(original.geradoEmMillis, decoded.geradoEmMillis)
        assertEquals(original.usuarioNome, decoded.usuarioNome)
        assertEquals(original.usuarioEmail, decoded.usuarioEmail)
        assertEquals(original.snapshot.clientes, decoded.snapshot.clientes)
        assertEquals(original.snapshot.produtos, decoded.snapshot.produtos)
        assertEquals(original.snapshot.pedidos, decoded.snapshot.pedidos)
        assertEquals(original.snapshot.itensPedido, decoded.snapshot.itensPedido)
        assertNull(decoded.snapshot.pedidos[1].dataEntregaPrevistaMillis)
    }
}
