# GlideSwitch 1.4.9

GlideSwitch, formerly Caps Language Lite, switches Thai and English on HUAWEI Glide Keyboard while keeping Gboard.

- Choose **Caps** or **Esc** in Android physical keyboard settings.
- In Caps mode, **Ctrl + Caps** toggles Caps Lock without switching language.
- In Esc mode, **Ctrl + Esc** restores the original Esc action without switching language.
- Use **Fn + Esc** and **Shift + Esc** for backtick/tilde in English and underscore/percent in Thai.
- Redesigned the app with keyboard status, settings cards and a typing test. Thai or English text follows the OS language.
- Added a minimal launcher icon and a subtle About link. About contains the app introduction, version, Terms of Service, bundled license/notices and email contact.

## Install or update

Download `glideswitch.apk`. Existing Caps Language Lite installations can update in place. Open GlideSwitch, select a GlideSwitch layout in Android physical keyboard settings, save with the checkmark and choose that layout instead of Automatic.

The app does not require ADB, root, an Accessibility service or a replacement keyboard app. Ctrl+Space remains disabled while these layouts are active to prevent leaving the selected layout.

## Validation

Verified with Gboard on Huawei MRDI-W09 and HUAWEI Glide Keyboard. Both loaded layouts passed 752 character/modifier checks in total, plus native Ctrl replacement and Ctrl+Space checks. Physical Ctrl+Caps and Ctrl+Esc were confirmed; a captured Ctrl+Esc sequence closed the dialog without changing the language or Caps Lock state.

Checked the main/About navigation, version placement, aligned symbol instructions, local license viewer, contact intent, installed icon and Thai/English/fallback resources. Other device and keyboard models have not been verified.

Assets include the APK, source archive, complete kit, installation guide, icon artwork and SHA256 checksums. Private signing keys are not distributed.
