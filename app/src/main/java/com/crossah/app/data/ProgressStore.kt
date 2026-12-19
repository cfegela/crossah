package com.crossah.app.data

import android.content.Context

data class PuzzleProgress(
    val solved: Boolean = false,
    val bestMoves: Int? = null,
    val bestTime: Int? = null,
    val stars: Int = 0
)

class ProgressStore(context: Context) {

    private val prefs = context.getSharedPreferences("crossah_progress", Context.MODE_PRIVATE)

    fun loadAll(): Map<String, PuzzleProgress> {
        val result = mutableMapOf<String, PuzzleProgress>()
        for (puzzle in PuzzleCatalog.allPuzzles) {
            val solved = prefs.getBoolean("${puzzle.id}_solved", false)
            if (solved) {
                val bestMoves = prefs.getInt("${puzzle.id}_moves", -1).takeIf { it > 0 }
                val bestTime = prefs.getInt("${puzzle.id}_time", -1).takeIf { it >= 0 }
                val stars = prefs.getInt("${puzzle.id}_stars", 1)
                result[puzzle.id] = PuzzleProgress(
                    solved = true,
                    bestMoves = bestMoves,
                    bestTime = bestTime,
                    stars = stars
                )
            }
        }
        return result
    }

    fun recordWin(
        puzzleId: String,
        moves: Int,
        elapsedTime: Int?,
        stars: Int
    ): PuzzleProgress {
        val prevSolved = prefs.getBoolean("${puzzleId}_solved", false)
        val prevMoves = prefs.getInt("${puzzleId}_moves", Int.MAX_VALUE)
        val prevTime = prefs.getInt("${puzzleId}_time", Int.MAX_VALUE)
        val prevStars = prefs.getInt("${puzzleId}_stars", 0)

        val bestMoves = if (prevSolved) minOf(prevMoves, moves) else moves
        val bestTime = if (elapsedTime != null) {
            if (prevSolved && prevTime != Int.MAX_VALUE) minOf(prevTime, elapsedTime) else elapsedTime
        } else null
        val bestStars = maxOf(prevStars, stars)

        prefs.edit().apply {
            putBoolean("${puzzleId}_solved", true)
            putInt("${puzzleId}_moves", bestMoves)
            if (bestTime != null) {
                putInt("${puzzleId}_time", bestTime)
            }
            putInt("${puzzleId}_stars", bestStars)
            apply()
        }

        return PuzzleProgress(
            solved = true,
            bestMoves = bestMoves,
            bestTime = bestTime,
            stars = bestStars
        )
    }
}
