package com.currencyfx.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

data class Currency(val code: String, val name: String)

val currencies = listOf(
    Currency("USD", "US dollar"),
    Currency("EUR", "Euro"),
    Currency("GBP", "Pound sterling"),
    Currency("JPY", "Japanese yen"),
)

/** Used when live rates can't be fetched. Units per 1 USD. */
val sampleRates = mapOf(
    "USD" to 1.0,
    "EUR" to 0.9205,
    "GBP" to 0.7862,
    "JPY" to 149.52,
)

sealed interface RatesState {
    data object Loading : RatesState
    data class Live(val rates: Map<String, Double>, val date: String) : RatesState
    data object Offline : RatesState
}

private val Muted = Color(0xFF5C5B57)
private val Teal = Color(0xFF0F766E)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Teal,
                    background = Color(0xFFF6F5F1),
                    surface = Color.White,
                ),
            ) {
                CurrencyFxApp()
            }
        }
    }
}

@Composable
fun CurrencyFxApp() {
    var tab by remember { mutableIntStateOf(0) }
    val ratesState by produceState<RatesState>(RatesState.Loading) {
        value = withContext(Dispatchers.IO) {
            runCatching { RatesApi.fetch(currencies.map { it.code }) }
                .fold(
                    onSuccess = { RatesState.Live(it.rates, it.date) },
                    onFailure = { RatesState.Offline },
                )
        }
    }

    // Use live rates when available; sample rates while loading or offline.
    val rates = (ratesState as? RatesState.Live)?.rates ?: sampleRates

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    icon = { Text("⇄") },
                    label = { Text("Convert") },
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    icon = { Text("≡") },
                    label = { Text("Rates") },
                )
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            if (tab == 0) {
                ConverterScreen(rates = rates, status = ratesState)
            } else {
                RatesScreen(rates = rates, status = ratesState)
            }
        }
    }
}

/** One line describing where the rates came from. */
fun statusText(state: RatesState): String = when (state) {
    RatesState.Loading -> "Loading live rates…"
    is RatesState.Live -> "Live rates, ECB date ${state.date}"
    RatesState.Offline -> "Offline: showing sample rates"
}

@Composable
fun ConverterScreen(rates: Map<String, Double>, status: RatesState) {
    var amountText by remember { mutableStateOf("1000") }
    var fromCode by remember { mutableStateOf("USD") }
    var toCode by remember { mutableStateOf("EUR") }

    val fromRate = rates[fromCode] ?: 1.0
    val toRate = rates[toCode] ?: 1.0
    val amount = amountText.toDoubleOrNull() ?: 0.0
    val rate = toRate / fromRate
    val result = amount * rate

    Column(
        Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text("CurrencyFX", fontSize = 20.sp, fontWeight = FontWeight.Bold)

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("You pay") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                CodePicker(label = "From", selected = fromCode) { fromCode = it }
                HorizontalDivider()
                Text("Recipient gets", fontSize = 13.sp, color = Muted)
                Text(
                    String.format(Locale.US, "%,.2f %s", result, toCode),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Teal,
                )
                CodePicker(label = "To", selected = toCode) { toCode = it }
            }
        }

        Text(
            String.format(Locale.US, "1 %s = %.4f %s", fromCode, rate, toCode),
            color = Muted,
        )
        Text(statusText(status), fontSize = 12.sp, color = Muted)
    }
}

@Composable
fun CodePicker(label: String, selected: String, onSelect: (String) -> Unit) {
    Column {
        Text(label, fontSize = 13.sp, color = Muted)
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            currencies.forEach { c ->
                FilterChip(
                    selected = c.code == selected,
                    onClick = { onSelect(c.code) },
                    label = { Text(c.code) },
                )
            }
        }
    }
}

@Composable
fun RatesScreen(rates: Map<String, Double>, status: RatesState) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Live rates", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Base currency: USD", color = Muted)
        Text(statusText(status), fontSize = 12.sp, color = Muted)

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth(),
        ) {
            LazyColumn {
                items(currencies) { c ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(c.code, fontWeight = FontWeight.SemiBold)
                            Text(c.name, fontSize = 13.sp, color = Muted)
                        }
                        Text(String.format(Locale.US, "%.4f", rates[c.code] ?: 0.0))
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}
