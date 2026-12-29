package com.example.pmp_phoneside.ui.list

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pmp_phoneside.data.repository.MusicPage
import com.example.pmp_phoneside.data.repository.MusicRepository
import com.example.pmp_phoneside.domain.model.MusicItem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

internal data class MusicListState(
    val songs: List<MusicItem> = emptyList(),
    val query: String = "",
    val hasNext: Boolean = true,
    val loading: Boolean = false,
    val failed: Boolean = false
) {
    /** 列表显示和创建播放队列使用同一份搜索结果。 */
    val visibleSongs: List<MusicItem>
        get() {
            val keyword = query.trim()
            return if (keyword.isEmpty()) songs else songs.filter { it.name.contains(keyword, ignoreCase = true) }
        }
}

/** 持有当前会话的曲库。只在成功后推进页码，失败时保留已加载的歌曲。 */
internal class MusicListViewModel(
    private val loadPage: suspend (Int) -> MusicPage = MusicRepository::loadPage
) : ViewModel() {
    var state by mutableStateOf(MusicListState())
        private set
    private var nextPage = 0

    init {
        loadNextPage()
    }

    fun search(query: String) {
        state = state.copy(query = query)
    }

    fun loadNextPage() {
        if (state.loading || !state.hasNext) return
        state = state.copy(loading = true, failed = false)
        viewModelScope.launch {
            try {
                val page = loadPage(nextPage)
                state = state.copy(
                    songs = (state.songs + page.items).distinctBy { it.id },
                    hasNext = page.hasNext,
                    loading = false
                )
                nextPage++
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                state = state.copy(loading = false, failed = true)
            }
        }
    }
}
