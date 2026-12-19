package com.artesao.app.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.artesao.app.domain.model.Pedido

fun normalizarTelefoneParaWhatsApp(telefone: String): String? {
    val digitos = telefone.filter { it.isDigit() }
    if (digitos.length < 10) return null
    return if (digitos.length in 10..11) "55$digitos" else digitos
}

fun montarMensagemResumoPedido(pedido: Pedido): String {
    return buildString {
        appendLine("Olá, ${pedido.cliente.nome}! Segue o resumo do seu pedido:")
        pedido.itens.forEach { item ->
            appendLine("• ${item.quantidade}x ${item.produto.nome} — ${formatarMoeda(item.subtotal)}")
        }
        appendLine("Total: ${formatarMoeda(pedido.valorTotal)}")
        append("Status: ${pedido.status.rotulo}")
        pedido.dataEntregaPrevistaMillis?.let { dataMillis ->
            appendLine()
            append("Previsão de entrega: ${formatarDataUtc(dataMillis)}")
        }
    }
}

fun abrirWhatsApp(
    context: Context,
    telefone: String,
    mensagem: String = ""
): Boolean {
    val numero = normalizarTelefoneParaWhatsApp(telefone) ?: return false
    val uriStr = buildString {
        append("https://wa.me/")
        append(numero)
        if (mensagem.isNotBlank()) {
            append("?text=")
            append(Uri.encode(mensagem))
        }
    }
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uriStr)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    return try {
        context.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}
