package br.edu.ifal.financeproject.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import br.edu.ifal.financeproject.repository.FinanceiroRepository
import br.edu.ifal.financeproject.ui.state.InflacaoIpcaUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class InflacaoIpcaViewModel(
    private val repository: FinanceiroRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(InflacaoIpcaUiState(carregando = true))
    val uiState: StateFlow<InflacaoIpcaUiState> = _uiState

    init {
        viewModelScope.launch {
            repository.observarHistoricoIpca().collect { resultados ->
                _uiState.value = _uiState.value.copy(resultados = resultados)
            }
        }
        atualizar()
    }

    fun atualizar() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(carregando = true, erro = null)
            try {
                val dadosAtualizados = repository.atualizarHistoricoIpca()
                _uiState.value = _uiState.value.copy(
                    resultados = dadosAtualizados.ifEmpty { _uiState.value.resultados },
                    carregando = false,
                    erro = if (dadosAtualizados.isNotEmpty()) null else {
                        "O Banco Central não retornou resultados do IPCA. Tente novamente."
                    }
                )
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(
                    carregando = false,
                    erro = "Não foi possível carregar o IPCA. Confira sua conexão e tente novamente."
                )
            }
        }
    }
}

class InflacaoIpcaViewModelFactory(
    private val repository: FinanceiroRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(InflacaoIpcaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return InflacaoIpcaViewModel(repository) as T
        }
        throw IllegalArgumentException("ViewModel desconhecido")
    }
}
