package br.edu.ifal.financeproject.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.ifal.financeproject.repository.IndicadoresRepository
import br.edu.ifal.financeproject.ui.state.IndicadoresUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class IndicadoresViewModel(
    private val repository: IndicadoresRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(IndicadoresUiState())

    val uiState: StateFlow<IndicadoresUiState> = _uiState

    init {
        buscarSelic()
    }

    private fun buscarSelic(){
        viewModelScope.launch {
            try {
                val dados = repository.buscarUltimaSelic()
                if (dados.isNotEmpty()) {
                val dado = dados.first()

                    _uiState.value = _uiState.value.copy(
                        taxaSelic = dado.valor,
                        taxaSelicNum = dado.valor.toDoubleOrNull() ?: 0.0,
                        dataAtualizacao = dado.data,
                        carregando = false,
                        erro = null
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        carregando = false,
                        erro = "Nenhum dado encontrado."
                    )
            }
        } catch (e: Exception){
            _uiState.value = _uiState.value.copy(
                carregando = false,
                erro = "erro ao consultar a Selic."
            )
        }
        }
    }
}
