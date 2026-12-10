package br.edu.ifal.financeproject.financas

import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val categoriasDisponiveis = listOf("Alimentação", "Transporte", "Lazer", "Educação", "Saúde", "Outros")

private val padraoData = Regex("\\d{2}/\\d{2}/\\d{4}")
private val formatoData = object : ThreadLocal<SimpleDateFormat>() {
    override fun initialValue() = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")).apply {
        isLenient = false
    }
}

fun interpretarData(texto: String): Date? {
    val entrada = texto.trim()
    if (!entrada.matches(padraoData)) return null
    val posicao = ParsePosition(0)
    return formatoData.get()!!.apply { timeZone = java.util.TimeZone.getDefault() }.parse(entrada, posicao)?.takeIf { posicao.index == entrada.length }
}

data class AlertaRecorrencia(val categoria: String, val quantidade: Int, val total: Double)

fun categoriasParaNotificar(atuais: Set<String>, jaNotificadas: Set<String>): Set<String> =
    atuais - jaNotificadas
