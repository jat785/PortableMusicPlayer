package com.example.pmp_phoneside.ui.player

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import com.example.pmp_phoneside.R
import com.example.pmp_phoneside.domain.model.PlaylistCatalog
import com.example.pmp_phoneside.player.togglePlayback

@Composable
internal fun MiniPlayer(player: Player, catalog: PlaylistCatalog, onOpen: () -> Unit) {
    val state = rememberPlayerState(player)
    val active = state.id != null
    Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Column(Modifier.fillMaxWidth()) {
            LinearProgressIndicator(
                progress = { (state.position.toFloat() / state.duration.coerceAtLeast(1)).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                Modifier.fillMaxWidth().clickable(enabled = active, onClick = onOpen)
                    .padding(start = 18.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        state.title.ifBlank { stringResource(R.string.no_selection) },
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    if (active) {
                        Text(
                            if (state.failed) stringResource(R.string.playback_failed)
                            else state.source(catalog) + " · " + stringResource(state.mode.label),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(onClick = player::togglePlayback, enabled = active) {
                    Icon(
                        painterResource(if (state.canPause) R.drawable.ic_pause else R.drawable.ic_play),
                        stringResource(if (state.canPause) R.string.pause else R.string.play)
                    )
                }
                IconButton(onClick = player::seekToNextMediaItem, enabled = state.hasNext) {
                    Icon(painterResource(R.drawable.ic_next), stringResource(R.string.next))
                }
            }
        }
    }
}
