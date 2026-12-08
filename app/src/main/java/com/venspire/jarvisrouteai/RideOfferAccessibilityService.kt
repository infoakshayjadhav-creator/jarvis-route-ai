package com.venspire.jarvisrouteai

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.speech.tts.TextToSpeech
import java.util.Locale

/** Announces only a visible acceptance confirmation from Porter, Rapido or Uber. */
class RideOfferAccessibilityService : AccessibilityService(), TextToSpeech.OnInitListener {
    private var speech: TextToSpeech? = null
    private var ttsReady = false
    private var lastText = ""
    private var lastSpokenAt = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        speech = TextToSpeech(applicationContext, this)
    }

    override fun onInit(status: Int) {
        ttsReady = status == TextToSpeech.SUCCESS
        if (ttsReady) {
            speech?.language = Locale.forLanguageTag("hi-IN")
            speech?.setSpeechRate(0.95f)
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        val pkg = event.packageName?.toString() ?: return
        if (!isSupportedRideApp(pkg)) return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            event.eventType != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED &&
            event.eventType != AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED) return
        val prefs = getSharedPreferences("jarvis_settings", MODE_PRIVATE)
        if (!prefs.getBoolean("offer_voice_enabled", true)) return
        val root = rootInActiveWindow ?: return
        val parts = LinkedHashSet<String>()
        collectVisibleText(root, parts, 0)
        root.recycle()
        val visibleText = parts.joinToString(". ").trim()
        if (visibleText.length < 8 || !isAcceptanceConfirmation(visibleText)) return
        val now = System.currentTimeMillis()
        if (visibleText == lastText && now - lastSpokenAt < 20000L) return
        if (now - lastSpokenAt < 3500L) return
        lastText = visibleText
        lastSpokenAt = now
        val appName = when {
            pkg.contains("porter", ignoreCase = true) -> "Porter"
            pkg.contains("rapido", ignoreCase = true) -> "Rapido"
            pkg.contains("uber", ignoreCase = true) -> "Uber"
            else -> getAppLabel(pkg)
        }
        val message = "भाई, $appName का ऑर्डर कन्फर्म हो गया है। $visibleText"
        if (ttsReady) speech?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "accepted-order-confirmation")
    }

    private fun isSupportedRideApp(pkg: String): Boolean {
        val p = pkg.lowercase(Locale.ROOT)
        if (p.contains("porter") || p.contains("rapido") || p.contains("uber")) return true
        val label = getAppLabel(pkg).lowercase(Locale.ROOT)
        return label.contains("porter") || label.contains("rapido") || label.contains("uber")
    }

    private fun getAppLabel(pkg: String): String = try {
        packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString()
    } catch (_: Exception) { "Ride app" }

    private fun isAcceptanceConfirmation(text: String): Boolean {
        val t = text.lowercase(Locale.ROOT)
        val confirmations = listOf(
            "order accepted", "ride accepted", "booking confirmed", "trip confirmed",
            "order confirmed", "you got the order", "you got a ride",
            "captain assigned", "driver assigned", "ride is confirmed",
            "ऑर्डर स्वीकार", "ऑर्डर कन्फर्म", "बुकिंग कन्फर्म",
            "राइड कन्फर्म", "ट्रिप कन्फर्म", "ऑर्डर मिल गया"
        )
        return confirmations.any { t.contains(it) }
    }

    private fun collectVisibleText(node: AccessibilityNodeInfo, out: MutableSet<String>, depth: Int) {
        if (depth > 18 || out.size > 100) return
        node.text?.toString()?.trim()?.takeIf { it.isNotBlank() }?.let { out.add(it) }
        node.contentDescription?.toString()?.trim()?.takeIf { it.isNotBlank() }?.let { out.add(it) }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            collectVisibleText(child, out, depth + 1)
            child.recycle()
        }
    }

    override fun onInterrupt() {}
    override fun onDestroy() {
        speech?.stop()
        speech?.shutdown()
        speech = null
        super.onDestroy()
    }
}