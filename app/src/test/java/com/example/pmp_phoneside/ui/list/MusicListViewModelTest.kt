package com.example.pmp_phoneside.ui.list

import com.example.pmp_phoneside.data.repository.MusicPage
import com.example.pmp_phoneside.domain.model.MusicItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class MusicListViewModelTest {
    private val main = StandardTestDispatcher()
    private val first = MusicItem("1", "Blue", 0, "https://example.org/1")
    private val second = MusicItem("2", "Red", 0, "https://example.org/2")

    @Before
    fun setUp() = Dispatchers.setMain(main)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun searchesLoadedSongsWithoutChangingTheirOrder() {
        val model = MusicListViewModel { MusicPage(listOf(first, second), hasNext = false) }
        model.search("  rED ")
        main.scheduler.runCurrent()
        assertEquals(listOf(second), model.state.visibleSongs)
        model.search(" ")
        assertEquals(listOf(first, second), model.state.visibleSongs)
    }

    @Test
    fun ignoresConcurrentLoadsAndStopsAtLastPage() {
        val requested = mutableListOf<Int>()
        val model = MusicListViewModel { page ->
            requested.add(page)
            val items = if (page == 0) listOf(first) else listOf(first, second)
            MusicPage(items, hasNext = page == 0)
        }
        assertTrue(model.state.loading)
        model.loadNextPage()
        main.scheduler.runCurrent()
        val originalQueue = model.state.visibleSongs
        model.loadNextPage()
        main.scheduler.runCurrent()
        model.loadNextPage()
        main.scheduler.runCurrent()
        assertEquals(listOf(0, 1), requested)
        assertEquals(listOf(first), originalQueue)
        assertEquals(listOf(first, second), model.state.visibleSongs)
        assertFalse(model.state.hasNext)
    }

    @Test
    fun skipsDuplicatesWithinAndAcrossPagesWithoutReplacingEarlierSongs() {
        val model = MusicListViewModel { page ->
            when (page) {
                0 -> MusicPage(listOf(first, first), true)
                1 -> MusicPage(listOf(first.copy(name = "Duplicate")), true)
                else -> MusicPage(listOf(second, first, second), false)
            }
        }
        main.scheduler.runCurrent()
        assertEquals(listOf(first), model.state.songs)
        model.loadNextPage()
        main.scheduler.runCurrent()
        assertEquals(listOf(first), model.state.songs)
        model.loadNextPage()
        main.scheduler.runCurrent()
        assertEquals(listOf(first, second), model.state.songs)
    }

    @Test
    fun failedPageRequiresExplicitRetryAndKeepsPreviousResults() {
        val requested = mutableListOf<Int>()
        val model = MusicListViewModel { page ->
            requested.add(page)
            if (requested.size == 2) throw IOException()
            MusicPage(listOf(if (page == 0) first else second), hasNext = page == 0)
        }
        main.scheduler.runCurrent()
        model.loadNextPage()
        main.scheduler.runCurrent()
        assertTrue(model.state.failed)
        assertFalse(model.state.loading)
        assertEquals(listOf(first), model.state.songs)
        model.loadNextPage()
        main.scheduler.runCurrent()
        assertEquals(listOf(0, 1, 1), requested)
        assertFalse(model.state.failed)
        assertEquals(listOf(first, second), model.state.songs)
    }
}
