package com.moyu.reader.book

/**
 * The one rule for "this line opens a chapter", shared by TXT, the PDF text view and EPUB, so the
 * same book gets the same chapters whichever format it arrives in.
 */
object ChapterHeading {
    /** Longest a line may be and still be a heading; body text that merely opens like one runs on. */
    const val MAX_CHARS = 45

    /** What a chapter line may start with. Nothing else about the line is assumed. */
    val OPENER: Regex = Regex(
        "^(第\\s*[0-9〇零一二三四五六七八九十百千万两]+\\s*[章节卷回部集篇]|" +
            "(?:序章|序言|引言|引子|楔子|前言|后记|尾声|终章|番外)|" +
            "(?:chapter|part|book)\\s+[0-9ivxl]+)",
        RegexOption.IGNORE_CASE,
    )

    /** A heading names itself; a sentence that starts like one is body text. */
    private val SENTENCE = Regex("[，。！？；;!?]")

    fun matches(line: String): Boolean =
        line.length <= MAX_CHARS && OPENER.containsMatchIn(line) && !SENTENCE.containsMatchIn(line)
}
