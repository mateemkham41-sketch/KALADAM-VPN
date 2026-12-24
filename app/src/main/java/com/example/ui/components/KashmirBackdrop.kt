package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.ObsidianVoid

/**
 * Full-bleed atmospheric obsidian-emerald background with subtle grid
 * and glowing topographic contour inspired by the Kashmir region map silhouette.
 */
@Composable
fun KashmirGridBackdrop(
    isArmed: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize().background(ObsidianVoid)) {
        val w = size.width
        val h = size.height

        // Deep radial green + warm yellow spotlight behind the central power orb
        val orbCenter = Offset(w * 0.50f, h * 0.36f)
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    if (isArmed) Color(0xFF154A20) else Color(0xFF282610),
                    ForestDeep.copy(alpha = 0.88f),
                    ObsidianVoid
                ),
                center = orbCenter,
                radius = w * 0.96f
            )
        )

        // Subtle green & yellow architectural grid
        val step = 36.dp.toPx()
        val greenGrid = EmeraldNeon.copy(alpha = 0.055f)
        val yellowGrid = AmberGold.copy(alpha = 0.035f)
        var x = 0f
        var xi = 0
        while (x < w) {
            drawLine(if (xi % 3 == 0) yellowGrid else greenGrid, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
            x += step
            xi++
        }
        var y = 0f
        var yi = 0
        while (y < h) {
            drawLine(if (yi % 3 == 0) yellowGrid else greenGrid, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
            y += step
            yi++
        }

        // Stylized topographic energy outline in Green -> Lime -> Solar Yellow
        val mapBrush = Brush.linearGradient(
            colors = if (isArmed) {
                listOf(
                    EmeraldNeon.copy(alpha = 0.65f),
                    LimeAccent.copy(alpha = 0.50f),
                    AmberGold.copy(alpha = 0.55f)
                )
            } else {
                listOf(
                    Color(0xFF3F5C44).copy(alpha = 0.32f),
                    Color(0xFF6B622B).copy(alpha = 0.28f)
                )
            },
            start = Offset(w * 0.10f, h * 0.22f),
            end = Offset(w * 0.92f, h * 0.50f)
        )

        val outerOutline = buildKashmirPath(w, h, scale = 1.0f)
        val midContour = buildKashmirPath(w, h, scale = 0.84f)
        val innerContour = buildKashmirPath(w, h, scale = 0.68f)

        drawPath(
            outerOutline,
            brush = mapBrush,
            style = Stroke(width = 2.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            outerOutline,
            brush = mapBrush,
            style = Stroke(width = 11f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            alpha = 0.20f
        )
        drawPath(
            midContour,
            color = EmeraldNeon.copy(alpha = if (isArmed) 0.18f else 0.08f),
            style = Stroke(width = 1.5f)
        )
        drawPath(
            innerContour,
            color = AmberGold.copy(alpha = if (isArmed) 0.18f else 0.08f),
            style = Stroke(width = 1.3f)
        )
    }
}

private fun buildKashmirPath(w: Float, h: Float, scale: Float): Path {
    val cx = w * 0.50f
    val cy = h * 0.36f
    fun pt(nx: Float, ny: Float): Offset {
        val dx = (nx - 0.50f) * w * scale
        val dy = (ny - 0.36f) * h * scale
        return Offset(cx + dx, cy + dy)
    }
    val points = listOf(
        pt(0.16f, 0.26f), pt(0.24f, 0.22f), pt(0.32f, 0.25f), pt(0.42f, 0.20f),
        pt(0.55f, 0.18f), pt(0.64f, 0.22f), pt(0.75f, 0.21f), pt(0.86f, 0.26f),
        pt(0.92f, 0.31f), pt(0.86f, 0.38f), pt(0.82f, 0.44f), pt(0.73f, 0.49f),
        pt(0.66f, 0.55f), pt(0.58f, 0.58f), pt(0.50f, 0.53f), pt(0.42f, 0.52f),
        pt(0.33f, 0.48f), pt(0.25f, 0.44f), pt(0.19f, 0.39f), pt(0.11f, 0.33f)
    )
    return Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size) {
            val prev = points[i - 1]
            val curr = points[i]
            val midX = (prev.x + curr.x) / 2f
            val midY = (prev.y + curr.y) / 2f
            quadraticTo(prev.x, prev.y, midX, midY)
        }
        close()
    }
}

/**
 * Multi-ring glowing power orb matching the hero centerpiece in the design mockup.
 */
@Composable
fun GlowingPowerOrb(
    isArmed: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "orb_pulse")
    val pulse by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val ringColors = if (isArmed) {
        listOf(EmeraldNeon, LimeAccent, AmberGold, LimeAccent, EmeraldNeon)
    } else {
        listOf(Color(0xFF4E6B3A), Color(0xFF7D7426), Color(0xFF5D7048), Color(0xFF4E6B3A))
    }

    Box(
        modifier = modifier
            .size(204.dp)
            .clip(CircleShape)
            .semantics {
                contentDescription = if (isArmed) {
                    "VPN security profile armed. Tap to toggle standby."
                } else {
                    "VPN security profile standby. Tap to arm protection."
                }
            }
            .testTag("power_orb_button")
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onToggle
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = center
            val baseR = size.minDimension * 0.44f
            val sweep = Brush.sweepGradient(colors = ringColors, center = c)

            // Outer ambient glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (isArmed) EmeraldNeon else AmberGold).copy(alpha = if (isArmed) 0.30f else 0.14f),
                        AmberGold.copy(alpha = if (isArmed) 0.18f else 0.06f),
                        Color.Transparent
                    ),
                    center = c,
                    radius = baseR * 1.18f * pulse
                ),
                radius = baseR * 1.18f * pulse,
                center = c
            )

            // Outer concentric glowing ring
            drawCircle(
                brush = sweep,
                radius = baseR * 0.96f,
                center = c,
                style = Stroke(width = 3.dp.toPx()),
                alpha = if (isArmed) 0.55f else 0.28f
            )
            // Mid crisp halo ring
            drawCircle(
                brush = sweep,
                radius = baseR * 0.80f,
                center = c,
                style = Stroke(width = 7.5.dp.toPx()),
                alpha = if (isArmed) 0.92f else 0.45f
            )
            // Soft thick glow behind inner ring
            drawCircle(
                brush = sweep,
                radius = baseR * 0.80f,
                center = c,
                style = Stroke(width = 20.dp.toPx()),
                alpha = if (isArmed) 0.28f else 0.10f
            )
            // Inner dark disc
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        if (isArmed) Color(0xFF1A3E1D) else Color(0xFF1F2212),
                        Color(0xFF0A160D)
                    ),
                    center = c,
                    radius = baseR * 0.72f
                ),
                radius = baseR * 0.70f,
                center = c
            )
            // Inner thin rim
            drawCircle(
                brush = sweep,
                radius = baseR * 0.68f,
                center = c,
                style = Stroke(width = 2.dp.toPx()),
                alpha = if (isArmed) 0.85f else 0.36f
            )
        }

        PowerSymbol(
            modifier = Modifier.size(64.dp),
            brush = Brush.linearGradient(
                colors = if (isArmed) {
                    listOf(EmeraldNeon, LimeAccent, AmberGold)
                } else {
                    listOf(AmberGold.copy(alpha = 0.75f), EmeraldNeon.copy(alpha = 0.55f))
                }
            )
        )
    }
}
