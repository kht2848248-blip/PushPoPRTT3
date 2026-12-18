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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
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
    var phase by rememberSaveable { mutableStateOf(Phase.READY) }
    var tiles by rememberSaveable { mutableStateOf(newBoard()) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var bestScore by rememberSaveable { mutableIntStateOf(0) }
    var wrongIndex by rememberSaveable { mutableIntStateOf(-1) }
    var blackTaps by rememberSaveable { mutableIntStateOf(0) }
    var timeLeftMs by rememberSaveable { mutableLongStateOf(GAME_TIME_MS) }
    var countdown by rememberSaveable { mutableIntStateOf(0) }
    var resultTitle by rememberSaveable { mutableStateOf("") }
    var isNewRecord by rememberSaveable { mutableStateOf(false) }
    var bonusJob: Job? by remember { mutableStateOf(null) }
    var countdownJob: Job? by remember { mutableStateOf(null) }

    val scope = rememberCoroutineScope()

    fun startCountdown() {
        countdownJob?.cancel()
        tiles = newBoard()
        score = 0
        blackTaps = 0
        wrongIndex = -1
        timeLeftMs = GAME_TIME_MS
        phase = Phase.COUNTDOWN
        countdownJob = scope.launch {
            logged("Countdown") {
                for (i in 3 downTo 1) {
                    countdown = i
                    delay(1000)
                }
                phase = Phase.PLAYING
                Log.d(TAG, "게임 시작")
            }
        }
    }

    fun cancelCountdown() {
        countdownJob?.cancel()
        phase = Phase.READY
        Log.d(TAG, "카운트다운 취소 버튼")
    }

    fun goHome() {
        wrongIndex = -1
        phase = Phase.READY
    }

    fun endGame(title: String, reason: String) {
        isNewRecord = score > bestScore
        if (isNewRecord) bestScore = score
        resultTitle = title
        phase = Phase.OVER
        Log.d(TAG, "게임 종료: $reason, 점수=$score")
    }

    LaunchedEffect(Unit) {
        Log.d(TAG, "화면 생성: phase=$phase, 점수=$score, 최고=$bestScore, 남은 시간=${timeLeftMs}ms")
        if (Tile.BONUS in tiles) {
            tiles = tiles.map { if (it == Tile.BONUS) Tile.WHITE else it }
        }
        when (phase) {
            Phase.PLAYING -> {
                phase = Phase.PAUSED
                Log.d(TAG, "복원: PLAYING -> PAUSED")
            }
            Phase.COUNTDOWN -> {
                phase = Phase.READY
                Log.d(TAG, "복원: COUNTDOWN -> READY")
            }
            else -> { }
        }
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
            endGame("시간 종료!", "시간 종료")
        }
    }

    fun onTileTap(index: Int) {
        if (phase != Phase.PLAYING) return
        when (tiles[index]) {
            Tile.BLACK -> {
                val points = pointsFor(blackTaps)
                blackTaps++
                score += points
                tiles = tapBlack(tiles, index)
                Log.d(TAG, "검은 칸 ${index}번 터치 ($blackTaps 번째, +$points) -> 점수 $score")
            }
            Tile.BONUS -> {
                score += BONUS_SCORE
                tiles = removeBonus(tiles, index)
                bonusJob?.cancel()
                Log.d(TAG, "보너스 ${index}번 터치 -> 점수 $score")
            }
            Tile.WHITE -> {
                wrongIndex = index
                endGame("게임 오버!", "흰 칸 ${index}번 터치")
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
        ScoreBar(
            bestScore = bestScore,
            score = score,
            timeLeftMs = timeLeftMs,
            points = pointsFor(blackTaps)
        )
        TileBoard(
            tiles = tiles,
            wrongIndex = wrongIndex,
            hidden = phase == Phase.PAUSED || phase == Phase.COUNTDOWN,
            onTap = { index -> onTileTap(index) },
            modifier = Modifier.fillMaxWidth()
        )
        TimeBar(fraction = timeLeftMs / GAME_TIME_MS.toFloat())
        ControlButtons(
            phase = phase,
            countdown = countdown,
            onStart = { startCountdown() },
            onCancelCountdown = { cancelCountdown() },
            onPause = {
                phase = Phase.PAUSED
                Log.d(TAG, "일시정지 버튼")
            },
            onResume = {
                phase = Phase.PLAYING
                Log.d(TAG, "계속 버튼")
            },
            onHome = { goHome() }
        )
    }

    if (phase == Phase.OVER) {
        ResultDialog(
            title = resultTitle,
            score = score,
            bestScore = bestScore,
            isNewRecord = isNewRecord,
            onRetry = { startCountdown() },
            onHome = { goHome() }
        )
    }
}