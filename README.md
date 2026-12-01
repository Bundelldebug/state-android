<div align="center">

<img src="docs/images/icon.png" width="96" alt="State icon">

# State

**A unified Android app suite hub and GitHub Releases updater**

Java · Android 8.0+ · AGSL Liquid Glass · GitHub Releases API

[![Latest release](https://img.shields.io/github/v/release/Bundelldebug/state-android?label=latest)](https://github.com/Bundelldebug/state-android/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/Bundelldebug/state-android/total)](https://github.com/Bundelldebug/state-android/releases)
[![License](https://img.shields.io/github/license/Bundelldebug/state-android)](LICENSE)

[**Download APK**](https://github.com/Bundelldebug/state-android/releases/latest) · [All releases](https://github.com/Bundelldebug/state-android/releases) · [한국어](README-ko.md)

<table>
<tr>
<td width="33%"><img src="docs/images/phone-apps-light.png" alt="State Hub light screen"></td>
<td width="33%"><img src="docs/images/phone-apps-dark.png" alt="State Hub dark screen"></td>
<td width="33%"><img src="docs/images/phone-settings-light.png" alt="State settings"></td>
</tr>
<tr>
<td align="center">App Hub (Light)</td>
<td align="center">App Hub (Dark)</td>
<td align="center">Settings &amp; Style</td>
</tr>
</table>

</div>

> These captures are rendered from the Robolectric UI test suite using mock installed/available suite states and sample release notes. Network downloads and package installation have not been verified on physical Android hardware.

## Contents

[Features](#features) · [Home-screen Widget](#home-screen-widget) · [Install](#install) · [Privacy and network](#privacy-and-network) · [Known limits](#known-limits) · [Build](#build)

## Features

- **Unified 7-App Hub**: Detects installation status across the 7 suite apps (`Prism`, `Play`, `Viewer`, `Workspace`, `Aurora`, `Checker`, `State`) using each app's actual launcher icon.
- **Parallel Update Check**: Queries `api.github.com/repos/Bundelldebug/*/releases/latest` in parallel, supporting both numeric `9.5.N` and next-gen `9.5 A1A1`–`Z9Z9` tags, with Markdown release notes and queued single/batch downloads.
- **Signature Verification**: Checks that downloaded APK assets come from trusted GitHub Releases HTTPS URLs and match the target package name plus existing installed signing certificate SHA-256 before launching Android's installer.
- **Appearance & Adaptation**: Supports A Style (Liquid Glass) & G Style (flat cards), accent themes, glass opacity, light/dark synchronization, and foldable/tablet navigation.

## Home-screen Widget

<table>
<tr>
<td width="50%"><img src="docs/images/widget-state-light.png" alt="State Clear Liquid Glass widget light"></td>
<td width="50%"><img src="docs/images/widget-state-dark.png" alt="State Clear Liquid Glass widget dark"></td>
</tr>
<tr>
<td align="center">Clear Liquid Glass Widget (Light)</td>
<td align="center">Clear Liquid Glass Widget (Dark)</td>
</tr>
</table>

Shows installed count, pending update status, quick refresh button, and up to 3 actionable suite module rows directly on the home screen.

## Install

**Requires:** Android 8.0 (API 26) or newer

1. Download `State_Android.apk` from the [latest release](https://github.com/Bundelldebug/state-android/releases/latest).
2. Allow installing from your browser or file manager when prompted.

> **Self-signed APK.** Play Protect may ask you to confirm installation because the APK is signed with the project's own key.

## Privacy and network

- **No telemetry**: Preferences and cached release JSON remain on your device.
- **HTTPS-only updates**: Connects only to `api.github.com` and GitHub Release asset hosts (`objects.githubusercontent.com` / `release-assets.githubusercontent.com`) with strict 1 MB catalog payload limits and package/signature verification.

## Known limits

- Verified on host Robolectric tests (`OK (5 tests)`) and widget renders; **real-device multi-app detection and Android package installation flows are not yet tested on physical hardware**.
- Please report problems in [Issues](https://github.com/Bundelldebug/state-android/issues) with your Android version and reproduction steps.

## Build

Requires JDK 21 and Android SDK Build-Tools 35 (`aapt2`, `d8`, `zipalign`, `apksigner`).

```powershell
powershell -ExecutionPolicy Bypass -File build.ps1
```

Outputs `dist/State_Android.apk`.

## License

[MIT License](LICENSE)

An independent open-source project, not affiliated with Samsung Electronics or Apple Inc. All trademarks and app icons belong to their respective owners.
