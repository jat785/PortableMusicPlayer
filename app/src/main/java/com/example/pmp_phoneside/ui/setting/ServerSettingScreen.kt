package com.example.pmp_phoneside.ui.setting

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun ServerSettingScreen(
    serverUrl: String,
    musicFolderPath: String,
    isLoading: Boolean,
    message: String?,
    onServerUrlChange: (String) -> Unit,
    onMusicFolderPathChange: (String) -> Unit,
    onConnectClick: () -> Unit
) {
    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "服务器设置",
                style = MaterialTheme.typography.headlineMedium
            )

            OutlinedTextField(
                value = serverUrl,
                onValueChange = onServerUrlChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("服务器域名") },
                placeholder = { Text("例如：https://xxx.ngrok-free.app") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
            )

            OutlinedTextField(
                value = musicFolderPath,
                onValueChange = onMusicFolderPathChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("音乐文件夹绝对路径") },
                placeholder = { Text("例如：D:\\\\Music 或 /home/user/music") },
                singleLine = true
            )

            Button(
                onClick = onConnectClick,
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isLoading) "正在连接..." else "保存并连接")
            }

            if (isLoading) {
                CircularProgressIndicator()
            }

            message?.takeIf { it.isNotBlank() }?.let {
                Text(
                    text = it,
                    color = if (it.startsWith("失败") || it.startsWith("请")) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                )
            }
        }
    }
}