package com.mccal.folio

import android.app.Notification
import android.media.session.MediaSession
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * What the island takes for a timer. A player that shows a running clock on its notification (MeeTube does) is still
 * a player: it used to show as an orange timer ahead of the music.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TimerNotificationTest {
    private val context get() = ApplicationProvider.getApplicationContext<android.content.Context>()

    private fun builder() = Notification.Builder(context, "c").setSmallIcon(android.R.drawable.ic_media_play)
        .setContentTitle("Song").setOngoing(true).setUsesChronometer(true).setWhen(1_000L)

    @Test fun `a clock app's countdown is a timer`() {
        assertTrue(IslandListenerService.isTimerNotification(builder().setChronometerCountDown(true).build()))
    }

    @Test fun `a stopwatch with no category is a timer`() {
        assertTrue(IslandListenerService.isTimerNotification(builder().build()))
    }

    @Test fun `no running clock is not a timer`() {
        assertFalse(IslandListenerService.isTimerNotification(builder().setUsesChronometer(false).build()))
    }

    @Test fun `a MediaStyle player with a running clock is not a timer`() {
        val session = MediaSession(context, "test")
        try {
            val n = builder().setCategory(Notification.CATEGORY_TRANSPORT)
                .setStyle(Notification.MediaStyle().setMediaSession(session.sessionToken)).build()
            assertFalse(IslandListenerService.isTimerNotification(n))
        } finally {
            session.release()
        }
    }

    @Test fun `a transport notification without a style is not a timer`() {
        assertFalse(IslandListenerService.isTimerNotification(builder().setCategory(Notification.CATEGORY_TRANSPORT).build()))
    }

    @Test fun `a media template without a category or session is not a timer`() {
        assertFalse(IslandListenerService.isTimerNotification(builder().setStyle(Notification.MediaStyle()).build()))
    }
}
