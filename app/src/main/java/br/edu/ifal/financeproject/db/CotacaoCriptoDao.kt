package br.edu.ifal.financeproject.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import br.edu.ifal.financeproject.domain.CotacaoCriptoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CotacaoCriptoDao {
    @Query("SELECT * FROM tabela_cotacoes_cripto ORDER BY simbolo")
    fun observarCotacoes(): Flow<List<CotacaoCriptoEntity>>

    @Upsert
    suspend fun salvarCotacoes(cotacoes: List<CotacaoCriptoEntity>)
}
