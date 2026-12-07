package com.venspire.jarvisrouteai

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Reads visible ride-offer cards from supported ride apps when their UI exposes
 * accessible text. It does not tap buttons or accept orders.
 */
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
        if (visibleText.length < 12 || !looksLikeOffer(visibleText)) return

        val now = System.currentTimeMillis()
        if (visibleText == lastText && now - lastSpokenAt < 10000L) return
        if (now - lastSpokenAt < 1800L) return

        val prefs = getSharedPreferences("jarvis_settings", MODE_PRIVATE)
        if (prefs.getBoolean("fare_filter_enabled", true)) {
            val minimumFare = prefs.getInt("minimum_fare", 100)
            val fare = findFare(visibleText)
            if (fare != null && fare < minimumFare) return
        }

        lastText = visibleText
        lastSpokenAt = now
        val appName = when {
            pkg.contains("porter", ignoreCase = true) -> "Porter"
            pkg.contains("rapido", ignoreCase = true) -> "Rapido"
            pkg.contains("uber", ignoreCase = true) -> "Uber"
            else -> getAppLabel(pkg)
        }
        val message = "भाई, $appName का ऑर्डर ऑफर आया है। $visibleText"
        if (ttsReady) speech?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "ride-offer")
    }

    private fun isSupportedRideApp(pkg: String): Boolean {
        val p = pkg.lowercase(Locale.ROOT)
        if (p.contains("porter") || p.contains("rapido") || p.contains("uber")) return true
        return getAppLabel(pkg).lowercase(Locale.ROOT).let {
            it.contains("porter") || it.contains("rapido") || it.contains("uber")
        }
    }

    private fun getAppLabel(pkg: String): String = try {
        packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString()
    } catch (_: Exception) {
        "Ride app"
    }

    private fun looksLikeOffer(text: String): Boolean {
        val t = text.lowercase(Locale.ROOT)
        val hasFare = t.contains("₹") || t.contains("rs.") || t.contains("inr") ||
            Regex("""\b[0-9]{2,5}\s*(?:rs|rupees)\b""", RegexOption.IGNORE_CASE).containsMatchIn(text)
        val hasRouteWords = listOf("pickup", "pick up", "pick-up", "drop", "from", "to", "कहाँ", "पिकअप").any { t.contains(it) }
        return hasFare || hasRouteWords
    }

    private fun findFare(text: String): Int? {
        val match = Regex("""(?:₹|rs\.?\s*|inr\s*)([0-9][0-9,]*)""", RegexOption.IGNORE_CASE).find(text)
            ?: return null
        return match.groupValues[1].replace(",", "").toIntOrNull()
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
