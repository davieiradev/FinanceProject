package br.edu.ifal.financeproject.repository

import br.edu.ifal.financeproject.domain.Divida
import br.edu.ifal.financeproject.db.DividaDao
import kotlinx.coroutines.flow.Flow

class DividaRepository(
    private val DividaDao : DividaDao
            ){
    fun listarDividas() : Flow<List<Divida>>{
        return DividaDao.listarTodas()
    }
}