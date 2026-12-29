package com.example.pmp_phoneside.ui.setting

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import com.example.pmp_phoneside.data.local.Wallpaper
import com.example.pmp_phoneside.domain.model.BackgroundPage
import com.example.pmp_phoneside.domain.model.ThemeMode
import com.example.pmp_phoneside.ui.theme.WallpaperLayer
import kotlin.math.roundToInt

internal val BackgroundPage.title: Int
    get() = if (this == BackgroundPage.HOME) R.string.home_background else R.string.player_background

@Composable
internal fun SettingsScreen(model: AppearanceViewModel) {
    var target by rememberSaveable { mutableStateOf(BackgroundPage.HOME) }
    val picker = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) model.importImage(target, uri)
    }
    fun choose(page: BackgroundPage) {
        target = page
        picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
    }

    val draft = model.draft
    if (draft != null) {
        BackgroundEditor(model, draft, onReplace = { choose(draft.page) })
        return
    }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(stringResource(R.string.settings), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.theme), style = MaterialTheme.typography.titleMedium)
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            ThemeMode.entries.forEachIndexed { index, mode ->
                val label = when (mode) {
                    ThemeMode.SYSTEM -> R.string.theme_system
                    ThemeMode.LIGHT -> R.string.theme_light
                    ThemeMode.DARK -> R.string.theme_dark
                }
                SegmentedButton(
                    selected = model.theme == mode,
                    onClick = { model.chooseTheme(mode) },
                    shape = SegmentedButtonDefaults.itemShape(index, ThemeMode.entries.size),
                    icon = {}
                ) { Text(stringResource(label)) }
            }
        }
        Text(stringResource(R.string.backgrounds), style = MaterialTheme.typography.titleMedium)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            BackgroundPage.entries.forEach { page ->
                val image = model.backgrounds[page]
                BackgroundCard(page, image, Modifier.weight(1f), enabled = !model.busy) {
                    if (image == null) choose(page) else model.edit(page)
                }
            }
        }
        Text(
            stringResource(R.string.local_images),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        ImageStatus(model)
    }
}

@Composable
private fun BackgroundCard(
    page: BackgroundPage, image: Wallpaper?, modifier: Modifier, enabled: Boolean, onClick: () -> Unit
) {
    ElevatedCard(onClick = onClick, modifier = modifier, enabled = enabled) {
        Box(
            Modifier.fillMaxWidth().height(156.dp).background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center
        ) {
            if (image == null) {
                Icon(
                    painterResource(R.drawable.ic_image), contentDescription = null,
                    modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary
                )
            } else {
                WallpaperLayer(image, Modifier.fillMaxSize())
            }
        }
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(page.title), style = MaterialTheme.typography.titleMedium)
            Text(
                if (image == null) stringResource(R.string.choose_image)
                else stringResource(R.string.edit_image, (image.frame.opacity * 100).roundToInt()),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
internal fun ImageStatus(model: AppearanceViewModel) {
    if (model.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    if (model.failed) Text(stringResource(R.string.image_failed), color = MaterialTheme.colorScheme.error)
}
