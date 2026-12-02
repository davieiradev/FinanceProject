package br.edu.ifal.financeproject.viewmodel

import android.database.sqlite.SQLiteException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import br.edu.ifal.financeproject.domain.CotacaoCriptoEntity
import br.edu.ifal.financeproject.repository.AtualizacaoCripto
import br.edu.ifal.financeproject.repository.CriptoRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class MercadoCriptoViewModel(private val repository: CriptoRepository) : ViewModel() {
    data class UiState(
        val cotacoes: List<CotacaoCriptoEntity> = emptyList(),
        val atualizacao: AtualizacaoCripto = AtualizacaoCripto(),
        val erroLeitura: Boolean = false
    )

    suspend fun atualizarCotacoes() = repository.atualizarCotacoes()

    val uiState = combine(
        repository.observarCotacoes(),
        repository.estadoAtualizacao
    ) { cotacoes, atualizacao ->
        UiState(cotacoes, atualizacao)
    }.catch {
        if (it !is SQLiteException) throw it
        emit(UiState(erroLeitura = true))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState())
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
