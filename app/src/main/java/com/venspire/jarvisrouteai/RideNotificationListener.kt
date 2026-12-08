package com.venspire.jarvisrouteai

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

/**
 * Intentionally does not speak general phone notifications.
 * Accepted-order voice confirmation is handled by RideOfferAccessibilityService
 * when a supported ride app exposes a clear confirmation state.
 */
class RideNotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        // Keep the listener silent: never read WhatsApp, SMS, or other notifications.
    }
}