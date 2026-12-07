package br.edu.ifal.financeproject

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import br.edu.ifal.financeproject.db.AppDataBase
import br.edu.ifal.financeproject.domain.CotacaoCriptoEntity
import br.edu.ifal.financeproject.domain.Divida
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class MigracaoTest {
    @Test
    fun preservaCarteiraDaVersaoCincoEPersisteCotacoes() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val nome = "teste_cripto_v5"
        context.deleteDatabase(nome)
        context.openOrCreateDatabase(nome, 0, null).use { db ->
            db.execSQL("CREATE TABLE tabela_despesas (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, titulo TEXT NOT NULL, valor REAL NOT NULL, data TEXT NOT NULL, categoria TEXT NOT NULL)")
            db.execSQL("CREATE TABLE tabela_dividas (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, titulo TEXT NOT NULL, valor REAL NOT NULL, dataVencimento TEXT NOT NULL, paga INTEGER NOT NULL, categoria TEXT NOT NULL)")
            db.execSQL("CREATE TABLE tabela_carteira_cripto (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, simbolo TEXT NOT NULL, nome TEXT NOT NULL, quantidade REAL NOT NULL, precoMedioCompra REAL NOT NULL, cotacaoReferencia REAL NOT NULL)")
            db.execSQL("CREATE TABLE tabela_dicas_financeiras (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, titulo TEXT NOT NULL, categoria TEXT NOT NULL, descricao TEXT NOT NULL)")
            db.execSQL("INSERT INTO tabela_carteira_cripto VALUES (1, 'BTC', 'Bitcoin', 0.002, 60000.0, 65000.0)")
            db.version = 5
        }
        fun abrir() = Room.databaseBuilder(context, AppDataBase::class.java, nome)
            .addMigrations(AppDataBase.MIGRATION_5_6, AppDataBase.MIGRATION_6_7)
            .build()
        var banco = abrir()
        try {
            val posicao = banco.carteiraCriptoDao().listarCarteira().first().single()
            assertEquals("BTC", posicao.simbolo)
            assertEquals(0.002, posicao.quantidade, 0.000001)
            val cotacao = CotacaoCriptoEntity("BTCUSDT", 66000.0, 1.0, 1000)
            banco.cotacaoCriptoDao().salvarCotacoes(listOf(cotacao))
            banco.cotacaoCriptoDao().salvarCotacoes(listOf(cotacao.copy(preco = 67000.0)))
            banco.close()
            banco = abrir()
            val salva = banco.cotacaoCriptoDao().observarCotacoes().first().single()
            assertEquals(67000.0, salva.preco, 0.001)
        } finally {
            banco.close()
            context.deleteDatabase(nome)
        }
    }


    @Test
    fun preservaVersaoDoisComESemDividasEPermiteReabrir() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        for (temDividas in listOf(false, true)) {
            val nome = "teste_v2_$temDividas"
            context.deleteDatabase(nome)
            context.openOrCreateDatabase(nome, 0, null).use { db ->
                db.execSQL("CREATE TABLE tabela_despesas (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, titulo TEXT NOT NULL, valor REAL NOT NULL, data TEXT NOT NULL, categoria TEXT NOT NULL)")
                db.execSQL("INSERT INTO tabela_despesas VALUES (1, 'Mercado', 25.0, '26/10/2026', 'Alimentação')")
                if (temDividas) {
                    db.execSQL("CREATE TABLE tabela_dividas (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, titulo TEXT NOT NULL, valor REAL NOT NULL, dataVencimento TEXT NOT NULL, paga INTEGER NOT NULL)")
                    db.execSQL("INSERT INTO tabela_dividas VALUES (1, 'Cartão', 100.0, '01/11/2026', 0)")
                }
                db.version = 2
            }
            fun abrir() = Room.databaseBuilder(context, AppDataBase::class.java, nome)
                .addMigrations(
                    AppDataBase.MIGRATION_2_3,
                    AppDataBase.MIGRATION_3_4,
                    AppDataBase.MIGRATION_4_5,
                    AppDataBase.MIGRATION_5_6,
                    AppDataBase.MIGRATION_6_7
                ).build()
            var banco = abrir()
            try {
                assertEquals("Mercado", banco.despesaDao().listarTodas().first().single().titulo)
                if (temDividas) {
                    val antiga = banco.dividaDao().listarTodas().first().single()
                    assertEquals("Outros", antiga.categoria)
                    assertEquals(100.0, antiga.valor, 0.001)
                }
                banco.dividaDao().inserir(
                    Divida(
                        titulo = "Curso", valor = 50.0,
                        dataVencimento = "05/11/2026", categoria = "Educação"
                    )
                )
                banco.close()
                banco = abrir()
                val nova = banco.dividaDao().listarTodas().first().first { it.titulo == "Curso" }
                assertEquals("Educação", nova.categoria)
                banco.dividaDao().deletar(nova)
                assertEquals(if (temDividas) 1 else 0, banco.dividaDao().listarTodas().first().size)
            } finally {
                banco.close()
                context.deleteDatabase(nome)
            }
        }
    }

    @Test
    fun preservaDespesasDaVersaoUmComESemCategoria() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        for (temCategoria in listOf(false, true)) {
            val nome = "teste_migracao_$temCategoria"
            context.deleteDatabase(nome)
            context.openOrCreateDatabase(nome, 0, null).use { db ->
                val coluna = if (temCategoria) ", categoria TEXT NOT NULL" else ""
                db.execSQL("CREATE TABLE tabela_despesas (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, titulo TEXT NOT NULL, valor REAL NOT NULL, data TEXT NOT NULL$coluna)")
                val categoria = if (temCategoria) ", 'Lazer'" else ""
                db.execSQL("INSERT INTO tabela_despesas VALUES (1, 'Cinema', 30.0, '12/10/2026'$categoria)")
                db.version = 1
            }
            val banco = Room.databaseBuilder(context, AppDataBase::class.java, nome)
                .addMigrations(
                    AppDataBase.MIGRATION_1_2,
                    AppDataBase.MIGRATION_2_3,
                    AppDataBase.MIGRATION_3_4,
                    AppDataBase.MIGRATION_4_5,
                    AppDataBase.MIGRATION_5_6,
                    AppDataBase.MIGRATION_6_7
                ).build()
            try {
                val despesa = banco.despesaDao().listarTodas().first().single()
                assertEquals("Cinema", despesa.titulo)
                assertEquals(30.0, despesa.valor, 0.001)
                assertEquals(if (temCategoria) "Lazer" else "Outros", despesa.categoria)
            } finally {
                banco.close()
                context.deleteDatabase(nome)
            }
        }
    }
}
