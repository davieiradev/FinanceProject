package br.edu.ifal.financeproject.dados.dao

import androidx.room.*
import br.edu.ifal.financeproject.dados.modelo.FormaPagamento
import br.edu.ifal.financeproject.dados.modelo.Gasto
import br.edu.ifal.financeproject.dados.modelo.GastoComParcelas
import br.edu.ifal.financeproject.dados.modelo.Parcela
import br.edu.ifal.financeproject.financas.gerarParcelas
import br.edu.ifal.financeproject.financas.interpretarData
import kotlinx.coroutines.flow.Flow

data class ParcelaComTitulo(@Embedded val parcela: Parcela, val titulo: String)
data class TotalCategoria(val categoria: String, val centavos: Long)

@Dao
abstract class GastoDao {
    @Transaction
    @Query("SELECT * FROM gastos ORDER BY id DESC")
    abstract fun observar(): Flow<List<GastoComParcelas>>

    @Transaction
    @Query("SELECT * FROM gastos WHERE data IN (:datas) ORDER BY id DESC")
    abstract fun historico(datas: List<String>): Flow<List<GastoComParcelas>>

    @Query("SELECT categoria, SUM(totalCentavos) AS centavos FROM gastos WHERE data IN (:datas) GROUP BY categoria ORDER BY centavos DESC, categoria")
    abstract fun grafico(datas: List<String>): Flow<List<TotalCategoria>>

    @Query("SELECT categoria, SUM(totalCentavos) AS centavos FROM gastos GROUP BY categoria ORDER BY centavos DESC, categoria")
    abstract fun graficoCompleto(): Flow<List<TotalCategoria>>

    @Query("SELECT categoria FROM gastos WHERE data IN (:datas) GROUP BY categoria ORDER BY COUNT(*) DESC, categoria LIMIT 3")
    abstract fun frequentes(datas: List<String>): Flow<List<String>>

    @Query("SELECT COALESCE(SUM(totalCentavos),0) FROM gastos WHERE data IN (:datas)")
    abstract fun totalLancado(datas: List<String>): Flow<Long>

    @Query("SELECT (SELECT COALESCE(SUM(totalCentavos),0) FROM gastos WHERE forma='A_VISTA' AND data IN (:datas)) + (SELECT COALESCE(SUM(centavos),0) FROM parcelas WHERE dataPagamento IN (:datas))")
    abstract fun totalPago(datas: List<String>): Flow<Long>

    @Query("SELECT * FROM gastos ORDER BY id DESC LIMIT 3")
    abstract fun recentes(): Flow<List<Gasto>>

    @Query("SELECT categoria, COUNT(*) AS quantidade, SUM(totalCentavos)/100.0 AS total FROM gastos WHERE data IN (:datas) GROUP BY categoria HAVING COUNT(*) >= 3 ORDER BY categoria")
    abstract fun recorrencias(datas: List<String>): Flow<List<br.edu.ifal.financeproject.financas.AlertaRecorrencia>>

    @Query("SELECT parcelas.*, gastos.titulo FROM parcelas JOIN gastos ON gastos.id=parcelas.gastoId WHERE dataPagamento IS NULL AND lembreteEnviado=0 AND vencimento IN (:datas)")
    abstract suspend fun lembretes(datas: List<String>): List<ParcelaComTitulo>

    @Insert
    protected abstract suspend fun inserir(gasto: Gasto): Long

    @Insert
    protected abstract suspend fun inserirParcelas(parcelas: List<Parcela>)

    @Transaction
    open suspend fun registrar(gasto: Gasto, quantidade: Int, primeiroVencimento: String?) {
        require(gasto.totalCentavos > 0 && gasto.titulo.isNotBlank() && interpretarData(gasto.data) != null)
        val id = inserir(gasto)
        when (gasto.forma) {
            FormaPagamento.A_VISTA -> require(quantidade == 0 && primeiroVencimento == null)
            FormaPagamento.A_PRAZO -> inserirParcelas(gerarParcelas(id, gasto.totalCentavos, quantidade,
                requireNotNull(primeiroVencimento)))
        }
    }

    @Delete
    abstract suspend fun excluir(gasto: Gasto)

    @Query("UPDATE parcelas SET dataPagamento = :data WHERE gastoId = :id AND numero = :numero AND dataPagamento IS NULL")
    abstract suspend fun pagar(id: Long, numero: Int, data: String): Int

    @Query("UPDATE parcelas SET lembreteEnviado = 1 WHERE gastoId = :id AND numero = :numero AND dataPagamento IS NULL AND lembreteEnviado = 0")
    abstract suspend fun marcarLembrete(id: Long, numero: Int): Int
}
