package com.example.ui_emoney.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import com.example.ui_emoney.data.AppDependencies
import java.text.DecimalFormat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.net.URL
import java.net.HttpURLConnection

object CurrencyManager {
    private var usdRate: Double = 1.0 / 25400.0
    private var eurRate: Double = 1.0 / 27500.0

    /**
     * Converts the input amount (assumed to be in VND from backend)
     * to the target currency.
     */
    fun convert(amountVnd: Double, targetCurrency: String): Double {
        return when (targetCurrency) {
            "USD" -> amountVnd * usdRate
            "EUR" -> amountVnd * eurRate
            else -> amountVnd
        }
    }

    /**
     * Formats the amount for display based on the selected currency.
     */
    fun format(amount: Long, currency: String): String {
        val converted = convert(amount.toDouble(), currency)
        return when (currency) {
            "USD" -> {
                val df = DecimalFormat("$#,##0.00")
                df.format(converted)
            }
            "EUR" -> {
                val df = DecimalFormat("€#,##0.00")
                df.format(converted)
            }
            else -> {
                val df = DecimalFormat("#,### ₫")
                df.format(converted)
            }
        }
    }

    @Composable
    fun formatWithState(amount: Long): String {
        val settingsStore = remember { AppDependencies.getSettingsStore() }
        val currency = settingsStore.currency.collectAsState(initial = "VND").value
        return format(amount, currency)
    }

    fun fetchExchangeRates() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val url = URL("https://open.er-api.com/v6/latest/VND")
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 5000
                connection.readTimeout = 5000
                if (connection.responseCode == 200) {
                    val text = connection.inputStream.bufferedReader().use { it.readText() }
                    val json = com.google.gson.JsonParser.parseString(text).asJsonObject
                    if (json.get("result").asString == "success") {
                        val rates = json.getAsJsonObject("rates")
                        if (rates.has("USD")) {
                            usdRate = rates.get("USD").asDouble
                        }
                        if (rates.has("EUR")) {
                            eurRate = rates.get("EUR").asDouble
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
