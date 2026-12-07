package br.edu.ifal.financeproject.ui.state

import br.edu.ifal.financeproject.domain.DicaFinanceira

data class DicasFinanceirasUiState(
    val dicas: List<DicaFinanceira> = emptyList(),
    val carregando: Boolean = true,
    val erro: String? = null
)
