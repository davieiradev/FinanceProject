package br.edu.ifal.financeproject.repository

import kotlinx.coroutines.flow.Flow
import br.edu.ifal.financeproject.db.DespesaDao
import br.edu.ifal.financeproject.domain.Despesa

class DespesaRepository(
    private val despesaDao: DespesaDao
    ){

    fun listarDespesas(): Flow<List<Despesa>>{
        return despesaDao.listarTodas()
    }
}