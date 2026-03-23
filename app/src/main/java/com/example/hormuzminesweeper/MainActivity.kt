package com.example.hormuzminesweeper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.hormuzminesweeper.game.BoardConfig
import com.example.hormuzminesweeper.game.GameEngine
import com.example.hormuzminesweeper.ui.BoardView
import com.example.hormuzminesweeper.ui.HormuzTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HormuzTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    var config by remember { mutableStateOf(BoardConfig.medium()) }
                    var engine by remember { mutableStateOf(GameEngine(config)) }
                    var face by remember { mutableStateOf("🙂") }
                    val scope = rememberCoroutineScope()
                    var faceResetJob by remember { mutableStateOf<Job?>(null) }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Top
                    ) {
                        // simple timer ticking
                        var force by remember { mutableStateOf(0) }
                        // Read force to ensure recomposition occurs when it changes
                        val ignored = force
                        // Restart ticking when a new engine is created
                        LaunchedEffect(engine) {
                            while (true) {
                                kotlinx.coroutines.delay(1000)
                                engine.tick()
                                force++
                            }
                        }
                        // Show game-over dialog when a mine is revealed (boom)
                        var showGameOverDialog by remember(engine) { mutableStateOf(false) }
                        LaunchedEffect(engine.isGameOver) {
                            if (engine.isGameOver) {
                                showGameOverDialog = true
                                face = "😱"
                            }
                        }
                        // Top bar: counters and new game
                        Row(horizontalArrangement = Arrangement.Center) {
                            Text(text = stringResource(R.string.mines) + ": " + engine.minesRemaining)
                            Spacer(Modifier.width(16.dp))
                            Text(text = face)
                            Spacer(Modifier.width(16.dp))
                            Text(text = stringResource(R.string.time) + ": " + engine.elapsedSeconds)
                        }
                        Spacer(Modifier.height(8.dp))

                        Row(horizontalArrangement = Arrangement.Center) {
                            Button(onClick = { config = BoardConfig.easy(); engine = GameEngine(config); faceResetJob?.cancel(); face = "🙂"; force++ }) { Text(stringResource(R.string.easy)) }
                            Spacer(Modifier.width(8.dp))
                            Button(onClick = { config = BoardConfig.medium(); engine = GameEngine(config); faceResetJob?.cancel(); face = "🙂"; force++ }) { Text(stringResource(R.string.medium)) }
                            Spacer(Modifier.width(8.dp))
                            Button(onClick = { config = BoardConfig.hard(); engine = GameEngine(config); faceResetJob?.cancel(); face = "🙂"; force++ }) { Text(stringResource(R.string.hard)) }
                        }
                        Spacer(Modifier.height(8.dp))

                        Button(onClick = { engine = GameEngine(config); faceResetJob?.cancel(); face = "🙂"; force++ }) { Text(stringResource(R.string.new_game)) }
                        Spacer(Modifier.height(16.dp))

                        BoardView(
                            engine = engine,
                            onTap = { r, c -> engine.reveal(r, c); force++ },
                            onLongPress = { r, c ->
                                // Toggle flag
                                engine.toggleFlag(r, c)
                                // Only update face if mines have been placed and this cell actually has a mine
                                val minesPlaced = engine.grid.any { row -> row.any { it.hasMine } }
                                if (minesPlaced && engine.grid.getOrNull(r)?.getOrNull(c)?.hasMine == true) {
                                    face = "😮"
                                    // Flash then reset after a short delay if game not over/win
                                    faceResetJob?.cancel()
                                    faceResetJob = scope.launch {
                                        delay(1500)
                                        if (!engine.isGameOver && !engine.isWin) {
                                            face = "🙂"
                                        }
                                    }
                                }
                                force++
                            }
                        )

                        if (engine.isWin) {
                            Spacer(Modifier.height(8.dp))
                            Text(stringResource(R.string.win))
                        } else if (engine.isGameOver) {
                            Spacer(Modifier.height(8.dp))
                            Text(stringResource(R.string.game_over))
                        }

                        if (showGameOverDialog) {
                            AlertDialog(
                                onDismissRequest = { showGameOverDialog = false },
                                confirmButton = {
                                    Button(onClick = { showGameOverDialog = false }) {
                                        Text(text = stringResource(R.string.ok))
                                    }
                                },
                                title = { Text(text = stringResource(R.string.game_over)) },
                                text = { Text(text = stringResource(R.string.you_hit_a_mine)) }
                            )
                        }
                    }
                }
            }
        }
    }
}
