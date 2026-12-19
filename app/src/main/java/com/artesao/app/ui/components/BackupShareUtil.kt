package com.artesao.app.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.artesao.app.domain.model.BackupResumo
import java.io.File

private const val FILE_PROVIDER_AUTHORITY = "com.artesao.app.fileprovider"

fun compartilharBackup(
    context: Context,
    arquivo: File,
    resumo: BackupResumo,
    emailDestino: String? = null
): Boolean {
    val uri = FileProvider.getUriForFile(context, FILE_PROVIDER_AUTHORITY, arquivo)
    val dataTexto = resumo.ultimaAtualizacaoMillis?.let { formatarDataHora(it) } ?: "agora"
    val assunto = "Backup Artesão — $dataTexto"
    val corpo = buildString {
        appendLine("Backup completo do aplicativo Artesão.")
        appendLine("Gerado em: $dataTexto")
        appendLine("• ${formatarQuantidade(resumo.totalClientes, "cliente", "clientes")}")
        appendLine("• ${formatarQuantidade(resumo.totalProdutos, "produto", "produtos")}")
        appendLine("• ${formatarQuantidade(resumo.totalPedidos, "pedido", "pedidos")}")
        appendLine()
        append("Guarde o arquivo JSON anexo em local seguro (Google Drive ou E-mail) para restaurar seus dados quando precisar.")
    }

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "application/json"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, assunto)
        putExtra(Intent.EXTRA_TEXT, corpo)
        if (!emailDestino.isNullOrBlank()) {
            putExtra(Intent.EXTRA_EMAIL, arrayOf(emailDestino))
        }
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    val chooserTitle = if (!emailDestino.isNullOrBlank()) {
        "Enviar backup por E-mail ou Drive"
    } else {
        "Salvar ou enviar backup completo"
    }
    val chooser = Intent.createChooser(intent, chooserTitle).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    return try {
        context.startActivity(chooser)
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}
