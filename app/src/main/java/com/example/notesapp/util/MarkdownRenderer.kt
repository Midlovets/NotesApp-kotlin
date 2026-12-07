package com.example.notesapp.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp

/**
 * Renders the lightweight markdown produced by [MarkdownFormatting] (bold,
 * italic, underline, H1-H3, bullet/numbered/dash lists) into styled text,
 * so formatted notes look right outside of the raw editor.
 */
object MarkdownRenderer {

    private val inlineRegex = Regex("(\\*\\*.+?\\*\\*|__.+?__|_.+?_)")

    fun render(raw: String): AnnotatedString = buildAnnotatedString {
        val lines = raw.split("\n")
        lines.forEachIndexed { index, lineRaw ->
            var line = lineRaw
            var headerSize = 0f
            when {
                line.startsWith("### ") -> { headerSize = 18f; line = line.removePrefix("### ") }
                line.startsWith("## ") -> { headerSize = 21f; line = line.removePrefix("## ") }
                line.startsWith("# ") -> { headerSize = 25f; line = line.removePrefix("# ") }
            }
            val isListItem = line.startsWith("- ") || line.startsWith("* ")
            val numberedMatch = Regex("^(\\d+)\\. (.*)").matchEntire(line)
            val bullet = when {
                line.startsWith("- ") -> "— "
                line.startsWith("* ") -> "• "
                numberedMatch != null -> "${numberedMatch.groupValues[1]}. "
                else -> ""
            }
            val content = when {
                isListItem -> line.substring(2)
                numberedMatch != null -> numberedMatch.groupValues[2]
                else -> line
            }

            if (bullet.isNotEmpty()) append(bullet)

            if (headerSize > 0f) {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold, fontSize = headerSize.sp)) {
                    appendInline(content)
                }
            } else {
                appendInline(content)
            }

            if (index != lines.lastIndex) append("\n")
        }
    }

    /** Strips markdown markers to plain text, for compact previews (note list cards). */
    fun toPlainText(raw: String): String {
        return raw
            .replace(Regex("\\*\\*(.+?)\\*\\*"), "$1")
            .replace(Regex("__(.+?)__"), "$1")
            .replace(Regex("_(.+?)_"), "$1")
            .replace(Regex("(?m)^#{1,3} "), "")
            .replace(Regex("(?m)^[-*] "), "")
            .replace(Regex("(?m)^\\d+\\. "), "")
    }

    private fun AnnotatedString.Builder.appendInline(text: String) {
        var cursor = 0
        for (match in inlineRegex.findAll(text)) {
            if (match.range.first > cursor) {
                append(text.substring(cursor, match.range.first))
            }
            val token = match.value
            when {
                token.startsWith("**") -> withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                    append(token.removePrefix("**").removeSuffix("**"))
                }
                token.startsWith("__") -> withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) {
                    append(token.removePrefix("__").removeSuffix("__"))
                }
                token.startsWith("_") -> withStyle(SpanStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)) {
                    append(token.removePrefix("_").removeSuffix("_"))
                }
            }
            cursor = match.range.last + 1
        }
        if (cursor < text.length) {
            append(text.substring(cursor))
        }
    }
}
