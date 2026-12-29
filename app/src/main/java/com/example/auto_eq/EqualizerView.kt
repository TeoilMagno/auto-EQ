package com.example.auto_eq

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private const val MAX_DB = 10f

@Composable
fun EqualizerView() {
    val levels by EqManager.levels.collectAsState()
    val selected by EqManager.presetName.collectAsState()
    val current by rememberUpdatedState(levels)
    val color = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.outlineVariant

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val names = listOf("flat", "rock", "pop", "hip hop", "electronic", "jazz", "classical")
            (names + listOfNotNull(selected)).distinct().forEach { name ->
                FilterChip(
                    selected = selected == name,
                    onClick = {
                        EqManager.applyPresetDb(PresetManager.getPresetForGenre(name).second, name)
                    },
                    label = { Text(name) }
                )
            }
        }

        Canvas(
            Modifier
                .fillMaxWidth()
                .height(220.dp)
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        val band = (down.position.x / (size.width / 5f)).toInt().coerceIn(0, 4)

                        fun update(y: Float) {
                            val pad = 12.dp.toPx()
                            val t = ((y - pad) / (size.height - 2 * pad)).coerceIn(0f, 1f)
                            val db = Math.round(MAX_DB - t * 2 * MAX_DB).toFloat()
                            if (current[band] != db) {
                                EqManager.applyPresetDb(
                                    current.toMutableList().also { it[band] = db }
                                )
                            }
                        }

                        update(down.position.y)
                        down.consume()
                        drag(down.id) {
                            update(it.position.y)
                            it.consume()
                        }
                    }
                }
        ) {
            val pad = 12.dp.toPx()
            val step = size.width / 5f
            val points = levels.mapIndexed { i, db ->
                val t = (MAX_DB - db.coerceIn(-MAX_DB, MAX_DB)) / (2 * MAX_DB)
                Offset(step * (i + 0.5f), pad + t * (size.height - 2 * pad))
            }

            points.forEach {
                drawLine(
                    track, Offset(it.x, pad), Offset(it.x, size.height - pad),
                    strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round
                )
            }

            val curve = Path().apply {
                moveTo(points[0].x, points[0].y)
                points.zipWithNext { a, b ->
                    val mid = (a.x + b.x) / 2
                    cubicTo(mid, a.y, mid, b.y, b.x, b.y)
                }
            }
            drawPath(curve, color, style = Stroke(3.dp.toPx()))
            points.forEach { drawCircle(color, 10.dp.toPx(), it) }
        }

        Row(Modifier.fillMaxWidth()) {
            listOf("60", "230", "910", "3.6k", "14k").forEachIndexed { i, hz ->
                Text(
                    "$hz Hz\n${levels[i].toInt()} dB",
                    Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}