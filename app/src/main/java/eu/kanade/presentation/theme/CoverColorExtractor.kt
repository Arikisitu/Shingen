package eu.kanade.presentation.theme

import android.content.Context
import android.graphics.Bitmap
import android.util.LruCache
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import eu.kanade.domain.ui.UiPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import tachiyomi.domain.manga.model.Manga
import kotlin.math.max
import kotlin.math.min

@Immutable
data class CoverPalette(
    val dominant: Color,
    val vibrant: Color,
    val muted: Color,
    val darkVibrant: Color,
    val darkMuted: Color,
    val lightVibrant: Color,
    val accent: Color,
    val onAccent: Color,
)

@Immutable
data class DynamicMangaColors(
    val topGradient: Color,
    val midGradient: Color,
    val bottomGradient: Color,
    val accent: Color,
    val onAccent: Color,
    val chipContainer: Color,
    val chipContent: Color,
    val progressTrack: Color,
    val isActive: Boolean,
)

object CoverColorExtractor {

    private val cache = LruCache<String, CoverPalette>(128)

    fun cacheKey(manga: Manga): String =
        "${manga.id}:${manga.thumbnailUrl.orEmpty()}:${manga.coverLastModified}"

    fun getCached(manga: Manga): CoverPalette? = cache.get(cacheKey(manga))

    suspend fun extract(context: Context, manga: Manga): CoverPalette? {
        val key = cacheKey(manga)
        cache.get(key)?.let { return it }

        return withContext(Dispatchers.IO) {
            try {
                val request = ImageRequest.Builder(context)
                    .data(manga)
                    .size(64, 64)
                    .allowHardware(false)
                    .build()
                val result = SingletonImageLoader.get(context).execute(request)
                val bitmap = (result as? SuccessResult)?.image?.toBitmap() ?: return@withContext null
                val palette = withContext(Dispatchers.Default) {
                    extractFromBitmap(bitmap)
                }
                if (palette != null) {
                    cache.put(key, palette)
                }
                palette
            } catch (_: Throwable) {
                null
            }
        }
    }

