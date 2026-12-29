package com.example.pmp_phoneside.domain.model

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaylistCatalogTest {
    private val a = MusicItem("1", "Same", 100, "https://example.org/a")
    private val b = MusicItem("2", "Same", 200, "https://example.org/b")
    private val c = MusicItem("3", "Other", 300, "https://example.org/c")

    @Test
    fun enforcesUniqueNamesAndStableIds() {
        val catalog = PlaylistCatalog().create("  Mix  ").create("睡前")
        val mix = catalog.playlists.first()
        assertEquals("Mix", mix.name)
        assertFalse(catalog.canName("  "))
        assertFalse(catalog.canName(" MIX "))
        assertThrows(IllegalArgumentException::class.java) { catalog.create("mix") }
        assertThrows(IllegalArgumentException::class.java) { catalog.rename(mix.id, "睡前") }
        assertEquals("新名字", catalog.rename(mix.id, "新名字").find(mix.id)?.name)
    }

    @Test
    fun batchAddAndRemoveUseIdsRatherThanTitles() {
        val list = PlaylistCatalog().create("A", listOf(a, a)).playlists.single()
        val updated = list.add(listOf(b, c, b, a))
        assertEquals(listOf(a, b, c), updated.songs)
        assertEquals(listOf(b), updated.remove(setOf(a.id, c.id)).songs)
        assertEquals(listOf(a), list.songs)
    }

    @Test
    fun reorderingAndDeletingDoNotChangeQueueOrOtherPlaylist() {
        val catalog = PlaylistCatalog().create("A", listOf(a, b, c)).create("B", listOf(a))
        val first = catalog.playlists.first()
        val queue = first.songs
        val moved = catalog.update(first.id) { it.move(0, 2) }
        assertEquals(listOf(b, c, a), moved.find(first.id)?.songs)
        assertEquals(first, first.move(2, 3))
        assertEquals(first, first.move(0, -1))
        val remaining = moved.delete(first.id)
        assertEquals(listOf(a), remaining.playlists.single().songs)
        assertEquals(listOf(a, b, c), queue)
    }

    @Test
    fun localSnapshotRoundTripPreservesOrderAndEmptyPlaylists() {
        val catalog = PlaylistCatalog().create("空").create("B", listOf(b, a))
        val gson = Gson()
        val restored = gson.fromJson(gson.toJson(catalog), PlaylistCatalog::class.java)
        assertEquals(catalog, restored)
        assertTrue(restored.playlists.first().songs.isEmpty())
    }
}
