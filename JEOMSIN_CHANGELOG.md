# 점신 포크 변경 이력 (JEOMSIN_CHANGELOG)

이 저장소는 `flutter/packages`를 포크한 저장소야. 점신 앱(`thyadang-techlabs/jeomsin_flutter`)은 이 중에서 **두 패키지만** `pubspec.yaml`의 `dependency_overrides`로 가져와 써.

- `packages/webview_flutter/webview_flutter_android`
- `packages/webview_flutter/webview_flutter_wkwebview`

앱이 어느 브랜치를 쓰는지, 그 브랜치가 원본과 무엇이 다른지, 그렇게 한 이유를 여기 기록해. 포크 브랜치를 바꾸거나 원본 버전을 올릴 때마다 이 파일을 갱신해.

---

## 브랜치 요약

| 브랜치 | 원본 기준 버전 | 상태 | 앱에서 사용 |
|---|---|---|---|
| `jeomsin-4.14.1` | android 4.14.1 / wkwebview 3.27.2 | **현재 사용** | 2026-12~ |
| `jeomsin` | android 3.16.0 / wkwebview 3.13.0 | 이전 사용 | 2023-10 ~ 2026-11 (중간에 원본을 쓴 기간 있음) |
| `main` | android 3.16.6 | 사용 안 함 | 앱 `pubspec.yaml` 이력에 한 번도 나오지 않음 |

---

## [jeomsin-4.14.1] 2026-12-17 (현재)

### 구성
- 원본 `webview_flutter_android-v4.14.1` 태그(`9854cd560`)가 기준이야.
- `webview_flutter_wkwebview` 디렉터리는 `webview_flutter_wkwebview-v3.27.2` 태그(`82c9ad5e6`) 내용으로 맞췄어. android 태그 시점에는 3.26.1이었어.
- 두 패키지는 `webview_flutter_platform_interface ^2.15.1`을 요구해. 앱 lock(2.15.1)과 맞아.

### 변경
1. **Android: iframe(서브프레임) 이동 차단 되돌림** (`427256289`)
   - `android/.../WebViewClientProxyApi.java` `shouldOverrideUrlLoading`
     ```diff
     - return request.isForMainFrame() && returnValueForShouldOverrideUrlLoading;
     + return returnValueForShouldOverrideUrlLoading;
     ```
   - `lib/src/android_webview_controller.dart` `_handleNavigation`
     ```diff
     - if (!isForMainFrame || onNavigationRequest == null || onLoadRequest == null) {
     + if (onNavigationRequest == null || onLoadRequest == null) {
     ```
   - 원본 테스트 2개의 기대값을 새 동작에 맞췄어. 대상은 `test/android_navigation_delegate_test.dart`와 `WebViewClientTest.urlLoadingNotForMainFrameWithOverride`야.
2. **iOS(wkwebview): 변경 없음.** 원본 3.27.2 그대로야.

