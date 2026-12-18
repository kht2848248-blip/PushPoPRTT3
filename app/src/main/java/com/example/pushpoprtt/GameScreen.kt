package com.example.pushpoprtt

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

suspend fun logged(name: String, block: suspend () -> Unit) {
    Log.d(TAG, "[$name] 시작")
    try {
        block()
        Log.d(TAG, "[$name] 정상 종료")
    } catch (e: CancellationException) {
        Log.d(TAG, "[$name] 취소됨")
        throw e
    }
}

@Composable
fun GameScreen(modifier: Modifier = Modifier) {
    var phase by remember { mutableStateOf(Phase.READY) }
    var tiles by remember { mutableStateOf(newBoard()) }
    var score by remember { mutableIntStateOf(0) }
    var bestScore by remember { mutableIntStateOf(0) }
    var wrongIndex by remember { mutableIntStateOf(-1) }
    var timeLeftMs by remember { mutableLongStateOf(GAME_TIME_MS) }
    var bonusJob: Job? by remember { mutableStateOf(null) }

    fun startGame() {
        tiles = newBoard()
        score = 0
        wrongIndex = -1
        timeLeftMs = GAME_TIME_MS
        phase = Phase.PLAYING
        Log.d(TAG, "게임 시작")
    }

    fun endGame(reason: String) {
        if (score > bestScore) bestScore = score
        phase = Phase.OVER
        Log.d(TAG, "게임 종료: $reason, 점수=$score")
    }

    LaunchedEffect(phase) {
        if (phase != Phase.PLAYING) return@LaunchedEffect

        launch {
            logged("Spawner") {
                while (true) {
                    delay(Random.nextLong(BONUS_MIN_DELAY_MS, BONUS_MAX_DELAY_MS + 1))
                    val index = bonusCandidate(tiles) ?: continue
                    tiles = setTile(tiles, index, Tile.BONUS)
                    bonusJob = launch {
                        try {
                            logged("Bonus$index") { delay(BONUS_LIFE_MS) }
                        } finally {
                            tiles = removeBonus(tiles, index)
                        }
                    }
                }
            }
        }

        logged("Timer") {
            val startLeft = timeLeftMs
            val startNanos = withFrameNanos { it }
            var loggedSec = -1L
            while (timeLeftMs > 0) {
                val now = withFrameNanos { it }
                timeLeftMs = (startLeft - (now - startNanos) / 1_000_000).coerceAtLeast(0)
                val sec = timeLeftMs / 1000
                if (sec != loggedSec) {
                    Log.d(TAG, "[Timer] 남은 시간 ${sec}초 (${timeLeftMs}ms)")
                    loggedSec = sec
                }
            }
            endGame("시간 종료")
        }
    }

    fun onTileTap(index: Int) {
        if (phase != Phase.PLAYING) return
        when (tiles[index]) {
            Tile.BLACK -> {
                score++
                tiles = tapBlack(tiles, index)
                Log.d(TAG, "검은 칸 ${index}번 터치 -> 점수 $score")
            }
            Tile.BONUS -> {
                score += BONUS_SCORE
                tiles = removeBonus(tiles, index)
                bonusJob?.cancel()
                Log.d(TAG, "보너스 ${index}번 터치 -> 점수 $score")
            }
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
        ScoreBar(bestScore = bestScore, score = score, timeLeftMs = timeLeftMs)
        TileBoard(
            tiles = tiles,
            wrongIndex = wrongIndex,
            hidden = phase == Phase.PAUSED,
            onTap = { index -> onTileTap(index) },
            modifier = Modifier.fillMaxWidth()
        )
        TimeBar(fraction = timeLeftMs / GAME_TIME_MS.toFloat())
        ControlButtons(
            phase = phase,
            onStart = { startGame() },
            onPause = {
                phase = Phase.PAUSED
                Log.d(TAG, "일시정지 버튼")
            },
            onResume = {
                phase = Phase.PLAYING
                Log.d(TAG, "계속 버튼")
            },
            onHome = { phase = Phase.READY }
        )
    }
}