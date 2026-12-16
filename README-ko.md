<div align="center">

<img src="docs/images/icon.png" width="96" alt="스테이트 아이콘">

# 스테이트

Book Project Android 앱을 GitHub 릴리스에서 설치하고 업데이트합니다.

[![최신 릴리스](https://img.shields.io/github/v/release/Bundelldebug/state-android?label=latest)](https://github.com/Bundelldebug/state-android/releases/latest)
[![라이선스](https://img.shields.io/github/license/Bundelldebug/state-android)](LICENSE)

[**APK 받기**](https://github.com/Bundelldebug/state-android/releases/latest) · [모든 릴리스](https://github.com/Bundelldebug/state-android/releases) · [English](README.md)

<table>
<tr>
<td width="33%"><img src="docs/images/phone-apps-light.png" alt="앱 (라이트)"></td>
<td width="33%"><img src="docs/images/phone-apps-dark.png" alt="앱 (다크)"></td>
<td width="33%"><img src="docs/images/phone-settings-light.png" alt="설정"></td>
</tr>
<tr>
<td align="center">앱 (라이트)</td>
<td align="center">앱 (다크)</td>
<td align="center">설정</td>
</tr>
</table>

</div>

스크린샷은 Robolectric 테스트에서 예시 설치 상태로 만든 것이며, 휴대폰에서 찍은 것이 아닙니다.

## 기능

- 프리즘, 플레이, 워크스페이스, 체커, 스테이트의 설치 여부와 새 GitHub 릴리스가 있는지 보여 주고, 하나씩 또는 모두 차례로 설치·업데이트합니다.
- 릴리스 노트를 보여 줍니다.
- 다른 앱을 GitHub 저장소로 추가할 수 있습니다.
- 뷰어(워크스페이스에 합쳐짐)와 오로라(개발 종료)는 더 이상 목록에 나오지 않습니다.
- Material 3 Expressive 디자인. 색은 배경화면 또는 직접 고른 색을 따르고, 라이트·다크는 시스템 설정을 따릅니다.
- 설치된 앱 수와 업데이트 수를 보여 주는 홈 화면 위젯.

<table>
<tr>
<td width="50%"><img src="docs/images/widget-state-light.png" alt="위젯 (라이트)"></td>
<td width="50%"><img src="docs/images/widget-state-dark.png" alt="위젯 (다크)"></td>
</tr>
</table>

## 설치

Android 12(API 31) 이상이 필요합니다.

1. [최신 릴리스](https://github.com/Bundelldebug/state-android/releases/latest)에서 `State_Android.apk`를 받습니다.
2. 브라우저나 파일 앱의 설치 허용을 묻으면 허용합니다.

APK는 이 프로젝트의 자체 키로 서명되어 Play 프로텍트가 확인을 요청할 수 있습니다.

## 개인정보와 네트워크

- 사용 통계를 보내지 않습니다. 설정과 릴리스 목록 캐시는 기기에만 저장됩니다.
- `api.github.com`과 GitHub 릴리스 다운로드 주소에만 HTTPS로 접속합니다. 설치 전에 패키지 이름과, 이미 설치된 앱이면 서명 인증서가 같은지 확인합니다.

## 확인하지 못한 것

- Robolectric 테스트 5개는 통과했습니다. 실제 휴대폰에서 앱을 받아 설치하는 과정은 확인하지 못했습니다.

## 빌드

JDK 21과 Android SDK Build-Tools 35(`aapt2`, `d8`, `zipalign`, `apksigner`)가 필요합니다.

```powershell
powershell -ExecutionPolicy Bypass -File build.ps1
```

결과물: `dist/State_Android.apk`

## 라이선스

[MIT 라이선스](LICENSE). Samsung Electronics, Google, Apple과 관계없는 프로젝트입니다.
