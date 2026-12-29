package com.example.pmp_phoneside.domain.model

import kotlin.math.min

internal enum class ThemeMode { SYSTEM, LIGHT, DARK }
internal enum class BackgroundPage { HOME, PLAYER }

/** 相对位置与屏幕像素无关。0 在左/上边缘，1 在右/下边缘。 */
internal data class Framing(
    val x: Float = 0.5f,
    val y: Float = 0.5f,
    val zoom: Float = 1f,
    val opacity: Float = 0.35f
)

/** 把取景框映射到图片像素，保证缩放和平移时图像始终铺满视口。 */
internal class CropViewport(
    private val imageWidth: Int,
    private val imageHeight: Int,
    private val viewWidth: Float,
    private val viewHeight: Float
) {
    private val fit = min(imageWidth / viewWidth, imageHeight / viewHeight)

    fun crop(frame: Framing): Crop {
        val scale = fit / frame.zoom
        val width = (viewWidth * scale).coerceAtMost(imageWidth.toFloat())
        val height = (viewHeight * scale).coerceAtMost(imageHeight.toFloat())
        return Crop((imageWidth - width) * frame.x, (imageHeight - height) * frame.y, width, height)
    }

    /** 双指缩放以手势中心为锚点，拖动距离按当前缩放倍率折算。 */
    fun transform(
        frame: Framing, panX: Float, panY: Float, zoomChange: Float,
        focusX: Float = viewWidth / 2, focusY: Float = viewHeight / 2
    ): Framing {
        val next = frame.copy(zoom = (frame.zoom * zoomChange).coerceIn(1f, 4f))
        val before = crop(frame)
        val after = crop(next)
        fun position(start: Float, focus: Float, pan: Float, range: Float): Float {
            if (range < 0.001f) return 0.5f
            val offset = start + focus * (fit / frame.zoom - fit / next.zoom) - pan * fit / next.zoom
            return (offset / range).coerceIn(0f, 1f)
        }
        return next.copy(
            x = position(before.left, focusX, panX, imageWidth - after.width),
            y = position(before.top, focusY, panY, imageHeight - after.height)
        )
    }
}

internal data class Crop(val left: Float, val top: Float, val width: Float, val height: Float)
