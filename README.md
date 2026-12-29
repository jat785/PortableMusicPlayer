# Portable Music Player · Android

通过 HTTPS 连接自建音乐服务器的 Android 客户端。使用 Kotlin、Jetpack Compose 和 Media3，最低支持 Android 10。音频按需串流，不读取手机本地音乐文件。

## 本机配置

在项目根目录创建 `pmp.properties`，填入自己的服务器地址和令牌。以下仅为示例：

```properties
PMP_BASE_URL=https://music.example.org/player/
PMP_AUTH_TOKEN=replace-with-your-token
```

- 地址应包含部署路径，不含用户名、密码、查询参数或片段。令牌不带 `Bearer` 前缀。
- 可用同名环境变量覆盖文件中的值。未配置时仍可编译、测试，启动后提示配置，不会连接默认服务器。
- `pmp.properties` 已忽略。不要将真实配置、构建目录、签名文件或含私有配置的 APK 上传到公开仓库。
- 配置在构建时写入 APK，**不是安全存储**。仅向受信任设备分发。如令牌曾公开，请在服务端作废旧令牌，更新本机配置并重新构建。

## 构建和检查

使用 JDK 21、Android SDK Platform 37.1 和 Build Tools 36.0.0。在项目根目录运行：

```sh
./gradlew testDebugUnitTest lintDebug assembleDebug
./gradlew assembleRelease
```

Windows 使用 `gradlew.bat`。产物位于 `app/build/outputs/apk/`；Release 默认未签名。单元测试使用模拟数据，不需要真实服务器。

## 播放与分页

- 每页 50 首。接近列表末尾时自动加载下一页。加载失败可重试，不会清掉已有歌曲。
- 搜索只过滤已加载的歌曲名称，忽略大小写和首尾空格。搜索时在列表末尾点“加载更多”继续翻页。
- 点歌从所选曲目开始顺序播放；“顺序播放”和“随机播放”使用当时显示的歌曲建立队列。之后的搜索、翻页不修改正在播放的队列。
- 播放页可切歌、暂停、切换随机模式和拖动进度。返回列表或切到后台不会主动停止播放。

## 服务端接口

所有相对路径都拼接在 `PMP_BASE_URL` 的部署路径后。列表和音频流共用网络客户端；仅对配置范围内的 HTTPS 请求添加 `Authorization: Bearer <token>`，重定向时重新检查。

`GET api/music/list?page=0&pageSize=50` 返回示例：

```json
{
  "items": [
    {"id": "track-1", "name": "示例", "duration": 180000, "streamUrl": "/api/music/stream/track-1"}
  ],
  "hasNext": false
}
```

歌曲 ID 应稳定且唯一。时长单位为毫秒，未知可填 0。音频地址兼容 `url` 字段，缺省时使用 `api/music/stream/{id}`。音频接口应支持 HTTP Range 和 206 响应以便拖动进度。外部 HTTPS 音频地址不会收到本站令牌。

## 源码导航

位于 `app/src/main/java/com/example/pmp_phoneside/`：

| 位置 | 职责 |
| --- | --- |
| `MainActivity.kt` | 应用入口、页面切换 |
| `data/remote`、`data/repository` | 网络配置、接口、分页与字段转换 |
| `domain/model` | 与服务器协议、播放器无关的歌曲模型 |
| `player` | 后台服务、控制器连接、创建队列 |
| `ui/list` | 曲库状态、搜索、翻页和列表展示 |
| `ui/player` | 播放状态观察、进度与播放控件 |
