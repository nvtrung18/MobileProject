import os

path = r'd:\MobileProject\UI\app\src\main\java\com\example\myapplication\ui\components\AppData.kt'
with open(path, 'r', encoding='utf-8') as f:
    content = f.read()

# Replace imports
import_old = "import androidx.compose.ui.graphics.Color\nimport com.example.myapplication.ui.theme.*"
import_old_crlf = import_old.replace('\n', '\r\n')
import_new = "import androidx.compose.runtime.Composable\nimport androidx.compose.runtime.compositionLocalOf\nimport androidx.compose.ui.graphics.Color\nimport com.example.myapplication.ui.theme.*\n\nval LocalCurrency = compositionLocalOf { \"VND (₫)\" }"
content = content.replace(import_old, import_new).replace(import_old_crlf, import_new)

idx = content.find("@Composable\nfun formatCurrency")
if idx == -1:
    idx = content.find("@Composable\r\nfun formatCurrency")

if idx != -1:
    content = content[:idx] + """@Composable
fun formatCurrency(amount: Long): String {
    val currencyStr = LocalCurrency.current
    val symbol = currencyStr.substringAfter("(").substringBefore(")")
    val rate = when {
        currencyStr.contains("USD") -> 25000L
        currencyStr.contains("EUR") -> 27000L
        else -> 1L
    }
    val converted = amount / rate

    return when {
        converted >= 1_000_000_000 -> "${converted / 1_000_000_000}B $symbol"
        converted >= 1_000_000 -> {
            val m = converted / 1_000_000
            val r = (converted % 1_000_000) / 100_000
            if (r > 0) "${m}.${r}M $symbol" else "${m}M $symbol"
        }
        converted >= 1_000 -> "${converted / 1_000}K $symbol"
        else -> "$converted $symbol"
    }
}

@Composable
fun formatCurrencyFull(amount: Long): String {
    val currencyStr = LocalCurrency.current
    val symbol = currencyStr.substringAfter("(").substringBefore(")")
    val rate = when {
        currencyStr.contains("USD") -> 25000L
        currencyStr.contains("EUR") -> 27000L
        else -> 1L
    }
    val converted = amount / rate
    
    val formatted = String.format("%,d", converted).replace(',', '.')
    return if (symbol == "₫") "$formatted $symbol" else "$symbol$formatted"
}
"""

with open(path, 'w', encoding='utf-8') as f:
    f.write(content)
print("Updated AppData.kt")
