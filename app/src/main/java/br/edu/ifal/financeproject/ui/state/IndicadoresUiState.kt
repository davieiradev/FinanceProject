package br.edu.ifal.financeproject.ui.state

data class IndicadoresUiState(
    val taxaSelic: String = "A carregar...",
    val taxaSelicNum: Double = 0.0,
    val dataAtualizacao: String = "",
    val carregando: Boolean = true,
    val erro: String? = null
)
