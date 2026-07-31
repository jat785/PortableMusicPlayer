# PMP安卓手机端

后端：https://github.com/jat785/PMP_PcSide

这是一个 Android 音乐在线播放器。它通过 HTTPS 访问远程 PC 端音乐服务器，读取服务器上的音乐列表，并使用 Media3/ExoPlayer 播放音频。

## 运行环境

建议使用：

- Android Studio；
- JDK 11 或更高版本；
- Android SDK；
- Android Gradle Plugin；
- Android Studio 自带 JDK；
- Android 手机或模拟器。

当前项目配置：

```text
minSdk: 29
targetSdk: 36
compileSdk: 37
```

最低支持 Android 10。

---

## 服务器地址

当前 Android 客户端固定访问：

```text
https://staffckgfgame.cn/pmp/
```

客户端不会要求用户输入服务器地址。

Retrofit 的接口地址实际为：

```text
https://staffckgfgame.cn/pmp/api/music/list
```

音频播放地址类似：

```text
https://staffckgfgame.cn/pmp/api/music/stream/{id}
```

这里假定 Caddy 使用：

```caddy
handle_path /pmp/* {
    reverse_proxy 127.0.0.1:18003
}
```

`handle_path` 会去掉 `/pmp` 前缀，因此 Python 音乐服务器实际收到：

```text
/api/music/list
/api/music/stream/{id}
```

Caddy 路由需要放在默认路由之前：

```caddy
staffckgfgame.cn {
    handle /ws {
        reverse_proxy 127.0.0.1:18001
    }

    handle /api/* {
        reverse_proxy 127.0.0.1:18001
    }

    handle /sms {
        reverse_proxy 127.0.0.1:18001
    }

    handle_path /mg* {
        reverse_proxy 127.0.0.1:18002
    }

    handle_path /pmp/* {
        reverse_proxy 127.0.0.1:18003
    }

    handle {
        reverse_proxy 127.0.0.1:18000
    }
}
```

---

## 鉴权

客户端请求会自动添加：

```http
Authorization: Bearer <TOKEN>
```

列表请求和音频播放请求都会携带 Token。

服务器端需要验证：

```http
Authorization: Bearer <TOKEN>
```

Token 目前写在 Android 客户端和 PC 服务器代码中。正式使用时建议：

1. 生成新的 Token；
2. 同时修改 Android 客户端；
3. 同时修改 PC 端服务器；
4. 不要把 Token 提交到公开 Git 仓库；
5. 不要把 Token 写入公开截图或文档。

需要注意的是：Token 写入 APK 后，理论上可以被反编译提取。因此该方案适合：

```text
个人使用
私有服务器
少量受信任设备
```

不适合作为复杂的多用户账号系统。

---

## 音乐服务器目录

PC 端服务器固定读取：

```text
D:\meitiku2\MusicToPhone
```

服务器会递归读取所有子文件夹。

例如：

```text
D:\meitiku2\MusicToPhone\song.mp3
D:\meitiku2\MusicToPhone\AlbumA\track01.mp3
D:\meitiku2\MusicToPhone\AlbumB\CD1\track02.mp3
```

都会被加入音乐列表。

服务器扫描的音频扩展名：

```text
.mp3
.flac
.wav
.m4a
.aac
.ogg
.opus
```

---

## 歌曲显示名称规则

### 根目录歌曲

如果歌曲位于音乐根目录：

```text
D:\meitiku2\MusicToPhone\song.mp3
```

显示名称为：

```text
song.mp3
```

### 子文件夹歌曲

如果歌曲位于子文件夹：

```text
D:\meitiku2\MusicToPhone\AlbumA\track01.mp3
```

显示名称为：

```text
AlbumA
```

更深层的路径使用直接父目录名称：

```text
D:\meitiku2\MusicToPhone\AlbumA\CD1\track02.mp3
```

显示名称为：

```text
CD1
```

---

## MP4 自动转换

PC 端服务器启动后，会在后台调用 FFmpeg，将：

