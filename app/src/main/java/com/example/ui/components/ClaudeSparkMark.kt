package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

private data class SunburstRay(
    val angleDeg: Float,
    val lengthFactor: Float,
    val widthFactor: Float
)

// Bespoke Claude-inspired organic 12-ray asymmetric sunburst for MirzzAiCode
private val MIRZZ_SUNBURST_RAYS = listOf(
    SunburstRay(angleDeg = -90f, lengthFactor = 0.96f, widthFactor = 1.0f),
    SunburstRay(angleDeg = -58f, lengthFactor = 0.80f, widthFactor = 0.92f),
    SunburstRay(angleDeg = -28f, lengthFactor = 1.00f, widthFactor = 1.05f),
    SunburstRay(angleDeg = 2f, lengthFactor = 0.76f, widthFactor = 0.90f),
    SunburstRay(angleDeg = 31f, lengthFactor = 0.95f, widthFactor = 1.00f),
    SunburstRay(angleDeg = 63f, lengthFactor = 0.84f, widthFactor = 0.94f),
    SunburstRay(angleDeg = 94f, lengthFactor = 0.98f, widthFactor = 1.02f),
    SunburstRay(angleDeg = 124f, lengthFactor = 0.78f, widthFactor = 0.90f),
    SunburstRay(angleDeg = 152f, lengthFactor = 0.94f, widthFactor = 1.00f),
    SunburstRay(angleDeg = 183f, lengthFactor = 0.82f, widthFactor = 0.92f),
    SunburstRay(angleDeg = 212f, lengthFactor = 1.00f, widthFactor = 1.04f),
    SunburstRay(angleDeg = 241f, lengthFactor = 0.79f, widthFactor = 0.90f)
)

@Composable
fun ClaudeSparkMark(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = MaterialTheme.colorScheme.primary,
    isAnimating: Boolean = false
) {
    val transition = rememberInfiniteTransition(label = "mirzz_spark_rotation")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mirzz_spark_angle"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mirzz_spark_pulse"
    )

    val currentRotation = if (isAnimating) angle else 0f
    val currentScale = if (isAnimating) pulse else 1f

    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val maxRadius = (this.size.minDimension / 2f) * 0.92f * currentScale
        val innerRadius = maxRadius * 0.14f

        rotate(degrees = currentRotation, pivot = Offset(cx, cy)) {
            drawCircle(
                color = tint,
                radius = maxRadius * 0.19f,
                center = Offset(cx, cy)
            )

            for (ray in MIRZZ_SUNBURST_RAYS) {
                val rad = ray.angleDeg * (Math.PI / 180.0)
                val cosA = cos(rad).toFloat()
                val sinA = sin(rad).toFloat()
                val perpX = -sinA
                val perpY = cosA

                val outerR = maxRadius * ray.lengthFactor
                val halfBase = maxRadius * 0.048f * ray.widthFactor
                val halfTip = maxRadius * 0.078f * ray.widthFactor

                val b1x = cx + cosA * innerRadius + perpX * halfBase
                val b1y = cy + sinA * innerRadius + perpY * halfBase
                val b2x = cx + cosA * innerRadius - perpX * halfBase
                val b2y = cy + sinA * innerRadius - perpY * halfBase

                val tipCx = cx + cosA * (outerR - halfTip)
                val tipCy = cy + sinA * (outerR - halfTip)
                val t1x = tipCx + perpX * halfTip
                val t1y = tipCy + perpY * halfTip
                val t2x = tipCx - perpX * halfTip
                val t2y = tipCy - perpY * halfTip
                val apexX = cx + cosA * outerR
                val apexY = cy + sinA * outerR

                val path = Path().apply {
                    moveTo(b1x, b1y)
                    lineTo(t1x, t1y)
                    quadraticTo(apexX, apexY, t2x, t2y)
                    lineTo(b2x, b2y)
                    close()
                }
                drawPath(path = path, color = tint)
            }
        }
    }
}
