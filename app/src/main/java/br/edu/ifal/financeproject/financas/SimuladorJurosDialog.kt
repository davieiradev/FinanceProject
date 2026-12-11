package br.edu.ifal.financeproject

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.edu.ifal.financeproject.financas.ModoJuros
import br.edu.ifal.financeproject.financas.ResultadoJuros
import br.edu.ifal.financeproject.financas.ResultadoJurosTotal
import br.edu.ifal.financeproject.financas.calcularJurosCompostos
import br.edu.ifal.financeproject.financas.calcularJurosTotalDaCompra
import java.text.NumberFormat
import java.util.Locale

private fun formatarDinheiroJuros(valor: Double): String =
    NumberFormat.getCurrencyInstance(Locale("pt", "BR")).format(valor)

@Composable
fun SimuladorJurosDialog(onFechar: () -> Unit) {
    // Estado apenas em memoria: nenhuma simulacao e salva no Room.
    var modo by remember { mutableStateOf(ModoJuros.COMPOSTOS_MENSAIS) }
    var valorTexto by remember { mutableStateOf("") }
    var taxaTexto by remember { mutableStateOf("") }
    var prazoTexto by remember { mutableStateOf("") }
    var erro by remember { mutableStateOf<String?>(null) }
    var resultadoComposto by remember { mutableStateOf<ResultadoJuros?>(null) }
    var resultadoCompra by remember { mutableStateOf<ResultadoJurosTotal?>(null) }

    fun limparResultado() {
        resultadoComposto = null
        resultadoCompra = null
        erro = null
    }

    AlertDialog(
        onDismissRequest = onFechar,
        title = { Text("Simular juros") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 500.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Tipo de simulação", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (modo == ModoJuros.COMPOSTOS_MENSAIS) {
                        Button(onClick = {}, modifier = Modifier.weight(1f)) { Text("Ao mes") }
                    } else {
                        OutlinedButton(
                            onClick = { modo = ModoJuros.COMPOSTOS_MENSAIS; limparResultado() },
                            modifier = Modifier.weight(1f)
                        ) { Text("Ao mes") }
                    }
                    if (modo == ModoJuros.TOTAL_DA_COMPRA) {
                        Button(onClick = {}, modifier = Modifier.weight(1f)) { Text("Na compra") }
                    } else {
                        OutlinedButton(
                            onClick = { modo = ModoJuros.TOTAL_DA_COMPRA; limparResultado() },
                            modifier = Modifier.weight(1f)
                        ) { Text("Na compra") }
                    }
                }
                Text(
                    if (modo == ModoJuros.COMPOSTOS_MENSAIS)
                        "Juros compostos: a taxa incide sobre o saldo acumulado a cada mês."
                    else
                        "Juros da compra: a taxa é aplicada uma única vez ao valor original."
                )
                OutlinedTextField(
                    value = valorTexto,
                    onValueChange = { valorTexto = it; limparResultado() },
                    label = { Text("Valor original (R$)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = taxaTexto,
                    onValueChange = { taxaTexto = it; limparResultado() },
                    label = {
                        Text(if (modo == ModoJuros.COMPOSTOS_MENSAIS) "Taxa ao mês (%)" else "Taxa TOTAL da compra (%)")
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = prazoTexto,
                    onValueChange = { prazoTexto = it; limparResultado() },
                    label = {
                        Text(if (modo == ModoJuros.COMPOSTOS_MENSAIS) "Prazo (meses)" else "Número de parcelas")
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                erro?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                resultadoComposto?.let { r ->
                    Text(
                        "Total: ${formatarDinheiroJuros(r.total)}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text("Juros: ${formatarDinheiroJuros(r.totalJuros)}")
                    Text("Evolução mês a mês", style = MaterialTheme.typography.titleSmall)
                    r.evolucao.forEach { mes ->
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Mês ${mes.mes}")
                                Text(formatarDinheiroJuros(mes.totalAcumulado))
                            }
                            Text(
                                "Juros do mês: ${formatarDinheiroJuros(mes.jurosDoMes)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    Text(
                        "Simulação de juros compostos sem pagamentos durante o prazo. Não representa uma tabela de amortização.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                resultadoCompra?.let { r ->
                    Text(
                        "Total da compra: ${formatarDinheiroJuros(r.total)}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text("Juros totais: ${formatarDinheiroJuros(r.totalJuros)}")
                    Text("Divisao em parcelas", style = MaterialTheme.typography.titleSmall)
                    r.parcelas.forEach { parcela ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Parcela ${parcela.numero}")
                            Text(formatarDinheiroJuros(parcela.valor))
                        }
                    }
                    Text(
                        "Taxa aplicada apenas uma vez. As parcelas somam exatamente o total, com distribuição dos centavos.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val valor = valorTexto.trim().replace(",", ".").toDoubleOrNull()
                val taxa = taxaTexto.trim().replace(",", ".").toDoubleOrNull()
                val prazo = prazoTexto.trim().toIntOrNull()
                erro = when {
                    valor == null || !valor.isFinite() || valor <= 0.0 ->
                        "Informe um valor maior que zero, como 100 ou 100,50."

                    taxa == null || !taxa.isFinite() ->
                        "Informe uma taxa percentual válida."

                    modo == ModoJuros.COMPOSTOS_MENSAIS && (taxa <= 0.0 || taxa > 20.0) ->
                        "A taxa mensal deve ser maior que 0% e de até 20%."

                    modo == ModoJuros.TOTAL_DA_COMPRA && taxa < 0.0 ->
                        "A taxa total não pode ser negativa."

                    prazo == null || prazo !in 1..60 ->
                        "Informe um prazo/parcelamento inteiro de 1 a 60."

                    else -> null
                }
                if (erro == null) {
                    try {
                        if (modo == ModoJuros.COMPOSTOS_MENSAIS) {
                            resultadoComposto = calcularJurosCompostos(valor!!, taxa!!, prazo!!)
                            resultadoCompra = null
                        } else {
                            resultadoCompra = calcularJurosTotalDaCompra(valor!!, taxa!!, prazo!!)
                            resultadoComposto = null
                        }
                    } catch (e: IllegalArgumentException) {
                        erro = e.message ?: "Não foi possível calcular."
                    }
                }
            }) { Text("Calcular") }
        },
        dismissButton = { TextButton(onClick = onFechar) { Text("Fechar") } }
    )
}
