package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.localization.AppStrings
import com.example.localization.LocalAppStrings
import com.example.localization.stringsFor
import com.example.ui.components.FloatingNeonBottomBar
import com.example.ui.components.LuminaLogoMark
import com.example.ui.components.MagicCategory
import com.example.ui.components.MagicHubModal
import com.example.ui.components.MagicNeonOrb
import com.example.ui.screens.DetailsScreen
import com.example.ui.screens.EnterNameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LivePlayerScreen
import com.example.ui.screens.LiveTvScreen
import com.example.ui.screens.MoviesScreen
import com.example.ui.screens.NoInternetScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SeriesScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.VideoPlayerScreen
import com.example.ui.screens.magic.MagicCinemaScreen
import com.example.ui.screens.magic.MagicMusicScreen
import com.example.ui.screens.magic.MagicPaintScreen
import com.example.ui.screens.magic.MagicPuzzleScreen
import com.example.ui.screens.magic.MagicTriviaScreen
import com.example.ui.screens.magic.MagicXoScreen
import com.example.ui.theme.LuminaBgPrimary
import com.example.ui.theme.LuminaBgSecondary
import com.example.ui.theme.LuminaBorder
import com.example.ui.theme.LuminaNeonCyan
import com.example.ui.theme.LuminaNeonDarkBg
import com.example.ui.theme.LuminaNeonPurple
import com.example.ui.theme.LuminaPrimaryAccent
import com.example.ui.theme.LuminaSecondaryAccent
import com.example.ui.theme.LuminaTextPrimary
import com.example.ui.theme.LuminaTextSecondary
import com.example.ui.theme.LuminaTheme
import com.example.ui.util.DeviceFormFactor
import com.example.ui.util.luminaFocusable

object Routes {
    const val SPLASH = "splash"
    const val ENTER_NAME = "enter_name"
    const val HOME = "home"
    const val SEARCH = "search"
    const val LIVE_TV = "live_tv"
    const val MOVIES = "movies"
    const val SERIES = "series"
    const val PROFILE = "profile"
    const val DETAILS = "details/{mediaId}"
    const val PLAYER = "player/{mediaId}?season={season}&episode={episode}"
    const val LIVE_PLAYER = "live_player/{channelId}"

    fun details(mediaId: String) = "details/$mediaId"
    fun player(mediaId: String, season: Int? = null, episode: Int? = null): String {
        val s = season ?: -1
        val e = episode ?: -1
        return "player/$mediaId?season=$s&episode=$e"
    }
    fun livePlayer(channelId: String) = "live_player/$channelId"
}

