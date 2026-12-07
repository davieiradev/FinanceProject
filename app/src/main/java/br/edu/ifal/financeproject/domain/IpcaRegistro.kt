package br.edu.ifal.financeproject.domain

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tabela_historico_ipca")
data class IpcaRegistro(
    @PrimaryKey
    val data: String,
    val valor: String
)
