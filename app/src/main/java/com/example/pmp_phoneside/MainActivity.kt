package com.example.pmp_phoneside

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.example.pmp_phoneside.data.repository.MusicRepository
import com.example.pmp_phoneside.domain.model.MusicItem
import com.example.pmp_phoneside.player.MusicPlayerManager
import com.example.pmp_phoneside.ui.list.MusicListScreen
import com.example.pmp_phoneside.ui.player.PlayerScreen
import com.example.pmp_phoneside.ui.theme.PMPPhoneSideTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = MusicRepository()
        setContent {
            PMPPhoneSideTheme {
                val scope = rememberCoroutineScope()
                val playerManager = remember { MusicPlayerManager(applicationContext) }
                val playerUiState by playerManager.uiState.collectAsState()
                val musicList = remember { mutableStateListOf<MusicItem>() }
                var searchQuery by remember { mutableStateOf("") }
                var currentScreen by remember { mutableStateOf(AppScreen.MusicList) }
                var nextPage by remember { mutableStateOf(0) }
                var hasNextPage by remember { mutableStateOf(true) }
                var isLoading by remember { mutableStateOf(false) }
                var message by remember { mutableStateOf<String?>(null) }

                fun loadNextPage() {
                    if (isLoading || !hasNextPage) return
                    scope.launch {
                        isLoading = true
                        message = null
                        try {
                            val page = repository.loadMusicPage(nextPage)
                            musicList.addAll(page.items)
                            hasNextPage = page.hasNext
                            nextPage += 1
                            if (musicList.isEmpty() && !hasNextPage) message = "暂无音乐"
                        } catch (_: Exception) {
                            message = "无法加载音乐列表，请检查网络或服务器配置"
                        } finally {
                            isLoading = false
                        }
                    }
                }

                LaunchedEffect(Unit) { loadNextPage() }
                LaunchedEffect(Unit) {
                    while (true) {
                        playerManager.refreshProgress()
                        delay(500)
                    }
                }
                DisposableEffect(Unit) { onDispose { playerManager.release() } }
                val displayedMusicList = musicList.filter { music ->
                    searchQuery.isBlank() || music.name.contains(searchQuery.trim(), ignoreCase = true)
                }

                when (currentScreen) {
                    AppScreen.MusicList -> MusicListScreen(
                        musicList = displayedMusicList,
                        searchQuery = searchQuery,
                        onSearchQueryChange = { searchQuery = it },
                        onSongClick = { index ->
                            playerManager.playList(displayedMusicList, index, shuffle = false)
                            currentScreen = AppScreen.Player
                        },
                        onPlaySequential = {
                            playerManager.playList(displayedMusicList, 0, shuffle = false)
                            currentScreen = AppScreen.Player
                        },
                        onPlayRandom = {
                            playerManager.playList(displayedMusicList, 0, shuffle = true)
                            currentScreen = AppScreen.Player
                        },
                        hasNextPage = hasNextPage,
                        isLoadingMore = isLoading,
                        onLoadMore = ::loadNextPage,
                        message = message
                    )
                    AppScreen.Player -> PlayerScreen(
                        uiState = playerUiState,
                        onPlayPauseClick = playerManager::playOrPause,
                        onPreviousClick = playerManager::previous,
                        onNextClick = playerManager::next,
                        onShuffleClick = playerManager::toggleShuffle,
                        onSeekFinished = playerManager::seekTo,
                        onBackToListClick = { currentScreen = AppScreen.MusicList }
                    )
                }
            }
        }
    }
}

private enum class AppScreen { MusicList, Player }