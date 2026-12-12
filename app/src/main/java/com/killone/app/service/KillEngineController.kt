package com.killone.app.service

import android.app.ActivityManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import com.killone.app.KillOneApp
import com.killone.app.MainActivity
import com.killone.app.data.InstalledAppItem
import com.killone.app.data.KillPhase
import com.killone.app.data.KillSessionState
import com.killone.app.system.AppScanner
import com.killone.app.system.RamMonitor
import com.killone.app.widget.KillWidgetProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

object KillEngineController {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _sessionState = MutableStateFlow(KillSessionState())
    val sessionState: StateFlow<KillSessionState> = _sessionState.asStateFlow()

    private val queue = ArrayDeque<InstalledAppItem>()
    private var watchdogJob: Job? = null
    private var activeContext: Context? = null
    private var autoReturnToApp: Boolean = true
    private var currentStepStartedAt: Long = 0L

    fun isAccessibilityEnabled(context: Context): Boolean {
        val expectedComponent = ComponentName(context, KillAccessibilityService::class.java)
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        return enabledServices.split(':').any { entry ->
            val component = ComponentName.unflattenFromString(entry)
            component != null && component == expectedComponent
        }
    }

    fun openAccessibilitySettings(context: Context) {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun startKillAll(context: Context, singleTarget: InstalledAppItem? = null) {
        val appContext = context.applicationContext
        if (_sessionState.value.isRunning) return

        if (!isAccessibilityEnabled(appContext)) {
            _sessionState.value = KillSessionState(
                isRunning = false,
                phase = KillPhase.IDLE,
                statusMessage = "Aktifkan Layanan Aksesibilitas KillOne terlebih dahulu."
            )
            openAccessibilitySettings(appContext)
            return
        }

        scope.launch {
            val repo = (appContext as KillOneApp).preferencesRepository
            val settings = repo.getSettingsSnapshot()
            autoReturnToApp = settings.autoReturnToApp

            val targets = if (singleTarget != null) {
                listOf(singleTarget)
            } else {
                AppScanner.getKillableTargets(
                    context = appContext,
                    whitelist = settings.whitelist,
                    includeSystemApps = settings.includeSystemApps
                )
            }

            if (targets.isEmpty()) {
                _sessionState.value = KillSessionState(
                    isRunning = false,
                    phase = KillPhase.COMPLETED,
                    statusMessage = "Semua aplikasi latar belakang sudah dalam keadaan berhenti."
                )
                return@launch
            }

            val am = appContext.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            targets.forEach {
                try {
                    am.killBackgroundProcesses(it.packageName)
                } catch (_: Exception) {
                }
            }

            val ramBefore = RamMonitor.getRamInfo(appContext).availableMb
            activeContext = appContext
            queue.clear()
            queue.addAll(targets)

            _sessionState.value = KillSessionState(
                isRunning = true,
                phase = KillPhase.OPENING_APP_INFO,
                totalTargets = targets.size,
                processedCount = 0,
                closedCount = 0,
                skippedCount = 0,
                ramBeforeMb = ramBefore,
                statusMessage = "Memulai penutupan ${targets.size} aplikasi..."
            )

            processNextTarget()
        }
    }

    fun cancelSession() {
        watchdogJob?.cancel()
        queue.clear()
        val state = _sessionState.value
        if (!state.isRunning) return

        _sessionState.update {
            it.copy(
                isRunning = false,
                phase = KillPhase.CANCELLED,
                statusMessage = "Dihentikan (${it.closedCount} aplikasi ditutup)."
            )
        }
        returnToAppIfNeeded()
    }

    fun onForceStopClicked() {
        if (!_sessionState.value.isRunning) return
        _sessionState.update {
            it.copy(
                phase = KillPhase.CONFIRMING_DIALOG,
                statusMessage = "Mengonfirmasi Paksa Berhenti: ${it.currentAppName}"
            )
        }
        restartWatchdog(timeoutMs = 2200L)
    }

    fun onCurrentAppConfirmedClosed() {
        if (!_sessionState.value.isRunning) return
        watchdogJob?.cancel()
        _sessionState.update {
            it.copy(
                processedCount = it.processedCount + 1,
                closedCount = it.closedCount + 1
            )
        }
        scope.launch {
            delay(220L)
            processNextTarget()
        }
    }

    fun onCurrentAppAlreadyStopped() {
        if (!_sessionState.value.isRunning) return
        watchdogJob?.cancel()
        _sessionState.update {
            it.copy(
                processedCount = it.processedCount + 1,
                skippedCount = it.skippedCount + 1
            )
        }
        scope.launch {
            delay(160L)
            processNextTarget()
        }
    }

    private fun processNextTarget() {
        watchdogJob?.cancel()
        val ctx = activeContext ?: return

        if (queue.isEmpty()) {
            finishSession()
            return
        }

        val nextApp = queue.removeFirst()
        currentStepStartedAt = System.currentTimeMillis()

        _sessionState.update {
            it.copy(
                phase = KillPhase.CLICKING_FORCE_STOP,
                currentAppName = nextApp.appName,
                currentPackageName = nextApp.packageName,
                statusMessage = "Menutup ${it.processedCount + 1}/${it.totalTargets}: ${nextApp.appName}"
            )
        }

        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", nextApp.packageName, null)
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_NO_HISTORY or
                        Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP
                )
            }
            ctx.startActivity(intent)
            restartWatchdog(timeoutMs = 2800L)
        } catch (_: Exception) {
            onCurrentAppAlreadyStopped()
        }
    }

    private fun restartWatchdog(timeoutMs: Long) {
        watchdogJob?.cancel()
        watchdogJob = scope.launch {
            delay(timeoutMs)
            if (_sessionState.value.isRunning) {
                onCurrentAppAlreadyStopped()
            }
        }
    }

    private fun finishSession() {
        val ctx = activeContext ?: return
        val ramAfter = RamMonitor.getRamInfo(ctx).availableMb
        val current = _sessionState.value
        val freedMb = (ramAfter - current.ramBeforeMb).coerceAtLeast(0L)

        _sessionState.update {
            it.copy(
                isRunning = false,
                phase = KillPhase.COMPLETED,
                ramFreedMb = freedMb,
                currentAppName = "",
                currentPackageName = "",
                statusMessage = "Selesai! ${it.closedCount} aplikasi ditutup paksa (${freedMb} MB RAM bebas)."
            )
        }

        scope.launch {
            val repo = (ctx as KillOneApp).preferencesRepository
            repo.saveLastKillResult(current.closedCount, freedMb)
            KillWidgetProvider.requestUpdateAll(ctx)
        }

        returnToAppIfNeeded()
    }

    private fun returnToAppIfNeeded() {
        val ctx = activeContext ?: return
        if (autoReturnToApp) {
            try {
                val intent = Intent(ctx, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                }
                ctx.startActivity(intent)
            } catch (_: Exception) {
            }
        }
    }

    fun getCurrentStepAgeMs(): Long = System.currentTimeMillis() - currentStepStartedAt
}
