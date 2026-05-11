package com.example.myapplication.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import com.example.myapplication.data.AppDependencies
import java.text.DecimalFormat

object CurrencyManager {
    private const val VND_TO_USD_RATE = 25000.0

    /**
     * Converts the input amount (assumed to be in VND from backend)
     * to the target currency.
     */
    fun convert(amountVnd: Double, targetCurrency: String): Double {
        return if (targetCurrency == "USD") {
            amountVnd / VND_TO_USD_RATE
        } else {
            amountVnd
        }
    }

    /**
     * Formats the amount for display based on the selected currency.
     */
    fun format(amount: Long, currency: String): String {
        val converted = convert(amount.toDouble(), currency)
        return if (currency == "USD") {
            val df = DecimalFormat("$#,##0.00")
            df.format(converted)
        } else {
            val df = DecimalFormat("#,### ₫")
            df.format(converted)
        }
    }

    @Composable
    fun formatWithState(amount: Long): String {
        val settingsStore = remember { AppDependencies.getSettingsStore() }
        val currency = settingsStore.currency.collectAsState(initial = "VND").value
        return format(amount, currency)
    }
}
