package com.example.minesweeper.ui.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.minesweeper.R
import androidx.lifecycle.viewmodel.compose.viewModel
import net.engawapg.lib.zoomable.rememberZoomState
import net.engawapg.lib.zoomable.zoomable

@Composable
fun MinesweeperScreen(modifier : Modifier = Modifier, minesweeperViewModel : MinesweeperViewModel = viewModel()) {

    val snackBar = remember { SnackbarHostState() }
    LaunchedEffect(minesweeperViewModel.message) {
        if (minesweeperViewModel.message.isNotEmpty())
            snackBar.showSnackbar(message = minesweeperViewModel.message, duration = SnackbarDuration.Long)
    }

    Scaffold(snackbarHost = { SnackbarHost(snackBar) }) { padding ->
        Column(modifier = modifier
            .fillMaxSize()
            .padding(padding)) {

            // greeting
            Column(modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {
                Text(stringResource(R.string.minesweeper), fontSize = 30.sp)
            }

            val zoomState = rememberZoomState()

            // board stuff
            Column(modifier = Modifier
                .fillMaxWidth()
                .weight(4f)
                .zoomable(zoomState),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {

                Row(verticalAlignment = Alignment.CenterVertically) {

                    RadioButton(selected = minesweeperViewModel.gameMode == GameMode.TRY_FIELD, onClick = { minesweeperViewModel.updateGameMode(GameMode.TRY_FIELD) })
                    Text(stringResource(R.string.try_field), modifier = Modifier.padding(end = 16.dp))

                    RadioButton(selected = minesweeperViewModel.gameMode == GameMode.PLACE_FLAG, onClick = { minesweeperViewModel.updateGameMode(GameMode.PLACE_FLAG) })
                    Text(stringResource(R.string.place_flag))

                }

                Spacer(modifier = Modifier.height(16.dp))
                MinesweeperGameArea(minesweeperViewModel)
            }

            // reset button
            Column(modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {
                Button(modifier = Modifier.width(200.dp), onClick = {minesweeperViewModel.resetGame()}) {
                    Text(stringResource(R.string.reset_game))
                }
            }

        }

    }
}

@Composable
fun MinesweeperGameArea(minesweeperViewModel: MinesweeperViewModel) {

    val textMeasurer = rememberTextMeasurer()
    val grid = MinesweeperViewModel.SIZE_GRID
    val bombImage: ImageBitmap = ImageBitmap.imageResource(R.drawable.bomb)

    Canvas(modifier = Modifier
        .fillMaxWidth(0.8f)
        .aspectRatio(1f)
        .pointerInput(key1 = Unit) {
            detectTapGestures { offset ->
                val cellX = (offset.x / (size.width / grid)).toInt().coerceIn(0, grid - 1)
                val cellY = (offset.y / (size.height / grid)).toInt().coerceIn(0, grid - 1)
                minesweeperViewModel.onCellClicked(BoardCell(cellY, cellX))
            }
        }) {

        val gridSize = size.minDimension
        val cellSize = gridSize / grid

        for (row in 0 until grid) {
            for (col in 0 until grid) {

                val cell = minesweeperViewModel.board[row][col]
                val cellColor = when {
                    cell.revealed && cell.hasMine -> Color(0xFFEF3646)
                    cell.revealed -> Color(0xFF9EE7A1)
                    cell.flagged -> Color(0xFFE7E08B)
                    else -> Color(0xFF8ACCEF)
                }

                drawRect(color = cellColor,
                    topLeft = Offset(col * cellSize, row * cellSize),
                    size = androidx.compose.ui.geometry.Size(cellSize, cellSize))

            }
        }

        for (i in 0..grid) {

            drawLine(color = Color.Black, strokeWidth = 8f,
                pathEffect = PathEffect.cornerPathEffect(4f),
                start = Offset(cellSize * i, 0f),
                end = Offset(cellSize * i, gridSize))

            drawLine(color = Color.Black, strokeWidth = 8f,
                start = Offset(0f, cellSize * i),
                end = Offset(gridSize, cellSize * i))

        }

        for (row in 0 until grid) {
            for (col in 0 until grid) {

                val cell = minesweeperViewModel.board[row][col]
                val centerX = col * cellSize + cellSize / 2
                val centerY = row * cellSize + cellSize / 2

                when {

                    cell.revealed && cell.hasMine -> {
                        drawImage(image = bombImage, srcOffset = IntOffset(0, 0),
                            dstOffset = IntOffset((col * cellSize).toInt(), (row * cellSize).toInt()),
                            srcSize = IntSize(bombImage.width, bombImage.height),
                            dstSize = IntSize(cellSize.toInt(), cellSize.toInt()))
                    }

                    cell.revealed && cell.adjacentMines > 0 -> {
                        val textColor = when (cell.adjacentMines) {
                            1 -> Color(0xFF1565C0)
                            2 -> Color(0xFF2E7D32)
                            3 -> Color(0xFFC62828)
                            else -> Color(0xFF6A1B9A) }

                        val textResult = textMeasurer.measure(
                            text = cell.adjacentMines.toString(),
                            style = TextStyle(fontSize = (cellSize * 0.5f).toSp(), fontWeight = FontWeight.Bold, color = textColor))

                        drawText(textResult, topLeft = Offset(
                            centerX - textResult.size.width / 2,
                            centerY - textResult.size.height / 2))

                    }

                    cell.flagged -> {

                        drawLine(color = Color(0xFF6D4C41), strokeWidth = 5f,
                            start = Offset(centerX - cellSize * 0.05f, centerY + cellSize * 0.3f),
                            end = Offset(centerX - cellSize * 0.05f, centerY - cellSize * 0.3f))

                        val path = androidx.compose.ui.graphics.Path().apply {
                            moveTo(centerX - cellSize * 0.05f, centerY - cellSize * 0.3f)
                            lineTo(centerX + cellSize * 0.3f, centerY - cellSize * 0.1f)
                            lineTo(centerX - cellSize * 0.05f, centerY + cellSize * 0.05f)
                            close() }

                        drawPath(path, color = Color(0xFFE53935))
                    }
                }

            }
        }

    }
}