package br.edu.ifal.financeproject.notificacoes

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.room.withTransaction
import br.edu.ifal.financeproject.R
import br.edu.ifal.financeproject.MainActivity
import br.edu.ifal.financeproject.dados.banco.AppDataBase
import br.edu.ifal.financeproject.dados.modelo.Parcela
import br.edu.ifal.financeproject.financas.AlertaRecorrencia
import br.edu.ifal.financeproject.financas.datasDoPeriodo
import br.edu.ifal.financeproject.financas.categoriasParaNotificar
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private const val CANAL_ALERTAS = "alertas_acolhedores"
private const val ID_ALERTA_RECORRENTE = 14
private const val PREFS_ALERTAS = "alertas_notificados"
private const val CATEGORIAS_ATIVAS = "categorias_ativas"
private val verificacaoMutex = Mutex()

fun configurarCanalDeAlertas(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

    val canal = NotificationChannel(
        CANAL_ALERTAS,
        "Lembretes acolhedores",
        NotificationManager.IMPORTANCE_DEFAULT
    ).apply {
        description = "Lembretes para revisar gastos e parcelas com calma."
    }
    context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
}

fun notificacoesPermitidas(context: Context): Boolean =
    NotificationManagerCompat.from(context).areNotificationsEnabled() &&
        (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED) &&
        (Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
            context.getSystemService(NotificationManager::class.java)
                .getNotificationChannel(CANAL_ALERTAS)?.importance != NotificationManager.IMPORTANCE_NONE)

private fun abrirApp(context: Context): PendingIntent = PendingIntent.getActivity(
    context, 0, Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
    }, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
)

private fun enviarAlertaAcolhedor(context: Context, alertas: List<AlertaRecorrencia>) {

    val resumo = alertas.joinToString(separator = " | ") {
        "${it.categoria}: ${it.quantidade} registros"
    }

    val mensagem = if (alertas.size == 1) {
        "Percebemos ${alertas.first().quantidade} registros em ${alertas.first().categoria}. Que tal revisar com calma?"
    } else {
        "Algumas categorias aparecem com frequência. Que tal olhar seus registros com calma?"
    }

    val notificacao = NotificationCompat.Builder(context, CANAL_ALERTAS)
        .setSmallIcon(R.drawable.ic_notificacao)
        .setContentIntent(abrirApp(context))
        .setContentTitle("Um lembrete para você")
        .setContentText(mensagem)
        .setStyle(
            NotificationCompat.BigTextStyle()
                .bigText("$mensagem\n$resumo")
        )
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setAutoCancel(true)
        .build()

    NotificationManagerCompat.from(context)
        .notify(ID_ALERTA_RECORRENTE, notificacao)
}

private const val ID_PARCELA = 19
private fun etiqueta(parcela: Parcela) = "parcela-${parcela.gastoId}-${parcela.numero}"

fun cancelarLembrete(context: Context, parcela: Parcela) {
    NotificationManagerCompat.from(context).cancel(etiqueta(parcela), ID_PARCELA)
}

suspend fun verificarAlertas(context: Context) = verificacaoMutex.withLock {
    configurarCanalDeAlertas(context)
    val banco = AppDataBase.getDatabase(context)
    val dao = banco.gastoDao()
    val alertas = dao.recorrencias(datasDoPeriodo("Semana")).first()
    val atuais = alertas.map { it.categoria }.toSet()
    val preferencias = context.getSharedPreferences(PREFS_ALERTAS, Context.MODE_PRIVATE)
    val anteriores = preferencias.getStringSet(CATEGORIAS_ATIVAS, emptySet()).orEmpty().toSet()
    val aindaAtivas = anteriores.intersect(atuais)
    if (aindaAtivas != anteriores) {
        preferencias.edit().putStringSet(CATEGORIAS_ATIVAS, aindaAtivas).apply()
    }
    if (atuais.isEmpty()) NotificationManagerCompat.from(context).cancel(ID_ALERTA_RECORRENTE)
    if (!notificacoesPermitidas(context)) return@withLock
    try {
        // Uma notificação por categoria enquanto ela permanecer acima do limiar.
        if (categoriasParaNotificar(atuais, aindaAtivas).isNotEmpty()) {
            enviarAlertaAcolhedor(context, alertas)
            preferencias.edit().putStringSet(CATEGORIAS_ATIVAS, atuais).apply()
        }
        val datas = datasDoPeriodo("Vencimentos")
        for ((parcela, titulo) in dao.lembretes(datas)) {
            val dias = datas.indexOf(parcela.vencimento)
            val quando = when (dias) {
                0 -> "hoje"
                1 -> "amanhã"
                else -> "em $dias dias"
            }
            val mensagem = "Oi! Sua parcela ${parcela.numero} de $titulo vence $quando. " +
                "Quando puder, é só registrar o pagamento."
            val aviso = NotificationCompat.Builder(context, CANAL_ALERTAS)
                .setSmallIcon(R.drawable.ic_notificacao)
                .setContentIntent(abrirApp(context))
                .setContentTitle("Lembrete de parcela")
                .setContentText(mensagem)
                .setStyle(NotificationCompat.BigTextStyle().bigText(mensagem))
                .setOnlyAlertOnce(true)
                .setAutoCancel(true)
                .build()
            banco.withTransaction {
                if (banco.gastoDao().marcarLembrete(parcela.gastoId, parcela.numero) == 1) {
                    NotificationManagerCompat.from(context).notify(etiqueta(parcela), ID_PARCELA, aviso)
                }
            }
        }
    } catch (_: SecurityException) {
        // A permissão pode mudar enquanto o lembrete está sendo enviado.
    }
}
