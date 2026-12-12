package com.killone.app.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.killone.app.data.KillPhase

class KillAccessibilityService : AccessibilityService() {

    private var lastActionTimestamp = 0L

    companion object {
        // ID tombol Force Stop pada AOSP, ColorOS (Oppo/Realme), Samsung One UI, Xiaomi HyperOS/MIUI
        private val FORCE_STOP_VIEW_IDS = listOf(
            "com.android.settings:id/force_stop_button",
            "com.android.settings:id/right_button",
            "com.android.settings:id/button2",
            "com.oplus.settings:id/force_stop_button",
            "com.coloros.settings:id/force_stop_button",
            "com.miui.securitycenter:id/am_force_stop"
        )

        // Label teks tombol Force Stop (Bahasa Indonesia & Inggris)
        private val FORCE_STOP_KEYWORDS = listOf(
            "paksa berhenti",
            "hentikan paksa",
            "berhenti paksa",
            "force stop"
        )

        // ID tombol konfirmasi dialog
        private val CONFIRM_VIEW_IDS = listOf(
            "android:id/button1",
            "com.android.settings:id/button1",
            "com.oplus.settings:id/button1",
            "com.coloros.settings:id/button1"
        )

        // Label tombol konfirmasi dialog (Bahasa Indonesia & Inggris)
        private val CONFIRM_KEYWORDS = listOf(
            "paksa berhenti",
            "hentikan paksa",
            "force stop",
            "ok",
            "ya",
            "yes",
            "hentikan",
            "konfirmasi"
        )

        private val CANCEL_KEYWORDS = listOf(
            "batal",
            "cancel",
            "tidak"
        )
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val state = KillEngineController.sessionState.value
        if (!state.isRunning) return

        val now = System.currentTimeMillis()
        if (now - lastActionTimestamp < 220L) return

        val root = rootInActiveWindow ?: return

        when (state.phase) {
            KillPhase.CLICKING_FORCE_STOP -> handleForceStopScreen(root)
            KillPhase.CONFIRMING_DIALOG -> handleConfirmDialog(root)
            else -> Unit
        }
    }

    private fun handleForceStopScreen(root: AccessibilityNodeInfo) {
        val targetNode = findNodeByIds(root, FORCE_STOP_VIEW_IDS)
            ?: findNodeByKeywords(root, FORCE_STOP_KEYWORDS)
            ?: return

        // Jika tombol Paksa Berhenti ditemukan tapi nonaktif (disabled), aplikasi sudah berhenti
        if (!targetNode.isEnabled) {
            if (KillEngineController.getCurrentStepAgeMs() >= 350L) {
                lastActionTimestamp = System.currentTimeMillis()
                KillEngineController.onCurrentAppAlreadyStopped()
            }
            return
        }

        if (clickNodeOrParent(targetNode)) {
            lastActionTimestamp = System.currentTimeMillis()
            KillEngineController.onForceStopClicked()
        }
    }

    private fun handleConfirmDialog(root: AccessibilityNodeInfo) {
        // Prioritas 1: ID tombol konfirmasi standar AlertDialog (android:id/button1, dll.)
        val byId = findNodeByIds(root, CONFIRM_VIEW_IDS)
        if (byId != null && byId.isEnabled && clickNodeOrParent(byId)) {
            lastActionTimestamp = System.currentTimeMillis()
            KillEngineController.onCurrentAppConfirmedClosed()
            return
        }

        // Prioritas 2: Fallback pencarian teks (wajib ada tombol Batal/Cancel di jendela yang sama
        // agar tidak salah mengklik ulang tombol Paksa Berhenti di layar Info Aplikasi sebelum dialog muncul)
        if (!hasCancelButton(root)) return

        val confirmNode = findConfirmButtonByKeywords(root) ?: return
        if (confirmNode.isEnabled && clickNodeOrParent(confirmNode)) {
            lastActionTimestamp = System.currentTimeMillis()
            KillEngineController.onCurrentAppConfirmedClosed()
        }
    }

    private fun hasCancelButton(root: AccessibilityNodeInfo): Boolean {
        if (!root.findAccessibilityNodeInfosByViewId("android:id/button2").isNullOrEmpty()) {
            return true
        }
        return findNodeByKeywords(root, CANCEL_KEYWORDS) != null
    }

    private fun findNodeByIds(root: AccessibilityNodeInfo, ids: List<String>): AccessibilityNodeInfo? {
        for (id in ids) {
            val nodes = root.findAccessibilityNodeInfosByViewId(id)
            if (!nodes.isNullOrEmpty()) {
                val match = nodes.firstOrNull { node ->
                    val text = extractNodeLabel(node)
                    id.contains("force_stop") ||
                        id.contains("button1") ||
                        FORCE_STOP_KEYWORDS.any { kw -> text.contains(kw) }
                }
                if (match != null) return match
            }
        }
        return null
    }

    private fun findNodeByKeywords(
        node: AccessibilityNodeInfo,
        keywords: List<String>
    ): AccessibilityNodeInfo? {
        val label = extractNodeLabel(node)
        if (label.isNotEmpty() && keywords.any { label == it || label.contains(it) }) {
            return node
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = findNodeByKeywords(child, keywords)
            if (found != null) return found
        }
        return null
    }

    private fun findConfirmButtonByKeywords(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        val label = extractNodeLabel(node)
        val className = node.className?.toString().orEmpty()
        val isButtonLike = className.contains("Button", ignoreCase = true) || node.isClickable

        if (isButtonLike && label.isNotEmpty()) {
            if (CANCEL_KEYWORDS.any { label.contains(it) }) return null
            if (CONFIRM_KEYWORDS.any { kw -> label == kw || label.contains(kw) }) {
                return node
            }
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = findConfirmButtonByKeywords(child)
            if (found != null) return found
        }
        return null
    }

    private fun extractNodeLabel(node: AccessibilityNodeInfo): String {
        val text = node.text?.toString()?.trim()?.lowercase().orEmpty()
        if (text.isNotEmpty()) return text
        return node.contentDescription?.toString()?.trim()?.lowercase().orEmpty()
    }

    private fun clickNodeOrParent(node: AccessibilityNodeInfo): Boolean {
        var current: AccessibilityNodeInfo? = node
        var depth = 0
        while (current != null && depth < 5) {
            if (current.isClickable && current.isEnabled) {
                return current.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            }
            current = current.parent
            depth++
        }
        return node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }

    override fun onInterrupt() {
        KillEngineController.cancelSession()
    }
}
