package com.crossah.app.engine

import java.util.ArrayDeque
import java.util.PriorityQueue

data class SolutionResult(
    val isSolvable: Boolean,
    val optimalMoves: Int,
    val optimalTime: Int?,
    val path: List<CrossingMove>
)

object PuzzleSolver {

    private data class CompactState(
        val locations: List<Bank>,
        val boatBank: Bank
    )

    private data class ParentLink(
        val prev: CompactState,
        val move: CrossingMove
    )

    private data class WeightedNode(
        val state: CompactState,
        val elapsedTime: Int,
        val moves: Int
    ) : Comparable<WeightedNode> {
        override fun compareTo(other: WeightedNode): Int {
            val timeCmp = elapsedTime.compareTo(other.elapsedTime)
            if (timeCmp != 0) return timeCmp
            return moves.compareTo(other.moves)
        }
    }

    fun solve(puzzle: PuzzleDefinition): SolutionResult {
        val initial = GameEngine.initialState(puzzle)
        return solveFrom(puzzle, initial)
    }

    /**
     * Computes an optimal solution from any current [GameState] (treating boarded passengers
     * as currently standing on [GameState.boatBank] so hints always suggest the full next crossing).
     */
    fun solveFrom(puzzle: PuzzleDefinition, state: GameState): SolutionResult {
        val chars = puzzle.characters
        val n = chars.size
        val startLocations = chars.map { state.locations[it.id] ?: Bank.LEFT }
        val start = CompactState(startLocations, state.boatBank)
        val goalLocations = List(n) { Bank.RIGHT }

        if (startLocations == goalLocations) {
            return SolutionResult(
                isSolvable = true,
                optimalMoves = 0,
                optimalTime = if (puzzle.usesTime) 0 else null,
                path = emptyList()
            )
        }

        val maxTime = puzzle.maxTime
        return if (maxTime != null) {
            solveWeighted(puzzle, start, goalLocations, state.elapsedTime, maxTime)
        } else {
            solveUnweighted(puzzle, start, goalLocations)
        }
    }

    fun getNextHint(puzzle: PuzzleDefinition, state: GameState): CrossingMove? {
        if (state.status != GameStatus.PLAYING) return null
        val result = solveFrom(puzzle, state)
        if (!result.isSolvable || result.path.isEmpty()) return null
        return result.path.first()
    }

    private fun solveUnweighted(
        puzzle: PuzzleDefinition,
        start: CompactState,
        goalLocations: List<Bank>
    ): SolutionResult {
        val queue = ArrayDeque<CompactState>()
        val parents = HashMap<CompactState, ParentLink?>()
        queue.add(start)
        parents[start] = null

        val maxVisited = 250_000

        while (queue.isNotEmpty() && parents.size < maxVisited) {
            val curr = queue.removeFirst()
            for ((nextState, move) in generateValidTransitions(puzzle, curr)) {
                if (nextState in parents) continue
                parents[nextState] = ParentLink(curr, move)
                if (nextState.locations == goalLocations) {
                    val path = reconstructPath(nextState, parents)
                    return SolutionResult(
                        isSolvable = true,
                        optimalMoves = path.size,
                        optimalTime = null,
                        path = path
                    )
                }
                queue.addLast(nextState)
            }
        }

        return SolutionResult(
            isSolvable = false,
            optimalMoves = -1,
            optimalTime = null,
            path = emptyList()
        )
    }

