package org.ucb.pablostify
import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import androidx.test.core.app.ApplicationProvider
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.ucb.pablostify.platform.AndroidNotificationGateway

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35],application=Application::class)
class NotificationTest {
    @Test fun postsInternalNotificationWithChannelAndOpenAction() {
        val app=ApplicationProvider.getApplicationContext<Application>()
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        assertTrue(AndroidNotificationGateway(app).show("PabloStify","Tu música te espera"))
        val manager=app.getSystemService(NotificationManager::class.java)
        assertNotNull(manager.getNotificationChannel("pablostify_music"))
        val notification=shadowOf(manager).allNotifications.single()
        assertEquals("PabloStify",notification.extras.getString(Notification.EXTRA_TITLE))
        assertNotNull(notification.contentIntent)
    }
    @Test fun deniedPermissionDoesNotPost() {
        val app=ApplicationProvider.getApplicationContext<Application>()
        shadowOf(app).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
        assertFalse(AndroidNotificationGateway(app).show("PabloStify","Demo"))
        assertTrue(shadowOf(app.getSystemService(NotificationManager::class.java)).allNotifications.isEmpty())
    }
}
