package com.bebo.autoskip.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.bebo.autoskip.data.PrefsManager

class AutoSkipAccessibilityService : AccessibilityService() {

    private lateinit var prefs: PrefsManager
    private val handler = Handler(Looper.getMainLooper())
    private var lastActionTime = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        prefs = PrefsManager(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!::prefs.isInitialized) prefs = PrefsManager(this)
        if (!prefs.applyAllApps) return

        val pkg = event?.packageName?.toString()?.lowercase() ?: ""
        if (pkg == packageName.lowercase()) return

        val delayMs = (prefs.skipDelaySeconds * 1000L).toLong().coerceIn(400L, 5000L)
        val now = System.currentTimeMillis()
        if (now - lastActionTime < delayMs) return

        val root = rootInActiveWindow ?: return
        val targets = collectTargetKeywords(pkg)

        val matchedNode = findMatchingNode(root, targets)
        if (matchedNode != null) {
            lastActionTime = now
            handler.postDelayed({
                if (performNodeClick(matchedNode)) {
                    prefs.incrementSkippedCount()
                }
            }, delayMs)
            return
        }

        if (prefs.cornerGesturesEnabled && shouldTapCorner(pkg)) {
            lastActionTime = now
            val metrics = resources.displayMetrics
            val tapX = metrics.widthPixels * 0.92f
            val tapY = metrics.heightPixels * 0.08f
            handler.postDelayed({
                tapAtCoordinates(tapX, tapY)
                prefs.incrementSkippedCount()
            }, delayMs)
        }
    }

    private fun collectTargetKeywords(pkg: String): List<String> {
        val list = mutableListOf<String>()

        prefs.customTexts.split(",")
            .map { it.trim().lowercase() }
            .filter { it.isNotEmpty() }
            .forEach { list.add(it) }

        val isYoutube = pkg.contains("youtube")
        val isMeta = pkg.contains("facebook") || pkg.contains("instagram")
        val isTiktok = pkg.contains("tiktok") || pkg.contains("zhiliaoapp")
        val isSnapOrX = pkg.contains("snapchat") || pkg.contains("twitter") || pkg == "com.x.android"

        if (isYoutube && prefs.isPlatformEnabled("youtube")) {
            list.addAll(listOf("تخطي", "تخطي الإعلان", "تخطي الإعلانات", "skip", "skip ad", "skip ads"))
        } else if (isMeta && prefs.isPlatformEnabled("meta")) {
            list.addAll(listOf("تخطي", "تخطي الإعلان", "skip ad", "skip"))
        } else if (isTiktok && prefs.isPlatformEnabled("tiktok")) {
            list.addAll(listOf("تخطي", "skip"))
        } else if (isSnapOrX && prefs.isPlatformEnabled("snap_x")) {
            list.addAll(listOf("تخطي", "skip", "close", "إغلاق"))
        } else if (prefs.isPlatformEnabled("ads_sdks")) {
            list.addAll(listOf("تخطي", "skip", "skip video", "close", "إغلاق"))
        }

        if (prefs.isPlatformEnabled("popups")) {
            list.addAll(listOf("موافق", "قبول", "accept", "agree", "allow all", "السماح للكل"))
        }

        return list.distinct()
    }

    private fun findMatchingNode(node: AccessibilityNodeInfo?, keywords: List<String>): AccessibilityNodeInfo? {
        if (node == null) return null
        val txt = node.text?.toString()?.trim()?.lowercase() ?: ""
        val desc = node.contentDescription?.toString()?.trim()?.lowercase() ?: ""

        if (txt.isNotEmpty() || desc.isNotEmpty()) {
            for (kw in keywords) {
                if (txt == kw || desc == kw || txt.contains(kw) || desc.contains(kw)) {
                    if (txt.length <= 32 || desc.length <= 32) {
                        return node
                    }
                }
            }
        }

        for (i in 0 until node.childCount) {
            val found = findMatchingNode(node.getChild(i), keywords)
            if (found != null) return found
        }
        return null
    }

    private fun performNodeClick(node: AccessibilityNodeInfo): Boolean {
        var current: AccessibilityNodeInfo? = node
        while (current != null) {
            if (current.isClickable) {
                return current.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            }
            current = current.parent
        }
        val rect = Rect()
        node.getBoundsInScreen(rect)
        if (!rect.isEmpty) {
            tapAtCoordinates(rect.exactCenterX(), rect.exactCenterY())
            return true
        }
        return false
    }

    private fun shouldTapCorner(pkg: String): Boolean {
        val isAdSdkPackage = !pkg.contains("launcher") && !pkg.contains("systemui")
        if (!isAdSdkPackage) return false
        return (prefs.isPlatformEnabled("ads_sdks") || prefs.isPlatformEnabled("tiktok") || prefs.isPlatformEnabled("snap_x"))
    }

    private fun tapAtCoordinates(x: Float, y: Float) {
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0L, 60L))
            .build()
        dispatchGesture(gesture, null, null)
    }

    override fun onInterrupt() {}
}
