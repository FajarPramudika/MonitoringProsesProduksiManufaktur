package com.example.monitoringprosesproduksimanufaktur.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PrecisionManufacturing
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.monitoringprosesproduksimanufaktur.domain.enums.LineStatus
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Error
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Info
import com.example.monitoringprosesproduksimanufaktur.ui.theme.MonitoringTheme
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Outline
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Success
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Surface
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextPrimary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextSecondary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Warning
import com.example.monitoringprosesproduksimanufaktur.util.Formatter

@Composable
fun LineCard(
    lineName: String,
    target: Int,
    actual: Int,
    gap: Int,
    achievement: Double,
    status: LineStatus,
    problemCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    totalMachines: Int = 10
) {
    val progressColor = when (status) {
        LineStatus.ACHIEVED -> Success
        LineStatus.ON_PROGRESS -> Info
        LineStatus.BEHIND_TARGET -> Error
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
        border = BorderStroke(1.dp, Outline),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header: Line Title & StatusBadge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = lineName,
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                StatusBadge(status = status)
            }

            // Progress bar and achievement percentage
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LinearProgressIndicator(
                    progress = { (achievement / 100.0).toFloat().coerceIn(0f, 1f) },
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = progressColor,
                    trackColor = Outline,
                    strokeCap = StrokeCap.Round
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = Formatter.formatPercent(achievement),
                    color = progressColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // 3 columns: Target, Actual, Gap
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Target", fontSize = 11.sp, color = TextSecondary)
                    Text(
                        text = Formatter.formatNumber(target),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
                Column {
                    Text(text = "Aktual", fontSize = 11.sp, color = TextSecondary)
                    Text(
                        text = Formatter.formatNumber(actual),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
                Column {
                    Text(text = "Gap", fontSize = 11.sp, color = TextSecondary)
                    Text(
                        text = (if (gap > 0) "+${Formatter.formatNumber(gap)}" else Formatter.formatNumber(gap)),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (gap < 0) Error else TextPrimary
                    )
                }
            }

            HorizontalDivider(thickness = 0.5.dp, color = Outline)

            // Bottom machine and problem summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.PrecisionManufacturing,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$totalMachines Mesin",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (problemCount > 0) {
                        Icon(
                            imageVector = Icons.Outlined.Warning,
                            contentDescription = null,
                            tint = Warning,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$problemCount bermasalah",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Warning
                        )
                    } else {
                        Text(
                            text = "0 bermasalah",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LineCardPreview() {
    MonitoringTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            LineCard(
                lineName = "Line 01",
                target = 1000,
                actual = 1020,
                gap = 20,
                achievement = 102.0,
                status = LineStatus.ACHIEVED,
                problemCount = 0,
                onClick = {}
            )
            Spacer(modifier = Modifier.height(12.dp))
            LineCard(
                lineName = "Line 02",
                target = 1000,
                actual = 820,
                gap = -180,
                achievement = 82.0,
                status = LineStatus.ON_PROGRESS,
                problemCount = 2,
                onClick = {}
            )
        }
    }
}