    /**
     * Extracts a balanced palette from a downsampled bitmap using 4-bit-per-channel color quantization.
     * Handles monochrome, very dark, very bright, and transparent images safely.
     */
    internal fun extractFromBitmap(bitmap: Bitmap): CoverPalette? {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= 0 || height <= 0) return null

        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
        return extractFromPixels(pixels, width, height)
    }

    internal fun extractFromPixels(pixels: IntArray, width: Int, height: Int): CoverPalette? {
        if (width <= 0 || height <= 0 || pixels.isEmpty()) return null

        // 16x16x16 = 4096 quantized buckets
        val bucketCounts = IntArray(4096)
        val bucketR = LongArray(4096)
        val bucketG = LongArray(4096)
        val bucketB = LongArray(4096)
        var validPixels = 0

        for (px in pixels) {
            val a = (px ushr 24) and 0xFF
            if (a < 128) continue
            val r = (px ushr 16) and 0xFF
            val g = (px ushr 8) and 0xFF
            val b = px and 0xFF
            val idx = ((r ushr 4) shl 8) or ((g ushr 4) shl 4) or (b ushr 4)
            bucketCounts[idx]++
            bucketR[idx] += r.toLong()
            bucketG[idx] += g.toLong()
            bucketB[idx] += b.toLong()
            validPixels++
        }

        if (validPixels == 0) return null

        data class Swatch(val argb: Int, val population: Int, val hsl: FloatArray)

        val swatches = ArrayList<Swatch>(32)
        for (i in bucketCounts.indices) {
            val count = bucketCounts[i]
            if (count > 0) {
                val r = (bucketR[i] / count).toInt().coerceIn(0, 255)
                val g = (bucketG[i] / count).toInt().coerceIn(0, 255)
                val b = (bucketB[i] / count).toInt().coerceIn(0, 255)
                val argb = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
                val hsl = rgbToHsl(r, g, b)
                swatches.add(Swatch(argb, count, hsl))
            }
        }
        if (swatches.isEmpty()) return null

        swatches.sortByDescending { it.population }

        val dominantSwatch = swatches.firstOrNull {
            it.hsl[2] in 0.08f..0.92f
        } ?: swatches.first()

        val vibrantSwatch = swatches.maxByOrNull { s ->
            val satScore = s.hsl[1] * 2.2f
            val lumScore = 1f - kotlin.math.abs(s.hsl[2] - 0.52f) * 1.4f
            val popScore = (s.population.toFloat() / validPixels.toFloat()).coerceAtMost(0.25f) * 2f
            satScore + lumScore + popScore
        } ?: dominantSwatch

        val mutedSwatch = swatches.maxByOrNull { s ->
            val satScore = 1f - kotlin.math.abs(s.hsl[1] - 0.30f)
            val lumScore = 1f - kotlin.math.abs(s.hsl[2] - 0.45f)
            val popScore = (s.population.toFloat() / validPixels.toFloat()).coerceAtMost(0.3f)
            satScore + lumScore + popScore
        } ?: dominantSwatch

        val dominant = Color(dominantSwatch.argb)
        val vibrant = Color(vibrantSwatch.argb)
        val muted = Color(mutedSwatch.argb)

        val darkVibrant = shiftLightness(vibrant, 0.24f)
        val darkMuted = shiftLightness(muted, 0.18f)
        val lightVibrant = shiftLightness(vibrant, 0.72f)

        // Ensure accent has readable saturation/luminance
        val baseAccent = if (vibrantSwatch.hsl[1] >= 0.18f) vibrant else dominant
        val accent = normalizeAccent(baseAccent)
        val onAccent = if (accent.luminance() > 0.42f) Color(0xFF101014) else Color.White

        return CoverPalette(
            dominant = dominant,
            vibrant = vibrant,
            muted = muted,
            darkVibrant = darkVibrant,
            darkMuted = darkMuted,
            lightVibrant = lightVibrant,
            accent = accent,
            onAccent = onAccent,
        )
    }

    private fun shiftLightness(color: Color, targetLightness: Float): Color {
        val argb = color.toArgb()
        val hsl = rgbToHsl((argb ushr 16) and 0xFF, (argb ushr 8) and 0xFF, argb and 0xFF)
        hsl[2] = targetLightness.coerceIn(0.05f, 0.92f)
        return Color(hslToArgb(hsl))
    }

    private fun normalizeAccent(color: Color): Color {
        val argb = color.toArgb()
        val hsl = rgbToHsl((argb ushr 16) and 0xFF, (argb ushr 8) and 0xFF, argb and 0xFF)
        hsl[1] = max(hsl[1], 0.32f).coerceAtMost(0.88f)
        hsl[2] = hsl[2].coerceIn(0.38f, 0.65f)
        return Color(hslToArgb(hsl))
    }

    private fun rgbToHsl(r: Int, g: Int, b: Int): FloatArray {
        val rf = r / 255f
        val gf = g / 255f
        val bf = b / 255f
        val maxVal = max(rf, max(gf, bf))
        val minVal = min(rf, min(gf, bf))
        val delta = maxVal - minVal
        val l = (maxVal + minVal) / 2f
        if (delta == 0f) return floatArrayOf(0f, 0f, l)
        val s = delta / (1f - kotlin.math.abs(2f * l - 1f))
        var h = when (maxVal) {
            rf -> ((gf - bf) / delta) % 6f
            gf -> (bf - rf) / delta + 2f
            else -> (rf - gf) / delta + 4f
        } * 60f
        if (h < 0f) h += 360f
        return floatArrayOf(h, s.coerceIn(0f, 1f), l.coerceIn(0f, 1f))
    }

    private fun hslToArgb(hsl: FloatArray): Int {
        val h = hsl[0]
        val s = hsl[1]
        val l = hsl[2]
        val c = (1f - kotlin.math.abs(2f * l - 1f)) * s
        val x = c * (1f - kotlin.math.abs((h / 60f) % 2f - 1f))
        val m = l - c / 2f
        val (rf, gf, bf) = when {
            h < 60f -> Triple(c, x, 0f)
            h < 120f -> Triple(x, c, 0f)
            h < 180f -> Triple(0f, c, x)
            h < 240f -> Triple(0f, x, c)
            h < 300f -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
        val r = ((rf + m) * 255f).toInt().coerceIn(0, 255)
        val g = ((gf + m) * 255f).toInt().coerceIn(0, 255)
        val b = ((bf + m) * 255f).toInt().coerceIn(0, 255)
        return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
    }
}

