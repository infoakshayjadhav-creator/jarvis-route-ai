package com.venspire.jarvisrouteai

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.speech.tts.TextToSpeech
import java.util.Locale

/** Conservative visible offer detector. It never presses accept or reject. */
class RideOfferAccessibilityService : AccessibilityService(), TextToSpeech.OnInitListener {
    private var speech: TextToSpeech? = null
    private var ttsReady = false
    private var lastText = ""
    private var lastSpokenAt = 0L
    private var lastOfferFingerprint = ""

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
        val appName = supportedRideApp(pkg) ?: return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            event.eventType != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED &&
            event.eventType != AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED) return

        val prefs = getSharedPreferences("jarvis_settings", MODE_PRIVATE)
        if (!prefs.getBoolean("jarvis_enabled", false)) return
        val root = rootInActiveWindow ?: return
        val parts = LinkedHashSet<String>()
        collectVisibleText(root, parts, 0)
        root.recycle()
        val lines = parts.map { it.trim() }.filter { it.length >= 2 }
        val visibleText = lines.joinToString("\n")
        if (visibleText.length < 8) return

        // Speak only a clear accepted-order confirmation, never offer-card text.
        if (prefs.getBoolean("offer_voice_enabled", true) && isAcceptanceConfirmation(visibleText)) {
            val now = System.currentTimeMillis()
            if ((visibleText != lastText || now - lastSpokenAt >= 20000L) && now - lastSpokenAt >= 3500L) {
                lastText = visibleText
                lastSpokenAt = now
                if (ttsReady) speech?.speak("भाई, ऑर्डर कन्फर्म हो गया है।", TextToSpeech.QUEUE_FLUSH, null, "accepted-order-confirmation")
            }
        }

        val candidate = detectOffer(lines) ?: return
        val fingerprint = "${'appName|${candidate.pickup}|${candidate.drop}|${candidate.fare}"}appName|${candidate.pickup}|${candidate.drop}|${candidate.fare}"
        if (fingerprint == lastOfferFingerprint) return
        lastOfferFingerprint = fingerprint
        prefs.edit()
            .putString("detected_offer_app", appName)
            .putString("detected_offer_pickup", candidate.pickup)
            .putString("detected_offer_drop", candidate.drop)
            .putString("detected_offer_fare", candidate.fare)
            .putLong("detected_offer_at", System.currentTimeMillis())
            .putBoolean("detected_offer_valid", true)
            .apply()
    }

    private data class OfferCandidate(val pickup: String, val drop: String, val fare: String)

    private fun detectOffer(lines: List<String>): OfferCandidate? {
        val pickupLabels = listOf("pickup", "pick up", "from", "पिकअप", "यहाँ से", "कहाँ से")
        val dropLabels = listOf("drop", "dropoff", "drop off", "to", "destination", "ड्रॉप", "कहाँ तक", "यहाँ तक")
        val fareRegex = Regex("(?:₹|rs\\.?\\s*)([0-9][0-9,]*)", RegexOption.IGNORE_CASE)
        val fare = lines.firstNotNullOfOrNull { line ->
            fareRegex.find(line)?.groupValues?.getOrNull(1)?.replace(",", "")?.let { "₹${'it"}it" }
        } ?: return null

        fun valueAfterLabel(labels: List<String>): String? {
            for (i in lines.indices) {
                val line = lines[i]
                val lower = line.lowercase(Locale.ROOT)
                val label = labels.firstOrNull { lower.startsWith(it) || lower.contains("${'it:") || lower.contains("${' }
                    ?: continue
                val after = line.substringAfter(label, "").trim().trim(':', '-', '•')
                if (after.length >= 3 && !after.matches(Regex("(?i)^(select|enter|search|location)$"))) return after.take(100)
                val next = lines.getOrNull(i + 1)?.trim()
                if (!next.isNullOrBlank() && next.length >= 3 && !fareRegex.containsMatchIn(next)) return next.take(100)
            }
            return null
        }
        val pickup = valueAfterLabel(pickupLabels) ?: return null
        val drop = valueAfterLabel(dropLabels) ?: return null
        if (pickup.equals(drop, ignoreCase = true)) return null
        return OfferCandidate(pickup, drop, fare)
    }

    private fun supportedRideApp(pkg: String): String? {
        val p = pkg.lowercase(Locale.ROOT)
        if (p.contains("porter")) return "Porter"
        if (p.contains("rapido")) return "Rapido"
        if (p.contains("uber")) return "Uber"
        val label = try {
            packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString().lowercase(Locale.ROOT)
        } catch (_: Exception) { "" }
        return when {
            label.contains("porter") -> "Porter"
            label.contains("rapido") -> "Rapido"
            label.contains("uber") -> "Uber"
            else -> null
        }
    }

    private fun isAcceptanceConfirmation(text: String): Boolean {
        val t = text.lowercase(Locale.ROOT)
        return listOf(
            "your order has been accepted", "order accepted successfully",
            "booking confirmed", "trip confirmed", "order confirmed",
            "ride confirmed", "ride is confirmed",
            "ऑर्डर स्वीकार कर लिया गया", "ऑर्डर कन्फर्म हो गया",
            "बुकिंग कन्फर्म हो गई", "राइड कन्फर्म हो गई",
            "ट्रिप कन्फर्म हो गई"
        ).any { t.contains(it) }
    }

    private fun collectVisibleText(node: AccessibilityNodeInfo, out: MutableSet<String>, depth: Int) {
        if (depth > 18 || out.size > 120) return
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
 }it ")}it:") || lower.contains("${'it ")}it ") }
                    ?: continue
                val after = line.substringAfter(label, "").trim().trim(':', '-', '•')
                if (after.length >= 3 && !after.matches(Regex("(?i)^(select|enter|search|location)$"))) return after.take(100)
                val next = lines.getOrNull(i + 1)?.trim()
                if (!next.isNullOrBlank() && next.length >= 3 && !fareRegex.containsMatchIn(next)) return next.take(100)
            }
            return null
        }
        val pickup = valueAfterLabel(pickupLabels) ?: return null
        val drop = valueAfterLabel(dropLabels) ?: return null
        if (pickup.equals(drop, ignoreCase = true)) return null
        return OfferCandidate(pickup, drop, fare)
    }

    private fun supportedRideApp(pkg: String): String? {
        val p = pkg.lowercase(Locale.ROOT)
        if (p.contains("porter")) return "Porter"
        if (p.contains("rapido")) return "Rapido"
        if (p.contains("uber")) return "Uber"
        val label = try {
            packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString().lowercase(Locale.ROOT)
        } catch (_: Exception) { "" }
        return when {
            label.contains("porter") -> "Porter"
            label.contains("rapido") -> "Rapido"
            label.contains("uber") -> "Uber"
            else -> null
        }
    }

    private fun isAcceptanceConfirmation(text: String): Boolean {
        val t = text.lowercase(Locale.ROOT)
        return listOf(
            "your order has been accepted", "order accepted successfully",
            "booking confirmed", "trip confirmed", "order confirmed",
            "ride confirmed", "ride is confirmed",
            "ऑर्डर स्वीकार कर लिया गया", "ऑर्डर कन्फर्म हो गया",
            "बुकिंग कन्फर्म हो गई", "राइड कन्फर्म हो गई",
            "ट्रिप कन्फर्म हो गई"
        ).any { t.contains(it) }
    }

    private fun collectVisibleText(node: AccessibilityNodeInfo, out: MutableSet<String>, depth: Int) {
        if (depth > 18 || out.size > 120) return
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
