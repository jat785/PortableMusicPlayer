package com.example.pmp_phoneside.ui.list

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.pmp_phoneside.R
import com.example.pmp_phoneside.domain.model.MusicItem
import com.example.pmp_phoneside.domain.model.PlaybackMode
import com.example.pmp_phoneside.domain.model.Playlist
import com.example.pmp_phoneside.ui.playlist.AddToPlaylistDialog
import com.example.pmp_phoneside.ui.playlist.ConfirmRemoval
import com.example.pmp_phoneside.ui.playlist.PlaylistViewModel
import kotlinx.coroutines.flow.first

private const val PREFETCH_DISTANCE = 5

/** 曲库、歌单详情和选歌共用列表。只对曲库分页；歌单始终使用本地完整顺序。 */
@Composable
internal fun MusicListScreen(
    library: MusicListViewModel,
    playlists: PlaylistViewModel,
    playlist: Playlist?,
    picking: Boolean,
    onDonePicking: () -> Unit,
    onPlay: (List<MusicItem>, Int, PlaybackMode?) -> Unit
) {
    val local = playlist?.takeUnless { picking }
    // 选歌与曲库共享分页结果，但两处搜索互不影响。
    var pickerQuery by rememberSaveable { mutableStateOf("") }
    val state = if (picking) library.state.copy(query = pickerQuery) else library.state
    val listState = rememberLazyListState()
    val songs = local?.songs ?: remember(state.songs, state.query) { state.visibleSongs }
    val excluded = remember(playlist, picking) {
        if (picking && playlist != null) playlist.songs.mapTo(hashSetOf()) { it.id } else emptySet()
    }
    // null 表示正常浏览，空集合表示已进入多选但还没勾选歌曲。
    var selection by rememberSaveable { mutableStateOf<Set<String>?>(if (picking) emptySet() else null) }
    val selected = selection
    var adding by remember { mutableStateOf<List<MusicItem>?>(null) }
    var removing by remember { mutableStateOf<Set<String>?>(null) }
    val catalog = playlists.catalog
    val context = LocalContext.current
    val resources = LocalResources.current

    fun finishSelection() {
        if (picking) onDonePicking() else selection = null
    }

    fun addTo(target: Playlist, items: List<MusicItem>) {
        val updated = target.add(items)
        playlists.save(catalog.update(target.id) { updated })
        val count = updated.songs.size - target.songs.size
        Toast.makeText(context, resources.getString(R.string.added_count, count, target.name), Toast.LENGTH_SHORT).show()
        adding = null
        finishSelection()
    }

    fun move(index: Int, to: Int) {
        if (local != null) playlists.save(catalog.update(local.id) { it.move(index, to) })
    }

    BackHandler(selected != null, onBack = ::finishSelection)
    if (local == null) LoadNearEnd(state, listState, songs.size, library::loadNextPage)

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (local == null) {
            OutlinedTextField(
                value = state.query,
                onValueChange = { if (picking) pickerQuery = it else library.search(it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.search)) },
                placeholder = { Text(stringResource(R.string.search_hint)) },
                singleLine = true
            )
        }
        if (selected != null) {
            val available = remember(songs, excluded) {
                songs.mapTo(hashSetOf()) { it.id }.apply { removeAll(excluded) }
            }
            SelectionActions(
                count = selected.size,
                all = available.isNotEmpty() && selected.containsAll(available),
                onSelectAll = { all -> selection = if (all) selected - available else selected + available },
                onCancel = ::finishSelection,
                onAdd = {
                    // 可能跨搜索词选歌，不仅限于当前可见的搜索结果。
                    val items = (local?.songs ?: state.songs).filter { it.id in selected }
                    if (picking && playlist != null) addTo(playlist, items) else adding = items
                },
                onRemove = if (local != null) ({ removing = selected }) else null
            )
        } else {
            PlaybackActions(
                enabled = songs.isNotEmpty(),
                onPlayInOrder = { onPlay(songs, 0, PlaybackMode.SEQUENTIAL) },
                onShuffle = { onPlay(songs, songs.indices.random(), PlaybackMode.SHUFFLE) },
                onSelect = { selection = emptySet() }
            )
        }
        LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
            itemsIndexed(songs, key = { _, song -> song.id }) { index, song ->
                SongRow(
                    song = song,
                    checked = selected?.contains(song.id),
                    alreadyAdded = song.id in excluded,
                    onClick = {
                        if (selected == null) onPlay(songs, index, null)
                        else selection = if (song.id in selected) selected - song.id else selected + song.id
                    },
                    onAdd = { adding = listOf(song) },
                    onRemove = if (local != null) ({ removing = setOf(song.id) }) else null,
                    onMoveUp = if (index > 0) ({ move(index, index - 1) }) else null,
                    onMoveDown = if (index < songs.lastIndex) ({ move(index, index + 1) }) else null
                )
                HorizontalDivider()
            }
            item {
                if (local == null) ListFooter(state, songs.isEmpty(), library::loadNextPage)
                else if (songs.isEmpty()) Text(stringResource(R.string.empty_playlist))
            }
        }
    }

    adding?.let { items ->
        AddToPlaylistDialog(
            catalog = catalog,
            onDismiss = { adding = null },
            onCreate = { name ->
                playlists.save(catalog.create(name, items))
                adding = null
                finishSelection()
            },
            onChoose = { addTo(it, items) }
        )
    }
    removing?.let { ids ->
        if (local != null) {
            ConfirmRemoval(
                message = stringResource(R.string.remove_confirm, local.name, ids.size),
                onDismiss = { removing = null }
            ) {
                playlists.save(catalog.update(local.id) { it.remove(ids) })
                removing = null
                finishSelection()
            }
        }
    }
}

@Composable
private fun LoadNearEnd(state: MusicListState, list: LazyListState, size: Int, loadMore: () -> Unit) {
    if (state.hasNext && !state.loading && !state.failed && state.query.isBlank() && size > 0) {
        LaunchedEffect(list, size) {
            snapshotFlow { list.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
                .first { it != null && it >= size - 1 - PREFETCH_DISTANCE }
            loadMore()
        }
    }
}

@Composable
private fun ListFooter(state: MusicListState, empty: Boolean, loadMore: () -> Unit) {
    Column(Modifier.padding(vertical = 12.dp)) {
        when {
            state.loading -> Text(stringResource(R.string.loading))
            state.failed -> {
                Text(stringResource(R.string.load_failed), color = MaterialTheme.colorScheme.error)
                TextButton(onClick = loadMore) { Text(stringResource(R.string.retry)) }
            }
            else -> {
                if (empty) {
                    Text(stringResource(if (state.query.isBlank()) R.string.no_music else R.string.no_matches))
                }
                if (state.hasNext && (empty || state.query.isNotBlank())) {
                    TextButton(onClick = loadMore) { Text(stringResource(R.string.load_more)) }
                }
            }
        }
    }
}
