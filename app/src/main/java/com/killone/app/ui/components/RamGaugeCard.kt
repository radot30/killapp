package com.killone.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.killone.app.data.RamInfo
import com.killone.app.system.RamMonitor
import com.killone.app.ui.theme.AmberWarning
import com.killone.app.ui.theme.CrimsonPrimary
import com.killone.app.ui.theme.EmeraldAccent
import com.killone.app.ui.theme.SlateBorder
import com.killone.app.ui.theme.SlateSurface
import com.killone.app.ui.theme.SlateSurfaceVariant
import com.killone.app.ui.theme.TextPrimary
import com.killone.app.ui.theme.TextSecondary

@Composable
fun RamGaugeCard(
    ramInfo: RamInfo,
    modifier: Modifier = Modifier
) {
    val animatedPercent by animateFloatAsState(
        targetValue = ramInfo.usedPercent,
        animationSpec = tween(durationMillis = 600),
        label = "ramPercent"
    )

    val gaugeColor = when {
        animatedPercent >= 0.82f -> CrimsonPrimary
        animatedPercent >= 0.65f -> AmberWarning
        else -> EmeraldAccent
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(SlateSurface, RoundedCornerShape(20.dp))
            .border(1.dp, SlateBorder, RoundedCornerShape(20.dp))
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(104.dp)
        ) {
            Canvas(modifier = Modifier.size(104.dp)) {
                val strokeWidth = 10.dp.toPx()
                val inset = strokeWidth / 2f
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)

                drawArc(
                    color = SlateSurfaceVariant,
                    startAngle = 135f,
                    sweepAngle = 270f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                drawArc(
                    color = gaugeColor,
                    startAngle = 135f,
                    sweepAngle = 270f * animatedPercent,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${(animatedPercent * 100).toInt()}%",
                    color = TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "RAM",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.width(20.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (ramInfo.isLowMemory) "Memori Kritis" else "Monitor Memori",
                color = if (ramInfo.isLowMemory) CrimsonPrimary else TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )

            RamMetricRow("Terpakai", RamMonitor.formatMb(ramInfo.usedMb), gaugeColor)
            RamMetricRow("Tersedia", RamMonitor.formatMb(ramInfo.availableMb), EmeraldAccent)
            RamMetricRow("Total RAM", RamMonitor.formatMb(ramInfo.totalMb), TextSecondary)
        }
    }
}

@Composable
private fun RamMetricRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = TextSecondary, fontSize = 13.sp)
        Text(
            text = value,
            color = valueColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
