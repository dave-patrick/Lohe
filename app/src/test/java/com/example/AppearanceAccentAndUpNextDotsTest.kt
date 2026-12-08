package com.example

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.LohePreferencesRepository
import com.example.data.local.LoheUserSettings
import com.example.edition.LoheBillingState
import com.example.ui.SettingsSubScreen
import com.example.ui.screens.SettingsContainerScreen
import com.example.ui.theme.AppAccentColor
import com.example.ui.theme.LoheElectricBlue
import com.example.ui.theme.LoheTheme
import com.example.ui.theme.QueuePresetColor
import com.example.ui.theme.colorToHexString
import com.example.ui.theme.colorToHsv
import com.example.ui.theme.hsvToColor
import com.example.ui.theme.normalizeHexColor
import com.example.ui.theme.parseHexColorOrDefault
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w412dp-h915dp")
class AppearanceAccentAndUpNextDotsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun allUpNextPresetColors_includingBlueTealAmber_renderColorDots() {
        composeTestRule.setContent {
            LoheTheme {
                SettingsContainerScreen(
                    currentSubScreen = SettingsSubScreen.APPEARANCE,
                    settings = LoheUserSettings(),
                    billingState = LoheBillingState(),
                    isCloudSyncBusy = false,
                    downloadedEpisodesCount = 0,
                    onNavigateSubScreen = {},
                    onBack = {},
                    onThemeChange = {},
                    onAppAccentColorChange = {},
                    onReducedMotionChange = {},
                    onUpNextIndicatorEnabledChange = {},
                    onIndicatorStyleChange = {},
                    onIndicatorSizeChange = {},
                    onPresetColorChange = {},
                    onCustomHexColorChange = { _, _ -> },
                    onSpeedChange = {},
                    onSkipDurationsChange = { _, _ -> },
                    onSkipSilenceChange = {},
                    onVolumeBoostChange = {},
                    onContinuousPlaybackChange = {},
                    onPlaybackExtraOptionsChange = { _, _, _ -> },
                    onFloatingPlayerChange = {},
                    onFloatingAppearanceChange = { _, _ -> },
                    onAutoArchivePolicyChange = {},
                    onKeepStarredChange = {},
                    onEpisodeLimitChange = {},
                    onArchivePlayedNow = {},
                    onAutoDownloadChange = { _, _, _ -> },
                    onNewEpisodeNotificationsChange = {},
                    onBackgroundSyncPolicyChange = { _, _ -> },
                    onStorageCleanupPolicyChange = { _, _ -> },
                    onClearDownloadsForPodcast = {},
                    onClearDownloads = {},
                    onRefreshFeedsNow = {},
                    onImportOpmlOrJson = {},
                    onExportOpml = {},
                    onExportJsonBackup = {},
                    onExportDatabase = {},
                    onSyncToGoogleDrive = {},
                    onRestoreFromGoogleDrive = {},
                    onToggleCloudAutoBackup = {},
                    onOpenProUpgradeModal = {},
                    onRestoreProPurchases = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        QueuePresetColor.entries.forEach { preset ->
            composeTestRule
                .onNodeWithTag("preset_color_dot_${preset.name.lowercase()}", useUnmergedTree = true)
                .assertExists()
        }
    }

    @Test
    fun appAccentPresetsAndCustomPicker_updateAccentColorAndTheme() {
        val currentHex = mutableStateOf(AppAccentColor.BLUE.hex)
        var capturedPrimary: Color? = null
        var capturedElectricBlue: Color? = null

        composeTestRule.setContent {
            val hex = currentHex.value
            LoheTheme(accentColor = parseHexColorOrDefault(hex)) {
                capturedPrimary = MaterialTheme.colorScheme.primary
                capturedElectricBlue = LoheElectricBlue
                SettingsContainerScreen(
                    currentSubScreen = SettingsSubScreen.APPEARANCE,
                    settings = LoheUserSettings(appAccentHex = hex),
                    billingState = LoheBillingState(),
                    isCloudSyncBusy = false,
                    downloadedEpisodesCount = 0,
                    onNavigateSubScreen = {},
                    onBack = {},
                    onThemeChange = {},
                    onAppAccentColorChange = { currentHex.value = normalizeHexColor(it) },
                    onReducedMotionChange = {},
                    onUpNextIndicatorEnabledChange = {},
                    onIndicatorStyleChange = {},
                    onIndicatorSizeChange = {},
                    onPresetColorChange = {},
                    onCustomHexColorChange = { _, _ -> },
                    onSpeedChange = {},
                    onSkipDurationsChange = { _, _ -> },
                    onSkipSilenceChange = {},
                    onVolumeBoostChange = {},
                    onContinuousPlaybackChange = {},
                    onPlaybackExtraOptionsChange = { _, _, _ -> },
                    onFloatingPlayerChange = {},
                    onFloatingAppearanceChange = { _, _ -> },
                    onAutoArchivePolicyChange = {},
                    onKeepStarredChange = {},
                    onEpisodeLimitChange = {},
                    onArchivePlayedNow = {},
                    onAutoDownloadChange = { _, _, _ -> },
                    onNewEpisodeNotificationsChange = {},
                    onBackgroundSyncPolicyChange = { _, _ -> },
                    onStorageCleanupPolicyChange = { _, _ -> },
                    onClearDownloadsForPodcast = {},
                    onClearDownloads = {},
                    onRefreshFeedsNow = {},
                    onImportOpmlOrJson = {},
                    onExportOpml = {},
                    onExportJsonBackup = {},
                    onExportDatabase = {},
                    onSyncToGoogleDrive = {},
                    onRestoreFromGoogleDrive = {},
                    onToggleCloudAutoBackup = {},
                    onOpenProUpgradeModal = {},
                    onRestoreProPurchases = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // Tap standard Purple preset
        composeTestRule.onNodeWithTag("app_accent_purple").performClick()
        composeTestRule.waitForIdle()

        assertEquals(AppAccentColor.PURPLE.hex, currentHex.value)
        assertEquals(AppAccentColor.PURPLE.color, capturedPrimary)
        assertEquals(AppAccentColor.PURPLE.color, capturedElectricBlue)

        // Open custom color picker dialog and verify its controls render
        composeTestRule.onNodeWithTag("app_accent_custom_picker_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("accent_color_picker_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("accent_picker_hue_slider").assertExists()
        composeTestRule.onNodeWithTag("accent_picker_saturation_slider").assertExists()
        composeTestRule.onNodeWithTag("accent_picker_value_slider").assertExists()
        composeTestRule.onNodeWithTag("accent_picker_hex_input").assertExists()
        composeTestRule.onNodeWithTag("accent_picker_apply_button").assertExists()

        // Verify custom hex + HSV round-trip helpers used by the picker
        val customHex = normalizeHexColor("ff3b82")
        assertEquals("#FF3B82", customHex)
        val hsv = colorToHsv(parseHexColorOrDefault(customHex))
        assertEquals("#FF3B82", colorToHexString(hsvToColor(hsv[0], hsv[1], hsv[2])))
    }

    @Test
    fun preferencesRepository_persistsNormalizedAppAccentHex() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = LohePreferencesRepository(context)
        repo.setAppAccentHex("14b8a6")
        val updated = repo.settingsFlow.first()
        assertEquals("#14B8A6", updated.appAccentHex)
    }
}
