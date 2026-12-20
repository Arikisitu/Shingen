package eu.kanade.presentation.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.manga.components.MangaCover
import eu.kanade.tachiyomi.ui.home.DashboardViewModel
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.CollectionsBookmark
import mihon.icons.materialsymbols.rounded.Download
import mihon.icons.materialsymbols.rounded.Explore
import mihon.icons.materialsymbols.rounded.QueryStats
import mihon.icons.materialsymbols.rounded.Refresh
import mihon.icons.materialsymbols.rounded.Schedule
import mihon.icons.materialsymbols.rounded.Search
import mihon.icons.materialsymbols.roundedfilled.PlayArrow
import tachiyomi.domain.history.model.HistoryWithRelations
import tachiyomi.domain.library.model.LibraryManga
import tachiyomi.presentation.core.components.material.Scaffold

@Composable
fun DashboardScreenContent(
    state: DashboardViewModel.DashboardState,
    onOpenManga: (Long) -> Unit,
    onResumeChapter: (Long, Long) -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenBrowse: () -> Unit,
    onRandomManga: () -> Unit,
    onUpdateLibrary: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "SHINGEN",
                        fontWeight = FontWeight.Bold,
                    )
                },
                actions = {
                    IconButton(onClick = onOpenSearch) {
                        Icon(MaterialSymbols.Rounded.Search, contentDescription = "Search")
                    }
                    IconButton(onClick = onUpdateLibrary) {
                        Icon(MaterialSymbols.Rounded.Refresh, contentDescription = "Update library")
                    }
                },
            )
        },
    ) { contentPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = contentPadding.calculateTopPadding() + 8.dp,
                bottom = contentPadding.calculateBottomPadding() + 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "overview") {
                ReadingOverviewCard(state = state)
            }

            item(key = "quick_actions") {
                QuickActionsRow(
                    onOpenLibrary = onOpenLibrary,
                    onOpenHistory = onOpenHistory,
                    onOpenDownloads = onOpenDownloads,
                    onOpenStats = onOpenStats,
                    onRandomManga = onRandomManga,
                    hasLibrary = state.librarySize > 0,
                )
            }

            if (state.librarySize == 0 && state.continueReading.isEmpty()) {
                item(key = "empty_home") {
                    EmptyDashboardCard(
                        onOpenBrowse = onOpenBrowse,
                        onOpenLibrary = onOpenLibrary,
                    )
                }
            }

            if (state.showContinueReading && state.continueReading.isNotEmpty()) {
                item(key = "continue_reading") {
                    DashboardSectionHeader("Continue Reading")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(
                            items = state.continueReading,
                            key = { "continue_${it.mangaId}" },
                        ) { entry ->
                            ContinueReadingCard(
                                entry = entry,
                                onOpenManga = { onOpenManga(entry.mangaId) },
                                onResume = { onResumeChapter(entry.mangaId, entry.chapterId) },
                            )
                        }
                    }
                }
            }

            if (state.showRecentlyUpdated && state.recentlyUpdated.isNotEmpty()) {
                item(key = "recently_updated") {
                    LibraryCarouselSection(
                        title = "Recently Updated",
                        items = state.recentlyUpdated,
                        subtitleProvider = { "${it.unreadCount} unread" },
                        onOpenManga = onOpenManga,
                    )
                }
            }

            if (state.showRecentlyAdded && state.recentlyAdded.isNotEmpty()) {
                item(key = "recently_added") {
                    LibraryCarouselSection(
                        title = "Recently Added",
                        items = state.recentlyAdded,
                        subtitleProvider = {
                            if (it.totalChapters > 0) "${it.totalChapters} chapters" else null
                        },
                        onOpenManga = onOpenManga,
                    )
                }
            }

            if (state.showRediscover && state.rediscover.isNotEmpty()) {
                item(key = "rediscover") {
                    LibraryCarouselSection(
                        title = "Rediscover",
                        items = state.rediscover,
                        subtitleProvider = { "${it.unreadCount} unread" },
                        onOpenManga = onOpenManga,
                    )
                }
            }

            if (state.showRecommendations && state.recommendations.isNotEmpty()) {
                item(key = "recommendations") {
                    DashboardSectionHeader("From Your Library")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(
                            items = state.recommendations,
                            key = { "rec_${it.manga.id}" },
                        ) { rec ->
                            LibraryCoverCard(
                                manga = rec.manga,
                                subtitle = rec.reason,
                                onClick = { onOpenManga(rec.manga.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReadingOverviewCard(
    state: DashboardViewModel.DashboardState,
) {
    val goalProgress = (state.chaptersReadToday.toFloat() / state.dailyGoal.toFloat()).coerceIn(0f, 1f)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Reading Overview",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = if (state.currentStreakDays > 0) {
                        "${state.currentStreakDays}-day streak"
                    } else {
                        "Start a streak today"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            LinearProgressIndicator(
                progress = { goalProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp)),
                strokeCap = StrokeCap.Round,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Today: ${state.chaptersReadToday} / ${state.dailyGoal} chapters",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "${state.librarySize} series • ${state.totalUnreadChapters} unread",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun QuickActionsRow(
    onOpenLibrary: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenStats: () -> Unit,
    onRandomManga: () -> Unit,
    hasLibrary: Boolean,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            AssistChip(
                onClick = onOpenLibrary,
                label = { Text("Library") },
                leadingIcon = { Icon(MaterialSymbols.Rounded.CollectionsBookmark, null, Modifier.size(18.dp)) },
            )
        }
        item {
            AssistChip(
                onClick = onOpenHistory,
                label = { Text("History") },
                leadingIcon = { Icon(MaterialSymbols.Rounded.Schedule, null, Modifier.size(18.dp)) },
            )
        }
        item {
            AssistChip(
                onClick = onOpenDownloads,
                label = { Text("Downloads") },
                leadingIcon = { Icon(MaterialSymbols.Rounded.Download, null, Modifier.size(18.dp)) },
            )
        }
        item {
            AssistChip(
                onClick = onRandomManga,
                enabled = hasLibrary,
                label = { Text("Random") },
                leadingIcon = { Icon(MaterialSymbols.Rounded.Explore, null, Modifier.size(18.dp)) },
            )
        }
        item {
            AssistChip(
                onClick = onOpenStats,
                label = { Text("Statistics") },
                leadingIcon = { Icon(MaterialSymbols.Rounded.QueryStats, null, Modifier.size(18.dp)) },
            )
        }
    }
}

@Composable
private fun ContinueReadingCard(
    entry: HistoryWithRelations,
    onOpenManga: () -> Unit,
    onResume: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .width(260.dp)
            .clickable(onClick = onOpenManga),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MangaCover.Book(
                data = entry.coverData,
                modifier = Modifier.height(92.dp),
                onClick = onOpenManga,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Ch. ${entry.chapterNumber.let { if (it == it.toLong().toDouble()) it.toLong() else it }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
                Spacer(modifier = Modifier.height(2.dp))
                FilledTonalButton(
                    onClick = onResume,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                ) {
                    Icon(
                        imageVector = MaterialSymbols.RoundedFilled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Resume", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun LibraryCarouselSection(
    title: String,
    items: List<LibraryManga>,
    subtitleProvider: (LibraryManga) -> String?,
    onOpenManga: (Long) -> Unit,
) {
    DashboardSectionHeader(title)
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(
            items = items,
            key = { "${title}_${it.id}" },
        ) { item ->
            LibraryCoverCard(
                manga = item,
                subtitle = subtitleProvider(item),
                onClick = { onOpenManga(item.id) },
            )
        }
    }
}

@Composable
private fun LibraryCoverCard(
    manga: LibraryManga,
    subtitle: String?,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(114.dp)
            .clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        MangaCover.Book(
            data = manga.manga,
            modifier = Modifier.fillMaxWidth(),
            onClick = onClick,
        )
        Text(
            text = manga.manga.title,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DashboardSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
    )
}

@Composable
private fun EmptyDashboardCard(
    onOpenBrowse: () -> Unit,
    onOpenLibrary: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Welcome to Shingen",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Your library is empty. Browse sources or add local manga, manhwa, and comics to get started.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilledTonalButton(onClick = onOpenBrowse) {
                    Icon(MaterialSymbols.Rounded.Explore, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Browse")
                }
                FilledTonalButton(onClick = onOpenLibrary) {
                    Icon(MaterialSymbols.Rounded.CollectionsBookmark, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Library")
                }
            }
        }
    }
}
