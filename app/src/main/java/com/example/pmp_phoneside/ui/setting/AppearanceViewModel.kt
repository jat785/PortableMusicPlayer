package com.example.pmp_phoneside.ui.setting

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pmp_phoneside.data.local.AppearanceStorage
import com.example.pmp_phoneside.data.local.Wallpaper
import com.example.pmp_phoneside.domain.model.BackgroundPage
import com.example.pmp_phoneside.domain.model.Framing
import com.example.pmp_phoneside.domain.model.ThemeMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal data class BackgroundDraft(val page: BackgroundPage, val wallpaper: Wallpaper)

/** 已保存的背景与编辑草稿相互独立。旋转屏幕保留草稿，取消不会覆盖旧图。 */
internal class AppearanceViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = AppearanceStorage(application)
    var theme by mutableStateOf(storage.theme)
        private set
    var backgrounds by mutableStateOf(emptyMap<BackgroundPage, Wallpaper?>())
        private set
    var draft by mutableStateOf<BackgroundDraft?>(null)
        private set
    var busy by mutableStateOf(false)
        private set
    var failed by mutableStateOf(false)
        private set

    private val initialLoad = runIO({ BackgroundPage.entries.associateWith(storage::load) }) { backgrounds = it }

    fun chooseTheme(value: ThemeMode) {
        theme = value
        storage.theme = value
    }

    fun edit(page: BackgroundPage) {
        failed = false
        backgrounds[page]?.let { draft = BackgroundDraft(page, it) }
    }

    fun importImage(page: BackgroundPage, uri: Uri) {
        // 系统可能在选图期间重建应用，不能因初始背景还未读完而丢弃选择结果。
        viewModelScope.launch {
            initialLoad.join()
            runIO({ storage.importImage(uri) }) { draft = BackgroundDraft(page, it) }
        }
    }

    fun adjust(frame: Framing) {
        val current = draft ?: return
        draft = current.copy(wallpaper = current.wallpaper.copy(frame = frame))
    }

    fun cancel() {
        if (!busy) {
            draft = null
            failed = false
        }
    }

    fun save(remove: Boolean = false) {
        if (busy) return
        val current = draft ?: return
        val page = current.page
        val value = current.wallpaper.takeUnless { remove }
        val previous = backgrounds[page]
        runIO({ storage.save(page, value, previous) }) {
            backgrounds = backgrounds + (page to value)
            draft = null
        }
    }

    private fun <T> runIO(work: () -> T, success: (T) -> Unit) = viewModelScope.launch {
        failed = false
        busy = true
        try {
            success(withContext(Dispatchers.IO) { work() })
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            failed = true
        } finally {
            busy = false
        }
    }
}
