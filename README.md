# IrisGram for Android

IrisGram is a fork of the official [Telegram Android](https://github.com/TelegramMessenger/Telegram-Android)
client, maintained by [AperturePrism](https://github.com/AperturePrism). Like
[IrisGramDesktop](https://github.com/AperturePrism/IrisGramDesktop), it keeps syncing the
official upstream and carries the IrisGram branding and fork configuration on top.

## Differences from upstream

- App name and launcher icon: IrisGram (`com.apertureprism.irisgram`).
- API credentials are injected at build time from `TELEGRAM_APP_ID` / `TELEGRAM_APP_HASH`.
- Google Play Billing, passkeys and FPN are disabled (they only work with the official app id).

## IrisGram features

AyuGram-style features are being ported (see [docs/FEATURES.md](docs/FEATURES.md)):

- Ghost mode: no read receipts, story read receipts, online status or typing/upload
  progress; go offline automatically after online; read on interact; scheduled sends;
  story ghost mode alert; silent sends
- Save deleted messages (bots optional), save edits history, disable ads,
  local Telegram Premium
- Disable open link warning, message time with seconds, hide premium statuses
- Disable custom backgrounds, show peer ID in profiles
- Disable stories (list bar and avatar rings), streamer mode (screen-capture protection)
- Regex filters (blocked users, shadow-ban list, shared patterns) and message shot (share a message as an image)

The settings live under **Settings → IrisGram** and are stored in
`SharedPreferences("iris_settings")`.

## Downloads

APK builds are attached to the [GitHub releases](https://github.com/AperturePrism/IrisGramAndroid/releases).

## Building

The build follows the official guide: Android SDK 36, NDK 27.2.12479018, JDK 17.
CI runs `.github/workflows/android.yml`.

```bash
./gradlew :TMessagesProj_App:assembleAfatRelease
```

`TELEGRAM_APP_ID` and `TELEGRAM_APP_HASH` override the sample credentials in `BuildVars.java`.
Signing uses `TMessagesProj/config/release.keystore` with the `RELEASE_*` properties from
`gradle.properties`; replace the dummy keystore and passwords for release builds.

## Syncing upstream

`master` is IrisGram's branch and tracks the official `master`. To sync:

```bash
git fetch upstream
git merge upstream/master
```

or use "Sync fork" on GitHub. Conflicts are expected in the files the fork touches:
`gradle.properties`, `TMessagesProj/build.gradle`, `BuildVars.java`,
`TMessagesProj_App/google-services.json` and the resources under
`TMessagesProj_App/src/main/res/`.

## License

Same as upstream; see [LICENSE](LICENSE).
