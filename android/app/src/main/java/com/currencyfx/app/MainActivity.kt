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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

/** [usdRate] is units of this currency per 1 USD. Placeholder values; replace with a live rates source. */
data class Currency(val code: String, val name: String, val usdRate: Double)

val currencies = listOf(
    Currency("USD", "US dollar", 1.0),
    Currency("EUR", "Euro", 0.9205),
    Currency("GBP", "Pound sterling", 0.7862),
    Currency("JPY", "Japanese yen", 149.52),
    Currency("AED", "UAE dirham", 3.6725),
)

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
            if (tab == 0) ConverterScreen() else RatesScreen()
        }
    }
}

@Composable
fun ConverterScreen() {
    var amountText by remember { mutableStateOf("1000") }
    var fromCode by remember { mutableStateOf("USD") }
    var toCode by remember { mutableStateOf("EUR") }

    val from = currencies.first { it.code == fromCode }
    val to = currencies.first { it.code == toCode }
    val amount = amountText.toDoubleOrNull() ?: 0.0
    val rate = to.usdRate / from.usdRate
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
fun RatesScreen() {
    Column(
        Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Live rates", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Base currency: USD", color = Muted)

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
                        Text(String.format(Locale.US, "%.4f", c.usdRate))
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}
