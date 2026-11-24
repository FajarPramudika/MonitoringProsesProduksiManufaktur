package com.example.monitoringprosesproduksimanufaktur.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Error
import com.example.monitoringprosesproduksimanufaktur.ui.theme.MonitoringTheme
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Outline
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Primary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.PrimaryContainer
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Success
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextPrimary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextSecondary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Warning
import com.example.monitoringprosesproduksimanufaktur.util.Formatter

@Composable
fun CalcCard(
    totalOutput: Int,
    rejectRate: Double,
    achievement: Double,
    modifier: Modifier = Modifier
) {
    val rejectRateColor = when {
        rejectRate <= 0.0 -> Success
        rejectRate < 5.0 -> Warning
        else -> Error
    }

    val achievementColor = when {
        achievement >= 100.0 -> Success
        achievement >= 85.0 -> Warning
        else -> Error
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = PrimaryContainer),
        border = BorderStroke(1.dp, Outline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Calculate,
                    contentDescription = null,
                    tint = Primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Kalkulasi Otomatis (Hanya Baca)",
                    color = Primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Total Output", fontSize = 10.sp, color = TextSecondary)
                    Text(
                        text = "${Formatter.formatNumber(totalOutput)} unit",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                Column {
                    Text(text = "Reject Rate", fontSize = 10.sp, color = TextSecondary)
                    Text(
                        text = Formatter.formatPercentTwoDecimals(rejectRate),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = rejectRateColor
                    )
                }

                Column {
                    Text(text = "Achievement", fontSize = 10.sp, color = TextSecondary)
                    Text(
                        text = Formatter.formatPercent(achievement),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = achievementColor
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CalcCardPreview() {
    MonitoringTheme {
        CalcCard(
            totalOutput = 880,
            rejectRate = 3.41,
            achievement = 85.0,
            modifier = Modifier.padding(16.dp)
        )
    }
}
