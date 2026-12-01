<div align="center">

<img src="docs/images/icon.png" width="96" alt="스테이트 아이콘">

# 스테이트 (State)

**7개 공개 Android 앱 통합 관리 허브 및 GitHub Releases 업데이터**

Java · Android 8.0+ · AGSL Liquid Glass · GitHub Releases API

[![최신 버전](https://img.shields.io/github/v/release/Bundelldebug/state-android?label=%EC%B5%9C%EC%8B%A0%20%EB%B2%84%EC%A0%84)](https://github.com/Bundelldebug/state-android/releases/latest)
[![다운로드 수](https://img.shields.io/github/downloads/Bundelldebug/state-android/total?label=%EB%8B%A4%EC%9A%B4%EB%A1%9C%EB%93%9C)](https://github.com/Bundelldebug/state-android/releases)
[![라이선스](https://img.shields.io/github/license/Bundelldebug/state-android?label=%EB%9D%BC%EC%9D%B4%EC%84%A0%EC%8A%A4)](LICENSE)

[**APK 다운로드**](https://github.com/Bundelldebug/state-android/releases/latest) · [모든 릴리스](https://github.com/Bundelldebug/state-android/releases) · [English](README.md)

<table>
<tr>
<td width="33%"><img src="docs/images/phone-apps-light.png" alt="스테이트 허브 라이트"></td>
<td width="33%"><img src="docs/images/phone-apps-dark.png" alt="스테이트 허브 다크"></td>
<td width="33%"><img src="docs/images/phone-settings-light.png" alt="스테이트 설정 화면"></td>
</tr>
<tr>
<td align="center">앱 허브 (라이트)</td>
<td align="center">앱 허브 (다크)</td>
<td align="center">설정 및 스타일</td>
</tr>
</table>

</div>

> 위 이미지는 Robolectric UI 테스트에서 가상의 설치/업데이트 상태를 구성해 렌더링한 화면입니다. 실기기에서의 패키지 설치 및 위젯 배치는 아직 확인하지 못했습니다.

## 차례

[주요 기능](#주요-기능) · [홈 화면 위젯](#홈-화면-위젯) · [설치](#설치) · [개인정보와 네트워크](#개인정보와-네트워크) · [알려진 제한](#알려진-제한) · [빌드](#빌드)

## 주요 기능

- **통합 앱 허브**: `프리즘`, `플레이`, `뷰어`, `워크스페이스`, `오로라`, `체커`, `스테이트` 7종 앱의 설치 여부와 실제 런처 아이콘을 한눈에 보여줍니다.
- **병렬 업데이트 및 차세대 버전 지원**: GitHub Releases를 병렬 조회하여 구형 `9.5.N` 및 신형 `9.5 A1A1`~`Z9Z9` 태그를 모두 판별하고, 마크다운 패치노트와 개별/전체 순차 업데이트를 지원합니다.
- **보안 검증**: GitHub Releases HTTPS URL인지, 다운로드한 APK의 패키지명과 기존 설치 앱의 서명 인증서 SHA-256이 일치하는지 대조한 뒤 설치기를 호출합니다.
- **리퀴드 글래스 & 폴더블 지원**: A/G 스타일, 강조 색상, 글래스 투명도, 라이트/다크 전환 및 폴더블/태블릿 배치를 지원합니다.

## 홈 화면 위젯

<table>
<tr>
<td width="50%"><img src="docs/images/widget-state-light.png" alt="스테이트 클리어 글래스 위젯 라이트"></td>
<td width="50%"><img src="docs/images/widget-state-dark.png" alt="스테이트 클리어 글래스 위젯 다크"></td>
</tr>
<tr>
<td align="center">클리어 리퀴드 글래스 위젯 (라이트)</td>
<td align="center">클리어 리퀴드 글래스 위젯 (다크)</td>
</tr>
</table>

설치된 앱 수, 업데이트 필요 상태, 새로고침 버튼과 주요 앱 바로가기를 홈 화면 위젯으로 제공합니다.

## 설치

**요구 사양:** Android 8.0 (API 26) 이상

1. [최신 릴리스](https://github.com/Bundelldebug/state-android/releases/latest)에서 `State_Android.apk`를 받아 설치합니다.
2. 출처를 알 수 없는 앱 설치 허용이 필요하면 허용해 주세요.

> **자체 서명 APK입니다.** Play 프로텍트 확인 메시지가 표시될 수 있습니다.

## 개인정보와 네트워크

- **수집 서버 없음**: 설정 및 캐시는 기기 내부에만 저장됩니다.
- **HTTPS 전용 통신**: `allowBackup=false`, `network_security_config` HTTPS 강제, 카탈로그 1 MB 상한 및 GitHub Releases URL/서명 SHA-256 검증이 적용되어 있습니다.

## 알려진 제한

- Robolectric 가상 환경의 빌드·UI·위젯 테스트(`OK (5 tests)`)는 통과했으나 **실기기 설치·업데이트 큐 실행은 확인하지 못했습니다.**
- 문제는 [Issues](https://github.com/Bundelldebug/state-android/issues)에 Android 버전과 재현 순서를 함께 남겨 주세요.

## 빌드

JDK 21 및 Android SDK Build-Tools 35(`aapt2`, `d8`, `zipalign`, `apksigner`)가 필요합니다.

```powershell
powershell -ExecutionPolicy Bypass -File build.ps1
```

빌드 후 `dist/State_Android.apk`가 생성됩니다.

## 라이선스

[MIT License](LICENSE)

삼성전자 또는 Apple Inc.와 무관한 개인 오픈소스 프로젝트입니다. 표시되는 상표 및 아이콘은 각 소유자에게 있습니다.
