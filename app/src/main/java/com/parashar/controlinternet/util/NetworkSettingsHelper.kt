package com.parashar.controlinternet.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.telephony.SubscriptionManager
import android.util.Log

object NetworkSettingsHelper {

    private const val TAG = "NetworkSettingsHelper"
    const val DIALER_CODE = "*#*#4636#*#*"
    const val TELEGRAM_USERNAME = "Parashar_Patel"
    const val TELEGRAM_URL = "https://t.me/Parashar_Patel"
    const val UPI_ID = "parasharpateldupp-1@oksbi"
    const val UPI_PAYEE_NAME = "Parashar Patel"

    // MIUI / HyperOS target identified via Activity Launcher
    const val PREFERRED_NETWORK_TYPE_PACKAGE = "com.android.phone"
    const val PREFERRED_NETWORK_TYPE_CLASS = "com.android.phone.settings.PreferredNetworkTypeListPreference"

    // ColorOS / OxygenOS / Realme UI (OPlus) SIM & Network Settings target confirmed on-device
    const val OPLUS_SIM_SETTINGS_PACKAGE = "com.android.phone"
    const val OPLUS_SIM_SETTINGS_CLASS = "com.android.phone.simsettings.OplusSimSettingsImpl"

    private const val EXTRA_SUB_ID = "android.provider.extra.SUB_ID"
    private const val EXTRA_SETTINGS_FRAGMENT_ARGS_KEY = ":settings:fragment_args_key"
    private const val EXTRA_SETTINGS_SHOW_FRAGMENT_ARGS = ":settings:show_fragment_args"
    private const val PREFERRED_NETWORK_HIGHLIGHT_KEY = "enabled_networks_key"
    private const val LEGACY_NETWORK_HIGHLIGHT_KEY = "preferred_network_mode_key"

    enum class RomFamily {
        MIUI_HYPEROS,
        OPLUS,
        OTHER
    }

    enum class Switch4gInstructionProfile {
        MIUI_HYPEROS,
        OPLUS,
        GENERIC
    }

    data class ActivityTarget(
        val packageName: String,
        val className: String
    )

    internal val OPLUS_EXACT_NETWORK_TYPE_TARGETS: List<ActivityTarget> = listOf(
        ActivityTarget(OPLUS_SIM_SETTINGS_PACKAGE, OPLUS_SIM_SETTINGS_CLASS)
    )

    internal val MIUI_NETWORK_TYPE_TARGETS: List<ActivityTarget> = listOf(
        ActivityTarget(PREFERRED_NETWORK_TYPE_PACKAGE, PREFERRED_NETWORK_TYPE_CLASS)
    )

    internal val GENERIC_NETWORK_TYPE_TARGETS: List<ActivityTarget> = listOf(
        ActivityTarget("com.android.phone", "com.android.phone.PreferredNetworkType"),
        ActivityTarget("com.android.phone", "com.android.phone.settings.PreferredNetworkType"),
        ActivityTarget("com.android.settings", "com.android.settings.Settings\$PreferredNetworkModeActivity")
    )

    internal val MOBILE_NETWORK_FALLBACK_TARGETS: List<ActivityTarget> = listOf(
        ActivityTarget("com.android.settings", "com.android.settings.network.telephony.MobileNetworkActivity"),
        ActivityTarget("com.android.settings", "com.android.settings.Settings\$MobileNetworkActivity"),
        ActivityTarget("com.android.settings", "com.android.settings.Settings\$MobileNetworkSettingsActivity"),
        ActivityTarget("com.android.phone", "com.android.phone.MobileNetworkSettings")
    )

    internal val OPLUS_SCAN_PACKAGES: List<String> = listOf(
        "com.oplus.wirelesssettings",
        "com.oplus.nas",
        "com.oplus.simsettings",
        "com.coloros.wirelesssettings",
        "com.coloros.simsettings",
        "com.oppo.settings",
        "com.oneplus.settings",
        "com.realme.settings",
        "com.android.phone",
        "com.android.settings"
    )

    internal val DEFAULT_SCAN_PACKAGES: List<String> = listOf(
        "com.android.phone",
        "com.android.settings"
    )

    private val EXCLUDED_DYNAMIC_KEYWORDS = listOf(
        "RadioInfo",
        "Testing",
        "MobileNetworkActivity",
        "MobileNetworkSettings",
        "PreferenceController",
        "NetworkSelect",
        "SelectNetwork",
        "SmartFiveG",
        "Smart5G",
        "Dialog",
        "Service",
        "Receiver",
        "Provider",
        "Test",
        "Debug",
        "Diagnostic",
        "Band",
        "Apn",
        "Roaming",
        "Usage",
        "Operator",
        "Carrier",
        "Search",
        "Help",
        "SimInfo",
        "SimSettings"
    )

