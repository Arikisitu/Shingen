package tachiyomi.domain.chapter.service

import io.kotest.matchers.ints.shouldBeLessThan
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import tachiyomi.domain.chapter.model.Chapter
import tachiyomi.domain.manga.model.Manga
import kotlin.system.measureTimeMillis

class ChapterSortTest {

    private fun chapter(name: String, number: Double, order: Long = 0L) = Chapter.create().copy(
        id = order,
        name = name,
        chapterNumber = number,
        sourceOrder = order,
    )

    @Test
    fun `naturalCompare orders chapter numbers and decimals naturally`() {
        val names = listOf(
            "Chapter 100 Part 2",
            "Chapter 10.10",
            "Chapter 2",
            "Chapter 10.5",
            "Chapter 10",
            "Chapter 1",
            "Chapter 100 Part 1",
        )
        val sorted = names.sortedWith(::naturalCompare)
        sorted shouldBe listOf(
            "Chapter 1",
            "Chapter 2",
            "Chapter 10",
            "Chapter 10.5",
            "Chapter 10.10",
            "Chapter 100 Part 1",
            "Chapter 100 Part 2",
        )
    }

    @Test
    fun `getChapterSort handles 10000 chapters quickly`() {
        val manga = Manga.create().copy(
            chapterFlags = Manga.CHAPTER_SORTING_NUMBER or Manga.CHAPTER_SORT_ASC,
        )
        val chapters = (10000 downTo 1).map { i ->
            chapter("Chapter $i", i.toDouble(), i.toLong())
        }
        val elapsedMs = measureTimeMillis {
            val sorted = chapters.sortedWith(getChapterSort(manga, sortDescending = false))
            sorted.first().chapterNumber shouldBe 1.0
            sorted.last().chapterNumber shouldBe 10000.0
        }
        elapsedMs.toInt() shouldBeLessThan 1000
    }
}
