package com.parashar.controlinternet.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.util.Log

object NetworkSettingsHelper {

    private const val TAG = "NetworkSettingsHelper"
    const val DIALER_CODE = "*#*#4636#*#*"
    const val TELEGRAM_USERNAME = "Parashar_Patel"
    const val TELEGRAM_URL = "https://t.me/Parashar_Patel"
    const val UPI_ID = "parasharpateldupp-1@oksbi"
    const val UPI_PAYEE_NAME = "Parashar Patel"

    // Primary target identified via Activity Launcher
    const val PREFERRED_NETWORK_TYPE_PACKAGE = "com.android.phone"
    const val PREFERRED_NETWORK_TYPE_CLASS = "com.android.phone.settings.PreferredNetworkTypeListPreference"

    sealed class LaunchResult {
        object SuccessDirectRadioInfo : LaunchResult()
        object SuccessNativeNetworkSettings : LaunchResult()
        data class Restricted(val reason: String) : LaunchResult()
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
     * Attempts to open Android's built-in native Preferred Network Type selector interface.
     * Uses the exact explicit intent identified via Activity Launcher first:
     * com.android.phone / com.android.phone.settings.PreferredNetworkTypeListPreference
     * Followed by device-compatible candidate resolution, dynamic inspection, and system fallbacks.
     * If no native selector is accessible, invokes onFallbackToPhoneInfo.
     */
    fun openNativeNetworkPreferenceSelector(
        context: Context,
        onFallbackToPhoneInfo: () -> Unit
    ): LaunchResult {
        val pm = context.packageManager

        // Priority 1: User's exact identified activity via explicit Intent
        val exactIntent = Intent(Intent.ACTION_MAIN).apply {
            setClassName(
                PREFERRED_NETWORK_TYPE_PACKAGE,
                PREFERRED_NETWORK_TYPE_CLASS
            )
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        if (tryLaunchIntent(context, exactIntent, "Exact PreferredNetworkTypeListPreference")) {
            return LaunchResult.SuccessNativeNetworkSettings
        }

        // Priority 2: Direct OEM & AOSP candidate activities for Preferred Network Type selector
        val candidateIntents = listOf(
            // com.android.phone variants
            Intent(Intent.ACTION_MAIN).apply {
                component = ComponentName("com.android.phone", "com.android.phone.PreferredNetworkType")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            },
            Intent(Intent.ACTION_MAIN).apply {
                component = ComponentName("com.android.phone", "com.android.phone.settings.PreferredNetworkType")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            },
            Intent(Intent.ACTION_MAIN).apply {
                component = ComponentName("com.android.phone", "com.android.phone.MobileNetworkSettings")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            },
            // com.android.settings variants (Pixel, Samsung, Xiaomi, Motorola, OnePlus)
            Intent(Intent.ACTION_MAIN).apply {
                component = ComponentName("com.android.settings", "com.android.settings.network.telephony.PreferredNetworkModePreferenceController")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            },
            Intent(Intent.ACTION_MAIN).apply {
                component = ComponentName("com.android.settings", "com.android.settings.Settings\$PreferredNetworkModeActivity")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            },
            Intent(Intent.ACTION_MAIN).apply {
                component = ComponentName("com.android.settings", "com.android.settings.network.telephony.MobileNetworkActivity")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            },
            Intent(Intent.ACTION_MAIN).apply {
                component = ComponentName("com.android.settings", "com.android.settings.Settings\$MobileNetworkActivity")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            },
            Intent(Intent.ACTION_MAIN).apply {
                component = ComponentName("com.android.settings", "com.android.settings.Settings\$MobileNetworkSettingsActivity")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )

        for (intent in candidateIntents) {
            val label = intent.component?.flattenToShortString() ?: "Component"
            if (tryLaunchIntent(context, intent, label)) {
                return LaunchResult.SuccessNativeNetworkSettings
            }
        }

        // Priority 3: Dynamic inspection of installed telephony package (com.android.phone) activities
        try {
            val packageInfo = pm.getPackageInfo("com.android.phone", PackageManager.GET_ACTIVITIES)
            val activities = packageInfo.activities
            if (activities != null) {
                for (activityInfo in activities) {
                    val activityName = activityInfo.name
                    // Check for network preference or mode activities
                    if (activityName.contains("PreferredNetwork", ignoreCase = true) ||
                        activityName.contains("NetworkMode", ignoreCase = true)
                    ) {
                        val inspectedIntent = Intent(Intent.ACTION_MAIN).apply {
                            setClassName("com.android.phone", activityName)
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        if (tryLaunchIntent(context, inspectedIntent, "Inspected: $activityName")) {
                            return LaunchResult.SuccessNativeNetworkSettings
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.d(TAG, "Telephony package inspection skipped: ${e.localizedMessage}")
        }

        // Priority 4: Standard Android Mobile Network / SIM operator settings
        val systemSettingsIntents = listOf(
            Intent(Settings.ACTION_NETWORK_OPERATOR_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            },
            Intent(Settings.ACTION_DATA_ROAMING_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )

        for (intent in systemSettingsIntents) {
            val label = intent.action ?: "Settings"
            if (tryLaunchIntent(context, intent, label)) {
                return LaunchResult.SuccessNativeNetworkSettings
            }
        }

        // Fallback: If no dedicated network selector could be launched, invoke user callback
        Log.i(TAG, "Dedicated network selector unavailable. Invoking fallback to Phone Information.")
        onFallbackToPhoneInfo()
        return LaunchResult.Restricted("Dedicated network selector unavailable on this device")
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
