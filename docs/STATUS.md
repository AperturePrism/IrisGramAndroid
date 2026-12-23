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

## 同步上游

```bash
git fetch upstream
git merge upstream/master
```

或者 GitHub 的 "Sync fork"。冲突集中在 fork 改过的文件：`gradle.properties`、
`TMessagesProj/build.gradle`、
`TMessagesProj/src/main/java/org/telegram/messenger/BuildVars.java`、
`TMessagesProj_App/google-services.json`、`TMessagesProj_App/src/main/res/`。
