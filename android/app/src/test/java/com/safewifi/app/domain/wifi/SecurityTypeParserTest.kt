package com.safewifi.app.domain.wifi

import com.safewifi.app.domain.model.SecurityType
import org.junit.Assert.assertEquals
import org.junit.Test

class SecurityTypeParserTest {
    @Test
    fun parsesOpenNetwork() {
        assertEquals(SecurityType.OPEN, SecurityTypeParser.parse("[ESS]"))
    }

    @Test
    fun parsesWepNetwork() {
        assertEquals(SecurityType.WEP, SecurityTypeParser.parse("[WEP][ESS]"))
    }

    @Test
    fun parsesWpa2Network() {
        assertEquals(SecurityType.WPA2, SecurityTypeParser.parse("[WPA2-PSK-CCMP][RSN][ESS]"))
    }

    @Test
    fun parsesWpa3Network() {
        assertEquals(SecurityType.WPA3, SecurityTypeParser.parse("[RSN-SAE-CCMP][ESS]"))
    }

    @Test
    fun parsesEnterpriseNetwork() {
        assertEquals(SecurityType.ENTERPRISE, SecurityTypeParser.parse("[WPA2-EAP-CCMP][ESS]"))
    }
}
