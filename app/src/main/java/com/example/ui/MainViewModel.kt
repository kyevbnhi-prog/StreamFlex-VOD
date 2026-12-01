package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.LuminaDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.WatchHistoryEntity
import com.example.data.network.ConnectivityObserver
import com.example.data.remote.VodCatalogApi
import com.example.data.repository.VodRepository
import com.example.localization.AppLanguage
import com.example.model.LiveChannel
import com.example.model.MediaType
import com.example.model.VodItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LuminaAppState(
    val isInitialized: Boolean = false,
    val userName: String = "",
    val language: AppLanguage = AppLanguage.EN,
    val isOnline: Boolean = true,
    val catalog: List<VodItem> = emptyList(),
    val liveChannels: List<LiveChannel> = emptyList(),
    val watchlistIds: Set<String> = emptySet(),
    val watchHistory: List<WatchHistoryEntity> = emptyList(),
    val searchHistory: List<String> = emptyList(),
    val favoriteChannelIds: Set<String> = emptySet(),
    val customCatalogUrl: String = "",
    val isCustomCatalogActive: Boolean = false,
    val isLoadingCatalog: Boolean = false,
    val catalogError: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = LuminaDatabase.getInstance(application)
    private val prefs = UserPreferencesRepository(application)
    private val repository = VodRepository(
        dao = database.luminaDao(),
        prefs = prefs,
        api = VodCatalogApi.create()
    )
    private val connectivityObserver = ConnectivityObserver(application)

    private val _catalog = MutableStateFlow(repository.getPreviewVodCatalog())
    private val _liveChannels = MutableStateFlow(repository.getPreviewLiveChannels())
    private val _isCustomCatalogActive = MutableStateFlow(false)
    private val _isLoadingCatalog = MutableStateFlow(false)
    private val _catalogError = MutableStateFlow<String?>(null)
    private val _isInitialized = MutableStateFlow(false)

    // Runtime user-supplied stream URL overrides for testing/playing valid media sources
    private val _streamOverrides = MutableStateFlow<Map<String, String>>(emptyMap())
    val streamOverrides: StateFlow<Map<String, String>> = _streamOverrides.asStateFlow()

    val uiState: StateFlow<LuminaAppState> = combine(
        _isInitialized,
        repository.userName,
        repository.language,
        connectivityObserver.isOnline,
        _catalog,
        _liveChannels,
        repository.watchlistIds,
        repository.watchHistory,
        repository.searchHistory,
        repository.favoriteChannelIds,
        repository.customCatalogUrl,
        _isCustomCatalogActive,
        _isLoadingCatalog,
        _catalogError
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        LuminaAppState(
            isInitialized = values[0] as Boolean,
            userName = values[1] as String,
            language = values[2] as AppLanguage,
            isOnline = values[3] as Boolean,
            catalog = values[4] as List<VodItem>,
            liveChannels = values[5] as List<LiveChannel>,
            watchlistIds = values[6] as Set<String>,
            watchHistory = values[7] as List<WatchHistoryEntity>,
            searchHistory = values[8] as List<String>,
            favoriteChannelIds = values[9] as Set<String>,
            customCatalogUrl = values[10] as String,
            isCustomCatalogActive = values[11] as Boolean,
            isLoadingCatalog = values[12] as Boolean,
            catalogError = values[13] as String?
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LuminaAppState(
            catalog = repository.getPreviewVodCatalog(),
            liveChannels = repository.getPreviewLiveChannels(),
            isOnline = connectivityObserver.isOnline.value
        )
    )

    init {
        viewModelScope.launch {
            // Ensure initial preferences are read before splash finishes
            repository.userName.first()
            val savedCatalogUrl = repository.customCatalogUrl.first()
            if (savedCatalogUrl.isNotBlank()) {
                loadCustomCatalogInternal(savedCatalogUrl)
            }
            _isInitialized.value = true
        }
    }

    fun saveUserName(name: String) {
        viewModelScope.launch {
            repository.saveUserName(name)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.saveLanguage(language)
        }
    }

    fun toggleWatchlist(item: VodItem) {
        viewModelScope.launch {
            val isSaved = uiState.value.watchlistIds.contains(item.id)
            repository.toggleWatchlist(item, isSaved)
        }
    }

    fun removeFromWatchlist(mediaId: String) {
        viewModelScope.launch {
            repository.removeFromWatchlist(mediaId)
        }
    }

    fun recordWatchProgress(
        mediaId: String,
        mediaType: MediaType,
        seasonNumber: Int?,
        episodeNumber: Int?,
        positionMs: Long,
        durationMs: Long
    ) {
        viewModelScope.launch {
            repository.upsertWatchHistory(
                mediaId = mediaId,
                mediaType = mediaType,
                seasonNumber = seasonNumber,
                episodeNumber = episodeNumber,
                positionMs = positionMs,
                durationMs = durationMs
            )
        }
    }

    suspend fun getSavedPositionMs(
        mediaId: String,
        seasonNumber: Int?,
        episodeNumber: Int?
    ): Long {
        return repository.getSavedPositionMs(mediaId, seasonNumber, episodeNumber)
    }

    fun removeWatchHistoryItem(historyKey: String) {
        viewModelScope.launch {
            repository.removeWatchHistoryItem(historyKey)
        }
    }

    fun clearWatchHistory() {
        viewModelScope.launch {
            repository.clearWatchHistory()
        }
    }

    fun recordSearchQuery(query: String) {
        viewModelScope.launch {
            repository.recordSearchQuery(query)
        }
    }

    fun removeSearchQuery(query: String) {
        viewModelScope.launch {
            repository.removeSearchQuery(query)
        }
    }

    fun clearSearchHistory() {
        viewModelScope.launch {
            repository.clearSearchHistory()
        }
    }

    fun toggleFavoriteChannel(channelId: String) {
        viewModelScope.launch {
            val isFav = uiState.value.favoriteChannelIds.contains(channelId)
            repository.toggleFavoriteChannel(channelId, isFav)
        }
    }

    fun setStreamOverride(key: String, url: String) {
        val trimmed = url.trim()
        if (trimmed.isNotEmpty()) {
            _streamOverrides.value = _streamOverrides.value + (key to trimmed)
        }
    }

    fun resolveStreamUrl(
        mediaId: String,
        seasonNumber: Int? = null,
        episodeNumber: Int? = null,
        defaultUrl: String? = null
    ): String? {
        val key = VodRepository.buildHistoryKey(mediaId, seasonNumber, episodeNumber)
        return _streamOverrides.value[key]
            ?: _streamOverrides.value[mediaId]
            ?: defaultUrl?.takeIf { it.isNotBlank() }
    }

    fun connectCustomCatalog(url: String) {
        viewModelScope.launch {
            val trimmed = url.trim()
            if (trimmed.isEmpty()) {
                resetToPreviewCatalog()
                return@launch
            }
            loadCustomCatalogInternal(trimmed)
        }
    }

    private suspend fun loadCustomCatalogInternal(url: String) {
        _isLoadingCatalog.value = true
        _catalogError.value = null
        val result = repository.fetchRemoteCatalog(url)
        result.fold(
            onSuccess = { (items, channels) ->
                if (items.isNotEmpty()) _catalog.value = items
                if (channels.isNotEmpty()) _liveChannels.value = channels
                repository.saveCustomCatalogUrl(url)
                _isCustomCatalogActive.value = true
            },
            onFailure = { error ->
                _catalogError.value = error.localizedMessage ?: "Failed to load catalog"
            }
        )
        _isLoadingCatalog.value = false
    }

    fun resetToPreviewCatalog() {
        viewModelScope.launch {
            repository.saveCustomCatalogUrl("")
            _catalog.value = repository.getPreviewVodCatalog()
            _liveChannels.value = repository.getPreviewLiveChannels()
            _isCustomCatalogActive.value = false
            _catalogError.value = null
        }
    }

    fun refreshConnectivity(): Boolean {
        return connectivityObserver.refreshConnectivity()
    }

    fun clearAllLocalData(onCleared: () -> Unit = {}) {
        viewModelScope.launch {
            repository.clearAllLocalData()
            _streamOverrides.value = emptyMap()
            resetToPreviewCatalog()
            onCleared()
        }
    }

    override fun onCleared() {
        super.onCleared()
        connectivityObserver.unregister()
    }
}
