package br.edu.ifal.financeproject.repository

import br.edu.ifal.financeproject.api.RetrofitClient
import br.edu.ifal.financeproject.domain.DadoEconomico

class IndicadoresRepository {

    suspend fun buscarUltimaSelic(): List<DadoEconomico>{
        return RetrofitClient.service.getUltimaSelic()
    }
}