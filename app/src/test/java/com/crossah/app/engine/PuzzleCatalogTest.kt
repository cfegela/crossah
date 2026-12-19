package com.crossah.app.engine

import com.crossah.app.data.PuzzleCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PuzzleCatalogTest {

    @Test
    fun catalogHasExactlyTenPuzzlesPerDifficulty() {
        assertEquals(30, PuzzleCatalog.allPuzzles.size)
        assertEquals(10, PuzzleCatalog.byDifficulty(Difficulty.EASY).size)
        assertEquals(10, PuzzleCatalog.byDifficulty(Difficulty.MEDIUM).size)
        assertEquals(10, PuzzleCatalog.byDifficulty(Difficulty.HARD).size)

        val uniqueIds = PuzzleCatalog.allPuzzles.map { it.id }.toSet()
        assertEquals(30, uniqueIds.size)

        val uniqueTitles = PuzzleCatalog.allPuzzles.map { it.title }.toSet()
        assertEquals(30, uniqueTitles.size)
    }

    @Test
    fun everyPuzzleIsSolvableAndEngineMatchesSolver() {
        for (puzzle in PuzzleCatalog.allPuzzles) {
            val solution = PuzzleSolver.solve(puzzle)
            assertTrue(
                "Puzzle '${puzzle.id}' (${puzzle.title}) must be solvable!",
                solution.isSolvable
            )
            assertTrue(
                "Puzzle '${puzzle.id}' (${puzzle.title}) should require at least 3 crossings, got ${solution.optimalMoves}",
                solution.optimalMoves >= 3
            )

            // Replay the solver's path step-by-step through GameEngine to prove 100% consistency.
            var state = GameEngine.initialState(puzzle)
            for (move in solution.path) {
                assertEquals(move.from, state.boatBank)
                for (charId in move.passengers) {
                    val (boarded, err) = GameEngine.boardCharacter(puzzle, state, charId)
                    assertTrue(
                        "Failed to board $charId in ${puzzle.id}: $err",
                        err == null
                    )
                    state = boarded
                }
                val result = GameEngine.executeCrossing(puzzle, state, move.to)
                assertTrue(
                    "Move $move blocked in ${puzzle.id}: $result",
                    result is CrossingResult.Success
                )
                state = (result as CrossingResult.Success).newState
            }

            assertEquals(
                "Puzzle '${puzzle.id}' (${puzzle.title}) should end in WON state",
                GameStatus.WON,
                state.status
            )
            assertEquals(solution.optimalMoves, state.moves)
            if (puzzle.maxTime != null) {
                assertNotNull(solution.optimalTime)
                assertTrue(
                    "Puzzle '${puzzle.id}' exceeded maxTime: ${state.elapsedTime} > ${puzzle.maxTime}",
                    state.elapsedTime <= puzzle.maxTime
                )
            }

            println(
                "[VERIFIED] ${puzzle.difficulty.label.padEnd(6)} | ${puzzle.id.padEnd(8)} | " +
                    "${puzzle.title.padEnd(30)} | optimalMoves=${solution.optimalMoves}" +
                    (solution.optimalTime?.let { " | optimalTime=${it}m/${puzzle.maxTime}m" } ?: "")
            )
        }
    }

    @Test
    fun smartHintWorksFromInitialStateForAllPuzzles() {
        for (puzzle in PuzzleCatalog.allPuzzles) {
            val initial = GameEngine.initialState(puzzle)
            val hint = PuzzleSolver.getNextHint(puzzle, initial)
            assertNotNull("Expected a hint for ${puzzle.id}", hint)
        }
    }

    @Test
    fun ruleViolationDetectedAndUndoable() {
        val wgc = PuzzleCatalog.byId("easy_01")!!
        var state = GameEngine.initialState(wgc)
        // Farmer leaves Wolf and Goat behind by crossing with Cabbage
        state = GameEngine.boardCharacter(wgc, state, "farmer").first
        state = GameEngine.boardCharacter(wgc, state, "cabbage").first
        val result = GameEngine.executeCrossing(wgc, state, Bank.RIGHT)
        assertTrue(result is CrossingResult.Success)
        val after = (result as CrossingResult.Success).newState
        assertTrue(after.status is GameStatus.VIOLATION)
        val violation = (after.status as GameStatus.VIOLATION).violation
        assertEquals(Bank.LEFT, violation.bank)
        assertTrue("wolf" in violation.involvedIds && "goat" in violation.involvedIds)
    }
}
