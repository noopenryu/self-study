package com.space.fandroid.data.text

import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets

data class ParsedWikiLink(
    val slug: String,
    val anchor: String?,
)

object WikiLinkResolver {
    private val ARTICLE_PREFIXES = listOf(
        "selfstudy://article/",
        "vnoi://article/",
    )

    fun parseArticleUri(uri: String): ParsedWikiLink? {
        val trimmed = uri.trim()
        val matchedPrefix = ARTICLE_PREFIXES.firstOrNull { trimmed.startsWith(it) } ?: return null

        val remainder = trimmed.removePrefix(matchedPrefix)
        val hashIndex = remainder.indexOf('#')
        val rawPath = if (hashIndex >= 0) remainder.substring(0, hashIndex) else remainder
        val rawAnchor = if (hashIndex >= 0) remainder.substring(hashIndex + 1) else null

        val pathWithoutQuery = rawPath.substringBefore('?')
        val decodedSlug = decodePercent(pathWithoutQuery)
            .trimStart('/')
            .removeSuffix(".md")
            .trim('/')

        if (decodedSlug.isBlank()) return null

        val decodedAnchor = rawAnchor
            ?.let(::decodePercent)
            ?.takeIf { it.isNotBlank() }

        return ParsedWikiLink(
            slug = decodedSlug,
            anchor = decodedAnchor,
        )
    }

    fun parseVnoiUri(uri: String): ParsedWikiLink? = parseArticleUri(uri)

    private fun decodePercent(input: String): String {
        if ('%' !in input) return input
        val bytes = ByteArrayOutputStream(input.length)
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            if (ch == '%' && i + 2 < input.length) {
                val hi = input[i + 1].digitToIntOrNull(16)
                val lo = input[i + 2].digitToIntOrNull(16)
                if (hi != null && lo != null) {
                    bytes.write((hi shl 4) or lo)
                    i += 3
                    continue
                }
            }
            val utf8 = ch.toString().toByteArray(StandardCharsets.UTF_8)
            bytes.write(utf8)
            i++
        }
        return bytes.toString(StandardCharsets.UTF_8)
    }
}
