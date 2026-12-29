package com.example.pmp_phoneside.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CropViewportTest {
    private val viewport = CropViewport(1600, 900, 300f, 600f)

    @Test
    fun centersCropAndClampsPanToEdges() {
        val frame = Framing()
        assertEquals(Crop(575f, 0f, 450f, 900f), viewport.crop(frame))
        val left = viewport.transform(frame, 1000f, -1000f, 1f)
        val right = viewport.transform(frame, -1000f, 1000f, 1f)
        assertEquals(0f, viewport.crop(left).left)
        assertEquals(1150f, viewport.crop(right).left)
        assertEquals(0.5f, right.y)
    }

    @Test
    fun pinchPreservesThePointUnderTheFingers() {
        val start = Framing(opacity = 0.7f)
        val next = viewport.transform(start, 0f, 0f, 2f, 60f, 450f)
        val crop = viewport.crop(next)
        assertEquals(665f, crop.left + crop.width * 0.2f, 0.001f)
        assertEquals(675f, crop.top + crop.height * 0.75f, 0.001f)
        assertEquals(start.opacity, next.opacity)
    }

    @Test
    fun zoomPanAndRotationAlwaysKeepTheViewportCovered() {
        val max = viewport.transform(Framing(), 0f, 0f, 10f)
        assertEquals(4f, max.zoom)
        assertEquals(1f, viewport.transform(max, 0f, 0f, 0.1f).zoom)
        for (ratio in listOf(0.45f, 1f, 2.2f)) {
            val rotated = CropViewport(1600, 900, 500 * ratio, 500f)
            for (side in listOf(-1f, 0f, 1f)) {
                val crop = rotated.crop(rotated.transform(max, side * 9000, side * 9000, 1f))
                assertTrue(crop.left >= 0f && crop.left + crop.width <= 1600f)
                assertTrue(crop.top >= 0f && crop.top + crop.height <= 900f)
                assertEquals(ratio, crop.width / crop.height, 0.0001f)
            }
        }
    }
}
