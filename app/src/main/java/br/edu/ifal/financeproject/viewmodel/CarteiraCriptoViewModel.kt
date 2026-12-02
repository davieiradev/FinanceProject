package br.edu.ifal.financeproject.viewmodel

import android.database.sqlite.SQLiteException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import br.edu.ifal.financeproject.domain.CarteiraCripto
import br.edu.ifal.financeproject.repository.CriptoRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

class CarteiraCriptoViewModel(repository: CriptoRepository) : ViewModel() {
    data class UiState(
        val posicoes: List<CarteiraCripto> = emptyList(),
        val carregando: Boolean = true,
        val erroCarteira: Boolean = false
    )

    val uiState = repository.observarCarteira()
        .onStart { repository.inicializarCarteira() }
        .map { UiState(posicoes = it, carregando = false) }
        .catch {
            if (it !is SQLiteException) throw it
            emit(UiState(carregando = false, erroCarteira = true))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState())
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
