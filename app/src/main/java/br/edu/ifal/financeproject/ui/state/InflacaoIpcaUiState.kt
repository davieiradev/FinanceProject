package br.edu.ifal.financeproject.ui.state

import br.edu.ifal.financeproject.domain.DadoEconomico

data class InflacaoIpcaUiState(
    val resultados: List<DadoEconomico> = emptyList(),
    val carregando: Boolean = false,
    val erro: String? = null
)
