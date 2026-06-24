# SafeWiFi

SafeWiFi는 주변 Wi-Fi AP 정보를 사용해 공공 Wi-Fi Evil Twin 공격 의심도를 계산하는 방어용 Android 앱입니다. 결과는 공격 확정이 아니라 스마트폰에서 관찰 가능한 여러 신호를 조합한 의심도 분석입니다.

## 목적

- 사용자가 공공 Wi-Fi에 연결하기 전에 위험 신호를 확인하도록 돕습니다.
- SSID 유사도, BSSID/OUI 변화, 보안 방식, 주파수, RSSI, 정보 요소 해시, 사용자 체크리스트를 함께 분석합니다.
- Beacon IE hash, 캡티브 포털 상태, 위치 기반 공식 AP 필터, 온디바이스 ML 분류 결과를 함께 보여줍니다.
- RTT/WIPS 같은 외부 신호는 Android 단독 스캔으로 항상 얻을 수 없으므로 repository 인터페이스와 mock 데이터로 분리했습니다.
- Wi-Fi 스캔 결과는 외부 서버로 전송하지 않고 기기 안에만 저장합니다.
- 가짜 AP 생성, deauthentication, 패킷 주입, credential 수집, 피싱 페이지 표시, 트래픽 가로채기는 구현하지 않습니다.

## SDGs 연결

- SDG 9: 안전한 디지털 인프라 사용을 돕는 보안 교육 도구입니다.
- SDG 10: 고령자와 디지털 취약 계층도 공공 Wi-Fi 위험을 이해할 수 있도록 쉬운 설명과 큰 글씨 모드를 제공합니다.
- SDG 11: 공공장소의 무료 Wi-Fi를 더 안전하게 이용하도록 돕습니다.

## Barrier-Free 연결

- 큰 글씨 모드
- 쉬운 설명 모드
- 고대비 모드
- 음성 안내 모드
- 색만으로 위험을 표현하지 않고 아이콘과 텍스트를 함께 표시
- 단순한 화면 구조와 큰 검사 버튼

## 권한 설명

- `ACCESS_FINE_LOCATION`: Android는 주변 Wi-Fi 목록을 위치 추정 가능 정보로 보기 때문에 Wi-Fi 스캔 결과 접근에 필요합니다.
- `NEARBY_WIFI_DEVICES`: Android 13 이상에서 주변 Wi-Fi 기기 접근에 필요합니다.
- `ACCESS_WIFI_STATE`: Wi-Fi 상태와 스캔 결과 확인에 필요합니다.
- `ACCESS_NETWORK_STATE`: Android 네트워크 기능으로 캡티브 포털 여부를 확인할 때 필요합니다.
- `CHANGE_WIFI_STATE`: `WifiManager.startScan()` 호출에 필요합니다.

백그라운드 위치 권한, 인터넷 권한, 패킷 캡처 권한은 요청하지 않습니다.

## 주요 기능

- 권한 온보딩
- 사용자가 누를 때만 실행되는 제한 반복 Wi-Fi 스캔
- 주변 AP 목록
- Evil Twin 의심도 점수화
- Beacon IE hash 비교와 표시
- Beacon IE 구조, vendor IE OUI, 채널 폭, 중심 주파수, Wi-Fi 표준, FTM 지원 여부 비교
- Android 네트워크 기능 기반 캡티브 포털 상태 확인
- 현재 위치 근처 공식 AP 우선 비교, 근처 공식 AP가 없으면 전체 공식 목록으로 폴백
- 로컬 로지스틱 모델 기반 ML 패턴 분류
- RSSI 급격한 차이, BSSID/채널 일관성, 보안 프로토콜 다운그레이드, RTT 기준값 편차, WIPS 경보 반영
- 결과 상세 이유와 권장 조치
- 오프라인 샘플 공식 공공 Wi-Fi DB
- 검사 기록
- 배리어프리 설정

## 탐지 근거

SafeWiFi는 단일 특징으로 공격을 단정하지 않고 여러 약한 신호를 합산합니다.

- RSSI fingerprint: 정상 AP의 물리 위치가 고정되어 있다는 가정 아래 급격한 RSSI 차이를 봅니다.
- Beacon/management fingerprint: Beacon IE hash, IE ID 구조, vendor IE OUI, 채널 폭, Wi-Fi 표준, FTM 지원 여부처럼 AP 구현 특성이 바뀌는지 봅니다.
- Multi-feature ML: RSSI, 채널, 보안 방식, IE fingerprint, RTT/WIPS 신호를 로컬 모델에 넣어 보조 확률을 표시합니다.
- RTT/WIPS: Android 단말 단독으로 항상 가능한 신호가 아니므로 repository 인터페이스로 분리했습니다.
- Captive portal: Android 네트워크 기능이 보고한 캡티브 포털 상태만 사용하며, 의심 페이지를 앱 안에서 열거나 수집하지 않습니다.

## 한계

- Evil Twin은 스마트폰 스캔 데이터만으로 100% 확정할 수 없습니다.
- SSID/BSSID는 위조될 수 있습니다.
- 공공 Wi-Fi는 같은 SSID를 가진 여러 AP를 정상적으로 운영할 수 있습니다.
- Android Wi-Fi 스캔은 권한과 시스템 정책에 따라 제한되며 throttling될 수 있습니다.
- RTT 분석은 AP와 단말이 Wi-Fi RTT/FTM을 지원하거나 별도 측정값이 있을 때만 의미가 있습니다.
- WIPS 분석은 공공기관/기업 인프라의 외부 경보가 연동될 때만 사용할 수 있습니다.
- ML 분류기는 앱 내부 샘플 가중치 기반 보조 신호이며 공격 확정 근거가 아닙니다.
- Beacon IE 구조나 vendor IE도 펌웨어 업데이트, AP 교체, 대규모 공공망 운영 정책에 따라 정상적으로 달라질 수 있습니다.
- 이 앱은 여러 특징을 점수화하는 의심도 접근을 사용합니다.

## 빌드/실행

1. Android Studio에서 `SafeWiFi` 폴더를 엽니다.
2. SDK가 API 36 이상 설치되어 있는지 확인합니다.
3. Gradle 동기화 후 `app` 구성을 실행합니다.
4. 실제 Wi-Fi 스캔은 Android 기기에서 권한과 위치 서비스를 켠 뒤 테스트합니다.

명령줄 빌드:

```powershell
.\gradlew.bat test
.\gradlew.bat assembleDebug
```

Windows에서 에뮬레이터까지 한 번에 실행하려면 프로젝트 폴더의 `Run SafeWiFi VM.bat` 또는 바탕화면의 `SafeWiFi VM 실행` 바로가기를 실행합니다.

## 공격적 사용 금지

SafeWiFi는 로컬 방어 분석과 사용자 교육만을 위한 앱입니다. 타인의 네트워크 공격, 접속 방해, 비밀번호 수집, 피싱, 트래픽 감청, 우회 접속에 사용할 수 없습니다.