### 이유
- 원본 android **3.16.1**(커밋 `6e6082660`, flutter/packages#6335 "Fixes iframe navigation being handled in the main frame")부터 iframe 이동이 Dart `onNavigationRequest`로 오지 않아.
- 그래서 PG 결제창 iframe이 `intent://` 같은 앱 스킴으로 이동하면, 앱이 카드 앱을 실행할 기회를 못 얻어.
  - 예: INNOPAY `appLink.jsp` → `intent://...#Intent;scheme=cloudpay;package=com.hanaskcard.paycla;end`
  - 그 결과 iframe 안에 `net::ERR_UNKNOWN_URL_SCHEME`가 떠.
  - 앱은 `onNavigationRequest` → `handleNavigationPayment` → `MainActivity.onLaynchCharge` 순서로 앱 스킴을 처리해.
- 3.16.0에는 이 차단이 없어서 예전 `jeomsin` 브랜치에서는 결제가 됐어.
- 버전을 3.16.0으로 내리면 그 뒤의 원본 수정을 못 받아. 그래서 최신 버전을 유지하고 **이 동작만 3.16.0과 같게** 되돌렸어.
- 부작용으로 iframe의 일반 http/https 이동도 Dart로 와. 허용(navigate)하면 메인 프레임 `loadRequest`로 처리돼. #6335가 고친 문제가 이거야.
  - 이 동작은 예전 `jeomsin`(3.16.0)과 같아.
  - 운영 앱이 이 상태로 계속 동작해 왔어.

### 일부러 옮기지 않은 것 (`jeomsin`의 변경)
- **v1 embedding 제거**: 원본 3.16.4에서 v1 지원이 제거됐어("Removes support for apps using the v1 Android embedding"). 4.14.1에는 v1 코드가 없어서 할 일이 없어.
- **`LegacyFlutterAssetManager` 대체 경로**
  - 한 번 이식했다가(`3ce201bf9`) 되돌렸어(`9b1534403`).
  - 이유 1: 대체 경로로 넘어가는 조건이 없어. `PluginBindingFlutterAssetManager` 생성이 예외를 내야 하는데, 생성자는 값만 저장해서 실패할 수 없어.
  - 이유 2: 넘어가더라도 결과가 같아. 공식 경로는 엔진 `FlutterLoader.fullAssetPathFrom` = `flutterAssetsDir + "/" + name`이고, 기본값은 `flutter_assets`야. 대체 경로도 `"flutter_assets/" + name`이야.
  - 앱은 `flutterAssetsDir`를 바꾸지 않아.
  - 그래서 빼도 앱 동작이 같고, 원본과의 차이만 줄어.
- **`JavaScriptChannelHostApi.setup` 인자 수정**: `jeomsin` 안에서 잘못 바꿨다가 되돌린 것이라 결과적으로 원본과 같아. 4.14.1은 등록 구조가 ProxyApi로 바뀌어서 해당 코드도 없어.
- **들여쓰기 변경**: 동작이 없어.

### 원본 버전을 올릴 때
1. 새 원본 태그에서 브랜치를 만들어. 예: `jeomsin-<android 버전>`
2. 위 "변경 1"의 두 곳(`WebViewClientProxyApi.java`의 `isForMainFrame() &&`, Dart `_handleNavigation`의 `!isForMainFrame`)이 아직 있는지 확인하고 같은 방식으로 되돌려.
3. 앱에서 점신 충전소(INNOPAY 카드 결제)와 부적 구매로 카드 앱 이동이 되는지 Android 실기기로 확인해.
4. 이 파일에 새 항목을 추가해.

---

## [jeomsin] 2023-10 ~ 2026-11 (이전 사용)

### 구성
- 원본 기준은 `92a8b7a0b`(2024-03-14)이고, android **3.16.0** / wkwebview **3.13.0**이야.
- 2023-10에 앱이 처음 `ref: jeomsin`을 쓸 때의 브랜치 내용은 남아 있지 않아. 지금 브랜치 이력은 2024-03 원본 기준으로 다시 만들어진 것이라 당시 내용은 확인할 수 없어.

### 커밋 (원본 기준 이후)
| 날짜 | 작성자 | 커밋 | 내용 |
|---|---|---|---|
| 2024-09-03 | 김성태 | `d85135f8f` | iOS `FWFUIDelegateHostApi.m`에 JS alert/confirm/prompt `UIAlertController` 추가 |
| 2024-09-03 | 김성태 | `5e99dd747` | 위 커밋 되돌림 → 결과적으로 변경 없음 |
| 2025-08-13 | yoojaeok | `af39a3738` | "flutter sdk version에 맞춰 코드 수정": `LegacyFlutterAssetManager` 추가, `onAttachedToEngine` try/catch 대체, 들여쓰기 변경 |
| 2025-08-13 | yoojaeok | `65a200367` | "flutter sdk version에 맞춰 코드 수정": v1 embedding(`registerWith`, `RegistrarFlutterAssetManager`) 제거. `JavaScriptChannelHostApi.setup` 인자를 `webViewHostApi`로 잘못 바꿈 |
| 2025-08-13 | yoojaeok | `f6d6fd539` | `JavaScriptChannelHostApi.setup` 인자를 `javaScriptChannelHostApi`로 되돌림 |

### 원본 대비 결과적으로 남은 변경
- v1 embedding 제거. Flutter 3.32.7 이상 엔진에 `PluginRegistry.Registrar`가 없어서 빌드가 깨지는 문제를 피하려고 한 것으로 보여.
- `LegacyFlutterAssetManager` + try/catch 대체. 실제로는 실행되지 않아(위 설명 참고).
- 들여쓰기.
- iOS는 결과적으로 변경 없음.
- **결제 intent 처리 코드는 없어.** 결제가 됐던 건 3.16.0에 iframe 차단(3.16.1)이 없었기 때문이야.

---

## [main] (사용 안 함)

- 원본 기준은 `4b0034396`(2024-08-10), android **3.16.6**이야. iframe 차단이 이미 들어 있는 버전이야.
- 2025-08-13 yoojaeok의 커밋 2개가 있어.
  - `b9b6d9467` "코드 수정": `jeomsin`의 `af39a3738`과 같은 내용
  - `a18088ec3` "코드 원복": v1 embedding `registerWith`/`RegistrarFlutterAssetManager`를 다시 추가
- `WebViewFlutterPlugin.java` 첫 줄이 `/ Copyright`로 깨져 있어서(`//` → `/`) 빌드가 안 되는 상태야.
- 같은 날 `jeomsin`에 올린 작업과 같은 시도의 흔적으로 보여(추정).
- 앱에서 쓴 적이 없으니 참고만 해.

---

## 앱(`jeomsin_flutter`)의 포크 사용 이력

`pubspec.yaml` 변경 이력 기준이야. 롤백 사유는 커밋 메시지에 적힌 만큼만 적었어.

| 날짜 | 작성자 | 앱 커밋 | 변경 | 커밋 메시지 / 비고 |
|---|---|---|---|---|
| 2023-10-16 | thyadang-techlabs | `1bd4077eb1` | wkwebview를 포크 `jeomsin`으로 | "webview_flutter_wkwebview 패키지 git 연동" |
| 2024-05-23 | dongwookim | `b11c5863ed` | android도 포크 `jeomsin`으로 | "webview_flutter 버전 원복, webview_flutter_android 버전 오버라이드" |
| 2024-05-24 | dongwookim | `8e26a15a52` | android 포크 고정 | "[빌드 오류 수정] webview_flutter_android 버전 고정" |
| 2024-08-20 | yoojaeok | `e1cc3424c8` | 원본 webview_flutter 4.8.0으로 전환(포크 주석 처리) | "webview_flutter 4.8.0 버전으로 업데이트에 따른 시스템 얼럿 노출 이슈 수정" |
| 2024-09-03 | 김성태 | `0cc2fb3f29` | 다시 포크 `jeomsin`으로 | "webview_flutter overrides". 사유는 기록 없음 |
| 2025-07-24 | yoojaeok | `33348fea9c` | 원본으로 전환(Flutter 버전 업) | "[기타] flutter version up" |
| 2025-08-13 | yoojaeok | `fb67cf8cb1` | 다시 포크 `jeomsin`으로 | "flutter webview 버그로 인한 fork 된 git에서 현재 flutter version 과 호환되게 수정함". 어떤 버그인지는 기록 없음 |
| 2026-11-18 | Kenneth | `f300783f4c`, `5c4e918089` | 원본 4.14.1 / 3.27.2로 전환(대화면 T-A2, PR #1275) | 포크 내용에 동작 변경 코드가 없다고 보고 전환함. 이후 Android 결제 intent 실패가 발견됨 |
| 2026-12-17 | Kenneth | (QC 수정 Q-support_folderble_ai-17) | 포크 `jeomsin-4.14.1`로 전환 | 이 문서 "[jeomsin-4.14.1]" 참고 |

- 원본으로 올렸다가 포크로 돌아간 일이 두 번(2024-09, 2025-08) 있었어.
- 원본을 쓴 두 기간 모두 iframe 차단(android 3.16.1)이 들어간 버전을 받았을 가능성이 커.
  - 2024-08: `webview_flutter ^4.8.0`은 `webview_flutter_android ^3.16.0`을 요구해서, 당시 최신 3.x가 설치됐을 거야. 정확한 버전은 lock이 남아 있지 않아 확인하지 못했어.
  - 2025-07: android 4.8.2였어. 이 버전에 차단 코드가 있는 걸 소스로 확인했어.
- 같은 결제 문제가 롤백 사유였을 가능성이 있지만, 기록이 없어서 **확인되지 않았어**.
