package br.edu.ifal.financeproject.ui.componentes.campos

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun CampoPorcentagem(rotulo: String, valor: String, aoAlterar: (String) -> Unit) {
    OutlinedTextField(
        value = valor,
        onValueChange = { entrada ->
            val normalizada = entrada.replace('.', ',')
            if (normalizada.matches(Regex("[0-9]*(,[0-9]{0,2})?"))) {
                aoAlterar(normalizada)
            }
        },
        label = { Text(rotulo) },
        suffix = { Text("%") },
        placeholder = { Text("0,00") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}
