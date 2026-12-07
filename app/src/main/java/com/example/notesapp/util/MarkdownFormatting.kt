package com.example.notesapp.util

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

/**
 * Lightweight text-formatting helpers for the note editor's formatting toolbar
 * (bold / italic / underline / headers / lists), mirroring the formatting
 * options the original web app's rich-text toolbar offered.
 *
 * Formatting is stored as plain markdown-like markers directly in the note
 * text (**bold**, _italic_, __underline__, # H1 / ## H2 / ### H3, "- ", "* ",
 * "1. " list prefixes), so it survives without needing a custom rich-text
 * widget.
 */
object MarkdownFormatting {

    /** Wrap the current selection with [prefix] / [suffix] (inserted around the cursor if nothing is selected). */
    fun wrapSelection(value: TextFieldValue, prefix: String, suffix: String = prefix): TextFieldValue {
        val start = value.selection.min
        val end = value.selection.max
        val text = value.text
        val before = text.substring(0, start)
        val selected = text.substring(start, end)
        val after = text.substring(end)

        val newText = before + prefix + selected + suffix + after
        val newSelection = if (selected.isEmpty()) {
            val pos = start + prefix.length
            TextRange(pos, pos)
        } else {
            TextRange(start + prefix.length, start + prefix.length + selected.length)
        }
        return value.copy(text = newText, selection = newSelection)
    }

    /** Insert [prefix] at the start of every line touched by the current selection (used for headers & lists). */
    fun prefixLines(value: TextFieldValue, prefix: String, numbered: Boolean = false): TextFieldValue {
        val text = value.text
        val start = value.selection.min
        val end = value.selection.max

        var lineStart = text.lastIndexOf('\n', (start - 1).coerceAtLeast(0)).let { if (it == -1) 0 else it + 1 }
        if (start == 0) lineStart = 0
        var lineEnd = text.indexOf('\n', end).let { if (it == -1) text.length else it }

        val block = text.substring(lineStart, lineEnd)
        val lines = block.split("\n")
        var counter = 1
        val newLines = lines.map { line ->
            val marker = if (numbered) "${counter++}. " else prefix
            if (line.startsWith(marker)) line else marker + line
        }
        val newBlock = newLines.joinToString("\n")

        val newText = text.substring(0, lineStart) + newBlock + text.substring(lineEnd)
        val delta = newBlock.length - block.length
        return value.copy(text = newText, selection = TextRange(end + delta, end + delta))
    }

    /** Strip all markdown-style formatting markers from the selection (or the whole text if nothing is selected). */
    fun clearFormatting(value: TextFieldValue): TextFieldValue {
        val start = value.selection.min
        val end = value.selection.max
        val text = value.text
        val hasSelection = start != end
        val rangeStart = if (hasSelection) start else 0
        val rangeEnd = if (hasSelection) end else text.length

        val target = text.substring(rangeStart, rangeEnd)
        val cleaned = target
            .replace(Regex("\\*\\*(.+?)\\*\\*"), "$1")
            .replace(Regex("__(.+?)__"), "$1")
            .replace(Regex("_(.+?)_"), "$1")
            .replace(Regex("(?m)^#{1,3} "), "")
            .replace(Regex("(?m)^[-*] "), "")
            .replace(Regex("(?m)^\\d+\\. "), "")

        val newText = text.substring(0, rangeStart) + cleaned + text.substring(rangeEnd)
        val newEnd = rangeStart + cleaned.length
        return value.copy(text = newText, selection = TextRange(newEnd, newEnd))
    }
}
