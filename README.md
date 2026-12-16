<div align="center">

<img src="docs/images/icon.png" width="96" alt="State icon">

# State

Installs and updates the Book Project Android apps from their GitHub releases.

[![Latest release](https://img.shields.io/github/v/release/Bundelldebug/state-android?label=latest)](https://github.com/Bundelldebug/state-android/releases/latest)
[![License](https://img.shields.io/github/license/Bundelldebug/state-android)](LICENSE)

[**Download APK**](https://github.com/Bundelldebug/state-android/releases/latest) · [All releases](https://github.com/Bundelldebug/state-android/releases) · [한국어](README-ko.md)

<table>
<tr>
<td width="33%"><img src="docs/images/phone-apps-light.png" alt="Apps, light theme"></td>
<td width="33%"><img src="docs/images/phone-apps-dark.png" alt="Apps, dark theme"></td>
<td width="33%"><img src="docs/images/phone-settings-light.png" alt="Settings"></td>
</tr>
<tr>
<td align="center">Apps (light)</td>
<td align="center">Apps (dark)</td>
<td align="center">Settings</td>
</tr>
</table>

</div>

Screenshots come from the Robolectric test suite with sample install states, not from a phone.

## Features

- Lists Prism, Play, Workspace, Checker and State, shows which are installed and which have a newer GitHub release, and installs or updates them one at a time or all in order.
- Shows each release's notes.
- You can add other apps by GitHub repository.
- Viewer (now part of Workspace) and Aurora (discontinued) are no longer listed.
- Material 3 Expressive design. Colors come from your wallpaper or a color you pick; light/dark follows the system.
- Home-screen widget with the number of installed apps and pending updates.

<table>
<tr>
<td width="50%"><img src="docs/images/widget-state-light.png" alt="Widget, light"></td>
<td width="50%"><img src="docs/images/widget-state-dark.png" alt="Widget, dark"></td>
</tr>
</table>

## Install

Requires Android 12 (API 31) or later.

1. Download `State_Android.apk` from the [latest release](https://github.com/Bundelldebug/state-android/releases/latest).
2. Allow installing from your browser or file manager when asked.

The APK is signed with the project's own key, so Play Protect may ask you to confirm.

## Privacy and network

- No analytics. Settings and the cached release list stay on the device.
- Connects only to `api.github.com` and GitHub's release download hosts over HTTPS. Before installing, it checks the package name and, for apps already installed, that the signing certificate matches.

## Not verified

- The Robolectric tests (5) pass. Downloading and installing apps on a real phone was not checked.

## Build

Requires JDK 21 and Android SDK Build-Tools 35 (`aapt2`, `d8`, `zipalign`, `apksigner`).

```powershell
powershell -ExecutionPolicy Bypass -File build.ps1
```

Output: `dist/State_Android.apk`.

## License

[MIT License](LICENSE). Not affiliated with Samsung Electronics, Google or Apple.
