package com.example.pmp_phoneside.ui.list

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.pmp_phoneside.R
import com.example.pmp_phoneside.domain.model.MusicItem
import com.example.pmp_phoneside.ui.MenuAction
import com.example.pmp_phoneside.ui.MoreMenu
import com.example.pmp_phoneside.ui.formatDuration

@Composable
internal fun SongRow(
    song: MusicItem,
    checked: Boolean?,
    alreadyAdded: Boolean,
    onClick: () -> Unit,
    onAdd: () -> Unit,
    onRemove: (() -> Unit)?,
    onMoveUp: (() -> Unit)?,
    onMoveDown: (() -> Unit)?
) {
    Row(
        modifier = Modifier.fillMaxWidth().combinedClickable(
            enabled = !alreadyAdded,
            onClick = onClick,
            onLongClickLabel = stringResource(R.string.add_to_playlist),
            onLongClick = if (checked == null) onAdd else null
        ).padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (checked != null) {
            Checkbox(
                checked = alreadyAdded || checked, onCheckedChange = null,
                enabled = !alreadyAdded, modifier = Modifier.padding(end = 12.dp)
            )
        }
        Text(
            song.name, modifier = Modifier.weight(1f).padding(vertical = 12.dp),
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 2, overflow = TextOverflow.Ellipsis
        )
        Text(
            if (alreadyAdded) stringResource(R.string.added) else formatDuration(song.duration),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (checked == null && onRemove != null) {
            MoreMenu(
                MenuAction(R.string.add_to_playlist, onAdd),
                MenuAction(R.string.move_up, onMoveUp),
                MenuAction(R.string.move_down, onMoveDown),
                MenuAction(R.string.remove, onRemove)
            )
        }
    }
}
