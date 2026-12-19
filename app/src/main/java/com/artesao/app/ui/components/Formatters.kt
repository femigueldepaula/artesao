package com.artesao.app.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.artesao.app.domain.model.StatusPedido
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

private val localePtBr = Locale("pt", "BR")
private val dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm", localePtBr)
private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy", localePtBr)
private val shortDateFormatter = DateTimeFormatter.ofPattern("dd/MM", localePtBr)

enum class PrazoEntrega {
    ATRASADO,
    HOJE,
    FUTURO,
    CONCLUIDO
}

fun formatarMoeda(valor: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(localePtBr)
    return formatter.format(valor)
}

fun formatarQuantidade(quantidade: Int, singular: String, plural: String): String {
    val rotulo = if (quantidade == 1) singular else plural
    return "$quantidade $rotulo"
}

fun formatarDataHora(millis: Long): String {
    return Instant.ofEpochMilli(millis)
        .atZone(ZoneId.systemDefault())
        .format(dateTimeFormatter)
}

/**
 * Formata datas selecionadas no DatePicker (armazenadas em meia-noite UTC)
 * sem deslocamento de fuso horário.
 */
fun formatarDataUtc(millis: Long): String {
    return Instant.ofEpochMilli(millis)
        .atZone(ZoneOffset.UTC)
        .toLocalDate()
        .format(dateFormatter)
}

fun formatarDataCurtaUtc(millis: Long): String {
    return Instant.ofEpochMilli(millis)
        .atZone(ZoneOffset.UTC)
        .toLocalDate()
        .format(shortDateFormatter)
}

fun diasAteEntrega(
    dataEntregaMillis: Long,
    hoje: LocalDate = LocalDate.now()
): Long {
    val dataEntrega = Instant.ofEpochMilli(dataEntregaMillis)
        .atZone(ZoneOffset.UTC)
        .toLocalDate()
    return ChronoUnit.DAYS.between(hoje, dataEntrega)
}

fun classificarPrazoEntrega(
    dataEntregaMillis: Long,
    status: StatusPedido,
    hoje: LocalDate = LocalDate.now()
): PrazoEntrega {
    if (status == StatusPedido.ENTREGUE || status == StatusPedido.CANCELADO) {
        return PrazoEntrega.CONCLUIDO
    }
    val dataEntrega = Instant.ofEpochMilli(dataEntregaMillis)
        .atZone(ZoneOffset.UTC)
        .toLocalDate()

    return when {
        dataEntrega.isBefore(hoje) -> PrazoEntrega.ATRASADO
        dataEntrega.isEqual(hoje) -> PrazoEntrega.HOJE
        else -> PrazoEntrega.FUTURO
    }
}

fun extrairDigitosTelefone(texto: String): String =
    texto.filter { it.isDigit() }.take(11)

/**
 * Formata números brasileiros em (XX) XXXXX-XXXX (11 dígitos) ou (XX) XXXX-XXXX (10 dígitos).
 */
fun formatarTelefone(texto: String): String {
    val digitos = texto.filter { it.isDigit() }
    if (digitos.isEmpty()) return texto.trim()

    return when {
        digitos.length <= 2 -> "(${digitos}"
        digitos.length <= 6 -> "(${digitos.substring(0, 2)}) ${digitos.substring(2)}"
        digitos.length <= 10 -> {
            "(${digitos.substring(0, 2)}) ${digitos.substring(2, 6)}-${digitos.substring(6)}"
        }
        digitos.length == 11 -> {
            "(${digitos.substring(0, 2)}) ${digitos.substring(2, 7)}-${digitos.substring(7)}"
        }
        else -> texto.trim()
    }
}

class TelefoneVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.filter { it.isDigit() }.take(11)
        val formatted = if (digits.isEmpty()) "" else formatarTelefone(digits)

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val clamped = offset.coerceIn(0, digits.length)
                if (clamped == 0) return 0
                return when {
                    clamped <= 2 -> clamped + 1 // "("
                    clamped <= 6 -> clamped + 3 // "(" + ") "
                    digits.length <= 10 -> clamped + 4 // "(" + ") " + "-"
                    clamped == 7 -> clamped + 3 // antes do "-" no formato 11 dígitos
                    else -> clamped + 4
                }.coerceAtMost(formatted.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                val clamped = offset.coerceIn(0, formatted.length)
                return formatted.substring(0, clamped).count { it.isDigit() }
                    .coerceIn(0, digits.length)
            }
        }

        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}

fun extrairIniciais(nome: String): String {
    val partes = nome.trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }

    return when {
        partes.isEmpty() -> "?"
        partes.size == 1 -> partes.first().take(2).uppercase(localePtBr)
        else -> "${partes.first().first()}${partes.last().first()}".uppercase(localePtBr)
    }
}

fun extrairCategorias(categoriaTexto: String): List<String> =
    categoriaTexto
        .split(",")
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .distinctBy { it.lowercase(localePtBr) }

/**
 * Converte texto de preço digitado pelo usuário (ex.: "45,90", "45.90", "1.250,00")
 * em Double. Retorna null se o formato for inválido ou negativo.
 */
fun parsePreco(texto: String): Double? {
    val limpo = texto.trim()
        .replace("R$", "")
        .replace(" ", "")
    if (limpo.isEmpty()) return 0.0

    val normalizado = if (limpo.contains(",")) {
        limpo.replace(".", "").replace(",", ".")
    } else {
        limpo
    }

    val valor = normalizado.toDoubleOrNull() ?: return null
    return if (valor.isFinite() && valor >= 0.0) valor else null
}

fun formatarPrecoParaInput(valor: Double): String {
    if (valor == 0.0) return ""
    return String.format(localePtBr, "%.2f", valor)
}
