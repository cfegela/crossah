package com.crossah.app.engine

object GameEngine {

    fun initialState(puzzle: PuzzleDefinition): GameState {
        return GameState(
            locations = puzzle.characters.associate { it.id to Bank.LEFT },
            boatBank = Bank.LEFT,
            boatPassengers = emptySet(),
            moves = 0,
            elapsedTime = 0,
            status = GameStatus.PLAYING
        )
    }

    fun currentBoatWeight(puzzle: PuzzleDefinition, passengers: Set<String>): Int {
        return passengers.sumOf { puzzle.characterMap[it]?.weight ?: 0 }
    }

    fun currentTripTime(puzzle: PuzzleDefinition, passengers: Set<String>): Int {
        if (!puzzle.usesTime || passengers.isEmpty()) return 0
        return passengers.maxOf { puzzle.characterMap[it]?.crossTime ?: 0 }
    }

    fun boardCharacter(
        puzzle: PuzzleDefinition,
        state: GameState,
        charId: String
    ): Pair<GameState, String?> {
        if (state.status != GameStatus.PLAYING) {
            return state to null
        }
        val charBank = state.locations[charId] ?: return state to null
        if (charId in state.boatPassengers) {
            return state to null
        }
        if (charBank != state.boatBank) {
            return state to "Move the boat to ${charBank.label} first."
        }
        if (state.boatPassengers.size >= puzzle.boatCapacity) {
            return state to "Boat is full (max ${puzzle.boatCapacity})."
        }
        val nextPassengers = state.boatPassengers + charId
        val nextState = state.copy(boatPassengers = nextPassengers)
        val maxWeight = puzzle.maxBoatWeight
        if (maxWeight != null) {
            val w = currentBoatWeight(puzzle, nextPassengers)
            if (w > maxWeight) {
                return nextState to "Overweight: ${w}kg / ${maxWeight}kg max."
            }
        }
        return nextState to null
    }

    fun unboardCharacter(state: GameState, charId: String): GameState {
        if (state.status != GameStatus.PLAYING) return state
        if (charId !in state.boatPassengers) return state
        return state.copy(boatPassengers = state.boatPassengers - charId)
    }

    fun validateBoatForCrossing(
        puzzle: PuzzleDefinition,
        state: GameState,
        targetBank: Bank
    ): String? {
        if (state.status != GameStatus.PLAYING) return "Puzzle is not active."
        if (targetBank == state.boatBank) return "Boat is already at ${targetBank.label}."
        if (targetBank !in puzzle.availableBanks) return "${targetBank.label} is not available."

        val passengers = state.boatPassengers
        if (passengers.isEmpty()) {
            return "Drag at least 1 passenger into the boat."
        }
        if (passengers.size > puzzle.boatCapacity) {
            return "Too many passengers (max ${puzzle.boatCapacity})."
        }
        val hasRower = passengers.any { puzzle.characterMap[it]?.canRow == true }
        if (!hasRower) {
            return "Someone who can row must be in the boat!"
        }
        val maxWeight = puzzle.maxBoatWeight
        if (maxWeight != null) {
            val totalWeight = currentBoatWeight(puzzle, passengers)
            if (totalWeight > maxWeight) {
                return "Boat is too heavy (${totalWeight}kg / ${maxWeight}kg max)."
            }
        }
        val maxTime = puzzle.maxTime
        if (maxTime != null) {
            val tripTime = currentTripTime(puzzle, passengers)
            if (state.elapsedTime + tripTime > maxTime) {
                val remaining = maxTime - state.elapsedTime
                return "Too slow! Needs ${tripTime}m, only ${remaining}m left."
            }
        }
        return null
    }

    fun checkBankSafety(
        puzzle: PuzzleDefinition,
        bank: Bank,
        presentIds: Set<String>
    ): RuleViolation? {
        if (presentIds.isEmpty()) return null
        for (rule in puzzle.rules) {
            val violation = rule.evaluate(presentIds, puzzle.characterMap)
            if (violation != null) {
                return violation.copy(bank = bank)
            }
        }
        return null
    }

    fun executeCrossing(
        puzzle: PuzzleDefinition,
        state: GameState,
        targetBank: Bank
    ): CrossingResult {
        val blockReason = validateBoatForCrossing(puzzle, state, targetBank)
        if (blockReason != null) {
            return CrossingResult.Blocked(blockReason)
        }

        val fromBank = state.boatBank
        val passengers = state.boatPassengers
        val tripTime = currentTripTime(puzzle, passengers)

        val newLocations = state.locations.toMutableMap()
        for (id in passengers) {
            newLocations[id] = targetBank
        }

        // Check departure bank first (most intuitive failure feedback), then arrival bank, then any other bank.
        val banksToCheck = listOf(fromBank, targetBank) +
            puzzle.availableBanks.filter { it != fromBank && it != targetBank }

        var foundViolation: RuleViolation? = null
        for (bank in banksToCheck) {
            val present = newLocations.entries
                .filter { it.value == bank }
                .map { it.key }
                .toSet()
            val v = checkBankSafety(puzzle, bank, present)
            if (v != null) {
                foundViolation = v
                break
            }
        }

        val allOnRight = newLocations.values.all { it == Bank.RIGHT }
        val nextStatus = when {
            foundViolation != null -> GameStatus.VIOLATION(foundViolation)
            allOnRight -> GameStatus.WON
            else -> GameStatus.PLAYING
        }

        val nextState = GameState(
            locations = newLocations,
            boatBank = targetBank,
            boatPassengers = emptySet(),
            moves = state.moves + 1,
            elapsedTime = state.elapsedTime + tripTime,
            status = nextStatus
        )
        return CrossingResult.Success(
            newState = nextState,
            move = CrossingMove(
                passengers = passengers,
                from = fromBank,
                to = targetBank,
                tripTime = tripTime
            )
        )
    }
}
