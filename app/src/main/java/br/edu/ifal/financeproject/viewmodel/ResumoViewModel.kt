package br.edu.ifal.financeproject.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.ifal.financeproject.repository.DespesaRepository
import br.edu.ifal.financeproject.repository.DividaRepository
import br.edu.ifal.financeproject.repository.ResumoUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch


class ResumoViewModel(
    private val despesaRepository: DespesaRepository,
    private val dividaRepository: DividaRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ResumoUiState())
    val uiState: StateFlow<ResumoUiState> = _uiState

    init {
        viewModelScope.launch {
            dividaRepository.listarDividas().collect { lista ->
                _uiState.value = _uiState.value.copy(
                    dividas = lista
                )
            }
        }

        viewModelScope.launch {
            despesaRepository.listarDespesas().collect { lista ->
                _uiState.value = _uiState.value.copy(
                    despesas = lista
                )
            }
        }
    }
}


