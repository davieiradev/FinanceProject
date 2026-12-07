package br.edu.ifal.financeproject.viewmodel

import android.database.sqlite.SQLiteException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import br.edu.ifal.financeproject.repository.CriptoRepository
import br.edu.ifal.financeproject.ui.state.CarteiraCriptoUiState
import br.edu.ifal.financeproject.ui.state.PosicaoCarteiraCripto
import br.edu.ifal.financeproject.ui.state.ValoresCarteiraCripto
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

class CarteiraCriptoViewModel(repository: CriptoRepository) : ViewModel() {
    val uiState = repository.observarCarteira()
        .onStart { repository.inicializarCarteira() }
        .map { carteira ->
            val posicoes = carteira.map { moeda ->
                PosicaoCarteiraCripto(
                    moeda = moeda,
                    valores = ValoresCarteiraCripto(
                        totalInvestido = moeda.quantidade * moeda.precoMedioCompra,
                        valorAtual = moeda.quantidade * moeda.cotacaoReferencia
                    )
                )
            }
            CarteiraCriptoUiState(
                posicoes = posicoes,
                totais = ValoresCarteiraCripto(
                    totalInvestido = posicoes.sumOf { it.valores.totalInvestido },
                    valorAtual = posicoes.sumOf { it.valores.valorAtual }
                ),
                carregando = false
            )
        }
        .catch {
            if (it !is SQLiteException) throw it
            emit(CarteiraCriptoUiState(carregando = false, erroCarteira = true))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CarteiraCriptoUiState())
}

class CarteiraCriptoViewModelFactory(
    private val repository: CriptoRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass == CarteiraCriptoViewModel::class.java)
        @Suppress("UNCHECKED_CAST")
        return CarteiraCriptoViewModel(repository) as T
    }
}