    private fun solveWeighted(
        puzzle: PuzzleDefinition,
        start: CompactState,
        goalLocations: List<Bank>,
        initialElapsedTime: Int,
        maxTime: Int
    ): SolutionResult {
        val pq = PriorityQueue<WeightedNode>()
        val bestCost = HashMap<CompactState, Pair<Int, Int>>()
        val parents = HashMap<CompactState, ParentLink?>()

        pq.add(WeightedNode(start, initialElapsedTime, 0))
        bestCost[start] = initialElapsedTime to 0
        parents[start] = null

        val maxVisited = 250_000

        while (pq.isNotEmpty() && bestCost.size < maxVisited) {
            val node = pq.poll() ?: break
            val recorded = bestCost[node.state]
            if (recorded != null && (node.elapsedTime > recorded.first ||
                    (node.elapsedTime == recorded.first && node.moves > recorded.second))
            ) {
                continue
            }

            if (node.state.locations == goalLocations) {
                val path = reconstructPath(node.state, parents)
                return SolutionResult(
                    isSolvable = true,
                    optimalMoves = path.size,
                    optimalTime = node.elapsedTime - initialElapsedTime,
                    path = path
                )
            }

            for ((nextState, move) in generateValidTransitions(puzzle, node.state)) {
                val nextTime = node.elapsedTime + move.tripTime
                if (nextTime > maxTime) continue
                val nextMoves = node.moves + 1
                val prevBest = bestCost[nextState]
                if (prevBest == null ||
                    nextTime < prevBest.first ||
                    (nextTime == prevBest.first && nextMoves < prevBest.second)
                ) {
                    bestCost[nextState] = nextTime to nextMoves
                    parents[nextState] = ParentLink(node.state, move)
                    pq.add(WeightedNode(nextState, nextTime, nextMoves))
                }
            }
        }

        return SolutionResult(
            isSolvable = false,
            optimalMoves = -1,
            optimalTime = null,
            path = emptyList()
        )
    }

    private fun generateValidTransitions(
        puzzle: PuzzleDefinition,
        curr: CompactState
    ): List<Pair<CompactState, CrossingMove>> {
        val chars = puzzle.characters
        val fromBank = curr.boatBank
        val indicesOnBank = ArrayList<Int>(chars.size)
        for (i in chars.indices) {
            if (curr.locations[i] == fromBank) {
                indicesOnBank.add(i)
            }
        }
        if (indicesOnBank.isEmpty()) return emptyList()

        val targetBanks = puzzle.availableBanks.filter { it != fromBank }
        val results = ArrayList<Pair<CompactState, CrossingMove>>()
        val chosen = ArrayList<Int>(puzzle.boatCapacity)

        fun backtrack(startIdx: Int, currentWeight: Int, hasRower: Boolean, currentMaxTime: Int) {
            if (chosen.isNotEmpty() && hasRower) {
                val passengerIds = chosen.map { chars[it].id }.toSet()
                for (targetBank in targetBanks) {
                    val nextLocations = curr.locations.toMutableList()
                    for (idx in chosen) {
                        nextLocations[idx] = targetBank
                    }
                    if (allBanksSafe(puzzle, nextLocations)) {
                        val nextState = CompactState(nextLocations, targetBank)
                        val move = CrossingMove(
                            passengers = passengerIds,
                            from = fromBank,
                            to = targetBank,
                            tripTime = if (puzzle.usesTime) currentMaxTime else 0
                        )
                        results.add(nextState to move)
                    }
                }
            }
            if (chosen.size == puzzle.boatCapacity) return

            for (i in startIdx until indicesOnBank.size) {
                val charIdx = indicesOnBank[i]
                val c = chars[charIdx]
                val nextWeight = currentWeight + c.weight
                if (puzzle.maxBoatWeight != null && nextWeight > puzzle.maxBoatWeight) {
                    continue
                }
                chosen.add(charIdx)
                backtrack(
                    startIdx = i + 1,
                    currentWeight = nextWeight,
                    hasRower = hasRower || c.canRow,
                    currentMaxTime = maxOf(currentMaxTime, c.crossTime)
                )
                chosen.removeAt(chosen.size - 1)
            }
        }

        backtrack(startIdx = 0, currentWeight = 0, hasRower = false, currentMaxTime = 0)
        return results
    }

    private fun allBanksSafe(puzzle: PuzzleDefinition, locations: List<Bank>): Boolean {
        val chars = puzzle.characters
        for (bank in puzzle.availableBanks) {
            val present = HashSet<String>()
            for (i in chars.indices) {
                if (locations[i] == bank) {
                    present.add(chars[i].id)
                }
            }
            if (GameEngine.checkBankSafety(puzzle, bank, present) != null) {
                return false
            }
        }
        return true
    }

    private fun reconstructPath(
        goal: CompactState,
        parents: Map<CompactState, ParentLink?>
    ): List<CrossingMove> {
        val path = ArrayList<CrossingMove>()
        var cursor: CompactState? = goal
        while (cursor != null) {
            val link = parents[cursor] ?: break
            path.add(link.move)
            cursor = link.prev
        }
        path.reverse()
        return path
    }
}
