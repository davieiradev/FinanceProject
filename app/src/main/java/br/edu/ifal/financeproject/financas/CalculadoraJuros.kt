package br.edu.ifal.financeproject.financas

import java.math.BigDecimal
import java.math.RoundingMode

fun interpretarPorcentagem(texto: String): BigDecimal? {
    val normalizado = texto.trim().replace(',', '.')
    if (!normalizado.matches(Regex("(?:[0-9]+(?:\\.[0-9]{0,2})?|\\.[0-9]{1,2})"))) return null
    return normalizado.toBigDecimalOrNull()?.takeIf { it.signum() > 0 }
}

// A taxa é total sobre o preço original, não uma taxa mensal composta.
fun calcularJurosDaCompra(principal: Long, porcentagem: BigDecimal): Long? {
    if (principal <= 0 || porcentagem.signum() <= 0) return null
    return try {
        val juros = BigDecimal.valueOf(principal).multiply(porcentagem)
            .movePointLeft(2).setScale(0, RoundingMode.HALF_UP).longValueExact()
        juros.takeIf { it <= Long.MAX_VALUE - principal }
    } catch (_: ArithmeticException) {
        null
    }
}


enum class ModoJuros {
    COMPOSTOS_MENSAIS,
    TOTAL_DA_COMPRA
}

data class EvolucaoJuros(
    val mes: Int,
    val jurosDoMes: Double,
    val totalAcumulado: Double
)

data class ResultadoJuros(
    val valorInicial: Double,
    val taxaMensalPercentual: Double,
    val prazoMeses: Int,
    val total: Double,
    val totalJuros: Double,
    val evolucao: List<EvolucaoJuros>
)

data class ParcelaJurosTotal(
    val numero: Int,
    val valor: Double
)

data class ResultadoJurosTotal(
    val valorOriginal: Double,
    val taxaTotalPercentual: Double,
    val quantidadeParcelas: Int,
    val total: Double,
    val totalJuros: Double,
    val parcelas: List<ParcelaJurosTotal>
)

/**
 * Item #17: juros compostos mensais sem amortizacao.
 * Nao acessa o banco de dados.
 */
fun calcularJurosCompostos(
    valor: Double,
    taxaMensalPercentual: Double,
    prazoMeses: Int
): ResultadoJuros {
    require(valor.isFinite() && valor > 0.0) { "O valor deve ser maior que zero." }
    require(taxaMensalPercentual.isFinite() && taxaMensalPercentual > 0.0 && taxaMensalPercentual <= 20.0) {
        "A taxa mensal deve ser maior que 0% e de ate 20%."
    }
    require(prazoMeses in 1..60) { "O prazo deve ser de 1 a 60 meses." }

    val taxa = taxaMensalPercentual / 100.0
    var acumulado = valor
    val evolucao = (1..prazoMeses).map { mes ->
        val jurosMes = acumulado * taxa
        acumulado += jurosMes
        require(acumulado.isFinite()) { "Valor muito alto para simular." }
        EvolucaoJuros(mes, jurosMes, acumulado)
    }

    return ResultadoJuros(
        valorInicial = valor,
        taxaMensalPercentual = taxaMensalPercentual,
        prazoMeses = prazoMeses,
        total = acumulado,
        totalJuros = acumulado - valor,
        evolucao = evolucao
    )
}

/**
 * Item #22: taxa UNICA aplicada ao preco original, antes de dividir em parcelas.
 * A ultima parcela absorve os centavos restantes. Nao grava nada no Room.
 *
 * Ex.: R$ 100, 10% total, 3 parcelas => R$ 36,67 + 36,67 + 36,66.
 */
fun calcularJurosTotalDaCompra(
    valor: Double,
    taxaTotalPercentual: Double,
    quantidadeParcelas: Int
): ResultadoJurosTotal {
    require(valor.isFinite() && valor > 0.0) { "O valor deve ser maior que zero." }
    // O backlog #22 nao estabelece teto para a taxa total. Zero representa compra sem juros.
    require(taxaTotalPercentual.isFinite() && taxaTotalPercentual >= 0.0) {
        "A taxa total deve ser zero ou positiva."
    }
    // Limite escolhido para esta interface de simulacao; ajuste se o lancamento permitir mais parcelas.
    require(quantidadeParcelas in 1..60) { "Informe de 1 a 60 parcelas." }

    val valorOriginal = BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP)
    val fator = BigDecimal.ONE.add(BigDecimal.valueOf(taxaTotalPercentual).movePointLeft(2))
    val total = valorOriginal.multiply(fator).setScale(2, RoundingMode.HALF_UP)
    val centavos = try {
        total.movePointRight(2).longValueExact()
    } catch (_: ArithmeticException) {
        throw IllegalArgumentException("Valor muito alto para simular.")
    }
    require(centavos > 0L) { "O total deve ser maior que zero." }

    require(centavos >= quantidadeParcelas) { "Valor insuficiente para o numero de parcelas." }
    val centavosBase = centavos / quantidadeParcelas
    val centavosRestantes = centavos % quantidadeParcelas
    // Distribui os centavos restantes nas primeiras parcelas.
    // Assim a soma fica exata e a ultima pode ter 1 centavo a menos.
    val parcelas = (1..quantidadeParcelas).map { numero ->
        val centavosDaParcela = centavosBase + if (numero <= centavosRestantes) 1L else 0L
        ParcelaJurosTotal(numero, centavosDaParcela / 100.0)
    }

    return ResultadoJurosTotal(
        valorOriginal = valorOriginal.toDouble(),
        taxaTotalPercentual = taxaTotalPercentual,
        quantidadeParcelas = quantidadeParcelas,
        total = total.toDouble(),
        totalJuros = total.subtract(valorOriginal).toDouble(),
        parcelas = parcelas
    )
}