```text
D:\meitiku2\yinyue2
```

中的 MP4 转换为 MP3，并保存到：

```text
D:\meitiku2\MusicToPhone
```

例如：

```text
D:\meitiku2\yinyue2\AlbumA\Song.mp4
```

转换为：

```text
D:\meitiku2\MusicToPhone\AlbumA\Song.mp3
```

转换特点：

- 递归扫描所有子目录；
- `.mp4` 扩展名不区分大小写；
- 已存在且非空的 MP3 会跳过；
- 转换使用临时文件；
- 只有转换成功后才生成正式 MP3；
- 转换过程中服务器仍然可以监听和处理请求；
- 每转换成功一个文件，就加入服务器音乐库；
- 单个文件转换失败不会影响其他文件。

Android 端可以在服务器转换过程中继续访问已经存在的音乐。

---

## 播放模式

### 单曲点击播放

点击某首歌曲后：

- 立即播放该歌曲；
- 当前已加载的音乐列表会作为播放队列；
- 默认关闭随机播放；
- 播放结束后继续播放下一首。

### 顺序播放

点击：

```text
顺序播放
```

播放器会：

- 从当前已加载列表的第一首开始；
- 按列表顺序播放；
- 自动进入下一首；
- 关闭 Shuffle。

### 随机播放

点击：

```text
随机播放
```

播放器会：

- 将当前已加载的歌曲加入播放队列；
- 开启 Media3 Shuffle；
- 自动随机进入下一首；
- 支持上一首和下一首控制。

播放界面还可以切换：

```text
随机播放：开
随机播放：关
```

注意：当前播放队列只包含 Android 已经加载到本地内存中的歌曲。如果服务器还有未加载的分页，未加载歌曲不会进入当前播放队列。

---

## 搜索音乐

音乐列表页顶部有搜索框：

```text
搜索音乐
输入文件名或文件夹名
```

搜索规则：

- 即时过滤；
- 不区分大小写；
- 搜索歌曲显示名称；
- 可以搜索根目录文件名；
- 可以搜索子文件夹名称。

例如：

```text
AlbumA
```

会显示名称为 `AlbumA` 的歌曲。

搜索结果还可以用于：

- 单曲播放；
- 顺序播放；
- 随机播放。

注意：当前搜索范围是已经加载到 Android 客户端的歌曲。

因为列表采用分页加载，如果服务器上有尚未加载的歌曲，它们暂时不会出现在搜索结果中。继续滚动列表加载更多分页后，这些歌曲才会参与搜索。

---

## 分页加载

客户端不会一次性加载所有歌曲。

默认请求：

```http
GET /api/music/list?page=0&pageSize=50
```

服务器返回：

```json
{
  "items": [
    {
      "id": "music-id",
      "name": "AlbumA",
      "duration": 0,
      "streamUrl": "/api/music/stream/music-id"
    }
  ],
  "page": 0,
  "pageSize": 50,
  "total": 120,
  "hasNext": true
}
```

当用户滚动到列表靠近底部的位置时，客户端会自动加载下一页。

---

## 音频流播放

音频接口：

```http
GET /api/music/stream/{id}
Authorization: Bearer <TOKEN>
Range: bytes=0-
```

服务器支持：

```http
Accept-Ranges: bytes
Content-Range: bytes ...
Content-Length: ...
```

这使 ExoPlayer 可以：

- 边下载边播放；
- 拖动播放进度；
- 请求音频中间部分；
- 减少一次性下载整个文件的需要。

---

## 后台播放

播放器使用：

```text
Media3 ExoPlayer
MediaSession
MediaSessionService
```

支持：

- 切换到后台继续播放；
- 锁屏控制；
- 通知栏控制；
- 播放/暂停；
- 上一首/下一首；
- 蓝牙设备控制；
- 音频焦点；
- 耳机拔出后暂停。

相关服务：

```text
MusicPlaybackService
```

播放器不再直接绑定 Activity 生命周期，因此返回列表或切换页面不会释放真正的后台播放器。

