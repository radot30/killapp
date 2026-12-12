package com.killone.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.killone.app.KillOneApp
import com.killone.app.data.InstalledAppItem
import com.killone.app.data.KillSessionState
import com.killone.app.data.RamInfo
import com.killone.app.data.UserSettings
import com.killone.app.service.KillEngineController
import com.killone.app.system.AppScanner
import com.killone.app.system.RamMonitor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = (application as KillOneApp).preferencesRepository

    val settings: StateFlow<UserSettings> = repo.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserSettings()
    )

    val killSession: StateFlow<KillSessionState> = KillEngineController.sessionState

    private val _ramInfo = MutableStateFlow(RamMonitor.getRamInfo(application))
    val ramInfo: StateFlow<RamInfo> = _ramInfo.asStateFlow()

    private val _apps = MutableStateFlow<List<InstalledAppItem>>(emptyList())
    val apps: StateFlow<List<InstalledAppItem>> = _apps.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _isAccessibilityEnabled = MutableStateFlow(false)
    val isAccessibilityEnabled: StateFlow<Boolean> = _isAccessibilityEnabled.asStateFlow()

    init {
        refreshStatusAndApps()
        startRamPolling()
        observeSettingsForRefresh()
    }

    private fun startRamPolling() {
        viewModelScope.launch {
            while (isActive) {
                _ramInfo.value = RamMonitor.getRamInfo(getApplication())
                _isAccessibilityEnabled.value =
                    KillEngineController.isAccessibilityEnabled(getApplication())
                delay(2000L)
            }
        }
    }

    private fun observeSettingsForRefresh() {
        viewModelScope.launch {
            repo.settingsFlow.collect { currentSettings ->
                val whitelist = currentSettings.whitelist
                _apps.value = _apps.value.map { item ->
                    item.copy(isWhitelisted = whitelist.contains(item.packageName))
                }
            }
        }
    }

    fun refreshStatusAndApps() {
        viewModelScope.launch {
            _isAccessibilityEnabled.value =
                KillEngineController.isAccessibilityEnabled(getApplication())
            _ramInfo.value = RamMonitor.getRamInfo(getApplication())
            _isScanning.value = true

            val currentWhitelist = repo.getSettingsSnapshot().whitelist
            val scanned = withContext(Dispatchers.IO) {
                AppScanner.scanInstalledApps(
                    context = getApplication(),
                    whitelist = currentWhitelist,
                    includeIcons = true
                )
            }
            _apps.value = scanned
            _isScanning.value = false
        }
    }

    fun toggleWhitelist(packageName: String) {
        viewModelScope.launch {
            repo.toggleWhitelist(packageName)
        }
    }

    fun setIncludeSystemApps(enabled: Boolean) {
        viewModelScope.launch {
            repo.setIncludeSystemApps(enabled)
        }
    }

    fun setAutoReturnToApp(enabled: Boolean) {
        viewModelScope.launch {
            repo.setAutoReturnToApp(enabled)
        }
    }

    fun startKillAll() {
        KillEngineController.startKillAll(getApplication())
    }

    fun killSingleApp(app: InstalledAppItem) {
        KillEngineController.startKillAll(getApplication(), singleTarget = app)
    }

    fun cancelKill() {
        KillEngineController.cancelSession()
    }

    fun openAccessibilitySettings() {
        KillEngineController.openAccessibilitySettings(getApplication())
    }
}
