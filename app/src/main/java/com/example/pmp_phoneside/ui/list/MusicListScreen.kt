package com.example.pmp_phoneside.ui.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pmp_phoneside.R
import com.example.pmp_phoneside.domain.model.MusicItem
import com.example.pmp_phoneside.ui.formatDuration
import kotlinx.coroutines.flow.first

private const val PREFETCH_DISTANCE = 5

@Composable
internal fun MusicListScreen(
    listState: LazyListState,
    onPlay: (songs: List<MusicItem>, index: Int, shuffle: Boolean) -> Unit,
    model: MusicListViewModel = viewModel()
) {
    val state = model.state
    val songs = remember(state.songs, state.query) { state.visibleSongs }

    // 搜索时手动继续翻页，避免少量匹配项触发连续下载整个曲库。
    if (state.hasNext && !state.loading && !state.failed && state.query.isBlank() && songs.isNotEmpty()) {
        LaunchedEffect(listState, songs.size) {
            snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
                .first { it != null && it >= songs.lastIndex - PREFETCH_DISTANCE }
            model.loadNextPage()
        }
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = model::search,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.search)) },
                placeholder = { Text(stringResource(R.string.search_hint)) },
                singleLine = true
            )
            Text(stringResource(R.string.music_list), style = MaterialTheme.typography.headlineMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onPlay(songs, 0, false) }, enabled = songs.isNotEmpty()) {
                    Text(stringResource(R.string.play_in_order))
                }
                Button(onClick = { onPlay(songs, 0, true) }, enabled = songs.isNotEmpty()) {
                    Text(stringResource(R.string.shuffle))
                }
            }
            LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                itemsIndexed(songs, key = { _, song -> song.id }) { index, song ->
                    MusicRow(song) { onPlay(songs, index, false) }
                    HorizontalDivider()
                }
                item {
                    ListFooter(state, songs.isEmpty(), model::loadNextPage)
                }
            }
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

@Composable
private fun MusicRow(song: MusicItem, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(song.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Text(formatDuration(song.duration), style = MaterialTheme.typography.bodyMedium)
    }
}
