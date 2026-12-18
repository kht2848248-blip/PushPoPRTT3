package com.example.pushpoprtt

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun GameScreen(modifier: Modifier = Modifier) {
    var phase by remember { mutableStateOf(Phase.READY) }
    var tiles by remember { mutableStateOf(newBoard()) }
    var score by remember { mutableIntStateOf(0) }
    var bestScore by remember { mutableIntStateOf(0) }
    var wrongIndex by remember { mutableIntStateOf(-1) }

    fun startGame() {
        tiles = newBoard()
        score = 0
        wrongIndex = -1
        phase = Phase.PLAYING
        Log.d(TAG, "게임 시작")
    }

    fun endGame(reason: String) {
        if (score > bestScore) bestScore = score
        phase = Phase.OVER
        Log.d(TAG, "게임 종료: $reason, 점수=$score")
    }

    fun onTileTap(index: Int) {
        if (phase != Phase.PLAYING) return
        when (tiles[index]) {
            Tile.BLACK -> {
                score++
                tiles = tapBlack(tiles, index)
                Log.d(TAG, "검은 칸 ${index}번 터치 -> 점수 $score")
            }
            Tile.BONUS -> { }
            Tile.WHITE -> {
                wrongIndex = index
                endGame("흰 칸 ${index}번 터치")
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically)
    ) {
        ScoreBar(bestScore = bestScore, score = score)
        TileBoard(
            tiles = tiles,
            wrongIndex = wrongIndex,
            onTap = { index -> onTileTap(index) },
            modifier = Modifier.fillMaxWidth()
        )
        ControlButtons(phase = phase, onStart = { startGame() })
    }
}