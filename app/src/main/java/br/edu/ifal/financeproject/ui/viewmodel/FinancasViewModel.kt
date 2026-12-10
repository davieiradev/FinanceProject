package br.edu.ifal.financeproject.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import br.edu.ifal.financeproject.dados.banco.AppDataBase
import br.edu.ifal.financeproject.dados.modelo.*
import br.edu.ifal.financeproject.dados.preferencias.LimitePreferencias
import br.edu.ifal.financeproject.financas.*
import br.edu.ifal.financeproject.notificacoes.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import java.util.Calendar

private fun calendario() = flow {
    while (true) {
        val hoje = Calendar.getInstance()
        emit(hoje)
        val amanha = (hoje.clone() as Calendar).apply {
            add(Calendar.DATE, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        delay((amanha.timeInMillis - System.currentTimeMillis()).coerceAtLeast(1L))
    }
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class FinancasViewModel(private val app: Application) : AndroidViewModel(app) {
    private val dao = AppDataBase.getDatabase(app).gastoDao()
    private val preferencias = LimitePreferencias(app)
    val limite = MutableStateFlow(preferencias.ler())
    val periodo = MutableStateFlow("Mês")
    private val mes = calendario().map { datasDoPeriodo("Mês", it) }
    val total = mes.flatMapLatest(dao::totalLancado)
    val pago = mes.flatMapLatest(dao::totalPago)
    val frequentes = mes.flatMapLatest(dao::frequentes)
    val recentes = dao.recentes()
    val alertas = calendario().flatMapLatest { dao.recorrencias(datasDoPeriodo("Semana", it)) }
    private val filtro = combine(periodo, calendario()) { p, hoje -> datasDoPeriodo(p, hoje) to (p == "Todos") }
    val historico = filtro.flatMapLatest { (datas, todos) -> if (todos) dao.observar() else dao.historico(datas) }
    val grafico = filtro.flatMapLatest { (datas, todos) -> if (todos) dao.graficoCompleto() else dao.grafico(datas) }

    fun salvarLimite(valor: Double) {
        preferencias.salvar(valor)
        limite.value = valor
    }

    suspend fun registrar(gasto: Gasto, quantidade: Int, primeira: String?) {
        dao.registrar(gasto, quantidade, primeira)
        verificarAlertas(app)
    }
    suspend fun excluir(registro: GastoComParcelas) {
        dao.excluir(registro.gasto)
        registro.parcelas.forEach { cancelarLembrete(app, it) }
        verificarAlertas(app)
    }
    suspend fun pagar(parcela: Parcela): Boolean {
        val pago = dao.pagar(parcela.gastoId, parcela.numero, dataHoje()) == 1
        if (pago) cancelarLembrete(app, parcela)
        return pago
    }
}
