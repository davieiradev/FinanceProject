package br.edu.ifal.financeproject.domain

import androidx.room.Entity
import androidx.room.PrimaryKey

data class CotacaoCripto(
    val symbol: String,
    val lastPrice: String,
    val priceChangePercent: String
)

@Entity(tableName = "tabela_cotacoes_cripto")
data class CotacaoCriptoEntity(
    @PrimaryKey val simbolo: String,
    val preco: Double,
    val variacao24h: Double,
    val atualizadaEm: Long
)
