package tachiyomi.domain.chapter.service

import tachiyomi.core.common.util.lang.compareToWithCollator
import tachiyomi.domain.chapter.model.Chapter
import tachiyomi.domain.manga.model.Manga

fun getChapterSort(
    manga: Manga,
    sortDescending: Boolean = manga.sortDescending(),
): (
    Chapter,
    Chapter,
) -> Int {
    return when (manga.sorting) {
        Manga.CHAPTER_SORTING_SOURCE -> when (sortDescending) {
            true -> { c1, c2 -> c1.sourceOrder.compareTo(c2.sourceOrder) }
            false -> { c1, c2 -> c2.sourceOrder.compareTo(c1.sourceOrder) }
        }
        Manga.CHAPTER_SORTING_NUMBER -> when (sortDescending) {
            true -> { c1, c2 ->
                val numCmp = c2.chapterNumber.compareTo(c1.chapterNumber)
                if (numCmp != 0) numCmp else naturalCompare(c2.name, c1.name)
            }
            false -> { c1, c2 ->
                val numCmp = c1.chapterNumber.compareTo(c2.chapterNumber)
                if (numCmp != 0) numCmp else naturalCompare(c1.name, c2.name)
            }
        }
        Manga.CHAPTER_SORTING_UPLOAD_DATE -> when (sortDescending) {
            true -> { c1, c2 ->
                val dateCmp = compareValues(c2.dateUpload, c1.dateUpload)
                if (dateCmp != 0) dateCmp else c1.sourceOrder.compareTo(c2.sourceOrder)
            }
            false -> { c1, c2 ->
                val dateCmp = compareValues(c1.dateUpload, c2.dateUpload)
                if (dateCmp != 0) dateCmp else c2.sourceOrder.compareTo(c1.sourceOrder)
            }
        }
        Manga.CHAPTER_SORTING_ALPHABET -> when (sortDescending) {
            true -> { c1, c2 -> naturalCompare(c2.name, c1.name) }
            false -> { c1, c2 -> naturalCompare(c1.name, c2.name) }
        }
        else -> throw NotImplementedError("Invalid chapter sorting method: ${manga.sorting}")
    }
}

/**
 * Natural alphanumeric comparison that orders embedded numbers numerically
 * (e.g. "Chapter 2" < "Chapter 10", "10.5" < "10.10") without losing leading-zero
 * or non-numeric distinctions.
 */
internal fun naturalCompare(a: String, b: String): Int {
    var i = 0
    var j = 0
    val lenA = a.length
    val lenB = b.length

    while (i < lenA && j < lenB) {
        val ca = a[i]
        val cb = b[j]

        if (ca.isDigit() && cb.isDigit()) {
            var numStartA = i
            while (i < lenA && a[i].isDigit()) i++
            var numStartB = j
            while (j < lenB && b[j].isDigit()) j++

            val segA = a.substring(numStartA, i).trimStart('0')
            val segB = b.substring(numStartB, j).trimStart('0')

            if (segA.length != segB.length) {
                return segA.length.compareTo(segB.length)
            }
            val cmp = segA.compareTo(segB)
            if (cmp != 0) return cmp

            val rawLenCmp = (i - numStartA).compareTo(j - numStartB)
            if (rawLenCmp != 0) return rawLenCmp
        } else {
            val charCmp = ca.lowercaseChar().compareTo(cb.lowercaseChar())
            if (charCmp != 0) return charCmp
            i++
            j++
        }
    }
    val lenCmp = (lenA - i).compareTo(lenB - j)
    return if (lenCmp != 0) lenCmp else a.compareToWithCollator(b)
}
