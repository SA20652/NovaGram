<p align="center">
  <img src="TMessagesProj/src/main/res-appicons/mipmap-xxxhdpi/ic_launcher.webp" width="96" alt="KuroGram">
</p>

<h1 align="center">KuroGram</h1>

<p align="center">
  An independent third-party Telegram client for Android, based on
  <a href="https://github.com/DrKLO/Telegram">Telegram for Android</a> and
  <a href="https://github.com/exteraSquad/exteraGram">exteraGram</a>.
</p>

## Features

- Python plugins in the Full edition, with settings and an SDK.
- Material You themes, icon packs and alternative app icons.
- Additional interface and chat customization options.

## Editions

| Flavor | Contents | ABIs |
|--------|----------|------|
| `full` | Python runtime, plugins and method hooking | `armeabi-v7a`, `arm64-v8a` |
| `lite` | Client without Python, plugins and method hooking | `armeabi-v7a`, `arm64-v8a`, `x86`, `x86_64` |

The ABI flavor is `armv7`, `arm64`, `x86`, `x64`, or `afat` for a universal ARM build. `beta` is a universal ARM build with beta naming.

## Building

### Requirements

- Android Studio with support for Android Gradle Plugin 9.1, or JDK 17 and the command line
- Android SDK 36 and NDK 29.0.14206865
- Python 3.11 for the `full` flavor

### Steps

1. Clone the repository with its submodules:
   ```bash
   git clone --recursive --shallow-submodules https://github.com/SA20652/NovaGram.git
   ```
2. Create `API_KEYS` in the repository root with your own Telegram API ID/hash and Maps key. Do not publish private keys.
3. Create your own Android signing keystore and place it at `TMessagesProj/config/exteraGram.jks`. Configure `SIGNING_KEY_PASSWORD`, `SIGNING_KEY_ALIAS`, and `SIGNING_KEY_STORE_PASSWORD` in `API_KEYS`.
4. Build, for example:
   ```bash
   ./gradlew :TMessagesProj:assembleFullArm64Debug
   ```

APK files are written to `TMessagesProj/build/outputs/apk/` and use the `KuroGram-` filename prefix.

## Attribution

KuroGram is a modified version based on exteraGram and Telegram for Android. Original copyright notices and applicable license terms are retained. See [LICENSE](LICENSE) and [ADDITIONAL_TERMS.md](ADDITIONAL_TERMS.md).

## License

[GNU General Public License v3.0 or later](LICENSE), with the applicable [additional terms](ADDITIONAL_TERMS.md).
