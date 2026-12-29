package com.example.pmp_phoneside

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.pmp_phoneside.data.remote.MusicServer
import com.example.pmp_phoneside.player.playQueue
import com.example.pmp_phoneside.player.rememberPlaybackController
import com.example.pmp_phoneside.ui.list.MusicListScreen
import com.example.pmp_phoneside.ui.player.PlayerScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { MusicApp() } }
    }
}

/** 只协调页面切换和队列入口，返回列表不会中断后台播放。 */
@Composable
private fun MusicApp() {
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

    val listState = rememberLazyListState()
    var showPlayer by rememberSaveable { mutableStateOf(false) }
    BackHandler(showPlayer) { showPlayer = false }
    if (showPlayer) {
        PlayerScreen(player, onBack = { showPlayer = false })
    } else {
        MusicListScreen(listState, onPlay = { songs, index, shuffle ->
            player.playQueue(songs, index, shuffle)
            showPlayer = true
        })
    }
}
