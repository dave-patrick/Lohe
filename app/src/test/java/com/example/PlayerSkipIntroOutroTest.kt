package com.example

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.local.EpisodeEntity
import com.example.data.local.LoheUserSettings
import com.example.data.local.PodcastEntity
import com.example.playback.PlaybackUiState
import com.example.ui.components.FullPlayerModalDialog
import com.example.ui.components.formatSkipSecondsLabel
import com.example.ui.theme.LoheTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w412dp-h915dp")
class PlayerSkipIntroOutroTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun skipLabel_formatsOffSecondsAndMinutes() {
        assertEquals("Off", formatSkipSecondsLabel(0))
        assertEquals("45s", formatSkipSecondsLabel(45))
        assertEquals("1:30", formatSkipSecondsLabel(90))
    }

    @Test
    fun nowPlayingSettings_adjustsPerPodcastSkipStartAndEnd() {
        val podcast = mutableStateOf(
            PodcastEntity(
                id = "pod_1", title = "Show", author = "A", description = "",
                feedUrl = "https://example.org/f.xml", artworkUrl = "", category = "Tech"
            )
        )
        val ep = EpisodeEntity(
            id = "ep_1", guid = "g1", podcastId = "pod_1", podcastTitle = "Show",
            title = "Episode 1", descriptionHtml = "", audioUrl = "https://example.com/1.mp3",
            artworkUrl = "", publishedAt = 1_700_000_000_000L, durationMs = 1_800_000L
        )
        val state = PlaybackUiState(currentEpisode = ep, positionMs = 0L, durationMs = 1_800_000L)

        composeTestRule.setContent {
            LoheTheme {
                FullPlayerModalDialog(
                    playbackState = state,
                    settings = LoheUserSettings(),
                    onDismiss = {},
                    onTogglePlayPause = {},
                    onSeekTo = {},
                    onSkipBack = {},
                    onSkipForward = {},
                    onSpeedChange = {},
                    onVolumeBoostChange = {},
                    onSkipSilenceChange = {},
                    onSleepTimerSelect = {},
                    onToggleStarred = {},
                    onOpenNotes = {},
                    currentPodcast = podcast.value,
                    onUpdatePodcastSkips = { intro, outro ->
                        podcast.value = podcast.value.copy(skipIntroSec = intro, skipOutroSec = outro)
                    }
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Now Playing Settings").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("full_player_skip_intro_plus").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("full_player_skip_intro_plus").performClick()
        composeTestRule.onNodeWithTag("full_player_skip_outro_plus").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertEquals(10, podcast.value.skipIntroSec)
        assertEquals(5, podcast.value.skipOutroSec)
        composeTestRule.onNodeWithTag("full_player_skip_intro_value").assertTextEquals("10s")

        composeTestRule.onNodeWithTag("full_player_skip_outro_minus").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(0, podcast.value.skipOutroSec)
        composeTestRule.onNodeWithTag("full_player_skip_outro_value").assertTextEquals("Off")
    }
}
