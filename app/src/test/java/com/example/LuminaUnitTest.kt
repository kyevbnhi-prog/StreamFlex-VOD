package com.example

import com.example.data.repository.DemoCatalogDataSource
import com.example.data.repository.VodRepository
import com.example.localization.AppLanguage
import com.example.localization.stringsFor
import com.example.model.MediaType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LuminaUnitTest {

    @Test
    fun `multilingual strings support english french and arabic rtl`() {
        val en = stringsFor(AppLanguage.EN)
        val fr = stringsFor(AppLanguage.FR)
        val ar = stringsFor(AppLanguage.AR)

        assertFalse(AppLanguage.EN.isRtl)
        assertFalse(AppLanguage.FR.isRtl)
        assertTrue(AppLanguage.AR.isRtl)

        assertEquals("Your watchlist is empty.", en.emptyWatchlistMessage)
        assertEquals("You haven't watched anything yet.", en.emptyHistoryMessage)
        assertEquals("No Internet Connection", en.noInternetTitle)

        assertEquals("Votre liste est vide.", fr.emptyWatchlistMessage)
        assertEquals("Vous n'avez encore rien regardé.", fr.emptyHistoryMessage)
        assertEquals("Aucune connexion Internet", fr.noInternetTitle)

        assertEquals("قائمة المشاهدة فارغة.", ar.emptyWatchlistMessage)
        assertEquals("لم تشاهد أي شيء بعد.", ar.emptyHistoryMessage)
        assertEquals("لا يوجد اتصال بالإنترنت", ar.noInternetTitle)

        assertEquals("Magic", en.navMagic)
        assertEquals("Magie", fr.navMagic)
        assertEquals("السحر", ar.navMagic)
        assertEquals("Music", en.catMusicTitle)
        assertEquals("Dessin", fr.catPaintTitle)
        assertEquals("ألغاز", ar.catPuzzleTitle)
    }

    @Test
    fun `demo preview catalog has movies series and live channels with no fabricated stream urls`() {
        val items = DemoCatalogDataSource.previewItems
        val channels = DemoCatalogDataSource.previewChannels

        assertTrue(items.any { it.mediaType == MediaType.MOVIE })
        assertTrue(items.any { it.mediaType == MediaType.SERIES && it.seasons.isNotEmpty() })
        assertTrue(channels.isNotEmpty())

        items.forEach { item ->
            assertTrue(item.isDemoPreview)
            assertNull(item.streamUrl)
            assertTrue(item.localizedTitle(AppLanguage.EN).isNotBlank())
            assertTrue(item.localizedTitle(AppLanguage.FR).isNotBlank())
            assertTrue(item.localizedTitle(AppLanguage.AR).isNotBlank())
        }

        channels.forEach { channel ->
            assertTrue(channel.isDemoPreview)
            assertNull(channel.streamUrl)
            assertTrue(channel.localizedName(AppLanguage.EN).isNotBlank())
            assertTrue(channel.localizedName(AppLanguage.FR).isNotBlank())
            assertTrue(channel.localizedName(AppLanguage.AR).isNotBlank())
        }
    }

    @Test
    fun `history key differentiates movies and series episodes`() {
        assertEquals("mov_1", VodRepository.buildHistoryKey("mov_1", null, null))
        assertEquals("ser_1:s2e3", VodRepository.buildHistoryKey("ser_1", 2, 3))
    }
}
