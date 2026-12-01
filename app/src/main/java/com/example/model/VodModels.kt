package com.example.model

import androidx.annotation.DrawableRes
import com.example.localization.AppLanguage
import com.example.localization.AppStrings

enum class MediaType {
    MOVIE,
    SERIES
}

enum class Genre {
    ALL,
    SCI_FI,
    THRILLER,
    FANTASY,
    ACTION,
    DRAMA,
    DOCUMENTARY,
    ANIMATION,
    CRIME;

    fun localizedName(strings: AppStrings): String = when (this) {
        ALL -> strings.genreAll
        SCI_FI -> strings.genreSciFi
        THRILLER -> strings.genreThriller
        FANTASY -> strings.genreFantasy
        ACTION -> strings.genreAction
        DRAMA -> strings.genreDrama
        DOCUMENTARY -> strings.genreDocumentary
        ANIMATION -> strings.genreAnimation
        CRIME -> strings.genreCrime
    }
}

enum class SortOption {
    TRENDING,
    TOP_RATED,
    NEWEST,
    ALPHABETICAL;

    fun localizedName(strings: AppStrings): String = when (this) {
        TRENDING -> strings.sortTrending
        TOP_RATED -> strings.sortTopRated
        NEWEST -> strings.sortNewest
        ALPHABETICAL -> strings.sortAlphabetical
    }
}

enum class LiveCategory {
    ALL,
    FAVORITES,
    CINEMA,
    NEWS,
    SPORTS,
    DOCUMENTARY,
    SCIENCE,
    MUSIC,
    KIDS;

    fun localizedName(strings: AppStrings): String = when (this) {
        ALL -> strings.catAll
        FAVORITES -> strings.catFavorites
        CINEMA -> strings.catCinema
        NEWS -> strings.catNews
        SPORTS -> strings.catSports
        DOCUMENTARY -> strings.catDocumentary
        SCIENCE -> strings.catScience
        MUSIC -> strings.catMusic
        KIDS -> strings.catKids
    }
}

data class SubtitleTrack(
    val id: String,
    val languageCode: String,
    val label: String,
    val url: String? = null
)

data class AudioTrackOption(
    val id: String,
    val languageCode: String,
    val label: String
)

data class Episode(
    val id: String,
    val seasonNumber: Int,
    val episodeNumber: Int,
    val titleEn: String,
    val titleFr: String,
    val titleAr: String,
    val descriptionEn: String,
    val descriptionFr: String,
    val descriptionAr: String,
    val durationMinutes: Int,
    val streamUrl: String? = null,
    val subtitleTracks: List<SubtitleTrack> = emptyList(),
    val audioTracks: List<AudioTrackOption> = emptyList()
) {
    fun localizedTitle(language: AppLanguage): String = when (language) {
        AppLanguage.EN -> titleEn
        AppLanguage.FR -> titleFr
        AppLanguage.AR -> titleAr
    }

    fun localizedDescription(language: AppLanguage): String = when (language) {
        AppLanguage.EN -> descriptionEn
        AppLanguage.FR -> descriptionFr
        AppLanguage.AR -> descriptionAr
    }
}

data class Season(
    val seasonNumber: Int,
    val episodes: List<Episode>
)

data class VodItem(
    val id: String,
    val mediaType: MediaType,
    val titleEn: String,
    val titleFr: String,
    val titleAr: String,
    val descriptionEn: String,
    val descriptionFr: String,
    val descriptionAr: String,
    val releaseYear: Int,
    val genres: List<Genre>,
    val durationMinutes: Int,
    val rating: Double,
    @DrawableRes val posterRes: Int? = null,
    @DrawableRes val backdropRes: Int? = null,
    val posterUrl: String? = null,
    val backdropUrl: String? = null,
    val cardGradientStart: Long,
    val cardGradientEnd: Long,
    val streamUrl: String? = null,
    val isDemoPreview: Boolean = true,
    val isFeatured: Boolean = false,
    val isTrending: Boolean = false,
    val isPopular: Boolean = false,
    val isRecentlyAdded: Boolean = false,
    val isRecommended: Boolean = false,
    val seasons: List<Season> = emptyList(),
    val subtitleTracks: List<SubtitleTrack> = emptyList(),
    val audioTracks: List<AudioTrackOption> = emptyList()
) {
    fun localizedTitle(language: AppLanguage): String = when (language) {
        AppLanguage.EN -> titleEn
        AppLanguage.FR -> titleFr
        AppLanguage.AR -> titleAr
    }

    fun localizedDescription(language: AppLanguage): String = when (language) {
        AppLanguage.EN -> descriptionEn
        AppLanguage.FR -> descriptionFr
        AppLanguage.AR -> descriptionAr
    }
}

data class LiveChannel(
    val id: String,
    val channelNumber: Int,
    val callsign: String,
    val nameEn: String,
    val nameFr: String,
    val nameAr: String,
    val currentProgramEn: String,
    val currentProgramFr: String,
    val currentProgramAr: String,
    val nextProgramEn: String,
    val nextProgramFr: String,
    val nextProgramAr: String,
    val category: LiveCategory,
    val primaryColorHex: Long,
    val secondaryColorHex: Long,
    val resolutionLabel: String = "HD",
    val streamUrl: String? = null,
    val isDemoPreview: Boolean = true
) {
    fun localizedName(language: AppLanguage): String = when (language) {
        AppLanguage.EN -> nameEn
        AppLanguage.FR -> nameFr
        AppLanguage.AR -> nameAr
    }

    fun localizedCurrentProgram(language: AppLanguage): String = when (language) {
        AppLanguage.EN -> currentProgramEn
        AppLanguage.FR -> currentProgramFr
        AppLanguage.AR -> currentProgramAr
    }

    fun localizedNextProgram(language: AppLanguage): String = when (language) {
        AppLanguage.EN -> nextProgramEn
        AppLanguage.FR -> nextProgramFr
        AppLanguage.AR -> nextProgramAr
    }
}
