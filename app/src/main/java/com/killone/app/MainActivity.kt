package com.killone.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.killone.app.ui.MainViewModel
import com.killone.app.ui.screens.AppListScreen
import com.killone.app.ui.screens.DashboardScreen
import com.killone.app.ui.theme.CrimsonPrimary
import com.killone.app.ui.theme.KillOneTheme
import com.killone.app.ui.theme.SlateBg
import com.killone.app.ui.theme.SlateSurface
import com.killone.app.ui.theme.TextPrimary
import com.killone.app.ui.theme.TextSecondary

private data class NavTab(val label: String, val icon: ImageVector)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KillOneTheme {
                KillOneRoot()
            }
        }
    }
}

@Composable
private fun KillOneRoot(viewModel: MainViewModel = viewModel()) {
    val ramInfo by viewModel.ramInfo.collectAsStateWithLifecycle()
    val apps by viewModel.apps.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val killSession by viewModel.killSession.collectAsStateWithLifecycle()
    val isAccessibilityEnabled by viewModel.isAccessibilityEnabled.collectAsStateWithLifecycle()
    val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshStatusAndApps()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf(
        NavTab("Beranda", Icons.Rounded.Dashboard),
        NavTab("Aplikasi", Icons.Rounded.Apps),
        NavTab("Whitelist", Icons.Rounded.Shield)
    )

    Scaffold(
        containerColor = SlateBg,
        bottomBar = {
            NavigationBar(containerColor = SlateSurface) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = TextPrimary,
                            selectedTextColor = TextPrimary,
                            indicatorColor = CrimsonPrimary.copy(alpha = 0.25f),
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> DashboardScreen(
                    ramInfo = ramInfo,
                    apps = apps,
                    settings = settings,
                    killSession = killSession,
                    isAccessibilityEnabled = isAccessibilityEnabled,
                    isScanning = isScanning,
                    onKillAll = viewModel::startKillAll,
                    onCancelKill = viewModel::cancelKill,
                    onOpenAccessibilitySettings = viewModel::openAccessibilitySettings,
                    onToggleSystemApps = viewModel::setIncludeSystemApps,
                    onToggleAutoReturn = viewModel::setAutoReturnToApp,
                    onRefresh = viewModel::refreshStatusAndApps
                )
                1 -> AppListScreen(
                    apps = apps,
                    whitelistOnly = false,
                    onToggleWhitelist = viewModel::toggleWhitelist,
                    onKillSingle = viewModel::killSingleApp
                )
                2 -> AppListScreen(
                    apps = apps,
                    whitelistOnly = true,
                    onToggleWhitelist = viewModel::toggleWhitelist,
                    onKillSingle = viewModel::killSingleApp
                )
            }
        }
    }
}
