package eu.kanade.tachiyomi.ui.home

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import eu.kanade.domain.ui.UiPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import tachiyomi.domain.history.interactor.GetHistory
import tachiyomi.domain.history.model.HistoryWithRelations
import tachiyomi.domain.library.model.LibraryManga
import tachiyomi.domain.manga.interactor.GetLibraryManga
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class, binding = binding<ViewModel>())
class DashboardViewModel(
    getLibraryManga: GetLibraryManga,
    getHistory: GetHistory,
    private val uiPreferences: UiPreferences,
) : ViewModel() {

    val state: StateFlow<DashboardState> = combine(
        getLibraryManga.subscribe(),
        getHistory.subscribe(""),
        uiPreferences.dailyChapterGoal.changes(),
        uiPreferences.showHomeContinueReading.changes(),
        uiPreferences.showHomeRecentlyUpdated.changes(),
        uiPreferences.showHomeRecentlyAdded.changes(),
        uiPreferences.showHomeRediscover.changes(),
        uiPreferences.showHomeRecommendations.changes(),
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val library = values[0] as List<LibraryManga>
        @Suppress("UNCHECKED_CAST")
        val history = values[1] as List<HistoryWithRelations>
        val dailyGoal = values[2] as Int
        val showContinue = values[3] as Boolean
        val showUpdated = values[4] as Boolean
        val showAdded = values[5] as Boolean
        val showRediscover = values[6] as Boolean
        val showRecs = values[7] as Boolean

        buildDashboardState(
            library = library,
            history = history,
            dailyGoal = dailyGoal,
            showContinue = showContinue,
            showUpdated = showUpdated,
            showAdded = showAdded,
            showRediscover = showRediscover,
            showRecs = showRecs,
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DashboardState(isLoading = true),
        )

    @Immutable
    data class DashboardState(
        val isLoading: Boolean = false,
        val librarySize: Int = 0,
        val totalReadChapters: Long = 0L,
        val totalUnreadChapters: Long = 0L,
        val chaptersReadToday: Int = 0,
        val currentStreakDays: Int = 0,
        val dailyGoal: Int = 3,
        val continueReading: List<HistoryWithRelations> = emptyList(),
        val recentlyUpdated: List<LibraryManga> = emptyList(),
        val recentlyAdded: List<LibraryManga> = emptyList(),
        val rediscover: List<LibraryManga> = emptyList(),
        val recommendations: List<LocalRecommendation> = emptyList(),
        val libraryMangaIds: List<Long> = emptyList(),
        val showContinueReading: Boolean = true,
        val showRecentlyUpdated: Boolean = true,
        val showRecentlyAdded: Boolean = true,
        val showRediscover: Boolean = true,
        val showRecommendations: Boolean = true,
    )

    @Immutable
    data class LocalRecommendation(
        val manga: LibraryManga,
        val reason: String,
    )

    companion object {
        internal fun buildDashboardState(
            library: List<LibraryManga>,
            history: List<HistoryWithRelations>,
            dailyGoal: Int,
            showContinue: Boolean = true,
            showUpdated: Boolean = true,
            showAdded: Boolean = true,
            showRediscover: Boolean = true,
            showRecs: Boolean = true,
            today: LocalDate = LocalDate.now(),
            zoneId: ZoneId = ZoneId.systemDefault(),
        ): DashboardState {
            val distinctLibrary = library.distinctBy { it.id }
            val totalRead = distinctLibrary.sumOf { it.readCount }
            val totalUnread = distinctLibrary.sumOf { it.unreadCount }

            val readDates = history.mapNotNull { h ->
                h.readAt?.let {
                    Instant.ofEpochMilli(it.toEpochMilliseconds()).atZone(zoneId).toLocalDate()
                }
            }
            val chaptersToday = readDates.count { it == today }
            val streak = calculateStreak(readDates.toSet(), today)

            val continueList = if (showContinue) {
                history.distinctBy { it.mangaId }.take(10)
            } else {
                emptyList()
            }

            val recentMangaIds = history.take(15).map { it.mangaId }.toSet()

            val updatedList = if (showUpdated) {
                distinctLibrary
                    .filter { it.unreadCount > 0 && it.manga.lastUpdate != null }
                    .sortedByDescending { it.manga.lastUpdate }
                    .take(10)
            } else {
                emptyList()
            }

            val addedList = if (showAdded) {
                distinctLibrary
                    .sortedByDescending { it.id }
                    .take(10)
            } else {
                emptyList()
            }

            val rediscoverList = if (showRediscover) {
                distinctLibrary
                    .filter { it.unreadCount > 0 && it.id !in recentMangaIds }
                    .sortedBy { it.id }
                    .take(10)
            } else {
                emptyList()
            }

            val recs = if (showRecs) {
                computeLocalRecommendations(distinctLibrary, recentMangaIds)
            } else {
                emptyList()
            }

            return DashboardState(
                isLoading = false,
                librarySize = distinctLibrary.size,
                totalReadChapters = totalRead,
                totalUnreadChapters = totalUnread,
                chaptersReadToday = chaptersToday,
                currentStreakDays = streak,
                dailyGoal = dailyGoal.coerceAtLeast(1),
                continueReading = continueList,
                recentlyUpdated = updatedList,
                recentlyAdded = addedList,
                rediscover = rediscoverList,
                recommendations = recs,
                libraryMangaIds = distinctLibrary.map { it.id },
                showContinueReading = showContinue,
                showRecentlyUpdated = showUpdated,
                showRecentlyAdded = showAdded,
                showRediscover = showRediscover,
                showRecommendations = showRecs,
            )
        }

        internal fun calculateStreak(readDates: Set<LocalDate>, today: LocalDate): Int {
            if (readDates.isEmpty()) return 0
            var cursor = if (today in readDates) today else today.minusDays(1)
            if (cursor !in readDates) return 0
            var streak = 0
            while (cursor in readDates) {
                streak++
                cursor = cursor.minusDays(1)
            }
            return streak
        }

        internal fun computeLocalRecommendations(
            library: List<LibraryManga>,
            recentMangaIds: Set<Long>,
        ): List<LocalRecommendation> {
            val readSeries = library.filter { it.readCount > 0 || it.id in recentMangaIds }
            if (readSeries.isEmpty()) return emptyList()

            val favoriteGenres = readSeries
                .flatMap { it.manga.genre.orEmpty() }
                .groupingBy { it.trim() }
                .eachCount()
                .entries
                .sortedByDescending { it.value }
                .take(3)
                .map { it.key }
                .toSet()

            if (favoriteGenres.isEmpty()) return emptyList()

            return library
                .filter { it.unreadCount > 0 && it.id !in recentMangaIds }
                .mapNotNull { candidate ->
                    val matchingGenre = candidate.manga.genre.orEmpty()
                        .firstOrNull { g -> favoriteGenres.any { it.equals(g.trim(), ignoreCase = true) } }
                    if (matchingGenre != null) {
                        LocalRecommendation(
                            manga = candidate,
                            reason = "Because you read $matchingGenre",
                        )
                    } else {
                        null
                    }
                }
                .take(10)
        }
    }
}
