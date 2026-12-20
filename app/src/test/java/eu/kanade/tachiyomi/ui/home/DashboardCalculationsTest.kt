package eu.kanade.tachiyomi.ui.home

import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import tachiyomi.domain.library.model.LibraryManga
import tachiyomi.domain.manga.model.Manga
import java.time.LocalDate

class DashboardCalculationsTest {

    @Test
    fun `calculateStreak counts consecutive days ending today or yesterday`() {
        val today = LocalDate.of(2026, 12, 20)
        val dates = setOf(
            today,
            today.minusDays(1),
            today.minusDays(2),
            today.minusDays(5),
        )
        DashboardViewModel.calculateStreak(dates, today) shouldBe 3

        val yesterdayOnly = setOf(today.minusDays(1), today.minusDays(2))
        DashboardViewModel.calculateStreak(yesterdayOnly, today) shouldBe 2

        val stale = setOf(today.minusDays(3))
        DashboardViewModel.calculateStreak(stale, today) shouldBe 0
    }

    @Test
    fun `computeLocalRecommendations suggests unread library series matching favorite genres`() {
        val readSeries = LibraryManga(
            manga = Manga.create().copy(id = 1L, title = "Read", genre = listOf("Action", "Fantasy")),
            categories = emptyList(),
            totalChapters = 10L,
            readCount = 10L,
            bookmarkCount = 0L,
            latestUpload = null,
            chapterFetchedAt = null,
            lastRead = null,
        )
        val unreadMatch = LibraryManga(
            manga = Manga.create().copy(id = 2L, title = "Candidate", genre = listOf("Fantasy")),
            categories = emptyList(),
            totalChapters = 20L,
            readCount = 0L,
            bookmarkCount = 0L,
            latestUpload = null,
            chapterFetchedAt = null,
            lastRead = null,
        )
        val recs = DashboardViewModel.computeLocalRecommendations(
            library = listOf(readSeries, unreadMatch),
            recentMangaIds = setOf(1L),
        )
        recs.shouldHaveSize(1)
        recs.first().manga.id shouldBe 2L
        recs.first().reason shouldBe "Because you read Fantasy"
    }
}
