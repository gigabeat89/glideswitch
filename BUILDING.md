# Building GlideSwitch

The app uses plain Java and Android SDK tools, without Gradle or external app libraries.

## Requirements

- JDK 21 (set `JAVA_HOME`, or place its tools on `PATH`)
- Python 3, Bash and `zip`
- Android SDK Platform 32
- Android SDK Build Tools 36.0.0

Set the Android SDK location and build:

```sh
export ANDROID_SDK_ROOT="/path/to/android-sdk"
bash build.sh
```

Output: `build/glideswitch.apk`. The script generates both keyboard maps, compiles resources and Java, aligns the APK and verifies its signature.

For SDKs stored in separate locations, set `ANDROID_JAR` to the platform's `android.jar` and `BUILD_TOOLS_DIR` to the build-tools directory. `ANDROID_PLATFORM` and `BUILD_TOOLS_VERSION` override the defaults when using a standard SDK installation. The original local toolchain in `../toolchain` remains a fallback.

## Signing

The script creates `build/local-signing.p12` on the first build and reuses it for subsequent builds. This is a local development key with the default password `android`. The build directory and signing keys are excluded from Git. Keep your own key backed up privately if you distribute builds.

The private signing key for the published APK is not included. A build signed with a different key cannot update the published APK in place: uninstall the existing app and select the keyboard layout again after installing your own build.

## Device verification

On the tested Huawei MRDI-W09 with HUAWEI Glide Keyboard and Gboard:

- Caps profile: Caps switches Thai/English; Ctrl + Caps toggles Caps Lock independently; Esc retains its normal action.
- Esc profile: Esc switches Thai/English; Ctrl + Esc restores Esc; Caps Lock toggles English uppercase independently.
- Thai characters and their Shift variants remain correct with Caps Lock on or off.
- Ctrl+Space does not leave the selected layout or insert a space.
- Both layouts passed 752 character/modifier checks in total. The Esc profile's loaded character map passed 47 keys × 8 modifier states (376 checks).
- The user confirmed the Esc profile's language switching and Caps Lock behavior on the physical keyboard in version 1.4.3.

Installation and layout selection do not require ADB. Developer diagnostics used ADB only during development.

The user confirmed Ctrl + Caps and Ctrl + Esc on the physical keyboard in 1.4.7. A recorded Ctrl+Esc chord closed the dialog with the language and Caps Lock state unchanged. The 1.4.9 update preserves both keyboard maps.
