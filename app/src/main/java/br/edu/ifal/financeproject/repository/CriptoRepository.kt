package br.edu.ifal.financeproject.repository

import android.database.sqlite.SQLiteException
import br.edu.ifal.financeproject.api.CryptoApiService
import br.edu.ifal.financeproject.db.CarteiraCriptoDao
import br.edu.ifal.financeproject.db.CotacaoCriptoDao
import br.edu.ifal.financeproject.domain.CotacaoCriptoEntity
import br.edu.ifal.financeproject.domain.CarteiraCripto
import com.google.gson.JsonParseException
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException

data class AtualizacaoCripto(
    val carregando: Boolean = true,
    val paresComFalha: Set<String> = emptySet(),
    val erroLocal: Boolean = false
)

class CriptoRepository(
    private val carteiraDao: CarteiraCriptoDao,
    private val cotacaoDao: CotacaoCriptoDao,
    private val api: CryptoApiService
) {
    private val inicializacao = Mutex()
    private val atualizacao = Mutex()
    private val _estadoAtualizacao = MutableStateFlow(AtualizacaoCripto())
    val estadoAtualizacao = _estadoAtualizacao.asStateFlow()

    fun observarCarteira() = carteiraDao.listarCarteira()
    fun observarCotacoes() = cotacaoDao.observarCotacoes()

    suspend fun inicializarCarteira() = inicializacao.withLock {
        if (carteiraDao.contarCriptomoedas() == 0) {
            carteiraDao.inserirTodas(
                listOf(
                    CarteiraCripto(
                        simbolo = "BTC", nome = "Bitcoin", quantidade = 0.002,
                        precoMedioCompra = 60000.0, cotacaoReferencia = 65000.0
                    ),
                    CarteiraCripto(
                        simbolo = "ETH", nome = "Ethereum", quantidade = 0.05,
                        precoMedioCompra = 3000.0, cotacaoReferencia = 3200.0
                    )
                )
            )
        }
    }

    suspend fun atualizarCotacoes() = atualizacao.withLock {
        val anterior = _estadoAtualizacao.value
        _estadoAtualizacao.value = anterior.copy(carregando = true)
        var resultado = anterior
        try {
            val pares = setOf("BTCUSDT", "ETHUSDT", "SOLUSDT")
            val cotacoes = pares.mapNotNull { buscarCotacao(it) }
            if (cotacoes.isNotEmpty()) cotacaoDao.salvarCotacoes(cotacoes)
            resultado = AtualizacaoCripto(
                carregando = false,
                paresComFalha = pares - cotacoes.map { it.simbolo }.toSet()
            )
        } catch (_: SQLiteException) {
            resultado = anterior.copy(erroLocal = true)
        } finally {
            _estadoAtualizacao.value = resultado.copy(carregando = false)
        }
    }

    private suspend fun buscarCotacao(par: String): CotacaoCriptoEntity? {
        val resposta = try {
            api.buscarCotacao(par)
        } catch (_: IOException) {
            return null
        } catch (_: HttpException) {
            return null
        } catch (_: JsonParseException) {
            return null
        }

        val precoTexto: String? = resposta.lastPrice
        val variacaoTexto: String? = resposta.priceChangePercent
        val preco = precoTexto?.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
        val variacao = variacaoTexto?.toDoubleOrNull()?.takeIf { it.isFinite() }
        if (resposta.symbol != par || preco == null || variacao == null) return null
        return CotacaoCriptoEntity(par, preco, variacao, System.currentTimeMillis())
    }
}
