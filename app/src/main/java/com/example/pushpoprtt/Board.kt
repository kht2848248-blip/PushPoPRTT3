package com.example.pushpoprtt

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput

@Composable
fun TileBoard(
    tiles: List<Tile>,
    onTap: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .aspectRatio(1f)
            .pointerInput(Unit) {
                detectTapGestures(onTap = { pos ->
                    // 터치 좌표(px) -> 칸 번호(0~8)
                    val cell = size.width / GRID.toFloat()
                    val col = (pos.x / cell).toInt().coerceIn(0, GRID - 1)
                    val row = (pos.y / cell).toInt().coerceIn(0, GRID - 1)
                    onTap(row * GRID + col)
                })
            }
    ) {
        val cell = size.width / GRID
        for (i in 0 until CELL_COUNT) {
            val topLeft = Offset((i % GRID) * cell, (i / GRID) * cell)
            val color = when (tiles[i]) {
                Tile.WHITE -> Color.White
                Tile.BLACK -> Color.Black
                Tile.BONUS -> Color(0xFFFFC107)
            }
            drawRect(color = color, topLeft = topLeft, size = Size(cell, cell))
            drawRect(
                color = Color.LightGray,
                topLeft = topLeft,
                size = Size(cell, cell),
                style = Stroke(width = 2f)
            )
        }
    }
}