package com.example.pmp_phoneside.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.pmp_phoneside.R

internal class MenuAction(@param:StringRes val label: Int, val onClick: (() -> Unit)?)

/** 歌曲和歌单共用的更多菜单。没有回调的操作保留位置，但不可点击。 */
@Composable
internal fun MoreMenu(vararg actions: MenuAction) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(painterResource(R.drawable.ic_more), stringResource(R.string.more))
        }
        DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
            actions.forEach { action ->
                DropdownMenuItem(
                    text = { Text(stringResource(action.label)) },
                    enabled = action.onClick != null,
                    onClick = {
                        expanded = false
                        action.onClick?.invoke()
                    }
                )
            }
        }
    }
}
