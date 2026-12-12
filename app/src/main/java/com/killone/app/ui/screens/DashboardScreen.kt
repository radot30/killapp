package com.killone.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.killone.app.data.InstalledAppItem
import com.killone.app.data.KillSessionState
import com.killone.app.data.RamInfo
import com.killone.app.data.UserSettings
import com.killone.app.ui.components.RamGaugeCard
import com.killone.app.ui.theme.AmberWarning
import com.killone.app.ui.theme.CrimsonDark
import com.killone.app.ui.theme.CrimsonPrimary
import com.killone.app.ui.theme.EmeraldAccent
import com.killone.app.ui.theme.SlateBorder
import com.killone.app.ui.theme.SlateSurface
import com.killone.app.ui.theme.SlateSurfaceVariant
import com.killone.app.ui.theme.TextPrimary
import com.killone.app.ui.theme.TextSecondary

@Composable
fun DashboardScreen(
    ramInfo: RamInfo,
    apps: List<InstalledAppItem>,
    settings: UserSettings,
    killSession: KillSessionState,
    isAccessibilityEnabled: Boolean,
    isScanning: Boolean,
    onKillAll: () -> Unit,
    onCancelKill: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onToggleSystemApps: (Boolean) -> Unit,
    onToggleAutoReturn: (Boolean) -> Unit,
    onRefresh: () -> Unit
) {
    val targetApps = apps.filter { app ->
        app.isRunning &&
            !app.isWhitelisted &&
            !app.isProtectedCore &&
            (settings.includeSystemApps || !app.isSystemApp)
    }

    val whitelistedCount = apps.count { it.isWhitelisted }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "KillOne",
                    color = TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isAccessibilityEnabled) {
                        "Layanan Aksesibilitas Aktif"
                    } else {
                        "Layanan Aksesibilitas Belum Aktif"
                    },
                    color = if (isAccessibilityEnabled) EmeraldAccent else AmberWarning,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            IconButton(
                onClick = onRefresh,
                modifier = Modifier
                    .background(SlateSurface, CircleShape)
                    .border(1.dp, SlateBorder, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Segarkan",
                    tint = TextPrimary
                )
            }
        }

        if (!isAccessibilityEnabled) {
            AccessibilitySetupCard(onOpenSettings = onOpenAccessibilitySettings)
        }

        RamGaugeCard(ramInfo = ramInfo)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlateSurface, RoundedCornerShape(24.dp))
                .border(1.dp, SlateBorder, RoundedCornerShape(24.dp))
                .padding(vertical = 24.dp, horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(136.dp)
                        .clip(CircleShape)
                        .background(
                            brush = if (killSession.isRunning) {
                                Brush.radialGradient(listOf(AmberWarning, Color(0xFF92400E)))
                            } else if (targetApps.isEmpty()) {
                                Brush.radialGradient(listOf(EmeraldAccent, Color(0xFF065F46)))
                            } else {
                                Brush.radialGradient(listOf(CrimsonPrimary, CrimsonDark))
                            }
                        )
                        .border(4.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                        .clickable {
                            if (killSession.isRunning) onCancelKill() else onKillAll()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = if (killSession.isRunning) {
                                Icons.Rounded.Close
                            } else {
                                Icons.Rounded.PowerSettingsNew
                            },
                            contentDescription = "Tutup Paksa Semua",
                            tint = Color.White,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = when {
                                killSession.isRunning -> "BATAL"
                                targetApps.isEmpty() -> "BERSIH"
                                else -> "TUTUP SEMUA"
                            },
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                    }
                }

                if (killSession.isRunning) {
                    val progress = if (killSession.totalTargets > 0) {
                        killSession.processedCount.toFloat() / killSession.totalTargets.toFloat()
                    } else 0f

                    Text(
                        text = killSession.statusMessage,
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = AmberWarning,
                        trackColor = SlateSurfaceVariant
                    )
                } else {
                    Text(
                        text = when {
                            isScanning -> "Memindai aplikasi aktif..."
                            targetApps.isEmpty() -> "Tidak ada aplikasi latar belakang yang perlu ditutup"
                            else -> "${targetApps.size} aplikasi siap ditutup paksa"
                        },
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )

                    if (killSession.statusMessage.isNotEmpty()) {
                        Text(
                            text = killSession.statusMessage,
                            color = EmeraldAccent,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MiniStatChip(
                        icon = Icons.Rounded.Memory,
                        label = "Target Aktif",
                        value = "${targetApps.size}",
                        tint = CrimsonPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    MiniStatChip(
                        icon = Icons.Rounded.Shield,
                        label = "Whitelist",
                        value = "$whitelistedCount",
                        tint = EmeraldAccent,
                        modifier = Modifier.weight(1f)
                    )
                    MiniStatChip(
                        icon = Icons.Rounded.CheckCircle,
                        label = "Terakhir",
                        value = "${settings.lastKilledCount} app",
                        tint = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlateSurface, RoundedCornerShape(20.dp))
                .border(1.dp, SlateBorder, RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Pengaturan Pembersihan",
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )

            SettingSwitchRow(
                title = "Sertakan Aplikasi Sistem",
                subtitle = "Menutup aplikasi bawaan non-inti (SystemUI & Launcher tetap dilindungi)",
                checked = settings.includeSystemApps,
                onCheckedChange = onToggleSystemApps
            )

            SettingSwitchRow(
                title = "Kembali ke KillOne setelah selesai",
                subtitle = "Otomatis kembali ke layar utama KillOne saat semua aplikasi selesai ditutup",
                checked = settings.autoReturnToApp,
                onCheckedChange = onToggleAutoReturn
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlateSurfaceVariant.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                .border(1.dp, SlateBorder, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.AccessibilityNew,
                contentDescription = null,
                tint = EmeraldAccent,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Tips: Tambahkan ubin Quick Settings \"KillOne\" di panel notifikasi atau Widget layar utama untuk pembersihan 1 ketukan kapan saja.",
                color = TextSecondary,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun AccessibilitySetupCard(onOpenSettings: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF2D1B06), RoundedCornerShape(18.dp))
            .border(1.dp, AmberWarning.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = AmberWarning,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Izin Aksesibilitas Diperlukan",
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = "Aktifkan \"KillOne Auto Force-Stop\" di menu Aksesibilitas agar aplikasi dapat menekan Paksa Berhenti secara otomatis. Pada Android 13+/ColorOS, izinkan \"Setelan terbatas\" di Info Aplikasi KillOne jika opsi terkunci.",
            color = TextSecondary,
            fontSize = 12.sp,
            lineHeight = 18.sp
        )

        Button(
            onClick = onOpenSettings,
            colors = ButtonDefaults.buttonColors(containerColor = AmberWarning, contentColor = Color.Black),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Buka Pengaturan Aksesibilitas", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun MiniStatChip(
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(SlateSurfaceVariant, RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Text(text = label, color = TextSecondary, fontSize = 11.sp)
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(text = subtitle, color = TextSecondary, fontSize = 12.sp, lineHeight = 16.sp)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = EmeraldAccent,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = SlateSurfaceVariant
            )
        )
    }
}
