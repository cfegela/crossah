package com.crossah.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.crossah.app.data.ProgressStore
import com.crossah.app.data.PuzzleCatalog
import com.crossah.app.data.PuzzleProgress
import com.crossah.app.engine.Bank
import com.crossah.app.engine.CrossingMove
import com.crossah.app.engine.CrossingResult
import com.crossah.app.engine.Difficulty
import com.crossah.app.engine.GameEngine
import com.crossah.app.engine.GameState
import com.crossah.app.engine.GameStatus
import com.crossah.app.engine.PuzzleDefinition
import com.crossah.app.engine.PuzzleSolver
import com.crossah.app.engine.SolutionResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class DifficultyFilter(val label: String) {
    ALL("All"),
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard");

    fun matches(difficulty: Difficulty): Boolean = when (this) {
        ALL -> true
        EASY -> difficulty == Difficulty.EASY
        MEDIUM -> difficulty == Difficulty.MEDIUM
        HARD -> difficulty == Difficulty.HARD
    }
}

data class HintDisplay(
    val move: CrossingMove?,
    val message: String
)

data class CrossahUiState(
    val filter: DifficultyFilter = DifficultyFilter.ALL,
    val currentPuzzle: PuzzleDefinition = PuzzleCatalog.allPuzzles.first(),
    val gameState: GameState = GameEngine.initialState(PuzzleCatalog.allPuzzles.first()),
    val optimalSolution: SolutionResult = PuzzleSolver.solve(PuzzleCatalog.allPuzzles.first()),
    val canUndo: Boolean = false,
    val feedbackBanner: String? = null,
    val activeHint: HintDisplay? = null,
    val progressByPuzzleId: Map<String, PuzzleProgress> = emptyMap(),
    val lastEarnedStars: Int = 0,
    val showDifficultyPrompt: Boolean = true,
    val showRulesDialog: Boolean = false,
    val showCatalogSheet: Boolean = false
) {
    val filteredPuzzles: List<PuzzleDefinition>
        get() = PuzzleCatalog.allPuzzles.filter { filter.matches(it.difficulty) }

    val solvedCountInFilter: Int
        get() = filteredPuzzles.count { progressByPuzzleId[it.id]?.solved == true }

    val totalSolvedCount: Int
        get() = progressByPuzzleId.values.count { it.solved }
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val progressStore = ProgressStore(application)
    private val undoStack = ArrayDeque<GameState>()
    private val solutionCache = HashMap<String, SolutionResult>()
    private var randomizedQueue = ArrayDeque<PuzzleDefinition>()

    private val _uiState = MutableStateFlow(CrossahUiState())
    val uiState: StateFlow<CrossahUiState> = _uiState.asStateFlow()

    init {
        val savedProgress = progressStore.loadAll()
        val initialFilter = DifficultyFilter.ALL
        refillQueue(initialFilter, savedProgress, excludeId = null)
        val firstPuzzle = randomizedQueue.removeFirstOrNull() ?: PuzzleCatalog.allPuzzles.first()
        _uiState.value = CrossahUiState(
            filter = initialFilter,
            currentPuzzle = firstPuzzle,
            gameState = GameEngine.initialState(firstPuzzle),
            optimalSolution = getOptimalSolution(firstPuzzle),
            progressByPuzzleId = savedProgress,
            showDifficultyPrompt = true,
            showRulesDialog = false
        )
    }

    private fun getOptimalSolution(puzzle: PuzzleDefinition): SolutionResult {
        return solutionCache.getOrPut(puzzle.id) { PuzzleSolver.solve(puzzle) }
    }

    private fun refillQueue(
        filter: DifficultyFilter,
        progress: Map<String, PuzzleProgress>,
        excludeId: String?
    ) {
        val pool = PuzzleCatalog.allPuzzles.filter { filter.matches(it.difficulty) }
        val unsolved = pool.filter { progress[it.id]?.solved != true && it.id != excludeId }.shuffled()
        val solved = pool.filter { progress[it.id]?.solved == true && it.id != excludeId }.shuffled()
        randomizedQueue = ArrayDeque(unsolved + solved)
        if (randomizedQueue.isEmpty() && pool.isNotEmpty()) {
            randomizedQueue = ArrayDeque(pool.shuffled())
        }
    }

    fun startWithDifficulty(difficulty: Difficulty) {
        val filter = when (difficulty) {
            Difficulty.EASY -> DifficultyFilter.EASY
            Difficulty.MEDIUM -> DifficultyFilter.MEDIUM
            Difficulty.HARD -> DifficultyFilter.HARD
        }
        val state = _uiState.value
        refillQueue(filter, state.progressByPuzzleId, excludeId = null)
        val first = randomizedQueue.removeFirstOrNull()
            ?: PuzzleCatalog.byDifficulty(difficulty).first()
        loadPuzzle(first, filter)
        _uiState.update { it.copy(showDifficultyPrompt = false) }
    }

    fun selectDifficultyFilter(filter: DifficultyFilter) {
        val state = _uiState.value
        val currentId = state.currentPuzzle.id
        refillQueue(filter, state.progressByPuzzleId, excludeId = currentId)
        val nextPuzzle = randomizedQueue.removeFirstOrNull()
            ?: PuzzleCatalog.allPuzzles.first { filter.matches(it.difficulty) }
        loadPuzzle(nextPuzzle, filter)
    }

    fun skipToNextPuzzle() {
        val state = _uiState.value
        if (randomizedQueue.isEmpty()) {
            refillQueue(state.filter, state.progressByPuzzleId, excludeId = state.currentPuzzle.id)
        }
        val nextPuzzle = randomizedQueue.removeFirstOrNull() ?: state.currentPuzzle
        loadPuzzle(nextPuzzle, state.filter)
    }

    fun selectPuzzleById(puzzleId: String) {
        val puzzle = PuzzleCatalog.byId(puzzleId) ?: return
        val currentFilter = _uiState.value.filter
        val nextFilter = if (currentFilter.matches(puzzle.difficulty)) {
            currentFilter
        } else {
            DifficultyFilter.ALL
        }
        randomizedQueue.removeAll { it.id == puzzleId }
        loadPuzzle(puzzle, nextFilter)
        _uiState.update { it.copy(showCatalogSheet = false) }
    }

    private fun loadPuzzle(puzzle: PuzzleDefinition, filter: DifficultyFilter) {
        undoStack.clear()
        _uiState.update {
            it.copy(
                filter = filter,
                currentPuzzle = puzzle,
                gameState = GameEngine.initialState(puzzle),
                optimalSolution = getOptimalSolution(puzzle),
                canUndo = false,
                feedbackBanner = null,
                activeHint = null,
                lastEarnedStars = 0,
                showRulesDialog = true
            )
        }
    }

    fun boardCharacter(charId: String) {
        val state = _uiState.value
        val (nextGame, msg) = GameEngine.boardCharacter(state.currentPuzzle, state.gameState, charId)
        _uiState.update {
            it.copy(
                gameState = nextGame,
                feedbackBanner = msg
            )
        }
    }

    fun unboardCharacter(charId: String) {
        val state = _uiState.value
        val nextGame = GameEngine.unboardCharacter(state.gameState, charId)
        _uiState.update {
            it.copy(
                gameState = nextGame,
                feedbackBanner = null
            )
        }
    }

    fun crossTo(targetBank: Bank) {
        val ui = _uiState.value
        val puzzle = ui.currentPuzzle
        val currentGame = ui.gameState

        when (val result = GameEngine.executeCrossing(puzzle, currentGame, targetBank)) {
            is CrossingResult.Blocked -> {
                _uiState.update { it.copy(feedbackBanner = result.reason) }
            }

            is CrossingResult.Success -> {
                undoStack.addLast(currentGame)
                val nextGame = result.newState
                var updatedProgress = ui.progressByPuzzleId
                var earnedStars = ui.lastEarnedStars

                if (nextGame.status == GameStatus.WON) {
                    earnedStars = computeStars(puzzle, nextGame, ui.optimalSolution)
                    val record = progressStore.recordWin(
                        puzzleId = puzzle.id,
                        moves = nextGame.moves,
                        elapsedTime = if (puzzle.usesTime) nextGame.elapsedTime else null,
                        stars = earnedStars
                    )
                    updatedProgress = updatedProgress + (puzzle.id to record)
                }

                _uiState.update {
                    it.copy(
                        gameState = nextGame,
                        canUndo = undoStack.isNotEmpty(),
                        feedbackBanner = null,
                        activeHint = null,
                        progressByPuzzleId = updatedProgress,
                        lastEarnedStars = earnedStars
                    )
                }
            }
        }
    }

    fun undo() {
        val previous = undoStack.removeLastOrNull() ?: return
        _uiState.update {
            it.copy(
                gameState = previous,
                canUndo = undoStack.isNotEmpty(),
                feedbackBanner = null,
                activeHint = null
            )
        }
    }

    fun resetPuzzle() {
        val puzzle = _uiState.value.currentPuzzle
        undoStack.clear()
        _uiState.update {
            it.copy(
                gameState = GameEngine.initialState(puzzle),
                canUndo = false,
                feedbackBanner = null,
                activeHint = null,
                lastEarnedStars = 0
            )
        }
    }

    fun requestHint() {
        val ui = _uiState.value
        val puzzle = ui.currentPuzzle
        val state = ui.gameState
        if (state.status != GameStatus.PLAYING) return

        val move = PuzzleSolver.getNextHint(puzzle, state)
        val hint = if (move != null) {
            val names = move.passengers.mapNotNull { puzzle.characterMap[it]?.name }.joinToString(" & ")
            val timeSuffix = if (puzzle.usesTime) " (${move.tripTime}m)" else ""
            HintDisplay(
                move = move,
                message = "Try sending $names to ${move.to.label}$timeSuffix."
            )
        } else {
            HintDisplay(
                move = null,
                message = "No winning path from this state — tap Undo or Reset!"
            )
        }
        _uiState.update { it.copy(activeHint = hint, feedbackBanner = null) }
    }

    fun dismissHint() {
        _uiState.update { it.copy(activeHint = null) }
    }

    fun dismissFeedback() {
        _uiState.update { it.copy(feedbackBanner = null) }
    }

    fun toggleRulesDialog(show: Boolean) {
        _uiState.update { it.copy(showRulesDialog = show) }
    }

    fun toggleCatalogSheet(show: Boolean) {
        _uiState.update { it.copy(showCatalogSheet = show) }
    }

    private fun computeStars(
        puzzle: PuzzleDefinition,
        wonState: GameState,
        optimal: SolutionResult
    ): Int {
        if (!optimal.isSolvable) return 3
        return if (puzzle.usesTime && optimal.optimalTime != null) {
            when {
                wonState.elapsedTime <= optimal.optimalTime -> 3
                wonState.elapsedTime <= optimal.optimalTime + 2 -> 2
                else -> 1
            }
        } else {
            when {
                wonState.moves <= optimal.optimalMoves -> 3
                wonState.moves <= optimal.optimalMoves + 2 -> 2
                else -> 1
            }
        }
    }
}
