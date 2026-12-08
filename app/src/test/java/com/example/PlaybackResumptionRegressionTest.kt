package com.example

import android.content.Context
import android.content.Intent
import android.os.Looper
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.test.core.app.ApplicationProvider
import com.example.playback.LohePlaybackService
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ServiceController
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class PlaybackResumptionRegressionTest {

    private lateinit var context: Context
    private lateinit var serviceController: ServiceController<LohePlaybackService>
    private lateinit var service: LohePlaybackService

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        serviceController = Robolectric.buildService(LohePlaybackService::class.java).create()
        service = serviceController.get()
        shadowOf(Looper.getMainLooper()).idle()
    }

    @After
    fun tearDown() {
        serviceController.destroy()
        shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun manifestRegistersExportedMediaButtonReceiverForLockScreenAndHeadsetResumption() {
        val intent = Intent(Intent.ACTION_MEDIA_BUTTON).setPackage(context.packageName)
        val receivers = context.packageManager.queryBroadcastReceivers(intent, 0)
        val mediaButtonReceiver = receivers.firstOrNull {
            it.activityInfo.name == "androidx.media3.session.MediaButtonReceiver"
        }
        assertNotNull("MediaButtonReceiver must be declared in AndroidManifest.xml", mediaButtonReceiver)
        assertTrue("MediaButtonReceiver must be exported", mediaButtonReceiver!!.activityInfo.exported)
    }

    @Test
    fun sessionPlayerPlay_whenIdleWithMediaItem_preparesAndRestoresCachedPosition() {
        val player = service.getPlayer()
        assertNotNull(player)
        player!!

        val mediaId = "ep_resume_idle_test"
        LohePlaybackService.cacheResumePositionMs(mediaId, 125_000L)
        player.setMediaItem(
            MediaItem.Builder()
                .setMediaId(mediaId)
                .setUri("https://example.com/test.mp3")
                .build()
        )
        player.stop()
        assertEquals(Player.STATE_IDLE, player.playbackState)

        player.play()
        shadowOf(Looper.getMainLooper()).idle()

        assertTrue("playWhenReady should be true after play()", player.playWhenReady)
        assertNotEquals("Player must leave STATE_IDLE via prepare()", Player.STATE_IDLE, player.playbackState)
        assertEquals(125_000L, player.currentPosition)
    }

    @Test
    fun sessionPlayerSetPlayWhenReadyTrue_whenIdle_preparesPlayer() {
        val player = service.getPlayer()
        assertNotNull(player)
        player!!

        val mediaId = "ep_resume_pwr_test"
        LohePlaybackService.cacheResumePositionMs(mediaId, 42_000L)
        player.setMediaItem(
            MediaItem.Builder()
                .setMediaId(mediaId)
                .setUri("https://example.com/test2.mp3")
                .build()
        )
        player.stop()
        assertEquals(Player.STATE_IDLE, player.playbackState)

        player.playWhenReady = true
        shadowOf(Looper.getMainLooper()).idle()

        assertTrue(player.playWhenReady)
        assertNotEquals(Player.STATE_IDLE, player.playbackState)
        assertEquals(42_000L, player.currentPosition)
    }
}
