package com.space.fandroid.data.text

import java.text.Normalizer
import java.util.Locale

object VietnameseNormalizer {
    private val combiningMarksRegex = Regex("\\p{InCombiningDiacriticalMarks}+")
    private val nonAlnumRegex = Regex("[^a-z0-9]+")

    fun normalize(input: String): String {
        if (input.isBlank()) return ""
        val replacedD = input
            .replace('đ', 'd')
            .replace('Đ', 'D')
        val decomposed = Normalizer.normalize(replacedD, Normalizer.Form.NFD)
        val stripped = combiningMarksRegex.replace(decomposed, "")
        return stripped
            .lowercase(Locale.ROOT)
            .let { nonAlnumRegex.replace(it, " ") }
            .trim()
    }

    fun toFtsQuery(rawQuery: String): String? {
        val normalized = normalize(rawQuery)
        if (normalized.isEmpty()) return null
        val tokens = normalized
            .split(' ')
            .filter { it.isNotBlank() }
        if (tokens.isEmpty()) return null
        return tokens.joinToString(separator = " ") { "$it*" }
    }
}
