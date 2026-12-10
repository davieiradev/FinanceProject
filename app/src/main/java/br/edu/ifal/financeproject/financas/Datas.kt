package br.edu.ifal.financeproject.financas

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

fun datasDoPeriodo(periodo: String, hoje: Calendar = Calendar.getInstance()): List<String> {
    val data = hoje.clone() as Calendar
    val dias = when (periodo) {
        "Semana" -> 7
        "Mês" -> data.get(Calendar.DAY_OF_MONTH)
        "Vencimentos" -> 4
        else -> 1
    }
    val passo = if (periodo == "Vencimentos") 1 else -1
    val formato = SimpleDateFormat("dd/MM/yyyy", Locale.ROOT)
    return List(dias) { formato.format(data.time).also { data.add(Calendar.DAY_OF_MONTH, passo) } }
}
