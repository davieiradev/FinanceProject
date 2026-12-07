package br.edu.ifal.financeproject.data.remote

import br.edu.ifal.financeproject.api.BcbApiService
import br.edu.ifal.financeproject.domain.DadoEconomico

class BcbRemoteDataSource(
    private val bcbApiService: BcbApiService
) {
    suspend fun buscarUltimosIpca(): List<DadoEconomico> =
        bcbApiService.getUltimosIpca()
}
