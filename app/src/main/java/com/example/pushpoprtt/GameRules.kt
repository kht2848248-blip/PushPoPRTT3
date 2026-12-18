package com.example.pushpoprtt



const val TAG = "PushPop"
const val GRID = 3
const val CELL_COUNT = GRID * GRID
const val BLACK_COUNT = 2
const val GAME_TIME_MS = 30_000L


enum class Tile { WHITE, BLACK, BONUS }


enum class Phase { READY, COUNTDOWN, PLAYING, PAUSED, OVER }


fun newBoard(): List<Tile> {
    val blacks = (0 until CELL_COUNT).shuffled().take(BLACK_COUNT)
    return List(CELL_COUNT) { i -> if (i in blacks) Tile.BLACK else Tile.WHITE }
}


fun tapBlack(tiles: List<Tile>, index: Int): List<Tile> {
    val next = tiles.toMutableList()
    next[index] = Tile.WHITE
    val candidates = next.indices.filter { next[it] == Tile.WHITE && it != index }
    next[candidates.random()] = Tile.BLACK
    return next
}