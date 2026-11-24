package com.example.monitoringprosesproduksimanufaktur.ui.components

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
import androidx.compose.material.icons.automirrored.outlined.ArrowForwardIos
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Error
import com.example.monitoringprosesproduksimanufaktur.ui.theme.ErrorContainer
import com.example.monitoringprosesproduksimanufaktur.ui.theme.MonitoringTheme
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Outline
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Success
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Surface
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextPrimary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextSecondary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Warning
import com.example.monitoringprosesproduksimanufaktur.util.Formatter

@Composable
fun LineRow(
    lineName: String,
    actual: Int,
    target: Int,
    achievement: Double,
    problemCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val percentColor = when {
        achievement >= 100.0 -> Success
        achievement >= 85.0 -> Warning
        else -> Error
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Surface)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = lineName,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Aktual: ${Formatter.formatNumber(actual)} / ${Formatter.formatNumber(target)}",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (problemCount > 0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(ErrorContainer)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Warning,
                                contentDescription = null,
                                tint = Error,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "$problemCount",
                                color = Error,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }

                Text(
                    text = Formatter.formatPercent(achievement),
                    color = percentColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForwardIos,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = Outline)
    }
}

@Preview(showBackground = true)
@Composable
fun LineRowPreview() {
    MonitoringTheme {
        Column {
            LineRow(
                lineName = "Line 01",
                actual = 1020,
                target = 1000,
                achievement = 102.0,
                problemCount = 0,
                onClick = {}
            )
            LineRow(
                lineName = "Line 02",
                actual = 820,
                target = 1000,
                achievement = 82.0,
                problemCount = 2,
                onClick = {}
            )
        }
    }
}
