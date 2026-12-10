package br.edu.ifal.financeproject.financas

import br.edu.ifal.financeproject.dados.modelo.FormaPagamento
import br.edu.ifal.financeproject.dados.modelo.Gasto
import org.junit.Assert.*
import org.junit.Test

class AnaliseFinanceiraTest {
    @Test fun recorrenciaNotificaAoCruzarLimiarEPermiteNovoCiclo() {
        val lazer = setOf("Lazer")
        val ambas = setOf("Lazer", "Outros")
        assertEquals(lazer, categoriasParaNotificar(lazer, emptySet()))
        assertTrue(categoriasParaNotificar(lazer, lazer).isEmpty())
        assertEquals(setOf("Outros"), categoriasParaNotificar(ambas, lazer))
        val rearmadas = ambas.intersect(emptySet())
        assertEquals(lazer, categoriasParaNotificar(lazer, rearmadas))
    }

    @Test fun datasPrecisamExistirEEstarNoFormatoCompleto() {
        assertNotNull(interpretarData("29/02/2024"))
        listOf("29/02/2026", "31/04/2026", "1/1/2026", "26/10/2026abc", "")
            .forEach { assertNull(it, interpretarData(it)) }
    }

    @Test fun janelasRespeitamViradaDoMes() {
        val hoje = java.util.Calendar.getInstance().apply { set(2026, 0, 2) }
        assertEquals(listOf("02/01/2026", "01/01/2026"), datasDoPeriodo("Mês", hoje))
        assertEquals("27/12/2025", datasDoPeriodo("Semana", hoje).last())
        assertEquals("05/01/2026", datasDoPeriodo("Vencimentos", hoje).last())
    }
}
