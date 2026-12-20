package eu.kanade.presentation.theme

import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class CoverColorExtractorTest {

    @Test
    fun `empty or zero-size pixels return null`() {
        CoverColorExtractor.extractFromPixels(IntArray(0), 0, 0).shouldBeNull()
        CoverColorExtractor.extractFromPixels(IntArray(4), 0, 2).shouldBeNull()
    }

    @Test
    fun `fully transparent image returns null`() {
        val pixels = IntArray(64) { 0x00FF0000 }
        CoverColorExtractor.extractFromPixels(pixels, 8, 8).shouldBeNull()
    }

    @Test
    fun `black and white cover extracts valid palette`() {
        val pixels = IntArray(64) { idx ->
            if (idx % 2 == 0) 0xFF111111.toInt() else 0xFFEEEEEE.toInt()
        }
        val palette = CoverColorExtractor.extractFromPixels(pixels, 8, 8)
        palette.shouldNotBeNull()
    }

    @Test
    fun `very dark cover extracts valid palette`() {
        val pixels = IntArray(64) { 0xFF0A0510.toInt() }
        val palette = CoverColorExtractor.extractFromPixels(pixels, 8, 8)
        palette.shouldNotBeNull()
    }

    @Test
    fun `very bright cover extracts valid palette`() {
        val pixels = IntArray(64) { 0xFFFFF8E7.toInt() }
        val palette = CoverColorExtractor.extractFromPixels(pixels, 8, 8)
        palette.shouldNotBeNull()
    }

    @Test
    fun `multicolored cover picks vibrant accent`() {
        val pixels = IntArray(100) { idx ->
            when {
                idx < 40 -> 0xFF1E1E2E.toInt()
                idx < 75 -> 0xFF8B5CF6.toInt()
                else -> 0xFFF59E0B.toInt()
            }
        }
        val palette = CoverColorExtractor.extractFromPixels(pixels, 10, 10)
        palette.shouldNotBeNull()
        (palette.accent.red != palette.accent.blue || palette.accent.green != palette.accent.blue) shouldBe true
    }
}
