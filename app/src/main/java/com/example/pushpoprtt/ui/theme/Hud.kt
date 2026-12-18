package com.example.pushpoprtt

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.sp

@Composable
fun ScoreBar(bestScore: Int, score: Int, timeLeftMs: Long, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("최고 점수", fontSize = 16.sp)
            Text("$bestScore", fontSize = 40.sp)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("점수", fontSize = 16.sp)
            Text("$score", fontSize = 40.sp)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("시간", fontSize = 16.sp)
            Text("${(timeLeftMs + 999) / 1000}", fontSize = 40.sp)
        }
    }
}


@Composable
fun ControlButtons(
    phase: Phase,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        when (phase) {
            Phase.READY -> Button(onClick = onStart) { Text("시작") }
            Phase.PLAYING -> Button(onClick = onPause) { Text("일시정지") }
            Phase.PAUSED -> Row {
                Button(onClick = onResume) { Text("계속") }
                Button(onClick = onHome, modifier = Modifier.padding(start = 8.dp)) {
                    Text("처음으로")
                }
            }
            Phase.OVER -> {
                Text("게임 오버!", fontSize = 28.sp)
                Button(onClick = onStart) { Text("다시 하기") }
            }
            Phase.COUNTDOWN -> { }
        }
    }
}