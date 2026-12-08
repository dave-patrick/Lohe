package com.example

import android.app.Application
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.EpisodeEntity
import com.example.data.local.LoheDatabase
import com.example.data.local.LoheUserSettings
import com.example.data.local.PlaylistEntity
import com.example.data.local.PodcastEntity
import com.example.data.local.SmartPlaylistType
import com.example.data.repository.LoheRepository
import com.example.playback.PlaybackUiState
import com.example.ui.LoheViewModel
import com.example.ui.screens.PlaylistDetailScreen
import com.example.ui.theme.LoheTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w412dp-h915dp")
class PlayedSmartPlaylistTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun sampleEpisode(
        id: String,
        title: String,
        publishedAt: Long,
        isPlayed: Boolean = false,
        playedAt: Long = 0L,
        isArchived: Boolean = false
    ) = EpisodeEntity(
        id = id,
        guid = "guid_$id",
        podcastId = "pod_1",
        podcastTitle = "Signal Show",
        title = title,
        descriptionHtml = "<p>$title</p>",
        audioUrl = "https://example.com/$id.mp3",
        artworkUrl = "https://example.com/pod_1.jpg",
        publishedAt = publishedAt,
        durationMs = 1_200_000L,
        isPlayed = isPlayed,
        playedAt = playedAt,
        isArchived = isArchived
    )

    @Test
    fun seedPublicSampleShowsIfEmpty_includesPlayedSmartPlaylist_andBackfillsExistingDb() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val freshDb = Room.inMemoryDatabaseBuilder(context, LoheDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val freshRepo = LoheRepository(freshDb.loheDao())
            freshRepo.seedPublicSampleShowsIfEmpty()
            val freshPlaylists = freshDb.loheDao().getCustomPlaylists().first()
            assertTrue(
                "Fresh seed must include the built-in Played smart playlist",
                freshPlaylists.any {
                    it.id == SmartPlaylistType.PLAYED.id &&
                        it.smartRuleType == SmartPlaylistType.PLAYED.name &&
                        it.name == "Played"
                }
            )
        } finally {
            freshDb.close()
        }

        val existingDb = Room.inMemoryDatabaseBuilder(context, LoheDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = existingDb.loheDao()
            dao.insertPlaylist(
                PlaylistEntity(
                    id = SmartPlaylistType.EVERYTHING.id,
                    name = SmartPlaylistType.EVERYTHING.title,
                    folderName = "General",
                    smartRuleType = SmartPlaylistType.EVERYTHING.name
                )
            )
            val repo = LoheRepository(dao)
            repo.seedPublicSampleShowsIfEmpty()
            repo.seedPublicSampleShowsIfEmpty()

            val playlists = dao.getCustomPlaylists().first()
            val playedMatches = playlists.filter {
                it.id == SmartPlaylistType.PLAYED.id || it.smartRuleType == SmartPlaylistType.PLAYED.name
            }
            assertEquals("Existing DB should backfill Played smart playlist exactly once", 1, playedMatches.size)
            assertEquals("Smart Mixes", playedMatches.first().folderName)
        } finally {
            existingDb.close()
        }
    }

    @Test
    fun resolvePlaylistEpisodes_returnsPlayedIncludingArchivedSortedByPlayedAt() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = LoheViewModel(app)

        val unplayed = sampleEpisode("ep_unplayed", "Unplayed", publishedAt = 5_000L, isPlayed = false)
        val playedOlder = sampleEpisode("ep_played_old", "Played Earlier", publishedAt = 4_000L, isPlayed = true, playedAt = 10_000L)
        val playedNewestArchived = sampleEpisode(
            "ep_played_archived",
            "Played & Archived",
            publishedAt = 2_000L,
            isPlayed = true,
            playedAt = 20_000L,
            isArchived = true
        )
        val playedNoTimestamp = sampleEpisode("ep_played_fallback", "Played Fallback", publishedAt = 15_000L, isPlayed = true, playedAt = 0L)

        val playedPlaylist = PlaylistEntity(
            id = SmartPlaylistType.PLAYED.id,
            name = SmartPlaylistType.PLAYED.title,
            folderName = "Smart Mixes",
            smartRuleType = SmartPlaylistType.PLAYED.name
        )
        val everythingPlaylist = PlaylistEntity(
            id = SmartPlaylistType.EVERYTHING.id,
            name = SmartPlaylistType.EVERYTHING.title,
            folderName = "General",
            smartRuleType = SmartPlaylistType.EVERYTHING.name
        )

        val allEpisodes = listOf(unplayed, playedOlder, playedNewestArchived, playedNoTimestamp)
        val resolvedPlayed = vm.resolvePlaylistEpisodes(playedPlaylist, allEpisodes)
        assertEquals(
            listOf("ep_played_archived", "ep_played_fallback", "ep_played_old"),
            resolvedPlayed.map { it.id }
        )

        val resolvedEverything = vm.resolvePlaylistEpisodes(everythingPlaylist, allEpisodes)
        assertEquals(listOf("ep_unplayed"), resolvedEverything.map { it.id })
    }

    @Test
    fun playlistDetailScreen_displaysPlayedEpisodesForPlayedSmartPlaylist() {
        val playedPlaylist = PlaylistEntity(
            id = SmartPlaylistType.PLAYED.id,
            name = SmartPlaylistType.PLAYED.title,
            folderName = "Smart Mixes",
            smartRuleType = SmartPlaylistType.PLAYED.name
        )
        val playedEp = sampleEpisode("ep_done", "Finished Episode", publishedAt = 10_000L, isPlayed = true, playedAt = 25_000L)
        val podcast = PodcastEntity(
            id = "pod_1",
            title = "Signal Show",
            author = "Host",
            description = "Desc",
            feedUrl = "https://example.com/feed.xml",
            artworkUrl = "https://example.com/pod_1.jpg",
            category = "Technology"
        )

        composeTestRule.setContent {
            LoheTheme {
                PlaylistDetailScreen(
                    playlist = playedPlaylist,
                    settings = LoheUserSettings(),
                    podcasts = listOf(podcast),
                    playlistEpisodes = listOf(playedEp),
                    upNextEpisodes = emptyList(),
                    playbackState = PlaybackUiState(),
                    onBack = {},
                    onDeletePlaylist = {},
                    onUpdateAssignedPodcasts = {},
                    onQueueAll = {},
                    onPlayEpisode = {},
                    onToggleUpNext = { _, _ -> },
                    onToggleStarred = {},
                    onToggleDownloaded = {},
                    onMarkPlayed = { _, _ -> },
                    onOpenNotes = {},
                    onOpenSettings = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Played").assertIsDisplayed()
        composeTestRule.onNodeWithTag("playlist_ep_row_ep_done").assertIsDisplayed()
        composeTestRule.onNodeWithText("Finished Episode").assertIsDisplayed()
        composeTestRule.onNodeWithText("Up Next").assertDoesNotExist()
        composeTestRule.onNodeWithContentDescription("Filter Unplayed").assertDoesNotExist()
    }
}
