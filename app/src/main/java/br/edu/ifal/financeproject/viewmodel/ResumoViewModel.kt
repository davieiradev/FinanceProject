package br.edu.ifal.financeproject.viewmodel

import androidx.lifecycle.ViewModel
import br.edu.ifal.financeproject.repository.DespesaRepository
import br.edu.ifal.financeproject.repository.DividaRepository

class ResumoViewModel(
    private val despesaRepository: DespesaRepository,
    private val dividaRepository: DividaRepository
) : ViewModel(){

    val despesas = despesaRepository.listarDespesas()

    val dividas = dividaRepository.listarDividas()
}