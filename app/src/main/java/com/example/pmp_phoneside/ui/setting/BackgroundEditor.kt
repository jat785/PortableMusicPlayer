package com.example.pmp_phoneside.ui.setting

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.pmp_phoneside.R
import com.example.pmp_phoneside.domain.model.CropViewport
import com.example.pmp_phoneside.domain.model.Framing
import com.example.pmp_phoneside.ui.playlist.ConfirmRemoval
import com.example.pmp_phoneside.ui.theme.WallpaperLayer
import kotlin.math.roundToInt

@Composable
internal fun BackgroundEditor(model: AppearanceViewModel, draft: BackgroundDraft, onReplace: () -> Unit) {
    BackHandler { model.cancel() }
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = model::cancel, enabled = !model.busy) { Text(stringResource(R.string.cancel)) }
            Text(stringResource(draft.page.title), style = MaterialTheme.typography.titleMedium)
            Button(onClick = { model.save() }, enabled = !model.busy) { Text(stringResource(R.string.save)) }
        }
        ImageStatus(model)
        BoxWithConstraints(Modifier.fillMaxSize()) {
            if (maxWidth > maxHeight) {
                Row {
                    Preview(model, draft, Modifier.weight(1f))
                    Adjustments(model, draft, onReplace, Modifier.weight(1f))
                }
            } else {
                val controlsHeight = maxHeight * 0.6f
                Column {
                    Preview(model, draft, Modifier.weight(1f))
                    Adjustments(model, draft, onReplace, Modifier.fillMaxWidth().heightIn(max = controlsHeight))
                }
            }
        }
    }
}

@Composable
private fun Preview(model: AppearanceViewModel, draft: BackgroundDraft, modifier: Modifier) {
    val window = LocalWindowInfo.current.containerSize
    val bitmap = draft.wallpaper.bitmap
    val description = stringResource(R.string.crop_hint)
    Box(
        modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainer).padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        WallpaperLayer(
            draft.wallpaper,
            Modifier.aspectRatio(window.width.coerceAtLeast(1).toFloat() / window.height.coerceAtLeast(1))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
                .semantics { contentDescription = description }
                .pointerInput(bitmap, model.busy) {
                    if (model.busy) return@pointerInput
                    detectTransformGestures { center, pan, zoom, _ ->
                        val frame = model.draft?.wallpaper?.frame ?: return@detectTransformGestures
                        val viewport = CropViewport(bitmap.width, bitmap.height, size.width.toFloat(), size.height.toFloat())
                        model.adjust(viewport.transform(frame, pan.x, pan.y, zoom, center.x, center.y))
                    }
                }
        )
    }
}

@Composable
private fun Adjustments(
    model: AppearanceViewModel, draft: BackgroundDraft, onReplace: () -> Unit, modifier: Modifier
) {
    val frame = draft.wallpaper.frame
    val enabled = !model.busy
    var confirming by rememberSaveable { mutableStateOf(false) }
    Column(modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(
            stringResource(R.string.crop_hint),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        Adjustment(R.string.zoom, frame.zoom, 1f..4f, enabled) { model.adjust(frame.copy(zoom = it)) }
        Adjustment(R.string.opacity, frame.opacity, 0f..1f, enabled) { model.adjust(frame.copy(opacity = it)) }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = onReplace, enabled = enabled) { Text(stringResource(R.string.replace_image)) }
            TextButton(onClick = { model.adjust(Framing()) }, enabled = enabled) { Text(stringResource(R.string.reset)) }
            if (model.backgrounds[draft.page] != null) {
                TextButton(onClick = { confirming = true }, enabled = enabled) {
                    Text(stringResource(R.string.clear_image), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
    if (confirming) {
        ConfirmRemoval(
            stringResource(R.string.clear_confirm, stringResource(draft.page.title)),
            onDismiss = { confirming = false }
        ) {
            confirming = false
            model.save(remove = true)
        }
    }
}

@Composable
private fun Adjustment(
    title: Int, value: Float, range: ClosedFloatingPointRange<Float>, enabled: Boolean, onChange: (Float) -> Unit
) {
    val label = stringResource(title)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Text(stringResource(R.string.percent, (value * 100).roundToInt()), style = MaterialTheme.typography.labelLarge)
    }
    Slider(
        value, onChange, valueRange = range, enabled = enabled,
        modifier = Modifier.semantics { contentDescription = label }
    )
}