@Composable
fun rememberCoverPalette(
    manga: Manga,
    enabled: Boolean,
): CoverPalette? {
    if (!enabled) return null
    val context = LocalContext.current
    val key = remember(manga.id, manga.thumbnailUrl, manga.coverLastModified) {
        CoverColorExtractor.cacheKey(manga)
    }
    val state by produceState<CoverPalette?>(
        initialValue = CoverColorExtractor.getCached(manga),
        key1 = key,
        key2 = enabled,
    ) {
        value = CoverColorExtractor.extract(context, manga)
    }
    return state
}

@Composable
fun rememberDynamicMangaColors(
    manga: Manga,
    enabled: Boolean,
    useGradients: Boolean,
    useButtonColors: Boolean,
    intensity: UiPreferences.GradientIntensity,
    animate: Boolean,
    isAmoled: Boolean,
): DynamicMangaColors {
    val palette = rememberCoverPalette(manga = manga, enabled = enabled)
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme() || colorScheme.background.luminance() < 0.5f

    val bg = if (isAmoled && isDark) Color.Black else colorScheme.background

    val targetTop: Color
    val targetMid: Color
    val targetAccent: Color
    val targetOnAccent: Color
    val targetChipContainer: Color
    val targetChipContent: Color

    if (palette != null && enabled) {
        val topFraction = (0.36f * intensity.factor).coerceIn(0.14f, 0.62f)
        val midFraction = (0.18f * intensity.factor).coerceIn(0.06f, 0.34f)

        if (useGradients) {
            val sourceTop = if (isDark) palette.darkVibrant else palette.lightVibrant
            val sourceMid = if (isDark) palette.darkMuted else palette.muted
            targetTop = lerp(bg, sourceTop, topFraction)
            targetMid = lerp(bg, sourceMid, midFraction)
        } else {
            targetTop = bg
            targetMid = bg
        }

        if (useButtonColors) {
            val rawAccent = if (isDark) {
                lerp(palette.accent, Color.White, 0.16f)
            } else {
                lerp(palette.accent, Color.Black, 0.12f)
            }
            targetAccent = rawAccent
            targetOnAccent = if (rawAccent.luminance() > 0.42f) Color(0xFF101014) else Color.White
            targetChipContainer = lerp(colorScheme.surfaceContainerHigh, rawAccent, if (isDark) 0.24f else 0.16f)
            targetChipContent = if (isDark) {
                lerp(rawAccent, Color.White, 0.55f)
            } else {
                lerp(rawAccent, Color.Black, 0.45f)
            }
        } else {
            targetAccent = colorScheme.primary
            targetOnAccent = colorScheme.onPrimary
            targetChipContainer = colorScheme.secondaryContainer
            targetChipContent = colorScheme.onSecondaryContainer
        }
    } else {
        targetTop = bg
        targetMid = bg
        targetAccent = colorScheme.primary
        targetOnAccent = colorScheme.onPrimary
        targetChipContainer = colorScheme.secondaryContainer
        targetChipContent = colorScheme.onSecondaryContainer
    }

    val duration = if (animate) 420 else 0
    val topGradient by animateColorAsState(targetTop, tween(duration), label = "TopGradient")
    val midGradient by animateColorAsState(targetMid, tween(duration), label = "MidGradient")
    val accent by animateColorAsState(targetAccent, tween(duration), label = "DynamicAccent")
    val onAccent by animateColorAsState(targetOnAccent, tween(duration), label = "DynamicOnAccent")
    val chipContainer by animateColorAsState(targetChipContainer, tween(duration), label = "DynamicChipContainer")
    val chipContent by animateColorAsState(targetChipContent, tween(duration), label = "DynamicChipContent")

    return DynamicMangaColors(
        topGradient = topGradient,
        midGradient = midGradient,
        bottomGradient = bg,
        accent = accent,
        onAccent = onAccent,
        chipContainer = chipContainer,
        chipContent = chipContent,
        progressTrack = accent.copy(alpha = 0.22f),
        isActive = palette != null && enabled,
    )
}