---

## 进度条

播放进度条采用以下行为：

- 拖动过程中只更新滑块位置；
- 不会在每一帧调用 `seekTo()`；
- 手指松开时通过 `onValueChangeFinished` 执行最终跳转；
- 减少网络播放器频繁 Seek；
- 更适合远程音频流。

---

## 编译

进入 Android 项目目录：

```powershell
cd "D:\desk\2nd_desk\something_trash\code\PortableMusicPlayer\PMP_PhoneSide"
```

编译 Debug APK：

```powershell
.\gradlew.bat assembleDebug
```

运行单元测试：

```powershell
.\gradlew.bat testDebugUnitTest
```

APK 通常位于：

```text
app\build\outputs\apk\debug\app-debug.apk
```

如果提示：

```text
JAVA_HOME is not set
```

请在 Android Studio 中配置 JDK，或者设置：

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
```

然后重新打开终端执行构建。

---

## Android 权限

当前主要使用：

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK" />
```

应用不需要读取手机本地音乐文件，因此不需要：

```text
READ_MEDIA_AUDIO
READ_EXTERNAL_STORAGE
```

音乐文件始终从服务器在线播放。

---

## PC 端服务器启动

在运行服务器的电脑上执行：

```powershell
cd "D:\path\to\PMP_PcSide"
python server.py
```

服务器默认监听：

```text
127.0.0.1:3001
```

运行服务器的电脑必须具备：

- Python；
- FFmpeg；
- `D:\meitiku2\yinyue2`；
- `D:\meitiku2\MusicToPhone`；
- frpc。

Caddy 和 frps 只负责公网转发，不负责读取电脑上的音乐目录，也不负责执行 FFmpeg。

---

## 故障排查

### 无法加载音乐列表

检查：

```powershell
Test-Path "D:\meitiku2\MusicToPhone"
```

检查服务器是否启动：

```powershell
Get-NetTCPConnection -LocalPort 3001
```

检查 FRP 是否运行：

```text
frpc 是否仍然在线
```

检查 Caddy 是否配置：

```caddy
handle_path /pmp/* {
    reverse_proxy 127.0.0.1:18003
}
```

### 无法播放

检查：

- Token 是否与服务器一致；
- Caddy 是否转发 `Authorization`；
- Caddy 是否转发 `Range`；
- 音频文件是否存在；
- Android 设备是否支持该格式；
- 服务器是否返回 `206 Partial Content`。

### FFmpeg 转换失败

在服务器电脑上执行：

```powershell
ffmpeg -version
```

检查目录：

```powershell
Test-Path "D:\meitiku2\yinyue2"
Test-Path "D:\meitiku2\MusicToPhone"
```

可以显式指定 FFmpeg：

```powershell
$env:FFMPEG_PATH = "C:\ffmpeg-8.0.1-essentials_build\bin\ffmpeg.exe"
python server.py
```

### 搜索不到歌曲

当前搜索只搜索已经加载到客户端的歌曲。

解决方法：

1. 继续滚动音乐列表；
2. 等待更多分页加载；
3. 再次搜索；
4. 或后续扩展服务器端搜索接口。

### 新转换的歌曲没有立即出现

后台转换完成的新歌曲会加入服务器内存列表，但 Android 已经加载的页面不会自动刷新。

可以：

- 继续滚动加载下一页；
- 重新进入音乐列表；
- 重启 App；
- 后续增加刷新按钮或定时刷新功能。

---

## 当前限制

- 搜索只作用于客户端已经加载的歌曲；
- 播放队列只包含当前已加载的歌曲；
- 服务器端歌曲时长当前可能为 `0`；
- Token 写在客户端中，理论上可以被反编译提取；
- 服务器当前使用固定目录；
- MP4 转换仅在 PC 端服务器启动后执行；
- 服务器重启后会重新检查 MP4 和 MP3；
- Android 构建需要正确配置 JDK；
- 实际播放能力取决于 Android 设备对音频格式的支持。
