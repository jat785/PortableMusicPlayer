package com.example.pmp_phoneside.ui.playlist

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.example.pmp_phoneside.R
import com.example.pmp_phoneside.domain.model.Playlist
import com.example.pmp_phoneside.domain.model.PlaylistCatalog

@Composable
internal fun PlaylistNameDialog(
    catalog: PlaylistCatalog,
    editing: Playlist? = null,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by rememberSaveable(editing?.id) { mutableStateOf(editing?.name.orEmpty()) }
    val valid = catalog.canName(name, editing?.id)
    val duplicate = name.isNotBlank() && !valid
    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.fillMaxWidth(0.9f),
        title = { Text(stringResource(if (editing == null) R.string.new_playlist else R.string.rename)) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                label = { Text(stringResource(R.string.playlist_name)) },
                isError = duplicate,
                supportingText = { if (duplicate) Text(stringResource(R.string.duplicate_playlist)) }
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name.trim()) }, enabled = valid) {
                Text(stringResource(R.string.confirm))
            }
        },
        dismissButton = { CancelButton(onDismiss) }
    )
}

/** 从音乐列表直接新建歌单时，一次保存新歌单和选中的歌曲。 */
@Composable
internal fun AddToPlaylistDialog(
    catalog: PlaylistCatalog,
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit,
    onChoose: (Playlist) -> Unit
) {
    var creating by rememberSaveable { mutableStateOf(catalog.playlists.isEmpty()) }
    if (creating) {
        PlaylistNameDialog(catalog, onDismiss = onDismiss, onConfirm = onCreate)
        return
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_to_playlist)) },
        text = {
            LazyColumn(Modifier.heightIn(max = 360.dp)) {
                items(catalog.playlists, key = { it.id }) { playlist ->
                    PlaylistRow(playlist, onClick = { onChoose(playlist) })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { creating = true }) { Text(stringResource(R.string.new_playlist)) }
        },
        dismissButton = { CancelButton(onDismiss) }
    )
}

@Composable
internal fun ConfirmRemoval(message: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.confirm), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { CancelButton(onDismiss) }
    )
}

@Composable
private fun CancelButton(onDismiss: () -> Unit) {
    TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
}
