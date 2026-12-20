package eu.kanade.tachiyomi.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.TabOptions
import dev.zacsweers.metrox.viewmodel.metroViewModel
import eu.kanade.presentation.home.DashboardScreenContent
import eu.kanade.presentation.util.Tab
import eu.kanade.tachiyomi.R
import eu.kanade.tachiyomi.data.library.LibraryUpdateWorker
import eu.kanade.tachiyomi.ui.browse.BrowseTab
import eu.kanade.tachiyomi.ui.browse.source.globalsearch.GlobalSearchScreen
import eu.kanade.tachiyomi.ui.download.DownloadQueueScreen
import eu.kanade.tachiyomi.ui.history.HistoryScreen
import eu.kanade.tachiyomi.ui.library.LibraryTab
import eu.kanade.tachiyomi.ui.manga.MangaScreen
import eu.kanade.tachiyomi.ui.reader.ReaderActivity
import eu.kanade.tachiyomi.ui.stats.StatsScreen
import eu.kanade.tachiyomi.util.system.toast
import eu.kanade.tachiyomi.util.system.workManager
import kotlinx.coroutines.launch

data object DashboardTab : Tab {

    override val options: TabOptions
        @Composable
        get() {
            return TabOptions(
                index = 0u,
                title = "Home",
                icon = painterResource(R.drawable.ic_shingen_notif),
            )
        }

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val tabNavigator = LocalTabNavigator.current
        val context = LocalContext.current
        val scope = rememberCoroutineScope()

        val viewModel = metroViewModel<DashboardViewModel>()
        val state by viewModel.state.collectAsStateWithLifecycle()

        DashboardScreenContent(
            state = state,
            onOpenManga = { mangaId -> navigator.push(MangaScreen(mangaId)) },
            onResumeChapter = { mangaId, chapterId ->
                context.startActivity(ReaderActivity.newIntent(context, mangaId, chapterId))
            },
            onOpenLibrary = { tabNavigator.current = LibraryTab },
            onOpenSearch = { navigator.push(GlobalSearchScreen()) },
            onOpenDownloads = { navigator.push(DownloadQueueScreen) },
            onOpenHistory = { navigator.push(HistoryScreen()) },
            onOpenStats = { navigator.push(StatsScreen()) },
            onOpenBrowse = { tabNavigator.current = BrowseTab },
            onRandomManga = {
                val ids = state.libraryMangaIds
                if (ids.isEmpty()) {
                    context.toast("Your library is empty")
                } else {
                    navigator.push(MangaScreen(ids.random()))
                }
            },
            onUpdateLibrary = {
                scope.launch {
                    val started = LibraryUpdateWorker.startNow(context.workManager, null)
                    if (!started) {
                        context.toast("Library update already running")
                    } else {
                        context.toast("Updating library…")
                    }
                }
            },
        )
    }
}
