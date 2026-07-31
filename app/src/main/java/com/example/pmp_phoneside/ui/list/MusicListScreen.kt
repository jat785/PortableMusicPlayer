package com.example.pmp_phoneside.ui.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pmp_phoneside.domain.model.MusicItem

@Composable
fun MusicListScreen(
    musicList: List<MusicItem>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSongClick: (Int) -> Unit,
    onPlaySequential: () -> Unit,
    onPlayRandom: () -> Unit,
    hasNextPage: Boolean,
    isLoadingMore: Boolean,
    onLoadMore: () -> Unit,
    message: String?
) {
    val listState = rememberLazyListState()
    LaunchedEffect(listState, musicList.size, hasNextPage, isLoadingMore) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .distinctUntilChanged()
            .collect { lastVisibleIndex ->
                if (
                    lastVisibleIndex != null &&
                    musicList.isNotEmpty() &&
                    lastVisibleIndex >= musicList.lastIndex - 5 &&
                    hasNextPage &&
                    !isLoadingMore
                ) {
                    onLoadMore()
                }
            }
    }
    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("搜索音乐") },
                placeholder = { Text("输入文件名或文件夹名") },
                singleLine = true
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "音乐列表",
                    style = MaterialTheme.typography.headlineMedium
                )

            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                androidx.compose.material3.Button(
                    onClick = onPlaySequential,
                    enabled = musicList.isNotEmpty()
                ) { Text("顺序播放") }
                androidx.compose.material3.Button(
                    onClick = onPlayRandom,
                    enabled = musicList.isNotEmpty()
                ) { Text("随机播放") }
            }

            if (musicList.isEmpty()) {
                Text(message ?: if (isLoadingMore) "正在加载音乐…" else "暂无音乐")
            } else {
                LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                    itemsIndexed(musicList, key = { _, item -> item.id }) { index, item ->
                        MusicListItem(
                            music = item,
                            onClick = { onSongClick(index) }
                        )
                        HorizontalDivider()
                    }
                    if (isLoadingMore) {
                        item { Text("正在加载更多…", modifier = Modifier.padding(16.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun MusicListItem(
    music: MusicItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = music.name,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge
        )

        Text(
            text = formatDuration(music.duration),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

fun formatDuration(durationMillis: Long): String {
    val totalSeconds = (durationMillis / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}