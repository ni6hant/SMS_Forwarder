package com.ni6hant.smsforwarder.domain

object PhoneNormalizer {
    fun normalize(input: String?): String {
        if (input.isNullOrBlank()) return ""
        // Keep leading +, strip other non-digits.
        val trimmed = input.trim()
        val hasPlus = trimmed.startsWith("+")
        val digits = trimmed.filter { it.isDigit() }
        return if (hasPlus) "+$digits" else digits
    }

    fun equalsNormalized(a: String?, b: String?): Boolean {
        val na = normalize(a)
        val nb = normalize(b)
        if (na.isBlank() || nb.isBlank()) return false
        // Compare by suffix to tolerate formatting/country code variations.
        val suffixLen = minOf(na.length, nb.length, 10)
        if (suffixLen < 7) return na == nb
        return na.takeLast(suffixLen) == nb.takeLast(suffixLen)
    }
}