package com.example.pmp_phoneside.ui.list

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.Player
import com.example.pmp_phoneside.R
import com.example.pmp_phoneside.domain.model.BackgroundPage
import com.example.pmp_phoneside.player.playQueue
import com.example.pmp_phoneside.player.playbackMode
import com.example.pmp_phoneside.ui.player.MiniPlayer
import com.example.pmp_phoneside.ui.playlist.PlaylistViewModel
import com.example.pmp_phoneside.ui.playlist.PlaylistsScreen
import com.example.pmp_phoneside.ui.setting.AppearanceViewModel
import com.example.pmp_phoneside.ui.setting.SettingsScreen
import com.example.pmp_phoneside.ui.theme.WallpaperLayer

private enum class LibraryTab(val label: Int, val icon: Int) {
    MUSIC(R.string.all_music, R.drawable.ic_music),
    PLAYLISTS(R.string.playlists, R.drawable.ic_playlists),
    SETTINGS(R.string.settings, R.drawable.ic_settings)
}

/** 分页曲库和歌单详情分别保留浏览位置。切换底部导航不会重新创建播放队列。 */
@Composable
internal fun LibraryScreen(
    player: Player,
    playlists: PlaylistViewModel,
    onOpenPlayer: () -> Unit,
    library: MusicListViewModel = viewModel(),
    appearance: AppearanceViewModel = viewModel()
) {
    var tab by rememberSaveable { mutableStateOf(LibraryTab.MUSIC) }
    var playlistId by rememberSaveable { mutableStateOf<String?>(null) }
    var picking by rememberSaveable { mutableStateOf(false) }
    val playlist = if (tab == LibraryTab.PLAYLISTS) playlists.catalog.find(playlistId) else null
    val pages = rememberSaveableStateHolder()
    val settings = tab == LibraryTab.SETTINGS
    val pageKey = when {
        playlist == null -> tab.name
        picking -> "picker"
        else -> playlist.id
    }

    fun back() {
        if (playlist == null) {
            tab = LibraryTab.MUSIC
        } else {
            pages.removeState(pageKey)
            if (picking) picking = false else playlistId = null
        }
    }
    BackHandler(tab != LibraryTab.MUSIC, onBack = ::back)

    if (!settings) {
        appearance.backgrounds[BackgroundPage.HOME]?.let { WallpaperLayer(it, Modifier.fillMaxSize()) }
    }
    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            if (!settings || appearance.draft == null) {
                Column {
                    MiniPlayer(player, playlists.catalog, onOpenPlayer)
                    NavigationBar {
                        LibraryTab.entries.forEach { item ->
                            NavigationBarItem(
                                selected = tab == item,
                                onClick = {
                                    if (tab == item && playlist != null) back() else tab = item
                                },
                                icon = { Icon(painterResource(item.icon), null) },
                                label = { Text(stringResource(item.label)) }
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (playlist != null) {
                PlaylistHeader(playlist.name, picking, onBack = ::back, onPick = { picking = true })
            }
            pages.SaveableStateProvider(pageKey) {
                when {
                    settings -> SettingsScreen(appearance)
                    tab == LibraryTab.PLAYLISTS && playlist == null ->
                        PlaylistsScreen(playlists, onOpen = { playlistId = it })
                    else -> MusicListScreen(
                        library, playlists, playlist, picking = playlist != null && picking, onDonePicking = ::back
                    ) { songs, index, mode ->
                        player.playQueue(songs, index, mode ?: player.playbackMode, playlist)
                        onOpenPlayer()
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaylistHeader(name: String, picking: Boolean, onBack: () -> Unit, onPick: () -> Unit) {
    Row(Modifier.padding(end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(painterResource(R.drawable.ic_back), stringResource(R.string.back))
        }
        Text(
            if (picking) stringResource(R.string.add_to_named, name) else name,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        if (!picking) {
            TextButton(onClick = onPick) { Text(stringResource(R.string.add_songs)) }
        }
    }
}
