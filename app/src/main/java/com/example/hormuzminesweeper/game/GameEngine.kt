package com.example.hormuzminesweeper.game

import kotlin.random.Random

class GameEngine(private val config: BoardConfig) {
    private val rows = config.rows
    private val cols = config.cols
    private val totalMines = config.mines

    val grid: Array<Array<Cell>>
    var isGameOver: Boolean = false
        private set
    var isWin: Boolean = false
        private set

    var elapsedSeconds: Int = 0
        private set

    private var started = false

    val minesRemaining: Int
        get() = totalMines - grid.sumOf { row -> row.count { it.state == CellState.Flagged } }

    init {
        grid = Array(rows) { r -> Array(cols) { c -> Cell(r, c) } }
    }

    fun tick() {
        if (started && !isGameOver && !isWin) elapsedSeconds++
    }

    fun toggleFlag(r: Int, c: Int) {
        if (isGameOver || isWin) return
        val cell = grid.getOrNull(r)?.getOrNull(c) ?: return
        if (cell.state == CellState.Revealed) return
        cell.state = if (cell.state == CellState.Flagged) CellState.Hidden else CellState.Flagged
        checkWin()
    }

    fun reveal(r: Int, c: Int) {
        if (isGameOver || isWin) return
        val cell = grid.getOrNull(r)?.getOrNull(c) ?: return
        if (!started) placeMinesAvoiding(r, c)
        if (cell.state != CellState.Hidden) return
        started = true
        floodReveal(r, c)
        if (cell.hasMine) {
            isGameOver = true
            revealAllMines()
        } else {
            checkWin()
        }
    }

    private fun neighbors(r: Int, c: Int): List<Cell> = buildList {
        for (dr in -1..1) for (dc in -1..1) if (!(dr == 0 && dc == 0)) {
            val nr = r + dr; val nc = c + dc
            grid.getOrNull(nr)?.getOrNull(nc)?.let { add(it) }
        }
    }

    private fun placeMinesAvoiding(sr: Int, sc: Int) {
        var placed = 0
        val avoid = (neighbors(sr, sc) + grid[sr][sc]).toSet()
        val rand = Random(System.currentTimeMillis())
        while (placed < totalMines) {
            val r = rand.nextInt(rows)
            val c = rand.nextInt(cols)
            val candidate = grid[r][c]
            if (candidate.hasMine || candidate in avoid) continue
            candidate.hasMine = true
            placed++
        }
        // compute adjacency
        for (r in 0 until rows) for (c in 0 until cols) {
            val cell = grid[r][c]
            cell.adjacent = neighbors(r, c).count { it.hasMine }
        }
    }

    private fun floodReveal(r: Int, c: Int) {
        val stack = ArrayDeque<Cell>()
        val start = grid[r][c]
        stack.add(start)
        while (stack.isNotEmpty()) {
            val cur = stack.removeLast()
            if (cur.state != CellState.Hidden) continue
            cur.state = CellState.Revealed
            if (cur.hasMine) continue
            if (cur.adjacent == 0) {
                neighbors(cur.row, cur.col).forEach {
                    if (it.state == CellState.Hidden && !it.hasMine) stack.add(it)
                }
            }
        }
    }

    private fun revealAllMines() {
        grid.flatten().filter { it.hasMine }.forEach { if (it.state == CellState.Hidden) it.state = CellState.Revealed }
    }

    private fun checkWin() {
        val allClear = grid.flatten().all { cell ->
            if (cell.hasMine) cell.state != CellState.Revealed else cell.state == CellState.Revealed
        }
        if (allClear && !isGameOver) isWin = true
    }
}

