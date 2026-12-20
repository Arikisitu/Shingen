package eu.kanade.tachiyomi.ui.reader.setting

import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import tachiyomi.domain.manga.model.Manga

class SmartReadingModeDetectorTest {

    private fun testManga(genres: List<String>? = null) = Manga.create().copy(
        id = 1L,
        title = "Test Series",
        genre = genres,
    )

    @Test
    fun `never overrides manual per-series reading mode`() {
        val result = SmartReadingModeDetector.detect(
            manga = testManga(listOf("Webtoon", "Manhwa")),
            currentMode = ReadingMode.RIGHT_TO_LEFT,
            hasManualModeOverride = true,
            pageDimensions = List(4) { SmartReadingModeDetector.PageDimension(800, 3200) },
        )
        result.suggestedMode.shouldBeNull()
    }

    @Test
    fun `detects vertical webtoon from tall page dimensions`() {
        val result = SmartReadingModeDetector.detect(
            manga = testManga(listOf("Action")),
            currentMode = ReadingMode.RIGHT_TO_LEFT,
            hasManualModeOverride = false,
            pageDimensions = List(3) { SmartReadingModeDetector.PageDimension(800, 2600) },
        )
        result.format shouldBe SmartReadingModeDetector.ContentFormat.VERTICAL_WEBTOON
        result.suggestedMode shouldBe ReadingMode.WEBTOON
    }

    @Test
    fun `does not suggest webtoon if already in webtoon mode`() {
        val result = SmartReadingModeDetector.detect(
            manga = testManga(listOf("Webtoon")),
            currentMode = ReadingMode.WEBTOON,
            hasManualModeOverride = false,
            pageDimensions = List(3) { SmartReadingModeDetector.PageDimension(800, 2400) },
        )
        result.format shouldBe SmartReadingModeDetector.ContentFormat.VERTICAL_WEBTOON
        result.suggestedMode.shouldBeNull()
    }

    @Test
    fun `keeps default when evidence is insufficient`() {
        val result = SmartReadingModeDetector.detect(
            manga = testManga(listOf("Action")),
            currentMode = ReadingMode.RIGHT_TO_LEFT,
            hasManualModeOverride = false,
            pageDimensions = listOf(SmartReadingModeDetector.PageDimension(1000, 1400)),
        )
        result.format shouldBe SmartReadingModeDetector.ContentFormat.UNKNOWN
        result.suggestedMode.shouldBeNull()
    }
}
