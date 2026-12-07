package br.edu.ifal.financeproject.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.ifal.financeproject.viewmodel.MercadoCriptoViewModel
import androidx.lifecycle.repeatOnLifecycle
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TelaMercadoCripto(
    viewModel: MercadoCriptoViewModel,
    modifier: Modifier = Modifier
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val cicloDeVida = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(cicloDeVida, viewModel) {
        cicloDeVida.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.manterCotacoesAtualizadas()
        }
    }
    val atualizacao = estado.atualizacao
    val aviso = when {
        estado.erroLeitura -> "Não foi possível ler as cotações no banco local."
        atualizacao.erroLocal -> "Não foi possível atualizar as cotações no banco local."
        atualizacao.paresComFalha.isNotEmpty() && estado.cotacoes.isEmpty() ->
            "Cotações indisponíveis."
        atualizacao.paresComFalha.isNotEmpty() ->
            "Falha na atualização de ${atualizacao.paresComFalha.joinToString()}."
        else -> null
    }

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Mercado de criptomoedas", style = MaterialTheme.typography.headlineSmall)
        Text("Cotações em USDT", style = MaterialTheme.typography.bodyMedium)

        if (!estado.erroLeitura && atualizacao.carregando && estado.cotacoes.isEmpty()) {
            CircularProgressIndicator()
        }
        aviso?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        estado.cotacoes.forEach { moeda ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val nome = when (moeda.simbolo) {
                        "BTCUSDT" -> "Bitcoin (BTC)"
                        "ETHUSDT" -> "Ethereum (ETH)"
                        "SOLUSDT" -> "Solana (SOL)"
                        else -> moeda.simbolo
                    }
                    val rotulo = if (atualizacao.erroLocal || moeda.simbolo in atualizacao.paresComFalha) {
                        "Último preço salvo"
                    } else {
                        "Preço"
                    }

                    Text(nome, style = MaterialTheme.typography.titleMedium)
                    Text("$rotulo: ${String.format(Locale.US, "%.2f", moeda.preco)} USDT")
                    Text("Variação em 24h: ${String.format(Locale.US, "%.2f", moeda.variacao24h)}%")
                    Text("Atualizada em ${formatarHorarioCotacao(moeda.atualizadaEm)}")
                }
            }
        }

        Text(
            "Atualização automática a cada 30 segundos.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

private fun formatarHorarioCotacao(instante: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(instante))
