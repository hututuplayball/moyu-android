package com.moyu.reader.book

/**
 * Turns a cached PDF extraction into the shared text-reader document. The PDF gives no table of
 * contents, so chapters are guessed from the paragraph openers a novel uses.
 */
object PdfTextBook {
    private const val MAX_TITLE_CHARS = 40

    fun document(entry: PdfTextCache.Entry): TextDocument {
        val texts = entry.paragraphs
        val headings = texts.map { ChapterHeading.matches(it) }
        // A PDF's contents page is a run of chapter-shaped lines with no prose under them, exactly
        // like the one a TXT novel carries.
        val contents = ContentsPage.lines(texts, headings)
        val chapters = ArrayList<TextChapter>()
        val paragraphs = texts.mapIndexed { index, text ->
            val heading = headings[index] && !contents[index]
            if (heading) chapters += TextChapter(text.take(MAX_TITLE_CHARS), index)
            TextParagraph(text, title = heading, chapterStart = heading)
        }
        return TextDocument.of(paragraphs, chapters)
    }
}
