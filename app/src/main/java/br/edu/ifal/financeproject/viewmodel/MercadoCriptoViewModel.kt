package br.edu.ifal.financeproject.viewmodel

import android.database.sqlite.SQLiteException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import br.edu.ifal.financeproject.repository.CriptoRepository
import br.edu.ifal.financeproject.ui.state.MercadoCriptoUiState
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive

class MercadoCriptoViewModel(private val repository: CriptoRepository) : ViewModel() {
    suspend fun manterCotacoesAtualizadas() {
        while (currentCoroutineContext().isActive) {
            repository.atualizarCotacoes()
            delay(30_000)
        }
    }

    val uiState = combine(
        repository.observarCotacoes(),
        repository.estadoAtualizacao
    ) { cotacoes, atualizacao ->
        MercadoCriptoUiState(cotacoes, atualizacao)
    }.catch {
        if (it !is SQLiteException) throw it
        emit(MercadoCriptoUiState(erroLeitura = true))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MercadoCriptoUiState())
}

class MercadoCriptoViewModelFactory(
    private val repository: CriptoRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass == MercadoCriptoViewModel::class.java)
        @Suppress("UNCHECKED_CAST")
        return MercadoCriptoViewModel(repository) as T
    }
}
