package com.artesao.app.data.backup

import com.artesao.app.data.local.dao.BancoCompletoSnapshot
import com.artesao.app.data.local.entity.ClienteEntity
import com.artesao.app.data.local.entity.ItemPedidoEntity
import com.artesao.app.data.local.entity.PedidoEntity
import com.artesao.app.data.local.entity.ProdutoEntity
import com.artesao.app.domain.model.StatusPedido

data class BackupPayload(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val geradoEmMillis: Long,
    val usuarioNome: String = "",
    val usuarioEmail: String = "",
    val snapshot: BancoCompletoSnapshot
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 4
    }
}

/**
 * Serializador e parser JSON em Kotlin puro (sem dependências externas),
 * garantindo portabilidade e testes unitários determinísticos em JVM.
 */
object BackupJsonCodec {

    fun encode(payload: BackupPayload): String {
        val sb = StringBuilder(2048)
        sb.append("{\n")
        sb.append("  \"schemaVersion\": ").append(payload.schemaVersion).append(",\n")
        sb.append("  \"geradoEmMillis\": ").append(payload.geradoEmMillis).append(",\n")
        sb.append("  \"usuarioNome\": ").append(quote(payload.usuarioNome)).append(",\n")
        sb.append("  \"usuarioEmail\": ").append(quote(payload.usuarioEmail)).append(",\n")

        sb.append("  \"clientes\": [\n")
        payload.snapshot.clientes.forEachIndexed { idx, c ->
            sb.append("    {")
                .append("\"id\": ").append(c.id).append(", ")
                .append("\"nome\": ").append(quote(c.nome)).append(", ")
                .append("\"endereco\": ").append(quote(c.endereco)).append(", ")
                .append("\"telefone\": ").append(quote(c.telefone))
                .append("}")
            if (idx < payload.snapshot.clientes.lastIndex) sb.append(",")
            sb.append("\n")
        }
        sb.append("  ],\n")

        sb.append("  \"produtos\": [\n")
        payload.snapshot.produtos.forEachIndexed { idx, p ->
            sb.append("    {")
                .append("\"id\": ").append(p.id).append(", ")
                .append("\"nome\": ").append(quote(p.nome)).append(", ")
                .append("\"categoria\": ").append(quote(p.categoria)).append(", ")
                .append("\"precoUnitario\": ").append(p.precoUnitario).append(", ")
                .append("\"descricao\": ").append(quote(p.descricao))
                .append("}")
            if (idx < payload.snapshot.produtos.lastIndex) sb.append(",")
            sb.append("\n")
        }
        sb.append("  ],\n")

        sb.append("  \"pedidos\": [\n")
        payload.snapshot.pedidos.forEachIndexed { idx, ped ->
            sb.append("    {")
                .append("\"id\": ").append(ped.id).append(", ")
                .append("\"clienteId\": ").append(ped.clienteId).append(", ")
                .append("\"observacoes\": ").append(quote(ped.observacoes)).append(", ")
                .append("\"status\": ").append(quote(ped.status.name)).append(", ")
                .append("\"dataEntregaPrevistaMillis\": ").append(ped.dataEntregaPrevistaMillis ?: "null").append(", ")
                .append("\"dataCriacaoMillis\": ").append(ped.dataCriacaoMillis)
                .append("}")
            if (idx < payload.snapshot.pedidos.lastIndex) sb.append(",")
            sb.append("\n")
        }
        sb.append("  ],\n")

        sb.append("  \"itensPedido\": [\n")
        payload.snapshot.itensPedido.forEachIndexed { idx, item ->
            sb.append("    {")
                .append("\"id\": ").append(item.id).append(", ")
                .append("\"pedidoId\": ").append(item.pedidoId).append(", ")
                .append("\"produtoId\": ").append(item.produtoId).append(", ")
                .append("\"quantidade\": ").append(item.quantidade).append(", ")
                .append("\"precoUnitarioRegistrado\": ").append(item.precoUnitarioRegistrado)
                .append("}")
            if (idx < payload.snapshot.itensPedido.lastIndex) sb.append(",")
            sb.append("\n")
        }
        sb.append("  ]\n")
        sb.append("}\n")
        return sb.toString()
    }

