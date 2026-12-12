package com.killone.app.data

import android.graphics.drawable.Drawable

data class InstalledAppItem(
    val packageName: String,
    val appName: String,
    val isSystemApp: Boolean,
    val isRunning: Boolean,
    val isWhitelisted: Boolean,
    val isProtectedCore: Boolean,
    val icon: Drawable? = null
)

data class RamInfo(
    val totalMb: Long = 0L,
    val availableMb: Long = 0L,
    val usedMb: Long = 0L,
    val usedPercent: Float = 0f,
    val isLowMemory: Boolean = false
)

data class UserSettings(
    val whitelist: Set<String> = emptySet(),
    val includeSystemApps: Boolean = false,
    val autoReturnToApp: Boolean = true,
    val lastKilledCount: Int = 0,
    val lastFreedRamMb: Long = 0L,
    val lastKillTimestamp: Long = 0L
)

enum class KillPhase {
    IDLE,
    OPENING_APP_INFO,
    CLICKING_FORCE_STOP,
    CONFIRMING_DIALOG,
    COMPLETED,
    CANCELLED
}

data class KillSessionState(
    val isRunning: Boolean = false,
    val phase: KillPhase = KillPhase.IDLE,
    val totalTargets: Int = 0,
    val processedCount: Int = 0,
    val closedCount: Int = 0,
    val skippedCount: Int = 0,
    val currentAppName: String = "",
    val currentPackageName: String = "",
    val ramBeforeMb: Long = 0L,
    val ramFreedMb: Long = 0L,
    val statusMessage: String = ""
)
