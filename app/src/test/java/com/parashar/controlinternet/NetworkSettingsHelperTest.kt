package com.parashar.controlinternet

import com.parashar.controlinternet.util.NetworkSettingsHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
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

    @Test
    fun testDetectRomFamilyByVendorAndProps() {
        assertEquals(
            NetworkSettingsHelper.RomFamily.MIUI_HYPEROS,
            NetworkSettingsHelper.detectRomFamily(manufacturer = "Xiaomi", brand = "POCO", miuiVersion = null, oplusVersion = null)
        )
        assertEquals(
            NetworkSettingsHelper.RomFamily.MIUI_HYPEROS,
            NetworkSettingsHelper.detectRomFamily(manufacturer = "Custom", brand = "Custom", miuiVersion = "V816", oplusVersion = null)
        )
        assertEquals(
            NetworkSettingsHelper.RomFamily.OPLUS,
            NetworkSettingsHelper.detectRomFamily(manufacturer = "OnePlus", brand = "OnePlus", miuiVersion = null, oplusVersion = null)
        )
        assertEquals(
            NetworkSettingsHelper.RomFamily.OPLUS,
            NetworkSettingsHelper.detectRomFamily(manufacturer = "OPPO", brand = "OPPO", miuiVersion = null, oplusVersion = null)
        )
        assertEquals(
            NetworkSettingsHelper.RomFamily.OPLUS,
            NetworkSettingsHelper.detectRomFamily(manufacturer = "realme", brand = "realme", miuiVersion = null, oplusVersion = null)
        )
        assertEquals(
            NetworkSettingsHelper.RomFamily.OPLUS,
            NetworkSettingsHelper.detectRomFamily(manufacturer = "Custom", brand = "Custom", miuiVersion = null, oplusVersion = "V15.0.0")
        )
        assertEquals(
            NetworkSettingsHelper.RomFamily.OTHER,
            NetworkSettingsHelper.detectRomFamily(manufacturer = "Google", brand = "google", miuiVersion = null, oplusVersion = null)
        )
        assertEquals(
            NetworkSettingsHelper.RomFamily.OTHER,
            NetworkSettingsHelper.detectRomFamily(manufacturer = "samsung", brand = "samsung", miuiVersion = null, oplusVersion = null)
        )
    }

    @Test
    fun testScanPackagesIncludeOplusOnlyForOplus() {
        val oplusPackages = NetworkSettingsHelper.scanPackagesFor(NetworkSettingsHelper.RomFamily.OPLUS)
        assertTrue(oplusPackages.contains("com.oplus.wirelesssettings"))
        assertTrue(oplusPackages.contains("com.coloros.wirelesssettings"))

        val miuiPackages = NetworkSettingsHelper.scanPackagesFor(NetworkSettingsHelper.RomFamily.MIUI_HYPEROS)
        assertFalse(miuiPackages.contains("com.oplus.wirelesssettings"))
    }

    @Test
    fun testDynamicCandidateFilterRequiresExportedAndExcludesNonSelectors() {
        assertTrue(
            NetworkSettingsHelper.isPreferredNetworkActivityCandidate(
                className = "com.oplus.wirelesssettings.PreferredNetworkTypeActivity",
                exported = true,
                enabled = true
            )
        )
        assertTrue(
            NetworkSettingsHelper.isPreferredNetworkActivityCandidate(
                className = "com.android.settings.Settings\$PreferredNetworkModeActivity",
                exported = true,
                enabled = true
            )
        )
        assertFalse(
            NetworkSettingsHelper.isPreferredNetworkActivityCandidate(
                className = "com.oplus.wirelesssettings.PreferredNetworkTypeActivity",
                exported = false,
                enabled = true
            )
        )
        assertFalse(
            NetworkSettingsHelper.isPreferredNetworkActivityCandidate(
                className = "com.oplus.wirelesssettings.PreferredNetworkTypeActivity",
                exported = true,
                enabled = false
            )
        )
        assertFalse(
            NetworkSettingsHelper.isPreferredNetworkActivityCandidate(
                className = "com.android.settings.network.telephony.PreferredNetworkModePreferenceController",
                exported = true,
                enabled = true
            )
        )
        assertFalse(
            NetworkSettingsHelper.isPreferredNetworkActivityCandidate(
                className = "com.android.settings.network.telephony.MobileNetworkActivity",
                exported = true,
                enabled = true
            )
        )
        assertFalse(
            NetworkSettingsHelper.isPreferredNetworkActivityCandidate(
                className = "com.android.phone.settings.RadioInfo",
                exported = true,
                enabled = true
            )
        )
    }

    @Test
    fun testPreferredNetworkCandidateRankingOrder() {
        val exact = NetworkSettingsHelper.preferredNetworkCandidateScore(NetworkSettingsHelper.PREFERRED_NETWORK_TYPE_CLASS)
        val prefType = NetworkSettingsHelper.preferredNetworkCandidateScore("com.oplus.wirelesssettings.PreferredNetworkTypeActivity")
        val pref = NetworkSettingsHelper.preferredNetworkCandidateScore("com.android.phone.PreferredNetworkSettings")
        val mode = NetworkSettingsHelper.preferredNetworkCandidateScore("com.android.settings.Settings\$NetworkModeActivity")
        val type = NetworkSettingsHelper.preferredNetworkCandidateScore("com.oplus.wirelesssettings.NetworkTypeActivity")

        assertTrue(exact < prefType)
        assertTrue(prefType < pref)
        assertTrue(pref < mode)
        assertTrue(mode < type)
    }

    @Test
    fun testGenericTargetsExcludePreferenceController() {
        assertFalse(
            NetworkSettingsHelper.GENERIC_NETWORK_TYPE_TARGETS.any {
                it.className.contains("PreferenceController")
            }
        )
    }

    @Test
    fun testExpandedOplusScanPackagesContainNasAndSubSettings() {
        val oplusPackages = NetworkSettingsHelper.scanPackagesFor(NetworkSettingsHelper.RomFamily.OPLUS)
        assertTrue(oplusPackages.contains("com.oplus.nas"))
        assertTrue(oplusPackages.contains("com.oplus.simsettings"))
        assertTrue(oplusPackages.contains("com.oppo.settings"))
        assertTrue(oplusPackages.contains("com.oneplus.settings"))
        assertTrue(oplusPackages.contains("com.realme.settings"))

        val defaultPackages = NetworkSettingsHelper.scanPackagesFor(NetworkSettingsHelper.RomFamily.OTHER)
        assertFalse(defaultPackages.contains("com.oplus.nas"))
    }

    @Test
    fun testBroadenedPreferredKeywordsAndExcludedNonSelectors() {
        assertTrue(
            NetworkSettingsHelper.isPreferredNetworkActivityCandidate(
                className = "com.oplus.wirelesssettings.WirelessNetModeActivity",
                exported = true,
                enabled = true
            )
        )
        assertTrue(
            NetworkSettingsHelper.isPreferredNetworkActivityCandidate(
                className = "com.oplus.nas.OplusPreferredModeActivity",
                exported = true,
                enabled = true
            )
        )
        assertTrue(
            NetworkSettingsHelper.isPreferredNetworkActivityCandidate(
                className = "com.android.phone.RatModeActivity",
                exported = true,
                enabled = true
            )
        )
        assertFalse(
            NetworkSettingsHelper.isPreferredNetworkActivityCandidate(
                className = "com.android.settings.Settings\$NetworkSelectActivity",
                exported = true,
                enabled = true
            )
        )
        assertFalse(
            NetworkSettingsHelper.isPreferredNetworkActivityCandidate(
                className = "com.oplus.wirelesssettings.SmartFiveGSettingsActivity",
                exported = true,
                enabled = true
            )
        )
        assertFalse(
            NetworkSettingsHelper.isPreferredNetworkActivityCandidate(
                className = "com.oplus.wirelesssettings.Smart5GActivity",
                exported = true,
                enabled = true
            )
        )
    }

    @Test
    fun testOplusAndMiuiPrimaryTargetsAreDistinct() {
        assertEquals("com.android.phone", NetworkSettingsHelper.OPLUS_SIM_SETTINGS_PACKAGE)
        assertEquals(
            "com.android.phone.simsettings.OplusSimSettingsImpl",
            NetworkSettingsHelper.OPLUS_SIM_SETTINGS_CLASS
        )

        val oplusTargets = NetworkSettingsHelper.primaryTargetsFor(NetworkSettingsHelper.RomFamily.OPLUS)
        assertEquals(1, oplusTargets.size)
        assertEquals("com.android.phone", oplusTargets.first().packageName)
        assertEquals("com.android.phone.simsettings.OplusSimSettingsImpl", oplusTargets.first().className)

        val miuiTargets = NetworkSettingsHelper.primaryTargetsFor(NetworkSettingsHelper.RomFamily.MIUI_HYPEROS)
        assertEquals(1, miuiTargets.size)
        assertEquals("com.android.phone", miuiTargets.first().packageName)
        assertEquals("com.android.phone.settings.PreferredNetworkTypeListPreference", miuiTargets.first().className)

        assertTrue(NetworkSettingsHelper.primaryTargetsFor(NetworkSettingsHelper.RomFamily.OTHER).isEmpty())
    }

    @Test
    fun testSwitch4gInstructionProfileMatchesRomFamily() {
        assertEquals(
            NetworkSettingsHelper.Switch4gInstructionProfile.OPLUS,
            NetworkSettingsHelper.instructionProfileFor(NetworkSettingsHelper.RomFamily.OPLUS)
        )
        assertEquals(
            NetworkSettingsHelper.Switch4gInstructionProfile.MIUI_HYPEROS,
            NetworkSettingsHelper.instructionProfileFor(NetworkSettingsHelper.RomFamily.MIUI_HYPEROS)
        )
        assertEquals(
            NetworkSettingsHelper.Switch4gInstructionProfile.GENERIC,
            NetworkSettingsHelper.instructionProfileFor(NetworkSettingsHelper.RomFamily.OTHER)
        )
    }
}