    sealed class LaunchResult {
        object SuccessDirectRadioInfo : LaunchResult()
        object SuccessNativeNetworkSettings : LaunchResult()
        data class Restricted(val reason: String) : LaunchResult()
    }

    /**
     * Detects the device ROM family to prioritize the most accurate network selector activity.
     * MIUI / HyperOS exposes PreferredNetworkTypeListPreference; ColorOS / OxygenOS / Realme UI
     * (OPlus) exposes OplusSimSettingsImpl; other Android builds fall back cleanly.
     */
    fun detectRomFamily(
        manufacturer: String = Build.MANUFACTURER.orEmpty(),
        brand: String = Build.BRAND.orEmpty(),
        miuiVersion: String? = readMiuiRomVersion(),
        oplusVersion: String? = readOplusRomVersion()
    ): RomFamily {
        val normalizedManufacturer = manufacturer.trim().lowercase()
        val normalizedBrand = brand.trim().lowercase()

        if (!miuiVersion.isNullOrBlank()) {
            return RomFamily.MIUI_HYPEROS
        }
        if (!oplusVersion.isNullOrBlank()) {
            return RomFamily.OPLUS
        }

        val miuiVendors = setOf("xiaomi", "redmi", "poco")
        if (normalizedManufacturer in miuiVendors || normalizedBrand in miuiVendors) {
            return RomFamily.MIUI_HYPEROS
        }

        val oplusVendors = setOf("oppo", "oneplus", "realme")
        if (normalizedManufacturer in oplusVendors || normalizedBrand in oplusVendors) {
            return RomFamily.OPLUS
        }

        return RomFamily.OTHER
    }

    fun instructionProfileFor(romFamily: RomFamily = detectRomFamily()): Switch4gInstructionProfile =
        when (romFamily) {
            RomFamily.MIUI_HYPEROS -> Switch4gInstructionProfile.MIUI_HYPEROS
            RomFamily.OPLUS -> Switch4gInstructionProfile.OPLUS
            RomFamily.OTHER -> Switch4gInstructionProfile.GENERIC
        }

    internal fun primaryTargetsFor(romFamily: RomFamily): List<ActivityTarget> = when (romFamily) {
        RomFamily.MIUI_HYPEROS -> MIUI_NETWORK_TYPE_TARGETS
        RomFamily.OPLUS -> OPLUS_EXACT_NETWORK_TYPE_TARGETS
        RomFamily.OTHER -> emptyList()
    }

    internal fun scanPackagesFor(romFamily: RomFamily): List<String> = when (romFamily) {
        RomFamily.OPLUS -> OPLUS_SCAN_PACKAGES
        RomFamily.MIUI_HYPEROS, RomFamily.OTHER -> DEFAULT_SCAN_PACKAGES
    }

    /**
     * Returns true when a manifest activity is exported, enabled, and looks like a standalone
     * preferred-network-type selector rather than a SIM overview page or controller class.
     */
    internal fun isPreferredNetworkActivityCandidate(
        className: String,
        exported: Boolean,
        enabled: Boolean = true
    ): Boolean {
        if (!exported || !enabled || className.isBlank()) return false

        val matchesPreferredKeyword =
            className.contains("PreferredNetwork", ignoreCase = true) ||
                className.contains("NetworkPreferred", ignoreCase = true) ||
                className.contains("NetworkMode", ignoreCase = true) ||
                className.contains("NetworkType", ignoreCase = true) ||
                className.contains("PreferredMode", ignoreCase = true) ||
                className.contains("NetMode", ignoreCase = true) ||
                className.contains("RatMode", ignoreCase = true)

        if (!matchesPreferredKeyword) return false

        return EXCLUDED_DYNAMIC_KEYWORDS.none { excluded ->
            className.contains(excluded, ignoreCase = true)
        }
    }

    /**
     * Lower score means higher priority when trying dynamically discovered activities.
     */
    internal fun preferredNetworkCandidateScore(className: String): Int = when {
        className.equals(PREFERRED_NETWORK_TYPE_CLASS, ignoreCase = true) -> 0
        className.contains("PreferredNetworkType", ignoreCase = true) -> 1
        className.contains("PreferredNetwork", ignoreCase = true) ||
            className.contains("NetworkPreferred", ignoreCase = true) -> 2
        className.contains("NetworkMode", ignoreCase = true) ||
            className.contains("PreferredMode", ignoreCase = true) -> 3
        className.contains("NetworkType", ignoreCase = true) ||
            className.contains("NetMode", ignoreCase = true) ||
            className.contains("RatMode", ignoreCase = true) -> 4
        else -> 5
    }

