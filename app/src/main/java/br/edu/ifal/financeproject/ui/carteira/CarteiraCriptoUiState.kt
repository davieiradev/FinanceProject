package br.edu.ifal.financeproject.ui.carteira

import br.edu.ifal.financeproject.domain.CarteiraCripto

data class CarteiraCriptoUiState(
    val posicoes: List<PosicaoCarteiraCripto> = emptyList(),
    val totais: ValoresCarteiraCripto = ValoresCarteiraCripto(),
    val carregando: Boolean = true,
    val erroCarteira: Boolean = false
)

data class PosicaoCarteiraCripto(
    val moeda: CarteiraCripto,
    val valores: ValoresCarteiraCripto
)

data class ValoresCarteiraCripto(
    val totalInvestido: Double = 0.0,
    val valorAtual: Double = 0.0
) {
    val resultado = valorAtual - totalInvestido
    val percentual = if (totalInvestido > 0) (resultado / totalInvestido) * 100 else 0.0
}
