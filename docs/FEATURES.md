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
| Read on Interact | Read on interact | 未发已读回执时，发送消息或点表情回应会通过 `MessagesController.irisMarkReadAfterAction` 补发一次已读 RPC |
| Schedule Messages | Schedule messages | Ghost mode 下把普通发送改成定时发送（约 12 秒后发出，媒体按大小延长，同桌面端 `getScheduleTime`） |
| Story Ghost Mode Alert | Story ghost mode alert | 打开故事前弹窗询问是否临时开启 Ghost mode，看完关闭故事后复原 |
| Save in Bot Dialogs | Save in bot dialogs | `saveDeletedMessages` 打开时，`updateDeleteMessages` 中机器人私聊的消息只有本项也打开才保留，否则照常删除 |
| Disable Ads | Disable ads | `MessagesController.getSponsoredMessages` 直接返回 null，不请求也不显示赞助消息 |
| Local Telegram Premium | Local Telegram Premium | `UserConfig.isPremium()` 本地返回 true（无服务器端权益） |
| Disable Custom Backgrounds | Disable custom backgrounds | `ChatThemeController.getDialogWallpaper` 返回 null，忽略会话自定义背景 |
| Hide Premium Statuses | Hide premium statuses | `DialogCell` 不绘制聊天列表里的 Premium 星标 / emoji 状态 |
| Show Peer ID | Show peer ID（Hidden / Telegram API / Bot API） | `ProfileActivity` 在简介下追加 `ID: …` |
| Save Edits History | Save edits history | 编辑消息时把旧文本存进 `IrisEditHistory`，消息菜单多出 Edit history 弹窗查看 |
| Streamer Mode | Streamer mode | 主窗口加 `FLAG_SECURE`（防截图/录屏，经 `FlagSecureReason`） |
| Disable Stories | Disable stories | 隐藏聊天列表 Stories 栏与头像故事环（`DialogsActivity` / `StoriesUtilities`）；资料页等其它 Stories 入口暂未隐藏 |
| Filters | Enable filters / Enable filters in chats / Hide messages from blocked users / Filter patterns / Shadow-banned IDs | `IrisFilters`：屏蔽用户消息、shadow-ban ID（含转发来源与 via bot）与共享正则（每行一条，`-` 取反，`(?i)` 忽略大小写）；在聊天加载与新消息时隐藏，开关改动需重进聊天生效；暂不支持按会话单独规则 / 排除、导入导出 |
| Message Shot | Message shot | 消息菜单把选中消息渲染成图片（发送者、时间、文本、表情回应）并分享；不是气泡截图，也不含媒体与原回复布局 |

## 暂不适用（桌面端专属）

- 桌面窗口/托盘/Drawer/标签栏布局、字体、动画、气泡圆角等外观类开关
- 桌面快捷键、右键菜单可见性、更新器相关项

## 版本

- IrisGram 自己的修订用版本名第四段表示，例如 `13.4.6.1`；`gradle.properties` 的
  `APP_VERSION_CODE` 随发布递增
- 推送 `v*` tag 触发 `.github/workflows/android.yml`，把签名 APK 挂到 GitHub Release
