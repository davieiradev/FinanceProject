package br.edu.ifal.financeproject.ui.state

import br.edu.ifal.financeproject.domain.CotacaoCriptoEntity
import br.edu.ifal.financeproject.repository.AtualizacaoCripto

data class MercadoCriptoUiState(
    val cotacoes: List<CotacaoCriptoEntity> = emptyList(),
    val atualizacao: AtualizacaoCripto = AtualizacaoCripto(),
    val erroLeitura: Boolean = false
)
