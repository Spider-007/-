package com.example.hormuzminesweeper.game

data class BoardConfig(val rows: Int, val cols: Int, val mines: Int) {
    companion object {
        fun easy() = BoardConfig(rows = 9, cols = 9, mines = 10)
        fun medium() = BoardConfig(rows = 16, cols = 16, mines = 40)
        fun hard() = BoardConfig(rows = 16, cols = 30, mines = 99)
    }
}

enum class CellState { Hidden, Revealed, Flagged }

data class Cell(
    val row: Int,
    val col: Int,
    var hasMine: Boolean = false,
    var adjacent: Int = 0,
    var state: CellState = CellState.Hidden
)

