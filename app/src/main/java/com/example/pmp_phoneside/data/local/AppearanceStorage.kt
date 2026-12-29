package com.example.pmp_phoneside.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.util.AtomicFile
import androidx.core.content.edit
import com.example.pmp_phoneside.domain.model.BackgroundPage
import com.example.pmp_phoneside.domain.model.Framing
import com.example.pmp_phoneside.domain.model.ThemeMode
import java.io.File
import java.io.IOException
import kotlin.math.max
import kotlin.math.sqrt

internal data class Wallpaper(val bitmap: Bitmap, val frame: Framing = Framing())

/** 图片仅在导入时访问系统选择器的 URI。保存经过解码的像素，不复制定位等照片元数据。 */
internal class AppearanceStorage(private val context: Context) {
    private val prefs = context.getSharedPreferences("appearance", Context.MODE_PRIVATE)

    var theme: ThemeMode
        get() = ThemeMode.entries.find { it.name == prefs.getString("theme", null) } ?: ThemeMode.SYSTEM
        set(value) = prefs.edit { putString("theme", value.name) }

    private fun file(page: BackgroundPage) =
        AtomicFile(File(context.noBackupFilesDir, "background-${page.name}"))

    fun importImage(uri: Uri): Wallpaper {
        require(uri.scheme == "content")
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            // 在解码前限制尺寸，避免把相机原图或超长截图全部读进内存。
            val w = info.size.width
            val h = info.size.height
            val scale = maxOf(1.0, max(w, h) / 2560.0, sqrt(w.toDouble() * h / 3_000_000))
            decoder.setTargetSize((w / scale).toInt().coerceAtLeast(1), (h / scale).toInt().coerceAtLeast(1))
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        }
        return Wallpaper(bitmap)
    }

    fun load(page: BackgroundPage): Wallpaper? {
        val bitmap = try {
            file(page).openRead().use { BitmapFactory.decodeStream(it) }
        } catch (_: IOException) {
            null
        } ?: return null
        val defaults = Framing()
        val frame = Framing(
            x = prefs.getFloat("$page.x", defaults.x),
            y = prefs.getFloat("$page.y", defaults.y),
            zoom = prefs.getFloat("$page.zoom", defaults.zoom),
            opacity = prefs.getFloat("$page.opacity", defaults.opacity)
        )
        return Wallpaper(bitmap, frame)
    }

    /** 只调取景和透明度时不重复压缩。替换失败则保留之前的图片。 */
    fun save(page: BackgroundPage, wallpaper: Wallpaper?, previous: Wallpaper?) {
        val file = file(page)
        if (wallpaper == null) {
            file.delete()
            prefs.edit {
                remove("$page.x")
                remove("$page.y")
                remove("$page.zoom")
                remove("$page.opacity")
            }
            return
        }
        val bitmap = wallpaper.bitmap
        if (bitmap !== previous?.bitmap) {
            val stream = file.startWrite()
            try {
                val format = if (bitmap.hasAlpha()) Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
                if (!bitmap.compress(format, 94, stream)) throw IOException("Image encoding failed")
                file.finishWrite(stream)
            } catch (e: Exception) {
                file.failWrite(stream)
                throw e
            }
        }
        val frame = wallpaper.frame
        prefs.edit {
            putFloat("$page.x", frame.x)
            putFloat("$page.y", frame.y)
            putFloat("$page.zoom", frame.zoom)
            putFloat("$page.opacity", frame.opacity)
        }
    }
}
