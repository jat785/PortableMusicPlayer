package com.example.pmp_phoneside

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pmp_phoneside.data.remote.MusicServer
import com.example.pmp_phoneside.domain.model.BackgroundPage
import com.example.pmp_phoneside.player.rememberPlaybackController
import com.example.pmp_phoneside.ui.list.LibraryScreen
import com.example.pmp_phoneside.ui.player.PlayerScreen
import com.example.pmp_phoneside.ui.playlist.PlaylistViewModel
import com.example.pmp_phoneside.ui.setting.AppearanceViewModel
import com.example.pmp_phoneside.ui.theme.MusicTheme
import com.example.pmp_phoneside.ui.theme.WallpaperLayer

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val appearance: AppearanceViewModel = viewModel()
            MusicTheme(appearance.theme) { MusicApp(appearance) }
        }
    }
}

/** 只协调页面切换和队列入口，返回列表不会中断后台播放。 */
@Composable
private fun MusicApp(appearance: AppearanceViewModel) {
    val configured = MusicServer.baseUrl != null
    val connection = if (configured) rememberPlaybackController() else null
    val player = connection?.getOrNull()
    if (player == null) {
        val message = when {
            !configured -> R.string.missing_config
            connection == null -> R.string.connecting
            else -> R.string.connection_failed
        }
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(message))
        }
        return
    }

    val playlists: PlaylistViewModel = viewModel()
    val pages = rememberSaveableStateHolder()
    var showPlayer by rememberSaveable { mutableStateOf(false) }
    BackHandler(showPlayer) { showPlayer = false }
    if (showPlayer) {
        appearance.backgrounds[BackgroundPage.PLAYER]?.let { WallpaperLayer(it, Modifier.fillMaxSize()) }
        PlayerScreen(player, playlists.catalog, onBack = { showPlayer = false })
    } else {
        pages.SaveableStateProvider("library") {
            LibraryScreen(player, playlists, onOpenPlayer = { showPlayer = true }, appearance = appearance)
        }
    }
}
