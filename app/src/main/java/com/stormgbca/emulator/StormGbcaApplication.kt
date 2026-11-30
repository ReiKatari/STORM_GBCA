package com.stormgbca.emulator

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.stormgbca.emulator.data.GbcaPrefs
import com.stormgbca.emulator.ui.theme.AppOrientationManager
import com.stormgbca.emulator.ui.theme.AppThemeManager

class StormGbcaApplication : Application() {
    companion object {
        const val NOTIFICATION_CHANNEL_ID_APP_UPDATES = "channel_app_updates"
    }

    override fun onCreate() {
        super.onCreate()
        GbcaPrefs.init(this)
        AppOrientationManager.registerLifecycleCallbacks(this)
        AppThemeManager.init(this)
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java) ?: return
            val updatesChannel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID_APP_UPDATES,
                getString(R.string.update_notif_channel_name),
                NotificationManager.IMPORTANCE_LOW,
            )
            manager.createNotificationChannel(updatesChannel)
        }
    }
}
