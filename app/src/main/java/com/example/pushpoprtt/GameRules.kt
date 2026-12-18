package com.example.pushpoprtt

const val TAG = "PushPop"
const val GRID = 3
const val CELL_COUNT = GRID * GRID
const val BLACK_COUNT = 2
const val GAME_TIME_MS = 30_000L

const val BONUS_SCORE = 3
const val BONUS_LIFE_MS = 1_500L
const val BONUS_MIN_DELAY_MS = 2_000L
const val BONUS_MAX_DELAY_MS = 5_000L

const val COMBO_STEP = 10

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

fun bonusCandidate(tiles: List<Tile>): Int? {
    if (Tile.BONUS in tiles) return null
    return tiles.indices.filter { tiles[it] == Tile.WHITE }.randomOrNull()
}

fun setTile(tiles: List<Tile>, index: Int, tile: Tile): List<Tile> =
    tiles.toMutableList().also { it[index] = tile }

fun removeBonus(tiles: List<Tile>, index: Int): List<Tile> =
    if (tiles[index] == Tile.BONUS) setTile(tiles, index, Tile.WHITE) else tiles

fun pointsFor(blackTaps: Int): Int = 1 + blackTaps / COMBO_STEP