# IrisGram Android — AyuGram 功能移植清单

参照桌面端 IrisGramDesktop（AyuGram）的设置项（`Telegram/SourceFiles/ayu/`）逐步移植。
Android 的设置入口在 **设置 → IrisGram** 分组，数据存于
`SharedPreferences("iris_settings")`（`org.telegram.messenger.iris.IrisSettings`）。

## 已移植

| AyuGram Desktop 设置 | Android 实现 | 说明 |
|---|---|---|
| Ghost Mode（总开关） | 设置 → IrisGram → Ghost mode | 一次关闭下面前四项，并打开 Go offline automatically（语义同桌面端 `setGhostModeEnabled`） |
| Don't Read Messages | Send read receipts 关闭 | `MessagesController`：`completeReadTask`、`markMessageContentAsRead`、`markMentionMessageAsRead`、`markMessageAsRead2`、`markMentionsAsRead` 跳过 RPC，本地已读照常 |
| Don't Read Stories | Send story read receipts 关闭 | `StoriesController.markStoryAsRead` 不发 `stories.readStories` |
| Don't Send Online | Send online status 关闭 | `MessagesController.updateTimerProc` 不上报 online |
| Don't Send Typing | Send upload progress and typing 关闭 | `MessagesController.sendTyping` 直接返回（typing / 上传进度都不发） |
| Go Offline Automatically | Send offline after online | 上线包成功后立刻补发 offline |
| Send without Sound | Send without sound（Never / In Ghost mode / Always） | `SendMessagesHelper.sendMessage` 把 `SendMessageParams.notify` 设为 `false` |
| Disable Open Link Warning | Disable open link warning | `AlertsCreator.showOpenUrlAlert` 跳过确认框直接打开 |
| Show Message Seconds | Show message seconds | `ChatMessageCell.timeString` 使用带秒的时间格式 |
| Save Deleted Messages | Save deleted messages | `MessagesController.processUpdateArray` 跳过服务器删除更新（`updateDeleteMessages` / `updateDeleteChannelMessages`），消息留在本地 |

## 计划中（待移植）

- Ghost：“Read on Interact”（markReadAfterAction）、“Schedule Messages”（useScheduledMessages）、
  “Story Ghost Mode Alert”（suggestGhostModeBeforeViewingStory）
- Spy：Message History（编辑历史）、Save for Bots
- 其它：Local Premium、Disable Ads、Disable Stories、Disable Custom Backgrounds、
  Hide Premium Statuses、Filters、Streamer Mode、Message Shot、Show Peer ID 等

## 暂不适用（桌面端专属）

- 桌面窗口/托盘/Drawer/标签栏布局、字体、动画、气泡圆角等外观类开关
- 桌面快捷键、右键菜单可见性、更新器相关项

## 版本

- IrisGram 自己的修订用版本名第四段表示，例如 `13.4.6.1`；`gradle.properties` 的
  `APP_VERSION_CODE` 随发布递增
- 推送 `v*` tag 触发 `.github/workflows/android.yml`，把签名 APK 挂到 GitHub Release
