package eu.kanade.presentation.manga.components

import eu.kanade.tachiyomi.data.download.model.Download
import eu.kanade.tachiyomi.ui.manga.ChapterList
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import tachiyomi.domain.chapter.model.Chapter

class ChapterListOptimizerTest {

    private fun item(id: Long, name: String, number: Double, scanlator: String? = null) = ChapterList.Item(
        chapter = Chapter.create().copy(
            id = id,
            name = name,
            chapterNumber = number,
            scanlator = scanlator,
        ),
        downloadState = Download.State.NOT_DOWNLOADED,
        selected = false,
    )

    @Test
    fun `filterChapters matches number, title, and scanlator`() {
        val items = listOf(
            item(1, "Chapter 1: Dawn", 1.0, "GroupA"),
            item(2, "Chapter 1050: Finale", 1050.0, "GroupB"),
            item(3, "Special Bonus", -1.0, "Official"),
        )
        ChapterListOptimizer.filterChapters(items, "1050").shouldHaveSize(1)
        ChapterListOptimizer.filterChapters(items, "Special").shouldHaveSize(1)
        ChapterListOptimizer.filterChapters(items, "GroupA").shouldHaveSize(1)
        ChapterListOptimizer.filterChapters(items, "").shouldHaveSize(3)
    }

    @Test
    fun `buildNodes groups duplicate chapter numbers while preserving all entries`() {
        val items = listOf(
            item(1, "Ch. 5", 5.0, "ScanA"),
            item(2, "Ch. 5", 5.0, "ScanB"),
            item(3, "Ch. 6", 6.0, "ScanA"),
        )
        val nodes = ChapterListOptimizer.buildNodes(items, groupDuplicates = true)
        nodes.shouldHaveSize(2)
        val dup = nodes.first() as ChapterDisplayNode.DuplicateGroup
        dup.primary.id shouldBe 1L
        dup.alternatives.shouldHaveSize(1)
        dup.alternatives.first().id shouldBe 2L
    }

    @Test
    fun `groupByRange splits 10000 chapters into clean range buckets`() {
        val items = (1..10000).map { i -> item(i.toLong(), "Chapter $i", i.toDouble()) }
        val nodes = ChapterListOptimizer.buildNodes(items, groupDuplicates = false)
        val buckets = ChapterListOptimizer.groupByRange(nodes, rangeSize = 50)
        buckets.shouldHaveSize(200)
        buckets.first().label shouldBe "Chapters 1–50 (50)"
        buckets.last().label shouldBe "Chapters 9951–10000 (50)"
    }
}
