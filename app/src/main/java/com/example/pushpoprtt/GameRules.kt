package com.example.pushpoprtt

const val TAG = "PushPop"
const val GRID = 3
const val CELL_COUNT = GRID * GRID
const val BLACK_COUNT = 2

enum class Tile { WHITE, BLACK, BONUS }

fun newBoard(): List<Tile> {
    val blacks = (0 until CELL_COUNT).shuffled().take(BLACK_COUNT)
    return List(CELL_COUNT) { i -> if (i in blacks) Tile.BLACK else Tile.WHITE }
}