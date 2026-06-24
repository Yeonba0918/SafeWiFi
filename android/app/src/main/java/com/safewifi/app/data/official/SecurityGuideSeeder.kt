package com.safewifi.app.data.official

import com.safewifi.app.data.db.dao.SecurityGuideDao
import com.safewifi.app.data.db.entities.SecurityGuideEntity

class SecurityGuideSeeder(private val securityGuideDao: SecurityGuideDao) {
    suspend fun seedIfNeeded() {
        if (securityGuideDao.count() > 0) return
        securityGuideDao.insertAll(
            listOf(
                SecurityGuideEntity(
                    title = "Evil Twin이란?",
                    content = "공격자가 공식 Wi-Fi와 비슷한 이름의 AP를 만들어 사용자가 잘못 연결하도록 유도하는 공격입니다. 이 앱은 스마트폰에서 관찰 가능한 신호만으로 의심도를 계산합니다.",
                    easyContent = "가짜 Wi-Fi가 진짜처럼 보이게 만드는 속임수입니다. 확정은 어렵지만 조심할 단서를 찾을 수 있습니다.",
                    category = "기초"
                ),
                SecurityGuideEntity(
                    title = "안전한 사용 습관",
                    content = "공공 Wi-Fi에서는 금융 서비스, 계정 비밀번호, 인증번호, 결제 정보 입력을 피하고, 자동 연결 목록을 주기적으로 정리하세요.",
                    easyContent = "공공 Wi-Fi에서는 돈, 비밀번호, 인증번호를 입력하지 않는 것이 안전합니다.",
                    category = "예방"
                ),
                SecurityGuideEntity(
                    title = "분석의 한계",
                    content = "SSID와 BSSID는 위조될 수 있고, 공공 Wi-Fi는 같은 SSID를 가진 여러 AP를 정상적으로 운영할 수 있습니다. 결과는 공격 확정이 아닌 의심도입니다.",
                    easyContent = "이 앱은 위험 신호를 알려주지만 100% 판정기는 아닙니다.",
                    category = "한계"
                )
            )
        )
    }
}
