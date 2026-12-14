package com.moyu.reader.book

import java.io.InputStream

/** Reads a plain-text novel: decode, split into paragraphs and mark chapter headings. */
object TxtParser {
    private const val MAX_BYTES = 64L * 1024 * 1024
    private const val MAX_PARAGRAPH_CHARS = 2400
    private const val MAX_TITLE_CHARS = 40
    private const val SPLIT_CHARS = 1200
    private const val SPLIT_MIN_CHARS = 400

    fun read(input: InputStream): TextDocument {
        val text = TextEncoding.decode(Streams.readCapped(input, MAX_BYTES, "这本书"))
        val lines = text.replace("\r\n", "\n").replace('\r', '\n').split('\n').map { it.trim() }
        val headings = lines.map { it.isNotEmpty() && ChapterHeading.matches(it) }
        val contents = ContentsPage.lines(lines, headings)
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
