package com.killone.app.system

import android.app.ActivityManager
import android.content.Context
import com.killone.app.data.RamInfo

object RamMonitor {

    fun getRamInfo(context: Context): RamInfo {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)

        val totalMb = memInfo.totalMem / (1024L * 1024L)
        val availMb = memInfo.availMem / (1024L * 1024L)
        val usedMb = (totalMb - availMb).coerceAtLeast(0L)
        val usedPercent = if (totalMb > 0L) {
            (usedMb.toFloat() / totalMb.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }

        return RamInfo(
            totalMb = totalMb,
            availableMb = availMb,
            usedMb = usedMb,
            usedPercent = usedPercent,
            isLowMemory = memInfo.lowMemory
        )
    }

    fun formatMb(mb: Long): String {
        return if (mb >= 1024L) {
            String.format("%.2f GB", mb / 1024.0)
        } else {
            "$mb MB"
        }
    }
}
