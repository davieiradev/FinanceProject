package br.edu.ifal.financeproject.ui.screen


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.ifal.financeproject.api.CryptoRetrofitClient
import br.edu.ifal.financeproject.db.AppDataBase
import br.edu.ifal.financeproject.db.DespesaDao
import br.edu.ifal.financeproject.db.DicaFinanceiraDao
import br.edu.ifal.financeproject.db.DividaDao
import br.edu.ifal.financeproject.db.LimitePreferencias
import br.edu.ifal.financeproject.api.CryptoRetrofitClient
import br.edu.ifal.financeproject.repository.CriptoRepository
import br.edu.ifal.financeproject.repository.DespesaRepository
import br.edu.ifal.financeproject.repository.DividaRepository
import br.edu.ifal.financeproject.ui.theme.FinanceProjectTheme
import br.edu.ifal.financeproject.viewmodel.CarteiraCriptoViewModel
import br.edu.ifal.financeproject.viewmodel.CarteiraCriptoViewModelFactory
import br.edu.ifal.financeproject.ui.carteira.CarteiraCriptoViewModel
import br.edu.ifal.financeproject.ui.carteira.CarteiraCriptoViewModelFactory
import br.edu.ifal.financeproject.ui.carteira.TelaCarteiraCripto
import br.edu.ifal.financeproject.ui.mercado.MercadoCriptoViewModel
import br.edu.ifal.financeproject.ui.mercado.MercadoCriptoViewModelFactory
import br.edu.ifal.financeproject.ui.mercado.TelaMercadoCripto
import br.edu.ifal.financeproject.viewmodel.DicasFinanceirasViewModel
import br.edu.ifal.financeproject.viewmodel.DicasFinanceirasViewModelFactory
import br.edu.ifal.financeproject.viewmodel.InflacaoIpcaViewModel
import br.edu.ifal.financeproject.viewmodel.MercadoCriptoViewModel
import br.edu.ifal.financeproject.viewmodel.MercadoCriptoViewModelFactory
import br.edu.ifal.financeproject.viewmodel.ResumoViewModel
import kotlinx.coroutines.delay

enum class Aba(val titulo: String, val icone: ImageVector) {
    RESUMO("Resumo", Icons.Filled.Home),
    INDICADORES("Economia", Icons.Filled.Info),
    MERCADO_CRIPTO("Mercado", Icons.Filled.List),
    CARTEIRA_CRIPTO("Carteira", Icons.Filled.Add),
    DICAS_FINANCEIRAS("Dicas", Icons.Filled.Lightbulb)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDataBase.getDatabase(applicationContext)
        val despesaDao = database.despesaDao()
        val dividaDao = database.dividaDao()
        val criptoRepository = CriptoRepository(
            carteiraDao = database.carteiraCriptoDao(),
            cotacaoDao = database.cotacaoCriptoDao(),
            api = CryptoRetrofitClient.api
        )
        val dicaFinanceiraDao = database.dicaFinanceiraDao()
        val preferencias = LimitePreferencias(applicationContext)

        setContent {
            FinanceProjectTheme {
                FluxoFinanceApp(
                    despesaDao,
                    dividaDao,
                    preferencias,
                    criptoRepository,
                    dicaFinanceiraDao
                )
            }
        }
    }
}

@Composable
fun FluxoFinanceApp(
    despesaDao: DespesaDao,
    dividaDao: DividaDao,
    preferencias: LimitePreferencias,
    criptoRepository: CriptoRepository,
    dicaFinanceiraDao: DicaFinanceiraDao
) {
    var limite by remember { mutableStateOf(preferencias.ler()) }
    var abaAtual by rememberSaveable { mutableStateOf(Aba.RESUMO) }
    var mostrandoIpca by rememberSaveable { mutableStateOf(false) }
    val snackbarState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val mercadoViewModel: MercadoCriptoViewModel = viewModel(
        factory = MercadoCriptoViewModelFactory(criptoRepository)
    )

    val carteiraViewModel: CarteiraCriptoViewModel = viewModel(
        factory = CarteiraCriptoViewModelFactory(criptoRepository)
    )
    val dicasViewModel: DicasFinanceirasViewModel = viewModel(
        factory = DicasFinanceirasViewModelFactory(dicaFinanceiraDao)
    )

    val resumoViewModel: ResumoViewModel = viewModel {
        ResumoViewModel(
            DespesaRepository(despesaDao),
            DividaRepository(dividaDao)
        )
    }

    val estado by resumoViewModel.uiState.collectAsState()

    val despesas = estado.despesas
    val dividas = estado.dividas

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarState) },
        bottomBar = {
            NavigationBar {
                Aba.entries.forEach { aba ->
                    NavigationBarItem(
                        selected = abaAtual == aba,
                        onClick = {
                            abaAtual = aba
                            if (aba != Aba.INDICADORES) mostrandoIpca = false
                        },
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
                despesas = despesas,
                dividas = dividas,
                limite = limite,
                onSalvarLimite = { valor ->
                    preferencias.salvar(valor)
                    limite = valor
                },
                modifier = modifier
            )

            Aba.INDICADORES -> if (mostrandoIpca) {
                val ipcaViewModel: InflacaoIpcaViewModel = viewModel()
                TelaInflacaoIpca(
                    viewModel = ipcaViewModel,
                    onVoltar = { mostrandoIpca = false },
                    modifier = modifier
                )
            } else {
                TelaIndicadores(
                    modifier = modifier,
                    onAbrirIpca = { mostrandoIpca = true }
                )
            }

            Aba.MERCADO_CRIPTO -> TelaMercadoCripto(
                viewModel = mercadoViewModel,
                modifier = modifier
            )

            Aba.CARTEIRA_CRIPTO -> TelaCarteiraCripto(
                viewModel = carteiraViewModel,
                modifier = modifier
            )

            Aba.DICAS_FINANCEIRAS -> TelaDicasFinanceiras(
                viewModel = dicasViewModel,
                modifier = modifier
            )
        }
    }
}
