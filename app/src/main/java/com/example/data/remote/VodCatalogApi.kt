package com.example.data.remote

import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Url
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class RemoteSubtitleDto(
    val id: String,
    val languageCode: String,
    val label: String,
    val url: String? = null
)

@JsonClass(generateAdapter = true)
data class RemoteAudioTrackDto(
    val id: String,
    val languageCode: String,
    val label: String
)

@JsonClass(generateAdapter = true)
data class RemoteEpisodeDto(
    val id: String,
    val seasonNumber: Int,
    val episodeNumber: Int,
    val titleEn: String,
    val titleFr: String? = null,
    val titleAr: String? = null,
    val descriptionEn: String = "",
    val descriptionFr: String? = null,
    val descriptionAr: String? = null,
    val durationMinutes: Int = 45,
    val streamUrl: String? = null,
    val subtitleTracks: List<RemoteSubtitleDto> = emptyList(),
    val audioTracks: List<RemoteAudioTrackDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class RemoteSeasonDto(
    val seasonNumber: Int,
    val episodes: List<RemoteEpisodeDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class RemoteVodItemDto(
    val id: String,
    val mediaType: String, // "MOVIE" or "SERIES"
    val titleEn: String,
    val titleFr: String? = null,
    val titleAr: String? = null,
    val descriptionEn: String = "",
    val descriptionFr: String? = null,
    val descriptionAr: String? = null,
    val releaseYear: Int = 2025,
    val genres: List<String> = emptyList(),
    val durationMinutes: Int = 110,
    val rating: Double = 8.0,
    val posterUrl: String? = null,
    val backdropUrl: String? = null,
    val streamUrl: String? = null,
    val isFeatured: Boolean = false,
    val isTrending: Boolean = false,
    val isPopular: Boolean = false,
    val isRecentlyAdded: Boolean = false,
    val isRecommended: Boolean = false,
    val seasons: List<RemoteSeasonDto> = emptyList(),
    val subtitleTracks: List<RemoteSubtitleDto> = emptyList(),
    val audioTracks: List<RemoteAudioTrackDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class RemoteLiveChannelDto(
    val id: String,
    val channelNumber: Int,
    val callsign: String,
    val nameEn: String,
    val nameFr: String? = null,
    val nameAr: String? = null,
    val currentProgramEn: String = "",
    val currentProgramFr: String? = null,
    val currentProgramAr: String? = null,
    val nextProgramEn: String = "",
    val nextProgramFr: String? = null,
    val nextProgramAr: String? = null,
    val category: String = "CINEMA",
    val resolutionLabel: String = "HD",
    val streamUrl: String? = null
)

@JsonClass(generateAdapter = true)
data class RemoteVodCatalogDto(
    val items: List<RemoteVodItemDto> = emptyList(),
    val channels: List<RemoteLiveChannelDto> = emptyList()
)

interface VodCatalogApi {
    @GET
    suspend fun fetchCatalog(@Url catalogUrl: String): RemoteVodCatalogDto

    companion object {
        fun create(): VodCatalogApi {
            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl("https://localhost/")
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()
                .create(VodCatalogApi::class.java)
        }
    }
}
