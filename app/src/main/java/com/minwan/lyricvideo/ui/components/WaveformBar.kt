package com.minwan.lyricvideo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.minwan.lyricvideo.ui.theme.StudioAccent
import com.minwan.lyricvideo.ui.theme.StudioSurfaceElevated

@Composable
fun WaveformBar(
    samples: List<Float>,
    progress: Float,
    onSeekFraction: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeBars = samples.ifEmpty { List(60) { 0.25f } }
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(84.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    if (size.width > 0) {
                        onSeekFraction((offset.x / size.width).coerceIn(0f, 1f))
                    }
                }
            }
    ) {
        val barCount = activeBars.size
        val step = size.width / barCount
        val barWidth = (step * 0.62f).coerceAtLeast(2f)
        val centerY = size.height / 2f
        activeBars.forEachIndexed { idx, amp ->
            val fraction = idx.toFloat() / barCount.coerceAtLeast(1)
            val barHeight = (size.height * amp).coerceAtLeast(8f)
            val color = if (fraction <= progress) StudioAccent else StudioSurfaceElevated
            drawRoundRect(
                color = color,
                topLeft = Offset(idx * step, centerY - barHeight / 2f),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }
    }
}
