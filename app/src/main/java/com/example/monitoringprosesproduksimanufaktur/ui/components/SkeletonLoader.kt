package com.example.monitoringprosesproduksimanufaktur.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.monitoringprosesproduksimanufaktur.ui.theme.MonitoringTheme
import com.example.monitoringprosesproduksimanufaktur.ui.theme.NeutralContainer
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Surface

@Composable
fun shimmerBrush(targetValue: Float = 1000f): Brush {
    val shimmerColors = listOf(
        NeutralContainer,
        Color(0xFFF6F7F9),
        NeutralContainer
    )

    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnimation = transition.animateFloat(
        initialValue = 0f,
        targetValue = targetValue,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_anim"
    )

    return Brush.linearGradient(
        colors = shimmerColors,
        start = Offset.Zero,
        end = Offset(x = translateAnimation.value, y = translateAnimation.value)
    )
}

@Composable
fun SkeletonBox(
    modifier: Modifier = Modifier,
    height: Dp = 16.dp,
    width: Dp? = null,
    radius: Dp = 8.dp
) {
    val widthModifier = if (width != null) Modifier.width(width) else Modifier.fillMaxWidth()
    Box(
        modifier = modifier
            .then(widthModifier)
            .height(height)
            .clip(RoundedCornerShape(radius))
            .background(shimmerBrush())
    )
}

@Composable
fun SkeletonDashboard(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Filter chip row skeleton
        SkeletonBox(height = 32.dp, width = 200.dp, radius = 16.dp)

        // 2x2 KPI skeleton
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SkeletonBox(height = 124.dp, modifier = Modifier.weight(1f), radius = 12.dp)
            SkeletonBox(height = 124.dp, modifier = Modifier.weight(1f), radius = 12.dp)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SkeletonBox(height = 124.dp, modifier = Modifier.weight(1f), radius = 12.dp)
            SkeletonBox(height = 124.dp, modifier = Modifier.weight(1f), radius = 12.dp)
        }

        // Summary row skeleton
        SkeletonBox(height = 40.dp, radius = 8.dp)

        // Line rows skeleton
        repeat(4) {
            SkeletonBox(height = 56.dp, radius = 8.dp)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SkeletonLoaderPreview() {
    MonitoringTheme {
        SkeletonDashboard()
    }
}
