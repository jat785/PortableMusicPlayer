package com.example.pmp_phoneside.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.pmp_phoneside.data.local.Wallpaper
import com.example.pmp_phoneside.domain.model.CropViewport
import kotlin.math.roundToInt

/** 编辑预览、设置缩略图和实际页面用相同的裁剪算法，图片透明度不影响上方控件。 */
@Composable
internal fun WallpaperLayer(wallpaper: Wallpaper, modifier: Modifier) {
    val image = remember(wallpaper.bitmap) { wallpaper.bitmap.asImageBitmap() }
    val frame = wallpaper.frame
    Canvas(modifier.background(MaterialTheme.colorScheme.background)) {
        if (size.isEmpty() || frame.opacity == 0f) return@Canvas
        val crop = CropViewport(image.width, image.height, size.width, size.height).crop(frame)
        val w = crop.width.roundToInt().coerceIn(1, image.width)
        val h = crop.height.roundToInt().coerceIn(1, image.height)
        drawImage(
            image = image,
            srcOffset = IntOffset(
                crop.left.roundToInt().coerceIn(0, image.width - w),
                crop.top.roundToInt().coerceIn(0, image.height - h)
            ),
            srcSize = IntSize(w, h),
            dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
            alpha = frame.opacity
        )
    }
}
