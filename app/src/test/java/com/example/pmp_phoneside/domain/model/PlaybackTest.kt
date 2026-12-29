package com.example.pmp_phoneside.domain.model

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackTest {
    private val songs = (1..3).map { MusicItem("id$it", "song", 90000, "https://example.org/$it") }
    private val queue = PlaybackQueue(songs, "playlist-id", "Mix", listOf(2, 0, 1))
    private val progress = PlaybackProgress("id2", 42000L, PlaybackMode.SHUFFLE)

    @Test
    fun modeButtonCyclesThroughAllFourModes() {
        val modes = generateSequence(PlaybackMode.SEQUENTIAL) { it.next() }.take(5).toList()
        assertEquals(
            listOf(PlaybackMode.SEQUENTIAL, PlaybackMode.REPEAT_ALL, PlaybackMode.REPEAT_ONE,
                PlaybackMode.SHUFFLE, PlaybackMode.SEQUENTIAL),
            modes
        )
    }

    @Test
    fun restoresTrackAndPositionByIdAndPreservesShuffleOrder() {
        val gson = Gson()
        val restored = gson.fromJson(gson.toJson(queue), PlaybackQueue::class.java)
        val point = gson.fromJson(gson.toJson(progress), PlaybackProgress::class.java)
        assertEquals(queue, restored)
        assertEquals(progress, point)
        assertEquals(1 to 42000L, restored.resumePoint(point))
        assertTrue(restored.validOrder())
    }

    @Test
    fun invalidProgressAndShuffleIndicesAreNotApplied() {
        assertEquals(0 to 0L, queue.resumePoint(null))
        assertEquals(0 to 0L, queue.resumePoint(progress.copy(songId = "missing")))
        assertEquals(1 to 0L, queue.resumePoint(progress.copy(positionMs = -1)))
        for (bad in listOf(listOf(1), listOf(0, 0, 1), listOf(0, 2, 3))) {
            assertFalse(queue.copy(shuffleOrder = bad).validOrder())
        }
    }
}
