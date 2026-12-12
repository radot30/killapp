package com.killone.app.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.killone.app.data.InstalledAppItem
import com.killone.app.ui.theme.AmberWarning
import com.killone.app.ui.theme.CrimsonPrimary
import com.killone.app.ui.theme.EmeraldAccent
import com.killone.app.ui.theme.SlateBorder
import com.killone.app.ui.theme.SlateSurface
import com.killone.app.ui.theme.SlateSurfaceVariant
import com.killone.app.ui.theme.TextPrimary
import com.killone.app.ui.theme.TextSecondary

enum class AppFilter(val label: String) {
    ACTIVE("Aktif"),
    USER("Pengguna"),
    SYSTEM("Sistem"),
    ALL("Semua")
}

@Composable
fun AppListScreen(
    apps: List<InstalledAppItem>,
    whitelistOnly: Boolean,
    onToggleWhitelist: (String) -> Unit,
    onKillSingle: (InstalledAppItem) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(AppFilter.ACTIVE) }

    val filtered = remember(apps, query, selectedFilter, whitelistOnly) {
        apps.filter { app ->
            val matchesWhitelistMode = if (whitelistOnly) app.isWhitelisted else true
            val matchesFilter = if (whitelistOnly) {
                true
            } else {
                when (selectedFilter) {
                    AppFilter.ACTIVE -> app.isRunning
                    AppFilter.USER -> !app.isSystemApp
                    AppFilter.SYSTEM -> app.isSystemApp
                    AppFilter.ALL -> true
                }
            }
            val q = query.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                app.appName.lowercase().contains(q) ||
                app.packageName.lowercase().contains(q)

            matchesWhitelistMode && matchesFilter && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(
            text = if (whitelistOnly) "Daftar Whitelist" else "Daftar Aplikasi",
            color = TextPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = if (whitelistOnly) {
                "Aplikasi di bawah ini tidak akan pernah ditutup paksa."
            } else {
                "Ketuk ikon perisai untuk melindungi aplikasi dari pembersihan."
            },
            color = TextSecondary,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Cari nama atau paket aplikasi...", color = TextSecondary, fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TextSecondary) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Hapus", tint = TextSecondary)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SlateSurface,
                unfocusedContainerColor = SlateSurface,
                focusedBorderColor = EmeraldAccent,
                unfocusedBorderColor = SlateBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            modifier = Modifier.fillMaxWidth()
        )

        if (!whitelistOnly) {
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AppFilter.entries) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter.label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CrimsonPrimary.copy(alpha = 0.22f),
                            selectedLabelColor = TextPrimary,
                            containerColor = SlateSurface,
                            labelColor = TextSecondary
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (whitelistOnly) {
                        "Belum ada aplikasi di Whitelist.\nTambahkan dari tab Aplikasi."
                    } else {
                        "Tidak ada aplikasi yang cocok."
                    },
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.packageName }) { app ->
                    AppItemCard(
                        app = app,
                        onToggleWhitelist = { onToggleWhitelist(app.packageName) },
                        onKillSingle = { onKillSingle(app) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AppItemCard(
    app: InstalledAppItem,
    onToggleWhitelist: () -> Unit,
    onKillSingle: () -> Unit
) {
    val iconBitmap = remember(app.packageName) {
        app.icon?.let { drawableToBitmap(it).asImageBitmap() }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SlateSurface, RoundedCornerShape(16.dp))
            .border(
                1.dp,
                if (app.isWhitelisted) EmeraldAccent.copy(alpha = 0.45f) else SlateBorder,
                RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (iconBitmap != null) {
            Image(
                bitmap = iconBitmap,
                contentDescription = app.appName,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(SlateSurfaceVariant, RoundedCornerShape(10.dp))
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = app.appName,
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = app.packageName,
                color = TextSecondary,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusPill(
                    text = if (app.isRunning) "Aktif" else "Berhenti",
                    color = if (app.isRunning) CrimsonPrimary else TextSecondary
                )
                if (app.isSystemApp) {
                    StatusPill(text = "Sistem", color = AmberWarning)
                }
                if (app.isProtectedCore) {
                    StatusPill(text = "Inti OS", color = EmeraldAccent)
                }
            }
        }

        if (app.isProtectedCore) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = "Dilindungi Sistem",
                tint = TextSecondary,
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .size(20.dp)
            )
        } else {
            IconButton(onClick = onToggleWhitelist) {
                Icon(
                    imageVector = if (app.isWhitelisted) Icons.Rounded.Shield else Icons.Outlined.Shield,
                    contentDescription = "Whitelist",
                    tint = if (app.isWhitelisted) EmeraldAccent else TextSecondary
                )
            }

            if (app.isRunning && !app.isWhitelisted) {
                IconButton(
                    onClick = onKillSingle,
                    modifier = Modifier
                        .size(36.dp)
                        .background(CrimsonPrimary.copy(alpha = 0.16f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PowerSettingsNew,
                        contentDescription = "Tutup Paksa",
                        tint = CrimsonPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusPill(text: String, color: Color) {
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.16f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private fun drawableToBitmap(drawable: Drawable): Bitmap {
    if (drawable is BitmapDrawable && drawable.bitmap != null) {
        return drawable.bitmap
    }
    val width = drawable.intrinsicWidth.coerceAtLeast(64)
    val height = drawable.intrinsicHeight.coerceAtLeast(64)
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bitmap
}
