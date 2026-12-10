package br.edu.ifal.financeproject.financas

import java.math.BigDecimal
import org.junit.Assert.*
import org.junit.Test

class CalculadoraJurosTest {
    @Test fun interpretaTaxaComVirgulaOuPonto() {
        assertEquals(BigDecimal("2.50"), interpretarPorcentagem("2,50"))
        assertEquals(BigDecimal("2.50"), interpretarPorcentagem("2.50"))
        assertEquals(BigDecimal("0.5"), interpretarPorcentagem(",5"))
        listOf("", "0", "-2", "1,234", "2%", "1e2", "NaN", "2,,5").forEach {
            assertNull(it, interpretarPorcentagem(it))
        }
    }

    @Test fun taxaTotalDaCompraCalculaCentavosSemCapitalizacaoMensal() {
        assertEquals(1000L, calcularJurosDaCompra(10000, BigDecimal("10")))
        assertEquals(250L, calcularJurosDaCompra(10000, BigDecimal("2.50")))
        assertEquals(1L, calcularJurosDaCompra(10, BigDecimal("5")))
        assertNull(calcularJurosDaCompra(Long.MAX_VALUE, BigDecimal("10")))
    }

    @Test fun simuladorContinuaComJurosCompostosMensais() {
        val resultado = calcularJurosCompostos(100.0, 10.0, 2)
        assertEquals(121.0, resultado.total, 0.001)
        assertEquals(21.0, resultado.totalJuros, 0.001)
    }
}
