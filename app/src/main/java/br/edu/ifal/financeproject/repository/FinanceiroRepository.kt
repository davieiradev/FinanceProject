package br.edu.ifal.financeproject.repository

import br.edu.ifal.financeproject.data.local.FinanceiroLocalDataSource
import br.edu.ifal.financeproject.data.remote.BcbRemoteDataSource
import br.edu.ifal.financeproject.domain.DadoEconomico
import br.edu.ifal.financeproject.domain.DicaFinanceira
import br.edu.ifal.financeproject.domain.IpcaRegistro
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FinanceiroRepository(
    private val localDataSource: FinanceiroLocalDataSource,
    private val remoteDataSource: BcbRemoteDataSource
) {
    fun observarDicas(): Flow<List<DicaFinanceira>> =
        localDataSource.observarDicas()

    suspend fun inserirDicasIniciaisSeAusentes(dicasIniciais: List<DicaFinanceira>) {
        val titulosSalvos = localDataSource.listarTitulosDasDicas().toSet()
        val dicasNovas = dicasIniciais.filterNot { it.titulo in titulosSalvos }
        if (dicasNovas.isNotEmpty()) {
            localDataSource.salvarDicas(dicasNovas)
        }
    }

    fun observarHistoricoIpca(): Flow<List<DadoEconomico>> =
        localDataSource.observarHistoricoIpca().map { registros ->
            registros.map { registro ->
                DadoEconomico(data = registro.data, valor = registro.valor)
            }
        }

    suspend fun atualizarHistoricoIpca(): List<DadoEconomico> {
        val dadosRemotos = remoteDataSource.buscarUltimosIpca()
        if (dadosRemotos.isEmpty()) return emptyList()

        val registrosLocais = dadosRemotos.map { dado ->
            IpcaRegistro(data = dado.data, valor = dado.valor)
        }
        localDataSource.salvarHistoricoIpca(registrosLocais)
        return dadosRemotos
    }
}
