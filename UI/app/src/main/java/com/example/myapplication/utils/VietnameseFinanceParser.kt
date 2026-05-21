package com.example.myapplication.utils

import java.text.Normalizer
import kotlin.math.pow

object VietnameseFinanceParser {
    private val millionUnits = setOf("trieu", "tr", "m", "mil", "cu", "chai")
    private val thousandUnits = setOf("nghin", "ngan", "k", "ca", "canh")
    private val hundredThousandUnits = setOf("lit", "liet", "loet", "l", "xi")
    private val moneyUnits = millionUnits + thousandUnits + hundredThousandUnits + setOf("d", "vnd", "dong")

    val financeKeywords = listOf(
        "an", "uong", "cafe", "ca phe", "tra sua", "com", "pho", "bun", "banh", "snack",
        "mua", "sam", "shopping", "shopee", "tiki", "lazada", "dien thoai", "laptop", "may tinh",
        "chi", "tra", "dong", "thanh toan", "chuyen khoan", "ck", "quẹt", "quet", "bill",
        "hoa don", "tien phong", "tien nha", "thue nha", "nha tro", "phong tro", "mat bang",
        "dien", "nuoc", "internet", "wifi", "cuoc", "gas", "rac", "netflix", "spotify",
        "xang", "grab", "taxi", "bus", "ve xe", "tau", "gui xe", "ship", "gojek", "be",
        "hoc", "hoc phi", "sach", "khoa hoc", "truong", "lop",
        "thuoc", "benh", "kham", "vien phi", "bao hiem", "y te",
        "game", "phim", "karaoke", "du lich", "di choi",
        "luong", "tien luong", "nhan luong", "thuong", "bonus", "thu nhap", "nhan tien",
        "duoc chuyen", "ban duoc", "freelance", "lam them", "job", "du an",
        "dau tu", "co phieu", "crypto", "lai", "lo", "vay", "no", "tra no",
        "tiet kiem", "ngan sach", "so du", "bao cao", "thong ke", "giao dich", "vi", "tai chinh",
        "muc tieu", "quy", "quet hoa don", "huong dan", "cach dung", "su dung app"
    )

    fun normalize(value: String): String =
        Normalizer.normalize(value.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .replace('đ', 'd')
            .replace('ð', 'd')
            .replace(Regex("\\s+"), " ")
            .trim()

    fun isFinanceScope(text: String): Boolean {
        val normalized = normalize(text)
        return financeKeywords.any { normalized.contains(it) } || parseAmount(text, requireMoneyHint = true) != null
    }

    fun parseAmount(rawText: String, requireMoneyHint: Boolean = false): Long? {
        val text = normalize(rawText).replace(',', '.')
        parseUnitAmount(text)?.let { return it }
        parseDongAmount(text)?.let { return it }
        if (!requireMoneyHint) parsePlainAmount(text)?.let { return it }
        return null
    }

    private fun parseUnitAmount(text: String): Long? {
        val unitPattern = (moneyUnits - setOf("d", "vnd", "dong")).joinToString("|") { Regex.escape(it) }
        val compact = Regex(
            """(?<![a-z0-9])(\d+(?:[.]\d+)?)\s*($unitPattern)(?:\s*(ruoi|r|le|phay)?\s*(\d{1,3}))?(?![a-z])""",
            RegexOption.IGNORE_CASE
        )

        compact.find(text)?.let { match ->
            val base = match.groupValues[1].toDoubleOrNull() ?: return null
            val unit = match.groupValues[2].lowercase()
            val halfWord = match.groupValues[3].isNotBlank()
            val tail = match.groupValues[4].takeIf { it.isNotBlank() }
            val multiplier = unitMultiplier(unit)
            val extra = when {
                halfWord && tail == null -> 0.5 * multiplier
                tail != null -> tailFraction(tail) * multiplier
                else -> 0.0
            }
            return (base * multiplier + extra).toLong().takeIf { it > 0 }
        }

        val half = Regex(
            """(?<![a-z0-9])(\d+)\s*($unitPattern)\s*(ruoi|r)(?![a-z])""",
            RegexOption.IGNORE_CASE
        )
        half.find(text)?.let { match ->
            val base = match.groupValues[1].toDoubleOrNull() ?: return null
            return ((base + 0.5) * unitMultiplier(match.groupValues[2].lowercase())).toLong()
        }

        return null
    }

    private fun parseDongAmount(text: String): Long? {
        val explicitDong = Regex("""(?<![a-z0-9])(\d{1,3}(?:[.]\d{3})+|\d{4,})\s*(d|vnd|dong)\b""")
        explicitDong.find(text)?.let { match ->
            return match.groupValues[1].replace(".", "").toLongOrNull()?.takeIf { it > 0 }
        }
        return null
    }

    private fun parsePlainAmount(text: String): Long? {
        val formatted = Regex("""(?<![a-z0-9])(\d{1,3}(?:[.]\d{3})+)(?![a-z0-9])""")
        formatted.find(text)?.let { match ->
            return match.groupValues[1].replace(".", "").toLongOrNull()?.takeIf { it > 0 }
        }

        val plain = Regex("""(?<![a-z0-9])(\d+)(?![a-z0-9])""").find(text)?.groupValues?.get(1)
            ?: return null
        val value = plain.toLongOrNull() ?: return null
        return when {
            value <= 0 -> null
            value < 1_000 -> value * 1_000
            else -> value
        }
    }

    private fun unitMultiplier(unit: String): Double = when (unit) {
        in millionUnits -> 1_000_000.0
        in thousandUnits -> 1_000.0
        in hundredThousandUnits -> 100_000.0
        else -> 1.0
    }

    private fun tailFraction(tail: String): Double {
        val numeric = tail.toDoubleOrNull() ?: return 0.0
        return numeric / 10.0.pow(tail.length)
    }
}
