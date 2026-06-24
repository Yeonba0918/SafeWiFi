# SafeWiFi iOS

SafeWiFi iOS는 공공 Wi-Fi의 Evil Twin 의심 신호를 사용자가 이해하기 쉽게 보여주는 방어용 SwiftUI 앱입니다. 결과는 공격 확정이 아니라 여러 단서를 조합한 의심도 분석입니다.

## 목적

- 현재 연결된 Wi-Fi 정보와 로컬 데모 AP 데이터를 기반으로 의심도 점수를 계산합니다.
- 공식 공공 Wi-Fi 목록, 이전 신뢰 지문, BSSID/OUI, 보안 방식, RSSI, Beacon IE hash 단서, 캡티브 포털 체크리스트를 비교합니다.
- Wi-Fi 진단 결과와 검사 기록은 기기 내부에만 저장합니다.

## iOS 제약

Apple은 일반 iOS 앱에 주변 Wi-Fi AP 전체 스캔 API를 제공하지 않습니다. 이 프로젝트는 `NEHotspotNetwork.fetchCurrent`로 현재 연결 Wi-Fi를 확인하고, 학습/데모용 주변 AP 카탈로그를 함께 분석합니다.

- Apple TN3111: iOS Wi-Fi API 개요: https://developer.apple.com/documentation/technotes/tn3111-ios-wifi-api-overview
- 현재 연결 Wi-Fi 조회: https://developer.apple.com/documentation/NetworkExtension/NEHotspotNetwork/fetchCurrent%28completionHandler%3A%29
- Access Wi-Fi Information entitlement: https://developer.apple.com/documentation/bundleresources/entitlements/com.apple.developer.networking.wifi-info

## SDGs 연결

- SDG 9: 안전한 디지털 인프라와 공공 네트워크 이용 환경을 돕습니다.
- SDG 11: 공공장소 Wi-Fi를 더 안전하게 이용하도록 시민 안내 기능을 제공합니다.
- SDG 16: 개인정보 탈취와 사칭 네트워크 피해를 줄이는 보안 교육 도구입니다.

## Barrier-Free 연결

- 큰 글씨 모드
- 쉬운 설명 모드
- 고대비 모드
- 한국어 음성 안내
- 색상만 쓰지 않고 아이콘, 텍스트, 점수를 함께 표시

## 권한 설명

- 위치 권한: iOS에서 현재 연결된 Wi-Fi SSID/BSSID 확인에 필요할 수 있습니다.
- Access Wi-Fi Information: Apple Developer의 앱 식별자에서 capability와 entitlement 설정이 필요합니다.
- 이 앱은 Wi-Fi 결과, 위치, 계정 정보, 비밀번호, 결제 정보를 외부 서버로 전송하지 않습니다.

## 제한 사항

- 스마트폰 스캔 정보만으로 Evil Twin을 100% 확정할 수 없습니다.
- SSID/BSSID는 스푸핑될 수 있습니다.
- 공공 Wi-Fi는 정상적으로 같은 SSID의 여러 AP를 사용할 수 있습니다.
- iOS는 일반 앱의 주변 Wi-Fi 전체 스캔을 제한합니다.
- Android와 달리 iOS에서는 RSSI, 채널, IE hash를 주변 전체 AP에서 직접 수집하기 어렵습니다.
- 이 앱은 여러 단서를 조합한 의심도 점수 방식을 사용합니다.

## 빌드/실행

1. macOS에서 `SafeWiFi.xcodeproj`를 Xcode로 엽니다.
2. Signing & Capabilities에서 Team을 본인 Apple Developer 계정으로 선택합니다.
3. App Identifier에 Access Wi-Fi Information capability를 활성화합니다.
4. 실제 기기에서 실행합니다. 시뮬레이터에서는 현재 Wi-Fi 정보가 제한될 수 있습니다.
5. 첫 실행 시 위치 권한을 허용합니다.

## 비공격 사용 고지

이 프로젝트는 방어, 교육, 로컬 진단만을 목적으로 합니다. 가짜 AP 생성, deauthentication, packet injection, credential collection, phishing page, traffic interception 기능은 포함하지 않습니다.

## 포함된 데모

- `SEOUL Secure Login`: 공식 SSID와 비슷하지만 보안 방식과 이름이 다른 명백한 의심 예시
- `Korea_Free_WiFi`: 이름은 같지만 새 BSSID/OUI 단서로만 `주의`가 뜨는 은근한 예시
- `Korea_Free_WiFi_Coupon`: 유인성 단어가 포함된 변형 SSID 예시

## 테스트

Xcode에서 `SafeWiFiTests` 타깃을 실행하면 다음 항목을 확인합니다.

- SSID 유사도
- 보안 방식 파서
- OUI 추출
- RiskAnalyzer 점수와 임계값
- FingerprintBuilder IE hash fallback
- 같은 이름/다른 BSSID `주의` 데모
