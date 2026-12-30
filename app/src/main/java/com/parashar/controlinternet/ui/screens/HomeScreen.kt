package com.parashar.controlinternet.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parashar.controlinternet.R
import com.parashar.controlinternet.ui.components.DialerFallbackDialog
import com.parashar.controlinternet.ui.components.DonationSection
import com.parashar.controlinternet.ui.components.FeatureCard
import com.parashar.controlinternet.ui.components.HeaderSection
import com.parashar.controlinternet.ui.components.NativeFallbackDialog
import com.parashar.controlinternet.ui.components.SupportSection
import com.parashar.controlinternet.ui.theme.Cyan5G
import com.parashar.controlinternet.ui.theme.Cyan5GLight
import com.parashar.controlinternet.ui.theme.Mint4G
import com.parashar.controlinternet.ui.theme.Mint4GLight
import com.parashar.controlinternet.ui.theme.RoyalPurple
import com.parashar.controlinternet.util.NetworkSettingsHelper

@Composable
fun HomeScreen(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var showDialerFallbackDialog by remember { mutableStateOf(false) }
    var showNativeFallbackDialog by remember { mutableStateOf(false) }
    val romFamily = remember { NetworkSettingsHelper.detectRomFamily() }

    // Dynamic accent colors for theme-appropriate contrast
    val accent5G = if (isDarkTheme) Cyan5G else Cyan5GLight
    val accent4G = if (isDarkTheme) Mint4G else Mint4GLight

    val nrInstructions = listOf(
        stringResource(id = R.string.nr_step_1),
        stringResource(id = R.string.nr_step_2),
        stringResource(id = R.string.nr_step_3),
        stringResource(id = R.string.nr_step_4),
        stringResource(id = R.string.nr_step_5),
        stringResource(id = R.string.nr_step_6)
    )

    val lteInstructions = when (NetworkSettingsHelper.instructionProfileFor(romFamily)) {
        NetworkSettingsHelper.Switch4gInstructionProfile.OPLUS -> listOf(
            stringResource(id = R.string.lte_oplus_step_1),
            stringResource(id = R.string.lte_oplus_step_2),
            stringResource(id = R.string.lte_oplus_step_3),
            stringResource(id = R.string.lte_oplus_step_4),
            stringResource(id = R.string.lte_oplus_step_5),
            stringResource(id = R.string.lte_oplus_step_6)
        )
        NetworkSettingsHelper.Switch4gInstructionProfile.MIUI_HYPEROS -> listOf(
            stringResource(id = R.string.lte_miui_step_1),
            stringResource(id = R.string.lte_miui_step_2),
            stringResource(id = R.string.lte_miui_step_3),
            stringResource(id = R.string.lte_miui_step_4),
            stringResource(id = R.string.lte_miui_step_5),
            stringResource(id = R.string.lte_miui_step_6)
        )
        NetworkSettingsHelper.Switch4gInstructionProfile.GENERIC -> listOf(
            stringResource(id = R.string.lte_step_1),
            stringResource(id = R.string.lte_step_2),
            stringResource(id = R.string.lte_step_3),
            stringResource(id = R.string.lte_step_4),
            stringResource(id = R.string.lte_step_5),
            stringResource(id = R.string.lte_step_6)
        )
    }

    // Handlers for the two distinct destinations:
    // Destination 1 (NR Only): Directly opens Phone Information (RadioInfo) page
    val handleOpenPhoneInfo: () -> Unit = {
        Toast.makeText(context, context.getString(R.string.toast_opening_phone_info), Toast.LENGTH_SHORT).show()
        NetworkSettingsHelper.openPhoneInfoSettings(
            context = context,
            onFallbackRequired = { _ ->
                showDialerFallbackDialog = true
            }
        )
    }

    // Destination 2 (Switch to 4G): Opens OplusSimSettingsImpl on OPlus, PreferredNetworkTypeListPreference on MIUI/HyperOS
    val handleOpenNativeNetworkSettings: () -> Unit = {
        NetworkSettingsHelper.openNativeNetworkPreferenceSelector(
            context = context,
            onFallbackToPhoneInfo = {
                showNativeFallbackDialog = true
            },
            onOpenedPreferredSelector = { target ->
                val messageRes = if (target.className == NetworkSettingsHelper.OPLUS_SIM_SETTINGS_CLASS) {
                    R.string.toast_opening_oplus_network_pref
                } else {
                    R.string.toast_opening_preferred_selector
                }
                Toast.makeText(
                    context,
                    context.getString(messageRes),
                    Toast.LENGTH_SHORT
                ).show()
            },
            onOpenedMobileNetworkFallback = {
                Toast.makeText(
                    context,
                    context.getString(R.string.toast_opening_network_pref),
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Ambient liquid glass glow backdrop (subtle & refined for light mode, rich for dark mode)
            Box(
                modifier = Modifier
                    .offset(x = (-80).dp, y = (-40).dp)
                    .size(280.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                accent5G.copy(alpha = if (isDarkTheme) 0.18f else 0.08f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = 100.dp, y = 80.dp)
                    .size(320.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                accent4G.copy(alpha = if (isDarkTheme) 0.15f else 0.07f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = (-60).dp, y = 80.dp)
                    .size(260.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                RoyalPurple.copy(alpha = if (isDarkTheme) 0.14f else 0.05f),
                                Color.Transparent
                            )
                        )
                    )
            )

            // Main Scrollable Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Header Section (without About button)
                HeaderSection(
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = onToggleTheme
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Feature Card 1: NR Only (5G Only) -> Destination: Phone Information page
                FeatureCard(
                    title = stringResource(id = R.string.nr_only_title),
                    badgeText = stringResource(id = R.string.nr_only_badge),
                    subtitle = stringResource(id = R.string.nr_only_subtitle),
                    networkLabel = "5G",
                    accentColor = accent5G,
                    accentGlowColor = accent5G.copy(alpha = 0.15f),
                    buttonText = stringResource(id = R.string.nr_only_button),
                    instructions = nrInstructions,
                    onOpenSettingsClick = handleOpenPhoneInfo
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Feature Card 2: Switch Back to 4G -> Destination: Native network selector
                FeatureCard(
                    title = stringResource(id = R.string.switch_4g_title),
                    badgeText = stringResource(id = R.string.switch_4g_badge),
                    subtitle = stringResource(id = R.string.switch_4g_subtitle),
                    networkLabel = "4G",
                    accentColor = accent4G,
                    accentGlowColor = accent4G.copy(alpha = 0.15f),
                    buttonText = stringResource(id = R.string.switch_4g_button),
                    instructions = lteInstructions,
                    onOpenSettingsClick = handleOpenNativeNetworkSettings
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Compatibility Note
                Text(
                    text = stringResource(id = R.string.device_compatibility_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Donation & Support Panel
                DonationSection()

                Spacer(modifier = Modifier.height(20.dp))

                // Feedback & Support Section (Above Developer Credit)
                SupportSection()

                Spacer(modifier = Modifier.height(28.dp))

                // Required Developer Credit Text: "Made with Love ❤️ by Parashar Patel"
                Text(
                    text = stringResource(id = R.string.footer_signature),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        letterSpacing = 0.35.sp,
                        lineHeight = 22.sp
                    ),
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                )
            }
        }

        // Native Selector Fallback Dialog (If separate network selector is not exposed)
        if (showNativeFallbackDialog) {
            NativeFallbackDialog(
                onDismissRequest = { showNativeFallbackDialog = false },
                onConfirmOpenPhoneInfo = handleOpenPhoneInfo
            )
        }

        // Dialer Fallback Dialog (If Phone Info is restricted by OEM security)
        if (showDialerFallbackDialog) {
            DialerFallbackDialog(
                onDismissRequest = { showDialerFallbackDialog = false }
            )
        }
    }
}
