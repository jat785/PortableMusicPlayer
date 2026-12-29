package com.example.pmp_phoneside.ui.playlist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.pmp_phoneside.R
import com.example.pmp_phoneside.domain.model.Playlist
import com.example.pmp_phoneside.ui.MenuAction
import com.example.pmp_phoneside.ui.MoreMenu

@Composable
internal fun PlaylistsScreen(model: PlaylistViewModel, onOpen: (String) -> Unit) {
    val catalog = model.catalog
    var creating by rememberSaveable { mutableStateOf(false) }
    var renameId by rememberSaveable { mutableStateOf<String?>(null) }
    var deleteId by rememberSaveable { mutableStateOf<String?>(null) }

    LazyColumn(Modifier.padding(horizontal = 16.dp)) {
        items(catalog.playlists, key = { it.id }) { playlist ->
            PlaylistRow(playlist, onClick = { onOpen(playlist.id) }) {
                MoreMenu(
                    MenuAction(R.string.rename) { renameId = playlist.id },
                    MenuAction(R.string.delete_playlist) { deleteId = playlist.id }
                )
            }
            HorizontalDivider()
        }
        item {
            if (catalog.playlists.isEmpty()) {
                Text(
                    stringResource(R.string.empty_playlists),
                    modifier = Modifier.padding(top = 20.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FilledTonalButton(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                onClick = { creating = true }
            ) {
                Icon(painterResource(R.drawable.ic_add), null)
                Text(stringResource(R.string.new_playlist))
            }
        }
    }

    val editing = catalog.find(renameId)
    if (creating || editing != null) {
        fun dismiss() {
            creating = false
            renameId = null
        }
        PlaylistNameDialog(catalog, editing, ::dismiss) { name ->
            model.save(if (editing == null) catalog.create(name) else catalog.rename(editing.id, name))
            dismiss()
        }
    }
    catalog.find(deleteId)?.let { playlist ->
        ConfirmRemoval(
            message = stringResource(R.string.delete_confirm, playlist.name),
            onDismiss = { deleteId = null }
        ) {
            model.save(catalog.delete(playlist.id))
            deleteId = null
        }
    }
}

@Composable
internal fun PlaylistRow(playlist: Playlist, onClick: () -> Unit, trailing: @Composable () -> Unit = {}) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(playlist.name, style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.song_count, playlist.songs.size),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        trailing()
    }
}
