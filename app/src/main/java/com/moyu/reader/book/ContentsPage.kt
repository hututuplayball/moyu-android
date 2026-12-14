package com.moyu.reader.book

/**
 * A table of contents is a row of heading-shaped lines with no prose after any of them; a real
 * chapter always has text under it. Those lines stay readable as body text but must not open
 * chapters, or the book's own contents page would outnumber its chapters. Three in a row are
 * required so a lone volume line above a chapter, or a heading the file ends on, still counts.
 */
object ContentsPage {
    private const val MIN_ENTRIES = 3

    /** Marks the lines of every contents page in [lines]; [headings] says which lines look like one. */
    fun lines(lines: List<String>, headings: List<Boolean>): BooleanArray {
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
            if (entries >= MIN_ENTRIES) for (line in index..end) contents[line] = true
            index = maxOf(scan, index + 1)
        }
        return contents
    }

    private fun hasProseAfter(lines: List<String>, headings: List<Boolean>, index: Int): Boolean {
        var next = index + 1
        while (next < lines.size && lines[next].isEmpty()) next++
        return next < lines.size && !headings[next]
    }
}
