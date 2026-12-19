package com.crossah.app.engine

enum class Difficulty(val label: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard")
}

enum class Bank(val label: String) {
    LEFT("Start Bank"),
    ISLAND("Island"),
    RIGHT("Goal Bank")
}

data class CharacterDef(
    val id: String,
    val name: String,
    val glyph: String,
    val accentColorHex: Long,
    val canRow: Boolean = true,
    val weight: Int = 0,
    val crossTime: Int = 0,
    val group: String? = null
)

data class RuleViolation(
    val bank: Bank? = null,
    val involvedIds: Set<String>,
    val message: String
)

sealed interface Rule {
    fun evaluate(presentIds: Set<String>, allChars: Map<String, CharacterDef>): RuleViolation?

    /**
     * [aId] and [bId] cannot be on the same bank unless at least one of [guardianIds] is also present.
     */
    data class ForbiddenTogether(
        val aId: String,
        val bId: String,
        val guardianIds: Set<String> = emptySet(),
        val message: String
    ) : Rule {
        override fun evaluate(
            presentIds: Set<String>,
            allChars: Map<String, CharacterDef>
        ): RuleViolation? {
            if (aId in presentIds && bId in presentIds && guardianIds.none { it in presentIds }) {
                return RuleViolation(
                    involvedIds = setOf(aId, bId),
                    message = message
                )
            }
            return null
        }
    }

    /**
     * On any bank with at least one member of [minorityGroup], members of [majorityGroup]
     * cannot strictly outnumber members of [minorityGroup].
     */
    data class NoOutnumber(
        val majorityGroup: String,
        val minorityGroup: String,
        val message: String
    ) : Rule {
        override fun evaluate(
            presentIds: Set<String>,
            allChars: Map<String, CharacterDef>
        ): RuleViolation? {
            val majority = presentIds.filter { allChars[it]?.group == majorityGroup }
            val minority = presentIds.filter { allChars[it]?.group == minorityGroup }
            if (minority.isNotEmpty() && majority.size > minority.size) {
                return RuleViolation(
                    involvedIds = (majority + minority).toSet(),
                    message = message
                )
            }
            return null
        }
    }

    /**
     * [protectedId] cannot share a bank with anyone in [dangerGroup] (other than [protectorId])
     * unless [protectorId] is also present on that bank.
     */
    data class PartnerProtection(
        val protectedId: String,
        val protectorId: String,
        val dangerGroup: String,
        val message: String
    ) : Rule {
        override fun evaluate(
            presentIds: Set<String>,
            allChars: Map<String, CharacterDef>
        ): RuleViolation? {
            if (protectedId !in presentIds || protectorId in presentIds) return null
            val threats = presentIds.filter { id ->
                id != protectorId && id != protectedId && allChars[id]?.group == dangerGroup
            }
            if (threats.isNotEmpty()) {
                return RuleViolation(
                    involvedIds = setOf(protectedId) + threats,
                    message = message
                )
            }
            return null
        }
    }

    /**
     * [actorId] cannot be on a bank with any other character unless [guardianId] is also present.
     */
    data class CannotBeAloneWithOthers(
        val actorId: String,
        val guardianId: String,
        val message: String
    ) : Rule {
        override fun evaluate(
            presentIds: Set<String>,
            allChars: Map<String, CharacterDef>
        ): RuleViolation? {
            if (actorId in presentIds && guardianId !in presentIds && presentIds.size > 1) {
                return RuleViolation(
                    involvedIds = presentIds,
                    message = message
                )
            }
            return null
        }
    }

    /**
     * [targetId] cannot be left completely alone on a bank.
     */
    data class CannotBeLeftAlone(
        val targetId: String,
        val message: String
    ) : Rule {
        override fun evaluate(
            presentIds: Set<String>,
            allChars: Map<String, CharacterDef>
        ): RuleViolation? {
            if (presentIds.size == 1 && targetId in presentIds) {
                return RuleViolation(
                    involvedIds = setOf(targetId),
                    message = message
                )
            }
            return null
        }
    }

    /**
     * Any member of [actorGroup] cannot be on a bank with any member of [victimGroup]
     * unless at least one member of [guardianGroup] is also present.
     */
    data class ForbiddenGroupWithoutGuardian(
        val actorGroup: String,
        val victimGroup: String,
        val guardianGroup: String,
        val message: String
    ) : Rule {
        override fun evaluate(
            presentIds: Set<String>,
            allChars: Map<String, CharacterDef>
        ): RuleViolation? {
            val actors = presentIds.filter { allChars[it]?.group == actorGroup }
            val victims = presentIds.filter { allChars[it]?.group == victimGroup }
            val guardians = presentIds.filter { allChars[it]?.group == guardianGroup }
            if (actors.isNotEmpty() && victims.isNotEmpty() && guardians.isEmpty()) {
                return RuleViolation(
                    involvedIds = (actors + victims).toSet(),
                    message = message
                )
            }
            return null
        }
    }
}

data class PuzzleDefinition(
    val id: String,
    val title: String,
    val difficulty: Difficulty,
    val story: String,
    val rulesSummary: List<String>,
    val characters: List<CharacterDef>,
    val boatCapacity: Int,
    val maxBoatWeight: Int? = null,
    val maxTime: Int? = null,
    val hasIsland: Boolean = false,
    val rules: List<Rule> = emptyList()
) {
    val characterMap: Map<String, CharacterDef> by lazy {
        characters.associateBy { it.id }
    }

    val usesWeight: Boolean get() = maxBoatWeight != null
    val usesTime: Boolean get() = maxTime != null
    val hasNonRowers: Boolean get() = characters.any { !it.canRow }

    val availableBanks: List<Bank>
        get() = if (hasIsland) listOf(Bank.LEFT, Bank.ISLAND, Bank.RIGHT)
        else listOf(Bank.LEFT, Bank.RIGHT)
}

data class CrossingMove(
    val passengers: Set<String>,
    val from: Bank,
    val to: Bank,
    val tripTime: Int = 0
)

sealed interface GameStatus {
    data object PLAYING : GameStatus
    data object WON : GameStatus
    data class VIOLATION(val violation: RuleViolation) : GameStatus
}

data class GameState(
    val locations: Map<String, Bank>,
    val boatBank: Bank = Bank.LEFT,
    val boatPassengers: Set<String> = emptySet(),
    val moves: Int = 0,
    val elapsedTime: Int = 0,
    val status: GameStatus = GameStatus.PLAYING
) {
    fun charactersOnBank(bank: Bank): List<String> =
        locations.entries
            .filter { (id, loc) -> loc == bank && id !in boatPassengers }
            .map { it.key }
}

sealed interface CrossingResult {
    data class Success(val newState: GameState, val move: CrossingMove) : CrossingResult
    data class Blocked(val reason: String) : CrossingResult
}
