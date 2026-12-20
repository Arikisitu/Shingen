package eu.kanade.tachiyomi.ui.reader.setting

import tachiyomi.domain.manga.model.Manga

/**
 * Analyzes already-loaded page dimensions and series metadata to suggest an optimal
 * reading mode without downloading extra pages or overriding manual user choices.
 */
object SmartReadingModeDetector {

    enum class ContentFormat {
        VERTICAL_WEBTOON,
        PAGED_MANGA,
        WESTERN_COMIC,
        UNKNOWN,
    }

    data class PageDimension(
        val width: Int,
        val height: Int,
    )

    data class DetectionResult(
        val format: ContentFormat,
        val suggestedMode: ReadingMode?,
        val confidence: Float,
        val reason: String,
    )

    private val webtoonTags = setOf(
        "webtoon",
        "long strip",
        "manhwa",
        "vertical",
        "full color",
    )

    private val comicTags = setOf(
        "comic",
        "comics",
        "western",
        "graphic novel",
        "bd",
        "bande dessinee",
    )

    private val mangaTags = setOf(
        "manga",
        "4-koma",
        "doujinshi",
    )

    fun detect(
        manga: Manga,
        currentMode: ReadingMode,
        hasManualModeOverride: Boolean,
        pageDimensions: List<PageDimension>,
    ): DetectionResult {
        if (hasManualModeOverride) {
            return DetectionResult(
                format = ContentFormat.UNKNOWN,
                suggestedMode = null,
                confidence = 0f,
                reason = "Manual per-series reading mode is active",
            )
        }

        val genres = manga.genre.orEmpty().map { it.trim().lowercase() }
        val hasWebtoonTag = genres.any { g -> webtoonTags.any { g.contains(it) } }
        val hasComicTag = genres.any { g -> comicTags.any { g.contains(it) } }
        val hasMangaTag = genres.any { g -> mangaTags.any { g.contains(it) } }

        val validDims = pageDimensions.filter { it.width > 0 && it.height > 0 }
        var tallPages = 0
        var veryTallPages = 0
        var standardPages = 0

        for (dim in validDims) {
            val ratio = dim.height.toFloat() / dim.width.toFloat()
            when {
                ratio >= 2.2f -> {
                    veryTallPages++
                    tallPages++
                }
                ratio >= 1.85f -> tallPages++
                ratio in 1.15f..1.75f -> standardPages++
            }
        }

        // High-confidence vertical webtoon detection
        val verticalScore = buildFloatScore(
            tagMatch = if (hasWebtoonTag) 0.45f else 0f,
            veryTallCount = veryTallPages,
            tallCount = tallPages,
            total = validDims.size,
        )

        if (verticalScore >= 0.72f) {
            val target = ReadingMode.WEBTOON
            val suggestion = if (currentMode != ReadingMode.WEBTOON && currentMode != ReadingMode.CONTINUOUS_VERTICAL) {
                target
            } else {
                null
            }
            return DetectionResult(
                format = ContentFormat.VERTICAL_WEBTOON,
                suggestedMode = suggestion,
                confidence = verticalScore,
                reason = "Vertical format detected",
            )
        }

        // Western comic vs Japanese manga when standard paged pages are observed
        if (hasComicTag && !hasMangaTag && standardPages >= 2) {
            val suggestion = if (currentMode != ReadingMode.LEFT_TO_RIGHT) ReadingMode.LEFT_TO_RIGHT else null
            return DetectionResult(
                format = ContentFormat.WESTERN_COMIC,
                suggestedMode = suggestion,
                confidence = 0.78f,
                reason = "Comic format detected",
            )
        }

        if (hasMangaTag && standardPages >= 2) {
            val suggestion = if (currentMode != ReadingMode.RIGHT_TO_LEFT) ReadingMode.RIGHT_TO_LEFT else null
            return DetectionResult(
                format = ContentFormat.PAGED_MANGA,
                suggestedMode = suggestion,
                confidence = 0.75f,
                reason = "Standard manga format detected",
            )
        }

        return DetectionResult(
            format = ContentFormat.UNKNOWN,
            suggestedMode = null,
            confidence = 0f,
            reason = "Insufficient evidence to override default",
        )
    }

    private fun buildFloatScore(
        tagMatch: Float,
        veryTallCount: Int,
        tallCount: Int,
        total: Int,
    ): Float {
        if (total == 0) return tagMatch * 0.8f
        val tallRatio = tallCount.toFloat() / total.toFloat()
        val veryTallBoost = if (veryTallCount >= 2) 0.35f else if (veryTallCount == 1) 0.18f else 0f
        return (tagMatch + tallRatio * 0.65f + veryTallBoost).coerceIn(0f, 1f)
    }
}
