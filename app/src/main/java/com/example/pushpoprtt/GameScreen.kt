package com.example.pushpoprtt

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


@Composable
fun GameScreen(modifier: Modifier = Modifier) {
    var tiles by remember { mutableStateOf(newBoard()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        TileBoard(
            tiles = tiles,
            onTap = { index -> Log.d(TAG, "터치: ${index}번 칸 (${tiles[index]})") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = { tiles = newBoard() }) { Text("새 판") }
    }
}