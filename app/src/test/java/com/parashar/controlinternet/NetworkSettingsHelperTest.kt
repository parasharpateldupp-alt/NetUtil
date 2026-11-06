package com.parashar.controlinternet

import com.parashar.controlinternet.util.NetworkSettingsHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class NetworkSettingsHelperTest {

    @Test
    fun testDialerCodeFormat() {
        assertEquals("*#*#4636#*#*", NetworkSettingsHelper.DIALER_CODE)
    }

    @Test
    fun testExactPreferredNetworkActivityConstants() {
        assertEquals("com.android.phone", NetworkSettingsHelper.PREFERRED_NETWORK_TYPE_PACKAGE)
        assertEquals("com.android.phone.settings.PreferredNetworkTypeListPreference", NetworkSettingsHelper.PREFERRED_NETWORK_TYPE_CLASS)
    }

    @Test
    fun testTelegramLink() {
        assertEquals("Parashar_Patel", NetworkSettingsHelper.TELEGRAM_USERNAME)
        assertEquals("https://t.me/Parashar_Patel", NetworkSettingsHelper.TELEGRAM_URL)
    }

    @Test
    fun testLaunchResultTypes() {
        val direct = NetworkSettingsHelper.LaunchResult.SuccessDirectRadioInfo
        val nativeSettings = NetworkSettingsHelper.LaunchResult.SuccessNativeNetworkSettings
        val restricted = NetworkSettingsHelper.LaunchResult.Restricted("OEM restriction")

        assertNotNull(direct)
        assertNotNull(nativeSettings)
        assertEquals("OEM restriction", restricted.reason)
    }
}
