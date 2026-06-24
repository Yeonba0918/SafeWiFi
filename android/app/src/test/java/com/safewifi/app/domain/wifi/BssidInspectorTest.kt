package com.safewifi.app.domain.wifi

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BssidInspectorTest {
    @Test
    fun detectsLocallyAdministeredBssid() {
        assertTrue(BssidInspector.isLocallyAdministered("02:11:22:33:44:55"))
        assertFalse(BssidInspector.isLocallyAdministered("24:6F:28:10:20:30"))
    }

    @Test
    fun detectsGroupAddressBssid() {
        assertTrue(BssidInspector.isMulticastOrGroupAddress("01:00:5E:00:00:01"))
        assertFalse(BssidInspector.isMulticastOrGroupAddress("24:6F:28:10:20:30"))
    }

    @Test
    fun invalidBssidDoesNotCrashInspection() {
        assertFalse(BssidInspector.isValid("not-a-bssid"))
        assertFalse(BssidInspector.isLocallyAdministered("not-a-bssid"))
        assertFalse(BssidInspector.isMulticastOrGroupAddress("not-a-bssid"))
    }
}