    @Suppress("UNCHECKED_CAST")
    fun decode(json: String): BackupPayload {
        val root = JsonParser(json).parseValue() as? Map<String, Any?>
            ?: throw IllegalArgumentException("Arquivo de backup inválido")

        val schemaVersion = (root["schemaVersion"] as? Number)?.toInt()
            ?: throw IllegalArgumentException("Versão do backup ausente")
        val geradoEmMillis = (root["geradoEmMillis"] as? Number)?.toLong()
            ?: System.currentTimeMillis()
        val usuarioNome = root["usuarioNome"] as? String ?: ""
        val usuarioEmail = root["usuarioEmail"] as? String ?: ""

        val clientesList = (root["clientes"] as? List<Any?>).orEmpty().map { raw ->
            val map = raw as Map<String, Any?>
            ClienteEntity(
                id = map.reqLong("id"),
                nome = map.optString("nome"),
                endereco = map.optString("endereco"),
                telefone = map.optString("telefone")
            )
        }

        val produtosList = (root["produtos"] as? List<Any?>).orEmpty().map { raw ->
            val map = raw as Map<String, Any?>
            ProdutoEntity(
                id = map.reqLong("id"),
                nome = map.optString("nome"),
                categoria = map.optString("categoria"),
                precoUnitario = map.optDouble("precoUnitario"),
                descricao = map.optString("descricao")
            )
        }

        val pedidosList = (root["pedidos"] as? List<Any?>).orEmpty().map { raw ->
            val map = raw as Map<String, Any?>
            val statusStr = map.optString("status")
            val status = when (statusStr) {
                "EM_PRODUCAO" -> StatusPedido.EM_PREPARACAO
                else -> runCatching { StatusPedido.valueOf(statusStr) }
                    .getOrDefault(StatusPedido.PENDENTE)
            }
            PedidoEntity(
                id = map.reqLong("id"),
                clienteId = map.reqLong("clienteId"),
                observacoes = map.optString("observacoes"),
                status = status,
                dataEntregaPrevistaMillis = (map["dataEntregaPrevistaMillis"] as? Number)?.toLong(),
                dataCriacaoMillis = (map["dataCriacaoMillis"] as? Number)?.toLong()
                    ?: System.currentTimeMillis()
            )
        }

        val itensList = (root["itensPedido"] as? List<Any?>).orEmpty().map { raw ->
            val map = raw as Map<String, Any?>
            ItemPedidoEntity(
                id = map.reqLong("id"),
                pedidoId = map.reqLong("pedidoId"),
                produtoId = map.reqLong("produtoId"),
                quantidade = (map["quantidade"] as? Number)?.toInt() ?: 1,
                precoUnitarioRegistrado = map.optDouble("precoUnitarioRegistrado")
            )
        }

        return BackupPayload(
            schemaVersion = schemaVersion,
            geradoEmMillis = geradoEmMillis,
            usuarioNome = usuarioNome,
            usuarioEmail = usuarioEmail,
            snapshot = BancoCompletoSnapshot(
                clientes = clientesList,
                produtos = produtosList,
                pedidos = pedidosList,
                itensPedido = itensList
            )
        )
    }

    private fun Map<String, Any?>.reqLong(key: String): Long =
        (this[key] as? Number)?.toLong()
            ?: throw IllegalArgumentException("Campo numérico obrigatório ausente: $key")

    private fun Map<String, Any?>.optString(key: String): String =
        this[key] as? String ?: ""

    private fun Map<String, Any?>.optDouble(key: String): Double =
        (this[key] as? Number)?.toDouble() ?: 0.0

