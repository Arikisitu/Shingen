package eu.kanade.domain.ui

import android.text.format.DateFormat
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import eu.kanade.domain.ui.model.AppTheme
import eu.kanade.domain.ui.model.TabletUiMode
import eu.kanade.domain.ui.model.ThemeMode
import eu.kanade.domain.ui.model.TimeFormat
import eu.kanade.tachiyomi.util.system.DeviceUtil
import eu.kanade.tachiyomi.util.system.isDynamicColorAvailable
import logcat.LogPriority
import tachiyomi.core.common.preference.Preference
import tachiyomi.core.common.preference.PreferenceStore
import tachiyomi.core.common.preference.getEnum
import tachiyomi.core.common.util.system.logcat
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.time.format.FormatStyle
import java.util.Locale

@Inject
@SingleIn(AppScope::class)
class UiPreferences(
    preferenceStore: PreferenceStore,
) {

    val themeMode: Preference<ThemeMode> = preferenceStore.getEnum("pref_theme_mode_key", ThemeMode.SYSTEM)

    val appTheme: Preference<AppTheme> = preferenceStore.getEnum(
        "pref_app_theme",
        AppTheme.DEFAULT,
    )

    val themeDarkAmoled: Preference<Boolean> = preferenceStore.getBoolean("pref_theme_dark_amoled_key", false)

    val relativeTime: Preference<Boolean> = preferenceStore.getBoolean("relative_time_v2", true)

    val dateFormat: Preference<String> = preferenceStore.getString("app_date_format", "")

    val timeFormat: Preference<TimeFormat> = preferenceStore.getEnum("app_time_format", TimeFormat.FOLLOW_LANGUAGE)

    val tabletUiMode: Preference<TabletUiMode> = preferenceStore.getEnum("tablet_ui_mode", TabletUiMode.AUTOMATIC)

    val imagesInDescription: Preference<Boolean> = preferenceStore.getBoolean("pref_render_images_description", true)

    // Dynamic Manga Cover Colors & Appearance
    val dynamicMangaColors: Preference<Boolean> = preferenceStore.getBoolean("pref_dynamic_manga_colors", true)

    val coverBackgroundGradients: Preference<Boolean> = preferenceStore.getBoolean("pref_cover_bg_gradients", true)

    val blurredCoverBackdrop: Preference<Boolean> = preferenceStore.getBoolean("pref_blurred_cover_backdrop", true)

    val dynamicButtonColors: Preference<Boolean> = preferenceStore.getBoolean("pref_dynamic_button_colors", true)

    val gradientIntensity: Preference<GradientIntensity> = preferenceStore.getEnum("pref_gradient_intensity", GradientIntensity.BALANCED)

    val gradientAnimation: Preference<Boolean> = preferenceStore.getBoolean("pref_gradient_animation", true)

    val reducedAnimations: Preference<Boolean> = preferenceStore.getBoolean("pref_reduced_animations", false)

    val hapticFeedback: Preference<Boolean> = preferenceStore.getBoolean("pref_haptic_feedback", true)

    val performanceProfile: Preference<PerformanceProfile> = preferenceStore.getEnum("pref_performance_profile", PerformanceProfile.AUTOMATIC)

    // Reading Goals & Home Dashboard
    val dailyChapterGoal: Preference<Int> = preferenceStore.getInt("pref_daily_chapter_goal", 3)

    val weeklyChapterGoal: Preference<Int> = preferenceStore.getInt("pref_weekly_chapter_goal", 20)

    val showHomeContinueReading: Preference<Boolean> = preferenceStore.getBoolean("pref_home_continue_reading", true)

    val showHomeRecentlyUpdated: Preference<Boolean> = preferenceStore.getBoolean("pref_home_recently_updated", true)

    val showHomeRecentlyAdded: Preference<Boolean> = preferenceStore.getBoolean("pref_home_recently_added", true)

    val showHomeRediscover: Preference<Boolean> = preferenceStore.getBoolean("pref_home_rediscover", true)

    val showHomeRecommendations: Preference<Boolean> = preferenceStore.getBoolean("pref_home_recommendations", true)

    enum class GradientIntensity(val title: String, val factor: Float) {
        SUBTLE("Subtle", 0.55f),
        BALANCED("Balanced", 1.0f),
        VIBRANT("Vibrant", 1.45f),
    }

    enum class PerformanceProfile(val title: String) {
        AUTOMATIC("Automatic"),
        BATTERY_SAVER("Battery Saver"),
        BALANCED("Balanced"),
        HIGH_PERFORMANCE("High Performance"),
    }

    companion object {
        fun dateFormat(format: String, locale: Locale): DateTimeFormatter = when (format) {
            "" -> DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT).withLocale(locale)
            else -> DateTimeFormatter.ofPattern(format, locale)
        }

        fun timeFormat(timeFormat: TimeFormat, locale: Locale, is24HourSystem: Boolean): DateTimeFormatter {
            val use24Hours = when (timeFormat) {
                TimeFormat.FOLLOW_LANGUAGE -> {
                    return DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale)
                }

                TimeFormat.FOLLOW_SYSTEM -> is24HourSystem
                TimeFormat.HOURS_24 -> true
                TimeFormat.HOURS_12 -> false
            }

            val skeleton = if (use24Hours) "Hm" else "hm"
            val pattern = DateFormat.getBestDateTimePattern(locale, skeleton)
            return try {
                DateTimeFormatter.ofPattern(pattern, locale)
            } catch (e: IllegalArgumentException) {
                val fallbackPattern = if (use24Hours) "HH:mm" else "h:mm a"
                logcat(LogPriority.ERROR, e) {
                    "Failed to apply best pattern ('$pattern'), falling back to '$fallbackPattern'"
                }
                DateTimeFormatter.ofPattern(fallbackPattern, locale)
            }
        }

        fun dateTimeFormat(
            dateFormat: String,
            timeFormat: TimeFormat,
            locale: Locale,
            is24HourSystem: Boolean,
        ): DateTimeFormatter {
            return DateTimeFormatterBuilder()
                .append(dateFormat(dateFormat, locale))
                .appendLiteral(' ')
                .append(timeFormat(timeFormat, locale, is24HourSystem))
                .toFormatter(locale)
        }
    }
}
