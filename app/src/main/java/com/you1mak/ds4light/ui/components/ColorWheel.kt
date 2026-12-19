package com.you1mak.ds4light.ui.components

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Smooth Jetpack Compose HSV color wheel with neon outer halo and double-ring reticle.
 */
@Composable
fun Ds4ColorWheel(
    baseColorInt: Int,
    onColorChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentOnColorChanged by rememberUpdatedState(onColorChanged)
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    val hsv = remember(baseColorInt) {
        FloatArray(3).also { AndroidColor.colorToHSV(baseColorInt, it) }
    }
    val hue = hsv[0]
    val saturation = hsv[1].coerceIn(0f, 1f)

    fun handlePoint(offset: Offset) {
        val w = canvasSize.width.toFloat()
        val h = canvasSize.height.toFloat()
        if (w <= 0f || h <= 0f) return
        val cx = w / 2f
        val cy = h / 2f
        val radius = (minOf(w, h) / 2f) - 24f
        if (radius <= 0f) return

        val dx = offset.x - cx
        val dy = offset.y - cy
        val dist = hypot(dx, dy).coerceAtMost(radius)
        var newHue = (atan2(dy, dx) * (180.0 / PI)).toFloat() - 90f
        if (newHue < 0f) newHue += 360f
        if (newHue >= 360f) newHue -= 360f
        val newSat = (dist / radius).coerceIn(0f, 1f)
        currentOnColorChanged(AndroidColor.HSVToColor(floatArrayOf(newHue, newSat, 1f)))
    }

    val selectedColor = Color(AndroidColor.HSVToColor(floatArrayOf(hue, saturation, 1f)))

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .onSizeChanged { canvasSize = it }
            .pointerInput(Unit) {
                detectTapGestures { offset -> handlePoint(offset) }
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset -> handlePoint(offset) },
                    onDrag = { change, _ ->
                        change.consume()
                        handlePoint(change.position)
                    }
                )
            }
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val center = Offset(cx, cy)
        val radius = (minOf(size.width, size.height) / 2f) - 24f
        if (radius <= 0f) return@Canvas

        // Outer subtle glow halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    selectedColor.copy(alpha = 0.25f),
                    Color.Transparent
                ),
                center = center,
                radius = radius + 24f
            ),
            radius = radius + 24f,
            center = center
        )

        rotate(degrees = 90f, pivot = center) {
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        Color.Red,
                        Color.Yellow,
                        Color.Green,
                        Color.Cyan,
                        Color.Blue,
                        Color.Magenta,
                        Color.Red
                    ),
                    center = center
                ),
                radius = radius,
                center = center
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, Color.Transparent),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )

            // Crisp outer border ring
            drawCircle(
                color = Color.White.copy(alpha = 0.2f),
                radius = radius,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )

            // Reticle marker
            val angleRad = Math.toRadians(hue.toDouble())
            val markerDist = saturation * radius
            val px = cx + (cos(angleRad) * markerDist).toFloat()
            val py = cy + (sin(angleRad) * markerDist).toFloat()
            val markerCenter = Offset(px, py)

            drawCircle(
                color = Color.Black.copy(alpha = 0.45f),
                radius = 13.dp.toPx(),
                center = markerCenter
            )
            drawCircle(
                color = selectedColor,
                radius = 10.dp.toPx(),
                center = markerCenter
            )
            drawCircle(
                color = Color.White,
                radius = 10.dp.toPx(),
                center = markerCenter,
                style = Stroke(width = 2.6.dp.toPx())
            )
            drawCircle(
                color = Color.Black.copy(alpha = 0.65f),
                radius = 11.4.dp.toPx(),
                center = markerCenter,
                style = Stroke(width = 1.dp.toPx())
            )
        }
    }
}
