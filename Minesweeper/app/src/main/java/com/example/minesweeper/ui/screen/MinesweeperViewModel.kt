package com.example.minesweeper.ui.screen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModel
import com.example.minesweeper.R

data class BoardCell(val row: Int, val col: Int)
enum class GameMode{TRY_FIELD, PLACE_FLAG}
enum class GameState{WIN, LOSE, IN_PROGRESS}

data class CellState(
    val hasMine : Boolean = false,
    val revealed : Boolean = false,
    val flagged : Boolean = false,
    val adjacentMines : Int = 0)

class MinesweeperViewModel : ViewModel() {

    companion object {
        const val SIZE_GRID = 5
        const val MINE_COUNT = 3
    }

    var board by mutableStateOf(Array(SIZE_GRID) { Array(SIZE_GRID) { CellState() } })
        private set

    var gameMode by mutableStateOf(GameMode.TRY_FIELD)
        private set

    var gameState by mutableStateOf(GameState.IN_PROGRESS)
        private set

    var message by mutableStateOf("")
        private set

    init {
        theBoard()
    }

    private fun theBoard() {

        val makeBoard = Array(SIZE_GRID) { Array(SIZE_GRID) { CellState() } }
        val positions = mutableListOf <Pair <Int, Int>>()

        for (row in 0 until SIZE_GRID) {
            for (col in 0 until SIZE_GRID)
                positions.add(row to col)
        }

        positions.shuffle()
        val placedMines = positions.take(MINE_COUNT).toSet()

        for (row in 0 until SIZE_GRID) {
            for (col in 0 until SIZE_GRID) {
                val hasMine = (row to col) in placedMines
                val adjacent = if (!hasMine) countAdjacentMines(row, col, placedMines) else 0
                makeBoard[row][col] = CellState(hasMine = hasMine, adjacentMines = adjacent)
            }
        }

        board = makeBoard
        gameState = GameState.IN_PROGRESS
        message = ""

    }

    private fun countAdjacentMines (row: Int, col: Int, placedMines : Set<Pair<Int, Int>>) : Int {

        var count = 0
        for (r in -1..1) {
            for (c in -1..1) {

                if (r == 0 && c == 0) continue
                val theRow = row + r; val theCol = col + c

                if (theRow in 0 until SIZE_GRID && theCol in 0 until SIZE_GRID &&
                    (theRow to theCol) in placedMines) count++

            }
        }

        return count

    }

    fun updateGameMode(mode: GameMode) { gameMode = mode }

    fun onCellClicked(cell: BoardCell) {

        if (gameState != GameState.IN_PROGRESS) return

        val row = cell.row; val col = cell.col
        val current = board[row][col]
        if (current.revealed) return

        val newBoard = board.map { it.clone() }.toTypedArray()

        when (gameMode) {

            GameMode.TRY_FIELD -> {

                if (current.hasMine) {

                    for (row in 0 until SIZE_GRID) {
                        for (col in 0 until SIZE_GRID) {
                            if (newBoard[row][col].hasMine) newBoard[row][col] = newBoard[row][col].copy(revealed = true)
                        }
                    }

                    board = newBoard
                    gameState = GameState.LOSE
                    message  =  "YOU LOST, NEVER PLAY AGAIN!! TRASHY AHH \uD83E\uDD23 \uD83E\uDD23"

                } else {
                    newBoard[row][col] = current.copy(revealed = true)
                    board = newBoard
                    message = ""
                }

            }

            GameMode.PLACE_FLAG -> {

                if (current.flagged) {
                    newBoard[row][col] = current.copy(flagged = false)
                    board = newBoard

                } else if (!current.hasMine) {
                    newBoard[row][col] = current.copy(flagged = true)
                    board = newBoard
                    gameState = GameState.LOSE
                    message = "YOU LOST!! NO MINE GOOFY AHH \uD83D\uDE1B✌\uFE0F"

                } else {
                    newBoard[row][col] = current.copy(flagged = true)
                    board = newBoard
                    checkWin(newBoard)
                }

            }
        }
    }

    private fun checkWin(theBoard: Array<Array<CellState>>) {

        val flaggedMines = (0 until SIZE_GRID).all {
            row -> (0 until SIZE_GRID).all {
                col -> val cell = theBoard[row][col]
                if (cell.hasMine) cell.flagged else true
            }
        }

        if (flaggedMines) {
            gameState = GameState.WIN
            message = "YOU WIN!! SMART HUMAN, ALL MINES REVEALED ✌\uFE0F\uD83C\uDF89\uD83D\uDE31"
        }

    }

    fun resetGame() { theBoard() }

}