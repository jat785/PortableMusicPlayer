package com.example.pmp_phoneside.ui.list

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.pmp_phoneside.R

@Composable
internal fun PlaybackActions(
    enabled: Boolean,
    onPlayInOrder: () -> Unit,
    onShuffle: () -> Unit,
    onSelect: () -> Unit
) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(onClick = onPlayInOrder, enabled = enabled) { Text(stringResource(R.string.play_in_order)) }
        Button(onClick = onShuffle, enabled = enabled) { Text(stringResource(R.string.shuffle)) }
        TextButton(onClick = onSelect, enabled = enabled) { Text(stringResource(R.string.select_multiple)) }
    }
}

@Composable
internal fun SelectionActions(
    count: Int,
    all: Boolean,
    onSelectAll: (Boolean) -> Unit,
    onCancel: () -> Unit,
    onAdd: () -> Unit,
    onRemove: (() -> Unit)?
) {
    Row(Modifier.horizontalScroll(rememberScrollState())) {
        TextButton(onClick = onCancel) { Text(stringResource(R.string.cancel)) }
        TextButton(onClick = { onSelectAll(all) }) {
            Text(stringResource(if (all) R.string.unselect_all else R.string.select_all))
        }
        Button(onClick = onAdd, enabled = count > 0) { Text(stringResource(R.string.add_count, count)) }
        if (onRemove != null) {
            TextButton(onClick = onRemove, enabled = count > 0) { Text(stringResource(R.string.remove)) }
        }
    }
}