    private fun readMiuiRomVersion(): String? =
        readSystemProperty("ro.miui.ui.version.name")
            ?: readSystemProperty("ro.miui.ui.version.code")

    private fun readOplusRomVersion(): String? =
        readSystemProperty("ro.build.version.oplusrom")
            ?: readSystemProperty("ro.build.version.opporom")
            ?: readSystemProperty("ro.build.version.realmeui")

    private fun readSystemProperty(key: String): String? {
        return try {
            val clazz = Class.forName("android.os.SystemProperties")
            val method = clazz.getMethod("get", String::class.java, String::class.java)
            (method.invoke(null, key, "") as? String)?.takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }

    private fun getDefaultDataSubIdOrInvalid(): Int {
        return try {
            SubscriptionManager.getDefaultDataSubscriptionId()
        } catch (_: Throwable) {
            SubscriptionManager.INVALID_SUBSCRIPTION_ID
        }
    }

    private fun buildExplicitIntent(
        target: ActivityTarget,
        highlightKey: String? = null,
        subId: Int = SubscriptionManager.INVALID_SUBSCRIPTION_ID
    ): Intent {
        return Intent(Intent.ACTION_MAIN).apply {
            component = ComponentName(target.packageName, target.className)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (highlightKey != null) {
                attachSettingsHighlight(this, highlightKey)
            }
            attachSubscriptionExtra(this, subId)
        }
    }

    private fun attachSubscriptionExtra(intent: Intent, subId: Int) {
        if (subId != SubscriptionManager.INVALID_SUBSCRIPTION_ID) {
            intent.putExtra(EXTRA_SUB_ID, subId)
        }
    }

    private fun attachSettingsHighlight(intent: Intent, highlightKey: String) {
        intent.putExtra(EXTRA_SETTINGS_FRAGMENT_ARGS_KEY, highlightKey)
        intent.putExtra(
            EXTRA_SETTINGS_SHOW_FRAGMENT_ARGS,
            Bundle().apply {
                putString(EXTRA_SETTINGS_FRAGMENT_ARGS_KEY, highlightKey)
            }
        )
    }

    /**
     * Specifically for NR ONLY:
     * Attempts to open the hidden Android Phone Information / Testing menu (RadioInfo)
     * where the user can manually force "NR Only" mode.
     * If direct access is blocked by OEM security permissions, invokes onFallbackRequired.
     */
    fun openPhoneInfoSettings(
        context: Context,
        onFallbackRequired: (reason: String) -> Unit
    ): LaunchResult {
        val radioInfoIntents = listOf(
            Intent(Intent.ACTION_MAIN).apply {
                component = ComponentName("com.android.phone", "com.android.phone.settings.RadioInfo")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            },
            Intent(Intent.ACTION_MAIN).apply {
                component = ComponentName("com.android.settings", "com.android.settings.RadioInfo")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            },
            Intent(Intent.ACTION_MAIN).apply {
                component = ComponentName("com.android.settings", "com.android.settings.TestingSettings")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        )

        for (intent in radioInfoIntents) {
            try {
                if (intent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(intent)
                    Log.i(TAG, "Launched RadioInfo directly via ${intent.component?.flattenToShortString()}")
                    return LaunchResult.SuccessDirectRadioInfo
                }
            } catch (se: SecurityException) {
                Log.w(TAG, "OEM blocked direct RadioInfo launch: ${se.localizedMessage}")
            } catch (e: Exception) {
                Log.w(TAG, "Failed RadioInfo intent ${intent.component}: ${e.localizedMessage}")
            }
        }

        val reason = "Direct access to Phone Information is restricted on your device firmware."
        Log.i(TAG, "Triggering dialer fallback dialog for Phone Info: $reason")
        onFallbackRequired(reason)
        return LaunchResult.Restricted(reason)
    }

    /**
     * Specifically for SWITCH TO 4G:
     * Routes based on ROM family so ColorOS / OxygenOS / Realme UI (OPlus) devices launch
     * com.android.phone.simsettings.OplusSimSettingsImpl, MIUI/HyperOS devices directly launch
     * com.android.phone.settings.PreferredNetworkTypeListPreference, and other Android builds scan
     * exported selectors before falling back to Mobile Network / SIM settings.
     * If no native selector is accessible, invokes onFallbackToPhoneInfo.
     */
    fun openNativeNetworkPreferenceSelector(
        context: Context,
        onFallbackToPhoneInfo: () -> Unit,
        onOpenedMobileNetworkFallback: (() -> Unit)? = null,
        onOpenedPreferredSelector: ((ActivityTarget) -> Unit)? = null
    ): LaunchResult {
        val pm = context.packageManager
        val romFamily = detectRomFamily()
        val defaultSubId = getDefaultDataSubIdOrInvalid()
        Log.i(TAG, "Resolving native network selector for ROM family: $romFamily (subId=$defaultSubId)")

        // 1. ROM-specific exact target (OplusSimSettingsImpl for OPlus, PreferredNetworkTypeListPreference for MIUI/HyperOS)
        val primaryTargets = primaryTargetsFor(romFamily)

        launchFirstMatchingTarget(context, primaryTargets, "Primary[$romFamily]", defaultSubId)?.let { target ->
            onOpenedPreferredSelector?.invoke(target)
            return LaunchResult.SuccessNativeNetworkSettings
        }

        // 2. For non-MIUI ROMs, scan exported activities in OEM/AOSP packages before generic fallback
        if (romFamily != RomFamily.MIUI_HYPEROS) {
            tryLaunchDynamicPreferredNetworkActivity(context, pm, scanPackagesFor(romFamily), defaultSubId)?.let { target ->
                onOpenedPreferredSelector?.invoke(target)
                return LaunchResult.SuccessNativeNetworkSettings
            }
        }

        // 3. Generic standalone AOSP/OEM Preferred Network Type targets
        launchFirstMatchingTarget(context, GENERIC_NETWORK_TYPE_TARGETS, "Generic", defaultSubId)?.let { target ->
            onOpenedPreferredSelector?.invoke(target)
            return LaunchResult.SuccessNativeNetworkSettings
        }

        // 4. For MIUI/HyperOS (or custom ROM ports on OTHER), run remaining scan / MIUI target
        if (romFamily == RomFamily.MIUI_HYPEROS) {
            tryLaunchDynamicPreferredNetworkActivity(context, pm, scanPackagesFor(romFamily), defaultSubId)?.let { target ->
                onOpenedPreferredSelector?.invoke(target)
                return LaunchResult.SuccessNativeNetworkSettings
            }
        } else if (romFamily == RomFamily.OTHER) {
            launchFirstMatchingTarget(context, MIUI_NETWORK_TYPE_TARGETS, "MIUI-Compat", defaultSubId)?.let { target ->
                onOpenedPreferredSelector?.invoke(target)
                return LaunchResult.SuccessNativeNetworkSettings
            }
        }

        // 5. Fallback to Mobile Network / SIM settings page with highlight & active data subId extras
        for (target in MOBILE_NETWORK_FALLBACK_TARGETS) {
            val highlightKey = if (target.packageName == "com.android.phone") {
                LEGACY_NETWORK_HIGHLIGHT_KEY
            } else {
                PREFERRED_NETWORK_HIGHLIGHT_KEY
            }
            val intent = buildExplicitIntent(target, highlightKey = highlightKey, subId = defaultSubId)
            if (tryLaunchIntent(context, intent, "Fallback: ${target.packageName}/${target.className}")) {
                onOpenedMobileNetworkFallback?.invoke()
                return LaunchResult.SuccessNativeNetworkSettings
            }
        }

        // 6. Standard Android Mobile Network / SIM operator settings with highlight & subId extras
        val systemSettingsIntents = listOf(
            Intent(Settings.ACTION_NETWORK_OPERATOR_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                attachSettingsHighlight(this, PREFERRED_NETWORK_HIGHLIGHT_KEY)
                attachSubscriptionExtra(this, defaultSubId)
            },
            Intent(Settings.ACTION_DATA_ROAMING_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                attachSubscriptionExtra(this, defaultSubId)
            }
        )

        for (intent in systemSettingsIntents) {
            val label = intent.action ?: "Settings"
            if (tryLaunchIntent(context, intent, label)) {
                onOpenedMobileNetworkFallback?.invoke()
                return LaunchResult.SuccessNativeNetworkSettings
            }
        }

        // Fallback: If no dedicated network selector could be launched, invoke user callback
        Log.i(TAG, "Dedicated network selector unavailable. Invoking fallback to Phone Information.")
        onFallbackToPhoneInfo()
        return LaunchResult.Restricted("Dedicated network selector unavailable on this device")
    }

    private fun launchFirstMatchingTarget(
        context: Context,
        targets: List<ActivityTarget>,
        groupLabel: String,
        subId: Int = SubscriptionManager.INVALID_SUBSCRIPTION_ID
    ): ActivityTarget? {
        for (target in targets) {
            val intent = buildExplicitIntent(target, subId = subId)
            if (tryLaunchIntent(context, intent, "$groupLabel: ${target.packageName}/${target.className}")) {
                return target
            }
        }
        return null
    }

    private fun tryLaunchDynamicPreferredNetworkActivity(
        context: Context,
        pm: PackageManager,
        packagesToScan: List<String>,
        subId: Int = SubscriptionManager.INVALID_SUBSCRIPTION_ID
    ): ActivityTarget? {
        val discovered = mutableListOf<ActivityTarget>()

        for (pkg in packagesToScan) {
            try {
                @Suppress("DEPRECATION")
                val packageInfo = pm.getPackageInfo(pkg, PackageManager.GET_ACTIVITIES)
                val activities = packageInfo.activities ?: continue
                for (activityInfo in activities) {
                    if (isPreferredNetworkActivityCandidate(
                            className = activityInfo.name,
                            exported = activityInfo.exported,
                            enabled = activityInfo.enabled
                        )
                    ) {
                        discovered.add(ActivityTarget(pkg, activityInfo.name))
                    }
                }
            } catch (e: Exception) {
                Log.d(TAG, "Package inspection skipped for $pkg: ${e.localizedMessage}")
            }
        }

        val ranked = discovered
            .distinct()
            .sortedBy { preferredNetworkCandidateScore(it.className) }

        for (target in ranked) {
            val intent = buildExplicitIntent(target, subId = subId)
            if (tryLaunchIntent(context, intent, "Inspected: ${target.packageName}/${target.className}")) {
                return target
            }
        }
        return null
    }

    /**
     * Safely checks and attempts to launch an intent, guarding against SecurityException
     * and ActivityNotFoundException without crashing.
     */
    private fun tryLaunchIntent(context: Context, intent: Intent, description: String): Boolean {
        return try {
            val resolveInfo = intent.resolveActivity(context.packageManager)
            if (resolveInfo != null) {
                context.startActivity(intent)
                Log.i(TAG, "Successfully launched network selector via $description")
                true
            } else {
                false
            }
        } catch (se: SecurityException) {
            Log.w(TAG, "SecurityException launching $description: ${se.localizedMessage}")
            false
        } catch (e: Exception) {
            Log.w(TAG, "Failed launching $description: ${e.localizedMessage}")
            false
        }
    }

    /**
     * Opens the developer's Telegram profile.
     * Tries the Telegram native application first, falling back to browser.
     */
    fun openTelegram(context: Context, username: String = TELEGRAM_USERNAME): Boolean {
        val appIntent = Intent(Intent.ACTION_VIEW, Uri.parse("tg://resolve?domain=$username")).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/$username")).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }

        return try {
            if (appIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(appIntent)
                true
            } else {
                context.startActivity(webIntent)
                true
            }
        } catch (e: Exception) {
            try {
                context.startActivity(webIntent)
                true
            } catch (e2: Exception) {
                Log.e(TAG, "Failed to open Telegram link: ${e2.localizedMessage}")
                false
            }
        }
    }

    /**
     * Opens the device phone dialer with the testing code pre-filled.
     */
    fun openDialer(context: Context, code: String = DIALER_CODE): Boolean {
        return try {
            val encodedCode = Uri.encode(code)
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:$encodedCode")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch dialer: ${e.localizedMessage}")
            false
        }
    }

    /**
     * Copies code or instructions to system clipboard.
     */
    fun copyToClipboard(context: Context, text: String, label: String = "NetUtil"): Boolean {
        return try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText(label, text)
            clipboard.setPrimaryClip(clip)
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to copy to clipboard: ${e.localizedMessage}")
            false
        }
    }

    /**
     * Launches a UPI payment intent targeting supported apps (GPay, PhonePe, Paytm, BHIM, etc.).
     */
    fun openUpiPayment(
        context: Context,
        upiId: String = UPI_ID,
        payeeName: String = UPI_PAYEE_NAME,
        amount: String? = null
    ): Boolean {
        return try {
            val uriBuilder = Uri.Builder()
                .scheme("upi")
                .authority("pay")
                .appendQueryParameter("pa", upiId)
                .appendQueryParameter("pn", payeeName)
                .appendQueryParameter("tn", "Support NetUtil Development")
                .appendQueryParameter("cu", "INR")

            if (!amount.isNullOrBlank()) {
                uriBuilder.appendQueryParameter("am", amount)
            }

            val upiUri = uriBuilder.build()
            val intent = Intent(Intent.ACTION_VIEW, upiUri).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            val chooser = Intent.createChooser(intent, "Donate via UPI").apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(chooser)
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch UPI intent: ${e.localizedMessage}")
            false
        }
    }
}
