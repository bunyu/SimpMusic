# Bunyu Audio

This Android fork changes how the app handles third-party requests, build dependencies and signing.

## Privacy changes

- **Lyrics** start with YouTube alone on a fresh install. You can enable other providers individually. Restored settings may re-enable them.
- **Background requests** no longer fetch TIDAL credentials or promotions at startup. The upstream chart request is removed, so that chart stays empty.
- **Upstream update checks, blog notifications and automatic lyrics contributions** are disabled, including for restored settings. Scrobbling defaults to off.
- **Cleartext HTTP** is disabled for clients that follow Android’s network security policy. This may affect local streaming.

Playback still contacts YouTube. Optional integrations can contact other services. These changes do not enforce a network allowlist.

## Android interface

- Removed promotional dialogs, community links and the lyrics contribution request from Home and Settings. Credits retains the required attribution.
- Google sign-in opens with at least 135% text scaling and supports pinch-to-zoom.

## Android build changes

- The Android app requires the FOSS build, with empty modules for crash reporting, Cast and Last.fm.
- A new launcher icon and application IDs let Bunyu Audio coexist with the original app. Release builds use `io.github.bunyu.audio` and debug builds use `io.github.bunyu.audio.dev`.
- Release builds verify the fork’s signing certificate locally using the configured SHA-256 fingerprint.
- The [Bunyu Android workflow](.github/workflows/bunyu-android.yml) applies the [core changes](privacy/core.patch), checks privacy defaults and builds debug APKs on demand.

For local builds, run `bash privacy/prepare.sh` after initializing the core submodule. See the [build and verification notes](privacy/README.md) for details.

Based on SimpMusic by maxrave-dev - https://github.com/maxrave-dev/SimpMusic
