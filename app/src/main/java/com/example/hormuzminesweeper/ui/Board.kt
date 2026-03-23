package com.example.hormuzminesweeper.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.hormuzminesweeper.game.Cell
import com.example.hormuzminesweeper.game.CellState
import com.example.hormuzminesweeper.game.GameEngine
import kotlin.math.floor

@Composable
fun BoardView(
    engine: GameEngine,
    onTap: (row: Int, col: Int) -> Unit,
    onLongPress: (row: Int, col: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val rows = engine.grid.size
    val cols = engine.grid[0].size

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(cols / rows.toFloat())
            .padding(4.dp)
            .background(MaterialTheme.colorScheme.background)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(cols / rows.toFloat())
                .pointerInput(engine, onTap, onLongPress) {
                    detectTapGestures(
                        onLongPress = { pos ->
                            val (r, c) = pos.toCell(rows, cols, size.width.toFloat(), size.height.toFloat())
                            onLongPress(r, c)
                        },
                        onTap = { pos ->
                            val (r, c) = pos.toCell(rows, cols, size.width.toFloat(), size.height.toFloat())
                            onTap(r, c)
                        }
                    )
                }
        ) {
            val cellW = size.width / cols
            val cellH = size.height / rows

            // Background water gradient-like stripes
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val cell = engine.grid[r][c]
                    val x = c * cellW
                    val y = r * cellH
                    val bg = if (cell.state == CellState.Hidden) Color(0xFF1E88E5) else Color(0xFF90CAF9)
                    drawRect(color = bg, topLeft = Offset(x, y), size = androidx.compose.ui.geometry.Size(cellW, cellH))

                    // Subtle wave lines
                    drawLine(
                        color = Color.White.copy(alpha = 0.06f),
                        start = Offset(x, y + cellH * 0.2f),
                        end = Offset(x + cellW, y + cellH * 0.2f),
                        strokeWidth = 2f
                    )

                    // Borders
                    drawRect(
                        color = Color.Black.copy(alpha = 0.1f),
                        topLeft = Offset(x, y),
                        size = androidx.compose.ui.geometry.Size(cellW, cellH)
                    )

                    drawCellForeground(cell, x, y, cellW, cellH)
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCellForeground(
    cell: Cell,
    x: Float,
    y: Float,
    w: Float,
    h: Float
) {
    when (cell.state) {
        CellState.Flagged -> {
            // Flag as a buoy icon: orange circle
            drawCircle(color = Color(0xFFFF7043), radius = minOf(w, h) * 0.25f, center = Offset(x + w / 2, y + h / 2))
        }
        CellState.Revealed -> {
            if (cell.hasMine) {
                // Mine as a dark sea mine
                drawCircle(color = Color(0xFF263238), radius = minOf(w, h) * 0.28f, center = Offset(x + w / 2, y + h / 2))
            } else if (cell.adjacent > 0) {
                drawIntoCanvas {
                    val text = cell.adjacent.toString()
                    drawContext.canvas.nativeCanvas.apply {
                        val paint = android.graphics.Paint().apply {
                            color = android.graphics.Color.BLACK
                            textAlign = android.graphics.Paint.Align.CENTER
                            textSize = minOf(w, h) * 0.55f
                            isAntiAlias = true
                        }
                        drawText(text, x + w / 2, y + h * 0.68f, paint)
                    }
                }
            }
        }
        else -> {
            Unit
        }
    }
}

private fun androidx.compose.ui.geometry.Offset.toCell(rows: Int, cols: Int, width: Float, height: Float): Pair<Int, Int> {
    val cellW = width / cols
    val cellH = height / rows
    val c = floor(x / cellW).toInt().coerceIn(0, cols - 1)
    val r = floor(y / cellH).toInt().coerceIn(0, rows - 1)
    return r to c
}
