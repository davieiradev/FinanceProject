package br.edu.ifal.financeproject.repository

import br.edu.ifal.financeproject.domain.Despesa
import br.edu.ifal.financeproject.domain.Divida

data class ResumoUiState(
    val despesas: List<Despesa> = emptyList(),
    val dividas: List<Divida> = emptyList()
)
