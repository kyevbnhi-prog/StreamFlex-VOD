package com.example.data.repository

import com.example.data.local.FavoriteChannelEntity
import com.example.data.local.LuminaDao
import com.example.data.local.SearchHistoryEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.WatchHistoryEntity
import com.example.data.local.WatchlistEntity
import com.example.data.remote.RemoteLiveChannelDto
import com.example.data.remote.RemoteVodItemDto
import com.example.data.remote.VodCatalogApi
import com.example.localization.AppLanguage
import com.example.model.AudioTrackOption
import com.example.model.Episode
import com.example.model.Genre
import com.example.model.LiveCategory
import com.example.model.LiveChannel
import com.example.model.MediaType
import com.example.model.Season
import com.example.model.SubtitleTrack
import com.example.model.VodItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class VodRepository(
    private val dao: LuminaDao,
    private val prefs: UserPreferencesRepository,
    private val api: VodCatalogApi
) {
    val userName: Flow<String> = prefs.userName
    val language: Flow<AppLanguage> = prefs.language
    val customCatalogUrl: Flow<String> = prefs.customCatalogUrl

    val watchlistIds: Flow<Set<String>> = dao.observeWatchlist().map { list ->
        list.map { it.mediaId }.toSet()
    }

    val watchHistory: Flow<List<WatchHistoryEntity>> = dao.observeWatchHistory()

    val searchHistory: Flow<List<String>> = dao.observeSearchHistory().map { list ->
        list.map { it.query }
    }

    val favoriteChannelIds: Flow<Set<String>> = dao.observeFavoriteChannels().map { list ->
        list.map { it.channelId }.toSet()
    }

    fun getPreviewVodCatalog(): List<VodItem> = DemoCatalogDataSource.previewItems

    fun getPreviewLiveChannels(): List<LiveChannel> = DemoCatalogDataSource.previewChannels

    suspend fun fetchRemoteCatalog(url: String): Result<Pair<List<VodItem>, List<LiveChannel>>> {
        return try {
            val dto = api.fetchCatalog(url)
            val items = dto.items.map { it.toDomain() }
            val channels = dto.channels.map { it.toDomain() }
            Result.success(items to channels)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveUserName(name: String) = prefs.setUserName(name)

    suspend fun saveLanguage(language: AppLanguage) = prefs.setLanguage(language)

    suspend fun saveCustomCatalogUrl(url: String) = prefs.setCustomCatalogUrl(url)

    suspend fun toggleWatchlist(item: VodItem, isCurrentlySaved: Boolean) {
        if (isCurrentlySaved) {
            dao.removeFromWatchlist(item.id)
        } else {
            dao.addToWatchlist(
                WatchlistEntity(
                    mediaId = item.id,
                    mediaType = item.mediaType.name
                )
            )
        }
    }

    suspend fun removeFromWatchlist(mediaId: String) {
        dao.removeFromWatchlist(mediaId)
    }

    suspend fun getSavedPositionMs(
        mediaId: String,
        seasonNumber: Int?,
        episodeNumber: Int?
    ): Long {
        val key = buildHistoryKey(mediaId, seasonNumber, episodeNumber)
        return dao.getWatchHistoryByKey(key)?.positionMs ?: 0L
    }

    suspend fun upsertWatchHistory(
        mediaId: String,
        mediaType: MediaType,
        seasonNumber: Int?,
        episodeNumber: Int?,
        positionMs: Long,
        durationMs: Long
    ) {
        val key = buildHistoryKey(mediaId, seasonNumber, episodeNumber)
        dao.upsertWatchHistory(
            WatchHistoryEntity(
                historyKey = key,
                mediaId = mediaId,
                mediaType = mediaType.name,
                seasonNumber = seasonNumber,
                episodeNumber = episodeNumber,
                positionMs = positionMs.coerceAtLeast(0L),
                durationMs = durationMs.coerceAtLeast(0L),
                lastWatchedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun removeWatchHistoryItem(historyKey: String) {
        dao.deleteWatchHistoryByKey(historyKey)
    }

    suspend fun clearWatchHistory() {
        dao.clearWatchHistory()
    }

    suspend fun recordSearchQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.isNotEmpty()) {
            dao.upsertSearchQuery(SearchHistoryEntity(query = trimmed))
        }
    }

    suspend fun removeSearchQuery(query: String) {
        dao.deleteSearchQuery(query)
    }

    suspend fun clearSearchHistory() {
        dao.clearSearchHistory()
    }

    suspend fun toggleFavoriteChannel(channelId: String, isCurrentlyFavorite: Boolean) {
        if (isCurrentlyFavorite) {
            dao.removeFavoriteChannel(channelId)
        } else {
            dao.addFavoriteChannel(FavoriteChannelEntity(channelId = channelId))
        }
    }

    suspend fun clearAllLocalData() {
        dao.clearWatchlist()
        dao.clearWatchHistory()
        dao.clearSearchHistory()
        dao.clearFavoriteChannels()
        prefs.clearAll()
    }

    companion object {
        fun buildHistoryKey(mediaId: String, seasonNumber: Int?, episodeNumber: Int?): String {
            return if (seasonNumber != null && episodeNumber != null) {
                "$mediaId:s${seasonNumber}e${episodeNumber}"
            } else {
                mediaId
            }
        }
    }
}

private fun RemoteVodItemDto.toDomain(): VodItem {
    val type = if (mediaType.equals("SERIES", ignoreCase = true)) MediaType.SERIES else MediaType.MOVIE
    val mappedGenres = genres.mapNotNull { g ->
        Genre.entries.firstOrNull { it.name.equals(g.replace("-", "_"), ignoreCase = true) }
    }.ifEmpty { listOf(Genre.DRAMA) }

    return VodItem(
        id = id,
        mediaType = type,
        titleEn = titleEn,
        titleFr = titleFr ?: titleEn,
        titleAr = titleAr ?: titleEn,
        descriptionEn = descriptionEn,
        descriptionFr = descriptionFr ?: descriptionEn,
        descriptionAr = descriptionAr ?: descriptionEn,
        releaseYear = releaseYear,
        genres = mappedGenres,
        durationMinutes = durationMinutes,
        rating = rating,
        posterUrl = posterUrl,
        backdropUrl = backdropUrl,
        cardGradientStart = 0xFF281F54,
        cardGradientEnd = 0xFF0A3D5C,
        streamUrl = streamUrl,
        isDemoPreview = false,
        isFeatured = isFeatured,
        isTrending = isTrending,
        isPopular = isPopular,
        isRecentlyAdded = isRecentlyAdded,
        isRecommended = isRecommended,
        seasons = seasons.map { s ->
            Season(
                seasonNumber = s.seasonNumber,
                episodes = s.episodes.map { ep ->
                    Episode(
                        id = ep.id,
                        seasonNumber = ep.seasonNumber,
                        episodeNumber = ep.episodeNumber,
                        titleEn = ep.titleEn,
                        titleFr = ep.titleFr ?: ep.titleEn,
                        titleAr = ep.titleAr ?: ep.titleEn,
                        descriptionEn = ep.descriptionEn,
                        descriptionFr = ep.descriptionFr ?: ep.descriptionEn,
                        descriptionAr = ep.descriptionAr ?: ep.descriptionEn,
                        durationMinutes = ep.durationMinutes,
                        streamUrl = ep.streamUrl,
                        subtitleTracks = ep.subtitleTracks.map {
                            SubtitleTrack(it.id, it.languageCode, it.label, it.url)
                        },
                        audioTracks = ep.audioTracks.map {
                            AudioTrackOption(it.id, it.languageCode, it.label)
                        }
                    )
                }
            )
        },
        subtitleTracks = subtitleTracks.map {
            SubtitleTrack(it.id, it.languageCode, it.label, it.url)
        },
        audioTracks = audioTracks.map {
            AudioTrackOption(it.id, it.languageCode, it.label)
        }
    )
}

private fun RemoteLiveChannelDto.toDomain(): LiveChannel {
    val cat = LiveCategory.entries.firstOrNull {
        it.name.equals(category, ignoreCase = true)
    } ?: LiveCategory.CINEMA
    return LiveChannel(
        id = id,
        channelNumber = channelNumber,
        callsign = callsign,
        nameEn = nameEn,
        nameFr = nameFr ?: nameEn,
        nameAr = nameAr ?: nameEn,
        currentProgramEn = currentProgramEn,
        currentProgramFr = currentProgramFr ?: currentProgramEn,
        currentProgramAr = currentProgramAr ?: currentProgramEn,
        nextProgramEn = nextProgramEn,
        nextProgramFr = nextProgramFr ?: nextProgramEn,
        nextProgramAr = nextProgramAr ?: nextProgramEn,
        category = cat,
        primaryColorHex = 0xFF7C5CFF,
        secondaryColorHex = 0xFF191F2B,
        resolutionLabel = resolutionLabel,
        streamUrl = streamUrl,
        isDemoPreview = false
    )
}
