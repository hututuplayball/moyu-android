package com.moyu.reader.book

import java.io.InputStream

/** Reads a plain-text novel: decode, split into paragraphs and mark chapter headings. */
object TxtParser {
    private const val MAX_BYTES = 64L * 1024 * 1024
    private const val MAX_PARAGRAPH_CHARS = 2400
    private const val MAX_HEADING_CHARS = 45
    private const val MAX_TITLE_CHARS = 40
    private const val SPLIT_CHARS = 1200
    private const val SPLIT_MIN_CHARS = 400
    private const val CONTENTS_MIN_ENTRIES = 3

    /** "第一章 …", "序章", "Chapter 1" and friends, as long as the whole line stays short. */
    private val HEADING = Regex(
        "^(第\\s*[0-9〇零一二三四五六七八九十百千万两]+\\s*[章节卷回部集][^，。！？]{0,24}|" +
            "(序章|楔子|引子|前言|后记|尾声|终章|番外)[^，。！？]{0,20}|" +
            "chapter\\s+\\d+[^，。！？]{0,24})$",
        RegexOption.IGNORE_CASE,
    )

    fun read(input: InputStream): TextDocument {
        val text = TextEncoding.decode(Streams.readCapped(input, MAX_BYTES, "这本书"))
        val lines = text.replace("\r\n", "\n").replace('\r', '\n').split('\n').map { it.trim() }
        val headings = lines.map { it.isNotEmpty() && isHeading(it) }
        val contents = contentsLines(lines, headings)
        val paragraphs = ArrayList<TextParagraph>()
        val chapters = ArrayList<TextChapter>()
        lines.forEachIndexed { index, line ->
            if (line.isEmpty()) return@forEachIndexed
            // A contents page looks exactly like a row of chapters; only the ones with prose after
            // them may open a chapter.
            val heading = headings[index] && !contents[index]
            if (heading) chapters += TextChapter(line.take(MAX_TITLE_CHARS), paragraphs.size)
            if (line.length <= MAX_PARAGRAPH_CHARS) {
                paragraphs += TextParagraph(line, title = heading, chapterStart = heading)
            } else {
                // A wall of text with no line breaks would become one unbreakable page.
                splitLongLine(line).forEach { paragraphs += TextParagraph(it) }
            }
        }
        return TextDocument.of(paragraphs, chapters)
    }

    /**
     * A table of contents is a row of heading-shaped lines with no prose after any of them; a real
     * chapter always has text under it. Those lines stay readable as body text but must not open
     * chapters, or the book's own contents page would outnumber its chapters. Three in a row are
     * required so a lone volume line above a chapter, or a heading the file ends on, still counts.
     */
    private fun contentsLines(lines: List<String>, headings: List<Boolean>): BooleanArray {
        val contents = BooleanArray(lines.size)
        var index = 0
        while (index < lines.size) {
            if (!headings[index] || hasProseAfter(lines, headings, index)) {
                index++
                continue
            }
            var end = index
            var entries = 0
            var scan = index
            while (scan < lines.size) {
                if (lines[scan].isEmpty()) {
                    scan++
                    continue
                }
                if (!headings[scan] || hasProseAfter(lines, headings, scan)) break
                entries++
                end = scan
                scan++
            }
            if (entries >= CONTENTS_MIN_ENTRIES) for (line in index..end) contents[line] = true
            index = maxOf(scan, index + 1)
        }
        return contents
    }

    private fun hasProseAfter(lines: List<String>, headings: List<Boolean>, index: Int): Boolean {
        var next = index + 1
        while (next < lines.size && lines[next].isEmpty()) next++
        return next < lines.size && !headings[next]
    }

    private fun isHeading(line: String): Boolean = line.length <= MAX_HEADING_CHARS && HEADING.matches(line)

    /** Breaks an oversized block at sentence enders, so lines never exceed [SPLIT_CHARS] by much. */
    private fun splitLongLine(line: String): List<String> {
        val parts = ArrayList<String>()
        var start = 0
        while (start < line.length) {
            var end = minOf(start + SPLIT_CHARS, line.length)
            if (end < line.length) {
                val boundary = line.lastIndexOfAny(charArrayOf('。', '！', '？', '…', '；'), end)
                if (boundary > start + SPLIT_MIN_CHARS) end = boundary + 1
            }
            parts += line.substring(start, end)
            start = end
        }
        return parts
    }
}