    private fun quote(value: String): String {
        val sb = StringBuilder(value.length + 2)
        sb.append('"')
        for (ch in value) {
            when (ch) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\b' -> sb.append("\\b")
                '\u000C' -> sb.append("\\f")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> {
                    if (ch < ' ') {
                        sb.append(String.format("\\u%04x", ch.code))
                    } else {
                        sb.append(ch)
                    }
                }
            }
        }
        sb.append('"')
        return sb.toString()
    }

    private class JsonParser(private val src: String) {
        private var pos = 0

        fun parseValue(): Any? {
            skipWhitespace()
            if (pos >= src.length) throw IllegalArgumentException("JSON incompleto")
            return when (src[pos]) {
                '{' -> parseObject()
                '[' -> parseArray()
                '"' -> parseString()
                't' -> parseLiteral("true", true)
                'f' -> parseLiteral("false", false)
                'n' -> parseLiteral("null", null)
                '-', in '0'..'9' -> parseNumber()
                else -> throw IllegalArgumentException("Caractere inesperado no JSON na posição $pos")
            }
        }

        private fun parseObject(): Map<String, Any?> {
            pos++ // '{'
            val map = LinkedHashMap<String, Any?>()
            skipWhitespace()
            if (peek() == '}') {
                pos++
                return map
            }
            while (true) {
                skipWhitespace()
                if (peek() != '"') throw IllegalArgumentException("Esperada chave string na posição $pos")
                val key = parseString()
                skipWhitespace()
                if (peek() != ':') throw IllegalArgumentException("Esperado ':' na posição $pos")
                pos++
                val value = parseValue()
                map[key] = value
                skipWhitespace()
                when (peek()) {
                    ',' -> pos++
                    '}' -> {
                        pos++
                        return map
                    }
                    else -> throw IllegalArgumentException("Esperado ',' ou '}' na posição $pos")
                }
            }
        }

        private fun parseArray(): List<Any?> {
            pos++ // '['
            val list = ArrayList<Any?>()
            skipWhitespace()
            if (peek() == ']') {
                pos++
                return list
            }
            while (true) {
                list.add(parseValue())
                skipWhitespace()
                when (peek()) {
                    ',' -> pos++
                    ']' -> {
                        pos++
                        return list
                    }
                    else -> throw IllegalArgumentException("Esperado ',' ou ']' na posição $pos")
                }
            }
        }

        private fun parseString(): String {
            pos++ // '"'
            val sb = StringBuilder()
            while (pos < src.length) {
                val ch = src[pos++]
                when (ch) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (pos >= src.length) throw IllegalArgumentException("Escape incompleto")
                        when (val esc = src[pos++]) {
                            '"' -> sb.append('"')
                            '\\' -> sb.append('\\')
                            '/' -> sb.append('/')
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                if (pos + 4 > src.length) throw IllegalArgumentException("Unicode incompleto")
                                val hex = src.substring(pos, pos + 4)
                                sb.append(hex.toInt(16).toChar())
                                pos += 4
                            }
                            else -> throw IllegalArgumentException("Escape inválido: \\$esc")
                        }
                    }
                    else -> sb.append(ch)
                }
            }
            throw IllegalArgumentException("String não finalizada")
        }

        private fun parseNumber(): Number {
            val start = pos
            if (peek() == '-') pos++
            while (pos < src.length && src[pos] in '0'..'9') pos++
            var isFloat = false
            if (pos < src.length && src[pos] == '.') {
                isFloat = true
                pos++
                while (pos < src.length && src[pos] in '0'..'9') pos++
            }
            if (pos < src.length && (src[pos] == 'e' || src[pos] == 'E')) {
                isFloat = true
                pos++
                if (pos < src.length && (src[pos] == '+' || src[pos] == '-')) pos++
                while (pos < src.length && src[pos] in '0'..'9') pos++
            }
            val token = src.substring(start, pos)
            return if (isFloat) token.toDouble() else token.toLong()
        }

        private fun parseLiteral(expected: String, result: Any?): Any? {
            if (!src.startsWith(expected, pos)) {
                throw IllegalArgumentException("Esperado '$expected' na posição $pos")
            }
            pos += expected.length
            return result
        }

        private fun skipWhitespace() {
            while (pos < src.length && src[pos].isWhitespace()) pos++
        }

        private fun peek(): Char? = if (pos < src.length) src[pos] else null
    }
}
