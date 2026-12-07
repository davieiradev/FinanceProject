package br.edu.ifal.financeproject.data.local

import br.edu.ifal.financeproject.db.DicaFinanceiraDao
import br.edu.ifal.financeproject.db.IpcaDao
import br.edu.ifal.financeproject.domain.DicaFinanceira
import br.edu.ifal.financeproject.domain.IpcaRegistro
import kotlinx.coroutines.flow.Flow

class FinanceiroLocalDataSource(
    private val dicaFinanceiraDao: DicaFinanceiraDao,
    private val ipcaDao: IpcaDao
) {
    fun observarDicas(): Flow<List<DicaFinanceira>> = dicaFinanceiraDao.listarTodas()

    suspend fun listarTitulosDasDicas(): List<String> =
        dicaFinanceiraDao.listarTitulosSalvos()

    suspend fun salvarDicas(dicas: List<DicaFinanceira>) =
        dicaFinanceiraDao.inserirTodas(dicas)

    fun observarHistoricoIpca(): Flow<List<IpcaRegistro>> =
        ipcaDao.observarHistorico()

    suspend fun salvarHistoricoIpca(registros: List<IpcaRegistro>) =
        ipcaDao.salvar(registros)
}
