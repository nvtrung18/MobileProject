package com.example.myapplication.utils

fun onlyDigits(value: String): String = value.filter { it.isDigit() }

fun formatMoneyInput(rawDigits: String): String {
    val digits = onlyDigits(rawDigits).trimStart('0')
    if (digits.isEmpty()) return ""
    return digits.reversed()
        .chunked(3)
        .joinToString(".")
        .reversed()
}
