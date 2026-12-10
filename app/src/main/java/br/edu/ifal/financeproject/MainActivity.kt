package br.edu.ifal.financeproject

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.ifal.financeproject.ui.viewmodel.*
import android.Manifest
import android.content.pm.PackageManager
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import br.edu.ifal.financeproject.notificacoes.configurarCanalDeAlertas
import br.edu.ifal.financeproject.notificacoes.notificacoesPermitidas
import br.edu.ifal.financeproject.notificacoes.verificarAlertas
import br.edu.ifal.financeproject.ui.telas.TelaEducacaoFinanceira
import br.edu.ifal.financeproject.ui.telas.TelaGastos
import br.edu.ifal.financeproject.ui.telas.TelaLancamento
import br.edu.ifal.financeproject.ui.telas.TelaResumo
import br.edu.ifal.financeproject.ui.theme.FinanceProjectTheme
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.launch

enum class Aba(val titulo: String, val icone: ImageVector) {
    RESUMO("Resumo", Icons.Filled.Home),
    GASTOS("Gastos", Icons.Filled.List),
    LANCAR("Lançar", Icons.Filled.Add),

    APRENDER("Aprender", Icons.Filled.Info)
}

class MainActivity : ComponentActivity() {
    private var podeNotificar by mutableStateOf(false)

    override fun onResume() {
        super.onResume()
        podeNotificar = notificacoesPermitidas(applicationContext)
        lifecycleScope.launch { verificarAlertas(applicationContext) }
    }

    private fun abrirConfiguracoesDeNotificacao() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))
        }
        startActivity(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configurarCanalDeAlertas(applicationContext)
        val verificacaoRecorrencias =
            PeriodicWorkRequestBuilder<VerificadorRecorrenciaWorker>(
                15, TimeUnit.MINUTES
            ).build()

        WorkManager.getInstance(applicationContext)
            .enqueueUniquePeriodicWork(
                "verificacao_recorrencias",
                ExistingPeriodicWorkPolicy.KEEP,
                verificacaoRecorrencias
            )
        podeNotificar = notificacoesPermitidas(applicationContext)
        val permissoes = getSharedPreferences("permissoes", MODE_PRIVATE)
        val pedirPermissaoNotificacoes = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { _ ->
            podeNotificar = notificacoesPermitidas(applicationContext)
            lifecycleScope.launch { verificarAlertas(applicationContext) }
        }
        val financas = ViewModelProvider(this)[FinancasViewModel::class.java]
        val aprender = ViewModelProvider(this)[AprenderViewModel::class.java]
        setContent {
            FinanceProjectTheme {
                FluxoFinanceApp(
                    financas, aprender,
                    notificacoesPermitidas = podeNotificar,
                    onSolicitarPermissaoDeNotificacao = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            ContextCompat.checkSelfPermission(
                                applicationContext,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            if (!permissoes.getBoolean("notificacao_solicitada", false) ||
                                shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {
                                permissoes.edit().putBoolean("notificacao_solicitada", true).apply()
                                pedirPermissaoNotificacoes.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else abrirConfiguracoesDeNotificacao()
                        } else {
                            abrirConfiguracoesDeNotificacao()
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun FluxoFinanceApp(
    financas: FinancasViewModel,
    aprender: AprenderViewModel,
    notificacoesPermitidas: Boolean,
    onSolicitarPermissaoDeNotificacao: () -> Unit
) {
    var dispensado by rememberSaveable { mutableStateOf<String?>(null) }
    var abaAtual by rememberSaveable { mutableStateOf(Aba.RESUMO) }
    val snackbarState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarState) },
        bottomBar = {
            NavigationBar {
                Aba.entries.forEach { aba ->
                    NavigationBarItem(
                        selected = abaAtual == aba,
                        onClick = { abaAtual = aba },
                        icon = { Icon(aba.icone, contentDescription = aba.titulo) },
                        label = { Text(aba.titulo) }
                    )
                }
            }
        }
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)

        when (abaAtual) {
            Aba.RESUMO -> TelaResumo(
                dispensado = dispensado,
                dispensar = { dispensado = it },
                gastos = financas.recentes.collectAsStateWithLifecycle(emptyList()).value,
                total = financas.total.collectAsStateWithLifecycle(0L).value,
                pago = financas.pago.collectAsStateWithLifecycle(0L).value,
                alertas = financas.alertas.collectAsStateWithLifecycle(emptyList()).value,
                limite = financas.limite.collectAsStateWithLifecycle().value,
                notificacoesPermitidas = notificacoesPermitidas,
                onSolicitarPermissaoDeNotificacao = onSolicitarPermissaoDeNotificacao,
                onSalvarLimite = financas::salvarLimite,
                modifier = modifier
            )

            Aba.GASTOS -> TelaGastos(
                filtrados = financas.historico.collectAsStateWithLifecycle(emptyList()).value,
                grafico = financas.grafico.collectAsStateWithLifecycle(emptyList()).value,
                periodoSelecionado = financas.periodo.collectAsStateWithLifecycle().value,
                selecionar = { financas.periodo.value = it },
                onExcluir = { gasto ->
                    scope.launch {
                        financas.excluir(gasto)
                        snackbarState.showSnackbar("Gasto excluído")
                    }
                },
                onPagar = { parcela ->
                    scope.launch {
                        if (financas.pagar(parcela)) {
                            snackbarState.showSnackbar("Pagamento registrado")
                        }
                    }
                },
                modifier = modifier
            )

            Aba.LANCAR -> TelaLancamento(
                categoriasMaisUsadas = financas.frequentes.collectAsStateWithLifecycle(emptyList()).value,
                onSalvar = { gasto, quantidade, primeira ->
                    financas.registrar(gasto, quantidade, primeira)
                    abaAtual = Aba.GASTOS
                    scope.launch { snackbarState.showSnackbar("Gasto salvo") }
                },
                modifier = modifier
            )

            Aba.APRENDER -> TelaEducacaoFinanceira(
                concluidas = aprender.concluidas.collectAsStateWithLifecycle(emptySet()).value,
                dicas = aprender.dicas.collectAsStateWithLifecycle(emptyList()).value,
                onConcluir = aprender::concluir,
                modifier = modifier
            )
        }
    }
}
