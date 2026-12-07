package br.edu.ifal.financeproject.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import br.edu.ifal.financeproject.domain.IpcaRegistro
import kotlinx.coroutines.flow.Flow

@Dao
interface IpcaDao {
    @Query(
        "SELECT * FROM (" +
            "SELECT * FROM tabela_historico_ipca " +
            "ORDER BY substr(data, 7, 4) DESC, " +
            "substr(data, 4, 2) DESC, substr(data, 1, 2) DESC LIMIT 6" +
            ") ORDER BY substr(data, 7, 4), " +
            "substr(data, 4, 2), substr(data, 1, 2)"
    )
    fun observarHistorico(): Flow<List<IpcaRegistro>>

    @Upsert
    suspend fun salvar(registros: List<IpcaRegistro>)
}
