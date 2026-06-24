# SafeWiFi

SafeWiFi는 공공 Wi-Fi Evil Twin 공격 의심도를 로컬에서 분석하는 방어용 보안 앱 프로젝트입니다.

이 저장소에는 Android 앱과 iOS 프로토타입 소스가 함께 포함되어 있습니다.

## 구성

- `android/`: Kotlin, Jetpack Compose, Room 기반 Android 앱
- `ios/`: SwiftUI 기반 iOS 프로토타입

## 핵심 기능

- Wi-Fi 권한 안내 및 온보딩
- 사용자가 직접 누르는 제한 반복 Wi-Fi 스캔
- 주변 AP 목록 표시
- Evil Twin 의심도 점수 분석
- RSSI, BSSID/OUI, 보안 방식, 채널, Beacon IE hash 기반 비교
- 캡티브 포털 및 사용자 체크리스트 반영
- 공식 공공 Wi-Fi DB repository 인터페이스와 mock 데이터
- 검사 기록 및 기록 삭제
- 큰 글씨, 쉬운 설명, 고대비, 음성 안내 등 배리어프리 설정

## 보안 원칙

이 프로젝트는 방어와 사용자 교육 목적입니다.

다음 기능은 구현하지 않습니다.

- fake AP 생성
- deauthentication
- packet injection
- credential 수집
- phishing page 표시
- traffic interception

Wi-Fi 스캔 결과는 외부 서버로 전송하지 않고 로컬 진단 데이터로만 사용합니다.

## 한계

- 스마트폰 스캔 데이터만으로 Evil Twin을 100% 확정할 수 없습니다.
- SSID/BSSID는 spoofing될 수 있습니다.
- 공공 Wi-Fi는 같은 SSID의 AP를 여러 대 정상 운용할 수 있습니다.
- Android Wi-Fi scanning은 권한과 throttling 제약을 받습니다.
- SafeWiFi는 여러 약한 단서를 합산해 의심도를 추정합니다.

## 실행

Android:

```bash
cd android
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

iOS:

```text
ios/SafeWiFi.xcodeproj 파일을 Xcode에서 열어 실행합니다.
```

