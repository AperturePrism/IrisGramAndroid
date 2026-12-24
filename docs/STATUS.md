# IrisGram Android 状态

IrisGram Android 是官方 [Telegram Android](https://github.com/TelegramMessenger/Telegram-Android)
的 fork（与桌面端 [IrisGramDesktop](https://github.com/AperturePrism/IrisGramDesktop) 同一套思路）：
持续同步官方上游，IrisGram 只在上游之上叠加品牌与 fork 配置。

## 仓库与分支

- 仓库：`AperturePrism/IrisGramAndroid`（fork 自 `TelegramMessenger/Telegram-Android`）
- `master`：IrisGram 工作分支，直接跟踪官方 `master`

## 已完成

- 品牌：应用名 IrisGram（`TMessagesProj_App/src/main/res/values*/strings.xml` 覆盖 `AppName`），
  启动图标（`TMessagesProj_App/src/main/res/mipmap-*` 覆盖上游资源）
- 应用 id：`com.apertureprism.irisgram`（`gradle.properties` 的 `APP_PACKAGE`），
  `TMessagesProj_App/google-services.json` 同步改为新包名
- API 凭据：`TELEGRAM_APP_ID` / `TELEGRAM_APP_HASH` secret 经 `BuildConfig.APP_ID` /
  `BuildConfig.APP_HASH` 注入 `BuildVars`
- fork 开关：`IS_BILLING_UNAVAILABLE = true`、`SUPPORTS_PASSKEYS = false`、
  `SUPPORTS_FPNV = false`
- 签名：发布 keystore 只存在仓库 secret（`ANDROID_KEYSTORE_BASE64`、`ANDROID_KEYSTORE_PASSWORD`、
  `ANDROID_KEY_ALIAS`、`ANDROID_KEY_PASSWORD`），私钥不入库
- CI：`.github/workflows/android.yml`
  - push 到 `master`：构建 `:TMessagesProj_App:assembleAfatRelease`，上传 `IrisGram-Android` artifact
  - 推 `v*` tag：把签名 APK 挂到 GitHub Release（`IrisGram-<版本>-Android.apk`）

## IrisGram 功能（移植自 AyuGram Desktop）

- 幽灵模式（Ghost mode）：设置页 `IrisGram` 分组，状态存于 `SharedPreferences("iris_settings")`
  （`org.telegram.messenger.iris.IrisSettings`）
  - Ghost mode 总开关：一次把下面四项改成「不发」并打开 Send offline after online（对应桌面端
    `setGhostModeEnabled`）
  - Send read receipts：关闭后不发消息已读回执（`markDialogAsRead` → `completeReadTask`、
    `markMessageContentAsRead`、`markMentionMessageAsRead`、`markMessageAsRead2`、`markMentionsAsRead`
    都不发 RPC，本地已读状态照常更新）
  - Send story read receipts：关闭后 `StoriesController.markStoryAsRead` 不发 `stories.readStories`
  - Send online status：关闭后 `MessagesController.updateTimerProc` 不发上线包
  - Send upload progress and typing：关闭后 `MessagesController.sendTyping` 直接返回，不发
    typing / 上传进度
  - Send offline after online：上线包成功后立刻补发一个离线包

其他移植的 AyuGram 设置：

- Disable open link warning：`AlertsCreator.showOpenUrlAlert` 不再弹打开链接确认框，直接打开
- Show message seconds：`ChatMessageCell.timeString` 的时间格式带秒（`getFormatterDayWithSeconds`）
- Send without sound（Never / In Ghost mode / Always）：`SendMessagesHelper.sendMessage` 里把
  `SendMessageParams.notify` 置为 `false`（静音发送）
- Save deleted messages：开启后 `MessagesController.processUpdateArray` 不再把
  `updateDeleteMessages` / `updateDeleteChannelMessages` 计入删除队列，消息保留在本地数据库与聊天界面里
- Read on interact：Ghost mode 下发送消息或点表情回应时，`MessagesController.irisMarkReadAfterAction`
  用会话 `top_message` 直接发一次已读 RPC（`completeReadTaskInternal`）。仅在未发已读回执时生效
- Schedule messages：Ghost mode 打开本项后，`SendMessagesHelper.sendMessage` 把普通发送改成
  定时发送（文字约 12 秒后，带媒体按大小加时，同桌面端 `getScheduleTime`），发送请求带 `schedule_date`
- Story ghost mode alert：未开 Ghost mode 且还在发故事已读回执时，`StoryViewer.open` 先弹窗询问；
  选 Yes 临时开启 Ghost mode（看完关闭故事后由 `StoryViewer.close` 复原），选 No 直接打开
- Save in bot dialogs：`saveDeletedMessages` 打开且本项关闭时，`updateDeleteMessages` 里属于机器人私聊的
  消息照常删除；打开本项才和普通聊天一样保留（对应桌面端 `isMessageSavable` 的 `saveForBots` 判断）
- Disable ads（默认开）：`MessagesController.getSponsoredMessages` 直接返回 null，不再请求和展示
  频道 / 机器人会话里的赞助消息
- Local Telegram Premium：`UserConfig.isPremium()` 在本地返回 true，界面按 Premium 状态工作
  （服务器端限额与权限仍以真实订阅为准）
- Disable custom backgrounds：`ChatThemeController.getDialogWallpaper` 返回 null，聊天不再使用会话自定义背景
- Hide premium statuses：`DialogCell` 不再绘制聊天列表里的 Premium 星标 / emoji 状态
- Show peer ID（Hidden / Telegram API / Bot API）：`ProfileActivity` 在简介下方追加 `ID: …`，
  Telegram API 用内部 id，Bot API 按 `-100…` / `-…` 规则格式化
- Save edits history（默认开）：`MessagesController` 在编辑消息替换缓存对象前，把旧文本存进
  `SharedPreferences("iris_edit_history")`（`IrisEditHistory`，每条消息最多 30 条）；聊天消息菜单里
  有记录时出现 Edit history，弹窗按时间倒序列出旧版本
- Streamer mode：`LaunchActivity` 的 `FlagSecureReason` 条件加上 `IrisSettings.streamerMode()`，
  开启后主窗口加 `FLAG_SECURE`（录屏/截图变黑，类似桌面端隐藏窗口），`onResume` 时刷新
- Disable stories：`DialogsActivity.updateStoriesVisibility` 强制隐藏聊天列表 Stories 栏，
  `StoriesUtilities`（`drawAvatarWithStory` / `getPredictiveUnreadState`）不再画头像故事环
- Filters：`IrisFilters` 按桌面端 `filters_controller` 语义实现共享正则规则（每行一条，
  行首 `-` 取反、`(?i)` 忽略大小写）、屏蔽用户与 shadow-ban ID 列表，含转发来源与 via bot 判断；
  在 `ChatActivity` 历史加载（`didReceivedNotification_messagesDidLoad`）与新消息
  （`processNewMessages`）时过滤，仅普通聊天 / 收藏夹模式，发送者自己的消息不隐藏；
  规则与 shadow-ban ID 按设置原文缓存解析结果，一批消息只读一次设置
- Message shot：`IrisMessageShot` 把选中消息渲染成 PNG（发送者、时间、文本/说明、表情回应）
  写入 `files/cache/shots/` 并经 `FileProvider` 分享；消息菜单项由 `IrisSettings.showMessageShot()` 控制

版本号：IrisGram 自己的修订用第四段表示（如 `13.4.6.1`），`APP_VERSION_CODE` 随发布递增。

## 同步上游

```bash
git fetch upstream
git merge upstream/master
```

或者 GitHub 的 "Sync fork"。冲突集中在 fork 改过的文件：`gradle.properties`、
`TMessagesProj/build.gradle`、
`TMessagesProj/src/main/java/org/telegram/messenger/BuildVars.java`、
`TMessagesProj_App/google-services.json`、`TMessagesProj_App/src/main/res/`。
