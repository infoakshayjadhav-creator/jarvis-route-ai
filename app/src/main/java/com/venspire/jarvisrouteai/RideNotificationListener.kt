package com.venspire.jarvisrouteai

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.speech.tts.TextToSpeech
import java.util.Locale

class RideNotificationListener : NotificationListenerService(), TextToSpeech.OnInitListener {
    private var speech: TextToSpeech? = null
    private var ready = false
    private val pending = ArrayDeque<String>()
    private var lastSpoken = ""
    private var lastSpokenAt = 0L

    override fun onCreate() {
        super.onCreate()
        speech = TextToSpeech(applicationContext, this)
    }

    override fun onInit(status: Int) {
        ready = status == TextToSpeech.SUCCESS
        if (ready) {
            // Prefer the Hindi (India) voice installed in the device's TTS engine.
            speech?.language = Locale.forLanguageTag("hi-IN")
            speech?.setSpeechRate(0.95f)
            while (pending.isNotEmpty()) speak(pending.removeFirst())
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val prefs = getSharedPreferences("jarvis_settings", MODE_PRIVATE)
        if (!prefs.getBoolean("notification_voice_enabled", true)) return
        val packageName = sbn.packageName ?: return
        val appName = try {
            packageManager.getApplicationLabel(packageManager.getApplicationInfo(packageName, 0)).toString()
        } catch (_: Exception) {
            return
        }
        val app = appName.lowercase(Locale.ROOT)
        if (!app.contains("porter") && !app.contains("rapido") && !app.contains("uber")) return

        val extras = sbn.notification.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val body = (extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?: extras.getCharSequence(Notification.EXTRA_TEXT))?.toString()?.trim().orEmpty()
        if (title.isBlank() && body.isBlank()) return

        // Filter only when the notification looks like a ride/order offer and exposes a fare.
        // If the amount cannot be read reliably, leave the notification visible/audible.
        val combinedText = "$title $body"
        val lowerText = combinedText.lowercase(Locale.ROOT)
        val looksLikeOffer = listOf("order", "ride", "pickup", "pick-up", "drop", "fare", "earning").any { lowerText.contains(it) }
        val filterEnabled = prefs.getBoolean("fare_filter_enabled", true)
        val minimumFare = prefs.getInt("minimum_fare", 100)
        if (filterEnabled && looksLikeOffer) {
            val fareMatch = Regex("""(?i)(?:fare|earning|trip amount|order amount)\\s*[:\\-]?\\s*(?:₹|rs\\.?\\s*)?([0-9][0-9,]*)|(?:₹|rs\\.?\\s*)([0-9][0-9,]*)""").find(combinedText)
            val detectedFare = fareMatch?.groupValues?.drop(1)?.firstOrNull { it.isNotBlank() }
                ?.replace(",", "")?.toIntOrNull()
            if (detectedFare != null && detectedFare < minimumFare) return
        }

        val message = "भाई, $appName का नोटिफिकेशन आया है। $title। $body"
        val now = System.currentTimeMillis()
        if (message == lastSpoken && now - lastSpokenAt < 15000L) return
        lastSpoken = message
        lastSpokenAt = now
        if (ready) speak(message) else if (pending.size < 5) pending.addLast(message)
    }

    private fun speak(message: String) {
        speech?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "ride-notification")
    }

    override fun onDestroy() {
        speech?.stop()
        speech?.shutdown()
        speech = null
        super.onDestroy()
    }
}