private data class TopNavItem(
    val route: String,
    val label: (AppStrings) -> String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val sideNavItems = listOf(
    TopNavItem(Routes.HOME, { it.navHome }, Icons.Filled.Home, Icons.Outlined.Home),
    TopNavItem(Routes.SEARCH, { it.navSearch }, Icons.Filled.Search, Icons.Outlined.Search),
    TopNavItem(Routes.LIVE_TV, { it.navLiveTv }, Icons.Filled.LiveTv, Icons.Outlined.LiveTv),
    TopNavItem(Routes.MOVIES, { it.navMovies }, Icons.Filled.Movie, Icons.Outlined.Movie),
    TopNavItem(Routes.SERIES, { it.navSeries }, Icons.Filled.Tv, Icons.Outlined.Tv),
    TopNavItem(Routes.PROFILE, { it.navProfile }, Icons.Filled.Person, Icons.Outlined.Person)
)

@Composable
fun LuminaAppRoot(
    viewModel: MainViewModel,
    formFactor: DeviceFormFactor
) {
    val appState by viewModel.uiState.collectAsStateWithLifecycle()
    val streamOverrides by viewModel.streamOverrides.collectAsStateWithLifecycle()
    val strings = remember(appState.language) { stringsFor(appState.language) }
    val layoutDirection = if (appState.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    LuminaTheme(isArabic = appState.language.isRtl) {
        CompositionLocalProvider(
            LocalAppStrings provides strings,
            LocalLayoutDirection provides layoutDirection
        ) {
            val navController = rememberNavController()
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination?.route
            var isMagicModalOpen by remember { mutableStateOf(false) }

            val showNavChrome = currentRoute in setOf(
                Routes.HOME,
                Routes.SEARCH,
                Routes.LIVE_TV,
                Routes.MOVIES,
                Routes.SERIES,
                Routes.PROFILE
            )

            fun navigateToTopTab(route: String) {
                isMagicModalOpen = false
                navController.navigate(route) {
                    popUpTo(Routes.HOME) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }

            if (isMagicModalOpen) {
                BackHandler {
                    isMagicModalOpen = false
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(LuminaNeonDarkBg)
            ) {
                Scaffold(
                    containerColor = LuminaBgPrimary,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        if (showNavChrome && formFactor == DeviceFormFactor.PHONE) {
                            FloatingNeonBottomBar(
                                currentRoute = currentRoute,
                                isMagicModalOpen = isMagicModalOpen,
                                onSelectRoute = ::navigateToTopTab,
                                onMagicOrbClick = { isMagicModalOpen = !isMagicModalOpen }
                            )
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (showNavChrome && formFactor == DeviceFormFactor.TABLET) {
                            LuminaTabletNavRail(
                                currentRoute = currentRoute,
                                isMagicModalOpen = isMagicModalOpen,
                                onSelect = ::navigateToTopTab,
                                onMagicClick = { isMagicModalOpen = !isMagicModalOpen }
                            )
                        } else if (showNavChrome && formFactor == DeviceFormFactor.TV) {
                            LuminaTvSidebar(
                                currentRoute = currentRoute,
                                isMagicModalOpen = isMagicModalOpen,
                                onSelect = ::navigateToTopTab,
                                onMagicClick = { isMagicModalOpen = !isMagicModalOpen }
                            )
                        }

                        NavHost(
                            navController = navController,
                            startDestination = Routes.SPLASH,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .let { mod ->
                                    if (showNavChrome) mod.windowInsetsPadding(WindowInsets.statusBars)
                                    else mod
                                },
                            enterTransition = {
                                fadeIn(animationSpec = tween(220)) + slideIntoContainer(
                                    towards = AnimatedContentTransitionScope.SlideDirection.Start,
                                    animationSpec = tween(240)
                                )
                            },
                            exitTransition = {
                                fadeOut(animationSpec = tween(180))
                            },
                            popEnterTransition = {
                                fadeIn(animationSpec = tween(220))
                            },
                            popExitTransition = {
                                fadeOut(animationSpec = tween(180)) + slideOutOfContainer(
                                    towards = AnimatedContentTransitionScope.SlideDirection.End,
                                    animationSpec = tween(240)
                                )
                            }
                        ) {
                            composable(Routes.SPLASH) {
                                SplashScreen(
                                    isInitialized = appState.isInitialized,
                                    hasUserName = appState.userName.isNotBlank(),
                                    onNavigateNext = { goToHome ->
                                        val dest = if (goToHome) Routes.HOME else Routes.ENTER_NAME
                                        navController.navigate(dest) {
                                            popUpTo(Routes.SPLASH) { inclusive = true }
                                        }
                                    }
                                )
                            }

                            composable(Routes.ENTER_NAME) {
                                EnterNameScreen(
                                    currentLanguage = appState.language,
                                    onSelectLanguage = viewModel::setLanguage,
                                    onContinue = { name ->
                                        viewModel.saveUserName(name)
                                        navController.navigate(Routes.HOME) {
                                            popUpTo(Routes.ENTER_NAME) { inclusive = true }
                                        }
                                    }
                                )
                            }

                            composable(Routes.HOME) {
                                HomeScreen(
                                    appState = appState,
                                    formFactor = formFactor,
                                    onOpenDetails = { vod ->
                                        navController.navigate(Routes.details(vod.id))
                                    },
                                    onPlayItem = { vod, s, e ->
                                        navController.navigate(Routes.player(vod.id, s, e))
                                    },
                                    onToggleWatchlist = viewModel::toggleWatchlist,
                                    onViewAllMovies = { navigateToTopTab(Routes.MOVIES) },
                                    onViewAllSeries = { navigateToTopTab(Routes.SERIES) }
                                )
                            }

                            composable(Routes.SEARCH) {
                                SearchScreen(
                                    appState = appState,
                                    formFactor = formFactor,
                                    onOpenDetails = { vod ->
                                        navController.navigate(Routes.details(vod.id))
                                    },
                                    onPlayLiveChannel = { ch ->
                                        navController.navigate(Routes.livePlayer(ch.id))
                                    },
                                    onToggleFavoriteChannel = viewModel::toggleFavoriteChannel,
                                    onRecordSearch = viewModel::recordSearchQuery,
                                    onRemoveSearchQuery = viewModel::removeSearchQuery,
                                    onClearSearchHistory = viewModel::clearSearchHistory
                                )
                            }

                            composable(Routes.LIVE_TV) {
                                LiveTvScreen(
                                    appState = appState,
                                    formFactor = formFactor,
                                    onSelectChannel = { ch ->
                                        navController.navigate(Routes.livePlayer(ch.id))
                                    },
                                    onToggleFavorite = viewModel::toggleFavoriteChannel
                                )
                            }

                            composable(Routes.MOVIES) {
                                MoviesScreen(
                                    appState = appState,
                                    formFactor = formFactor,
                                    onOpenDetails = { vod ->
                                        navController.navigate(Routes.details(vod.id))
                                    },
                                    onPlayItem = { vod ->
                                        navController.navigate(Routes.player(vod.id))
                                    },
                                    onToggleWatchlist = viewModel::toggleWatchlist
                                )
                            }

                            composable(Routes.SERIES) {
                                SeriesScreen(
                                    appState = appState,
                                    formFactor = formFactor,
                                    onOpenDetails = { vod ->
                                        navController.navigate(Routes.details(vod.id))
                                    },
                                    onPlayItem = { vod, s, e ->
                                        navController.navigate(Routes.player(vod.id, s, e))
                                    },
                                    onToggleWatchlist = viewModel::toggleWatchlist
                                )
                            }

                            composable(Routes.PROFILE) {
                                ProfileScreen(
                                    appState = appState,
                                    onUpdateName = viewModel::saveUserName,
                                    onSelectLanguage = viewModel::setLanguage,
                                    onOpenDetails = { vod ->
                                        navController.navigate(Routes.details(vod.id))
                                    },
                                    onPlayFromHistory = { vod, s, e ->
                                        navController.navigate(Routes.player(vod.id, s, e))
                                    },
                                    onRemoveWatchlist = viewModel::removeFromWatchlist,
                                    onRemoveHistoryItem = viewModel::removeWatchHistoryItem,
                                    onClearWatchHistory = viewModel::clearWatchHistory,
                                    onExploreContent = { navigateToTopTab(Routes.HOME) },
                                    onConnectCatalogUrl = viewModel::connectCustomCatalog,
                                    onResetCatalogToPreview = viewModel::resetToPreviewCatalog,
                                    onClearAllData = {
                                        viewModel.clearAllLocalData {
                                            navController.navigate(Routes.ENTER_NAME) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    inclusive = true
                                                }
                                            }
                                        }
                                    }
                                )
                            }

                            composable(MagicCategory.MUSIC.route) {
                                MagicMusicScreen(
                                    language = appState.language,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(MagicCategory.TRIVIA.route) {
                                MagicTriviaScreen(
                                    language = appState.language,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(MagicCategory.XO.route) {
                                MagicXoScreen(
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(MagicCategory.CINEMA.route) {
                                MagicCinemaScreen(
                                    appState = appState,
                                    formFactor = formFactor,
                                    onBack = { navController.popBackStack() },
                                    onOpenMovies = { navigateToTopTab(Routes.MOVIES) },
                                    onOpenSeries = { navigateToTopTab(Routes.SERIES) },
                                    onOpenDetails = { vod ->
                                        navController.navigate(Routes.details(vod.id))
                                    }
                                )
                            }

                            composable(MagicCategory.PUZZLE.route) {
                                MagicPuzzleScreen(
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(MagicCategory.PAINT.route) {
                                MagicPaintScreen(
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(
                                route = Routes.DETAILS,
                                arguments = listOf(navArgument("mediaId") { type = NavType.StringType })
                            ) { entry ->
                                val mediaId = entry.arguments?.getString("mediaId").orEmpty()
                                val item = appState.catalog.firstOrNull { it.id == mediaId }
                                if (item != null) {
                                    DetailsScreen(
                                        item = item,
                                        appState = appState,
                                        formFactor = formFactor,
                                        onBack = { navController.popBackStack() },
                                        onPlay = { vod, s, e ->
                                            navController.navigate(Routes.player(vod.id, s, e))
                                        },
                                        onToggleWatchlist = viewModel::toggleWatchlist,
                                        onOpenSimilar = { similar ->
                                            navController.navigate(Routes.details(similar.id))
                                        }
                                    )
                                }
                            }

                            composable(
                                route = Routes.PLAYER,
                                arguments = listOf(
                                    navArgument("mediaId") { type = NavType.StringType },
                                    navArgument("season") { type = NavType.IntType; defaultValue = -1 },
                                    navArgument("episode") { type = NavType.IntType; defaultValue = -1 }
                                )
                            ) { entry ->
                                val mediaId = entry.arguments?.getString("mediaId").orEmpty()
                                val seasonArg = entry.arguments?.getInt("season")?.takeIf { it > 0 }
                                val episodeArg = entry.arguments?.getInt("episode")?.takeIf { it > 0 }
                                val item = appState.catalog.firstOrNull { it.id == mediaId }
                                if (item != null) {
                                    val episodeUrl = if (seasonArg != null && episodeArg != null) {
                                        item.seasons.firstOrNull { it.seasonNumber == seasonArg }
                                            ?.episodes?.firstOrNull { it.episodeNumber == episodeArg }
                                            ?.streamUrl
                                    } else null
                                    val resolvedUrl = remember(streamOverrides, item, seasonArg, episodeArg) {
                                        viewModel.resolveStreamUrl(
                                            mediaId = item.id,
                                            seasonNumber = seasonArg,
                                            episodeNumber = episodeArg,
                                            defaultUrl = episodeUrl ?: item.streamUrl
                                        )
                                    }
                                    VideoPlayerScreen(
                                        item = item,
                                        language = appState.language,
                                        seasonNumber = seasonArg,
                                        episodeNumber = episodeArg,
                                        initialStreamUrl = resolvedUrl,
                                        onLoadSavedPosition = {
                                            viewModel.getSavedPositionMs(item.id, seasonArg, episodeArg)
                                        },
                                        onSaveProgress = { posMs, durMs ->
                                            viewModel.recordWatchProgress(
                                                mediaId = item.id,
                                                mediaType = item.mediaType,
                                                seasonNumber = seasonArg,
                                                episodeNumber = episodeArg,
                                                positionMs = posMs,
                                                durationMs = durMs
                                            )
                                        },
                                        onAttachStreamUrl = { url ->
                                            val key = com.example.data.repository.VodRepository.buildHistoryKey(
                                                item.id,
                                                seasonArg,
                                                episodeArg
                                            )
                                            viewModel.setStreamOverride(key, url)
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                }
                            }

                            composable(
                                route = Routes.LIVE_PLAYER,
                                arguments = listOf(navArgument("channelId") { type = NavType.StringType })
                            ) { entry ->
                                val channelId = entry.arguments?.getString("channelId").orEmpty()
                                val channel = appState.liveChannels.firstOrNull { it.id == channelId }
                                    ?: appState.liveChannels.firstOrNull()
                                if (channel != null) {
                                    LivePlayerScreen(
                                        initialChannel = channel,
                                        allChannels = appState.liveChannels,
                                        language = appState.language,
                                        resolveStreamUrl = { ch ->
                                            viewModel.resolveStreamUrl(
                                                mediaId = ch.id,
                                                defaultUrl = ch.streamUrl
                                            )
                                        },
                                        onAttachStreamUrl = { chId, url ->
                                            viewModel.setStreamOverride(chId, url)
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                }
                            }
                        }
                    }
                }

                // Futuristic Dark Glassmorphism Magic Entertainment Hub Modal
                MagicHubModal(
                    visible = isMagicModalOpen,
                    onDismiss = { isMagicModalOpen = false },
                    onSelectCategory = { category ->
                        isMagicModalOpen = false
                        navController.navigate(category.route)
                    }
                )

                // Automatic Offline Overlay (preserves NavHost backstack underneath!)
                val showOfflineOverlay = !appState.isOnline &&
                    currentRoute != null &&
                    currentRoute != Routes.SPLASH &&
                    currentRoute != Routes.ENTER_NAME

                AnimatedVisibility(
                    visible = showOfflineOverlay,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    NoInternetScreen(
                        onRetry = { viewModel.refreshConnectivity() }
                    )
                }
            }
        }
    }
}

@Composable
private fun LuminaTabletNavRail(
    currentRoute: String?,
    isMagicModalOpen: Boolean,
    onSelect: (String) -> Unit,
    onMagicClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    Row(modifier = Modifier.fillMaxHeight()) {
        NavigationRail(
            containerColor = LuminaNeonDarkBg,
            header = {
                Column(
                    modifier = Modifier.padding(top = 14.dp, bottom = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LuminaLogoMark(size = 32.dp)
                    MagicNeonOrb(
                        isActive = isMagicModalOpen,
                        label = strings.navMagic,
                        onClick = onMagicClick,
                        orbSize = 44.dp
                    )
                }
            },
            modifier = Modifier.safeDrawingPadding()
        ) {
            sideNavItems.forEach { navItem ->
                val selected = currentRoute == navItem.route && !isMagicModalOpen
                NavigationRailItem(
                    selected = selected,
                    onClick = { onSelect(navItem.route) },
                    icon = {
                        Icon(
                            imageVector = if (selected) navItem.selectedIcon else navItem.unselectedIcon,
                            contentDescription = navItem.label(strings)
                        )
                    },
                    label = {
                        Text(
                            text = navItem.label(strings),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = LuminaNeonCyan,
                        selectedTextColor = LuminaTextPrimary,
                        indicatorColor = LuminaNeonPurple.copy(alpha = 0.28f),
                        unselectedIconColor = LuminaTextSecondary,
                        unselectedTextColor = LuminaTextSecondary
                    ),
                    modifier = Modifier
                        .luminaFocusable(shape = RoundedCornerShape(14.dp))
                        .testTag("nav_${navItem.route}")
                )
            }
        }
        VerticalDivider(color = LuminaBorder, thickness = 1.dp)
    }
}

@Composable
private fun LuminaTvSidebar(
    currentRoute: String?,
    isMagicModalOpen: Boolean,
    onSelect: (String) -> Unit,
    onMagicClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    Row(modifier = Modifier.fillMaxHeight()) {
        Column(
            modifier = Modifier
                .width(224.dp)
                .fillMaxHeight()
                .background(LuminaNeonDarkBg)
                .safeDrawingPadding()
                .padding(horizontal = 14.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                LuminaLogoMark(size = 34.dp)
                Text(
                    text = strings.appName,
                    style = MaterialTheme.typography.titleLarge,
                    color = LuminaTextPrimary
                )
            }

            // Magic Orb Trigger in TV Sidebar
            Surface(
                color = if (isMagicModalOpen) LuminaNeonPurple.copy(alpha = 0.28f) else Color(0xFF14172B),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.2.dp, LuminaNeonCyan.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .luminaFocusable(shape = RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onMagicClick)
                    .testTag("nav_magic_tv")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = strings.navMagic,
                        tint = LuminaNeonCyan,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = strings.navMagic,
                        style = MaterialTheme.typography.titleSmall,
                        color = LuminaTextPrimary
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            sideNavItems.forEach { navItem ->
                val selected = currentRoute == navItem.route && !isMagicModalOpen
                Surface(
                    color = if (selected) LuminaPrimaryAccent.copy(alpha = 0.24f) else Color.Transparent,
                    shape = RoundedCornerShape(14.dp),
                    border = if (selected) BorderStroke(1.dp, LuminaPrimaryAccent) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .luminaFocusable(shape = RoundedCornerShape(14.dp))
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelect(navItem.route) }
                        .testTag("nav_${navItem.route}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(
                            imageVector = if (selected) navItem.selectedIcon else navItem.unselectedIcon,
                            contentDescription = navItem.label(strings),
                            tint = if (selected) LuminaSecondaryAccent else LuminaTextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = navItem.label(strings),
                            style = MaterialTheme.typography.titleSmall,
                            color = if (selected) LuminaTextPrimary else LuminaTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        VerticalDivider(color = LuminaBorder, thickness = 1.dp)
    }
}
