package br.edu.ifal.financeproject.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.edu.ifal.financeproject.dados.banco.AppDataBase
import br.edu.ifal.financeproject.dados.modelo.ProgressoLicao
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class AprenderViewModel(app: Application) : AndroidViewModel(app) {
    private val banco = AppDataBase.getDatabase(app)
    val dicas = banco.dicaFinanceiraDao().observarTodas()
    val concluidas = banco.progressoLicaoDao().observarProgresso().map { itens ->
        itens.filter { it.concluida }.map { it.licaoId }.toSet()
    }
    fun concluir(id: Int) { viewModelScope.launch { banco.progressoLicaoDao().marcarConcluida(ProgressoLicao(id)) } }
}
