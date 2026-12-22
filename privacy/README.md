# Bunyu Audio • independent Android test build

Based on SimpMusic by maxrave-dev - https://github.com/maxrave-dev/SimpMusic

Source study and changes for bunyu/SimpMusic at dff92f87459cd08e891231ea458ea65fce1afdde, core 1d3c115bf969f4ef6e17689d93f3c76ee9abb473. Keep LICENSE and notices. This is a personal test version. Some inherited screens, links and graphics still refer to the upstream project. Review those before distribution.

## Build

Use the Git checkout with its core submodule initialized. From the project root on Linux with Microsoft JDK 21, Android SDK 37.2 and Python 3, run

```sh
git submodule update --init --recursive
bash privacy/prepare.sh
./gradlew -PisFullBuild=false :androidApp:assembleDebug
```

The patch is stored in the parent project because core belongs to a different repository. Preparation checks its revision and can be repeated. A modified core working tree is expected. Review any upstream changes before refreshing the patch. In the packaged source snapshot the patch is already applied and Git metadata is excluded. Skip the first two commands there and run python3 privacy/check.py before Gradle.

The Android app builds only ARM64 APKs. The debug output `androidApp/build/outputs/apk/debug/androidApp-arm64-v8a-debug.apk` uses io.github.bunyu.audio.dev. Use a test device without personal credentials. The new manual Bunyu workflow builds debug only from a Git checkout. Do not use the inherited release workflows, which can select Full and upstream publishing settings. The workflow requires the repository Actions secret `BUNYU_ANDROID_KEYSTORE`, containing the base64-encoded Bunyu Audio keystore with alias `androiddebugkey`. It re-signs the ARM64 APK and checks the expected certificate fingerprint before uploading. Keep an encrypted backup of the keystore outside GitHub. Increase the Android version code for new versions. Users switching from a build signed with a different key must back up their data and reinstall once.

Release ID is io.github.bunyu.audio. For a local release use -PbunyuSignerSha256= followed by the lowercase 64 hex digits of your own public signing certificate fingerprint without separators, with :androidApp:assembleRelease. Align and sign with the corresponding private key locally and verify using apksigner verify --print-certs. Without the matching pin the release UI refuses to open. Never commit a keystore or password. The pin checks the installed certificate locally and does not prove authenticity against someone rebuilding the source. Keep automatic upstream update checks disabled and review security fixes manually.

## Privacy findings

These are source observations, not captured traffic. File names refer to the pinned original unless noted.

| Path or action | Evidence and possible disclosure | Bunyu change |
|---|---|---|
| Android build | gradle.properties defaults to Full. androidApp/build.gradle.kts and composeApp/build.gradle.kts select integrations. The real crashlytics module uses Sentry, including an app-open transaction and player errors. Actual delivery depends on initialization and configuration. | FOSS selected and Full rejected. Cast and Last.fm use stubs. The Sentry Gradle plugin remains a build tool. Verify the packaged dependencies separately. |
| Startup | core CommonRepositoryImpl.kt requests GitHub raw remote configuration containing TIDAL client settings and promotions. That discloses a connection and request metadata to the host. This code does not establish a listening-history upload. | Removed the fetch job. Related features may lack configuration. |
| Lyrics | core LyricsSource.kt enables several sources by default. SharedViewModel.kt iterates enabled providers. SimpMusicLyrics.kt sends video IDs to api-lyrics.simpmusic.org and other providers can receive artist and title. Requests depend on settings and results. | YouTube alone starts enabled. Manual choices and restored preferences may enable others. Fewer synchronized lyrics are likely. Translation and contribution already default off. |
| Charts | PlaylistRepositoryImpl.kt calls a chart.simpmusic.org playlist endpoint via Ytmusic.kt. | Returns an empty list. External links can still open in a browser. |
| Update and news | MainActivity.kt reads update and blog preferences. The blog worker uses www.simpmusic.org/rss.xml. Upstream release identity checks reference F-Droid metadata. | Checks and notifications default off. Fork release checks use a local certificate pin. |
| Playback | YouTube can see requests, IP, account cookies when signed in and requested media. The separate Send back to Google history setting already defaults off. FaradayCipherEngine.kt references GitHub-hosted player configuration. | Preserved playback. No guarantee of Google-only traffic. |
| Account | DataStoreManagerImpl.kt stores a cookie value. CommonRepositoryImpl.kt writes Netscape cookies to the private Android files directory (ExpectFileSystem.android.kt) in ytdlp-cookie.txt. Android disables automatic backup and excludes data transfer in its XML. | Storage unchanged. Treat app data, logs and manual exports as sensitive. Encryption of all copies and deletion on logout have not been verified. |
| Optional services | Scrobbling needs an account or token. SponsorBlock already defaults off. AI, Discord, recognition, device pairing and other integrations can exchange data if used. | Four scrobbling defaults off. Optional integrations remain. |
| Transport | Original Android network security config permits cleartext. This alone does not demonstrate HTTP was used. | Cleartext denied for clients honoring the Android policy. Local HTTP casting or sync may break. Raw sockets are outside this guarantee. |

## Verification before personal use

1. Inspect releaseRuntimeClasspath with Gradle and the merged manifest and APK with Android Studio. Check for Sentry, Firebase analytics, unexpected receivers and debug flags. Inspect the final signing certificate.
2. On a fresh profile capture per-app DNS and connection metadata locally. Compare idle launch, search, one track, opening lyrics, switching tracks, screen off and restart. Check for analytics, lyrics, charts, blog and remote-config traffic. GitHub raw also hosts player data, so domain alone cannot establish what was fetched. Do not share raw captures or tokens.
3. Enable one provider at a time and verify requests stop after disabling it. Test restored settings separately. Inspect logout for leftover cookies, exported backups and log output. Test offline playback and local network features.
4. Run privacy/check.py and the Kotlin main in privacy/LyricsCheck.kt with core's LyricsSource.kt after every merge. The checks cover defaults and selected call sites only. No global domain firewall is implemented.
