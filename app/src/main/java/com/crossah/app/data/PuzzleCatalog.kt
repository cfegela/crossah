package com.crossah.app.data

import com.crossah.app.engine.CharacterDef
import com.crossah.app.engine.Difficulty
import com.crossah.app.engine.PuzzleDefinition
import com.crossah.app.engine.Rule

object PuzzleCatalog {

    private const val C_BLUE = 0xFF3B82F6
    private const val C_TEAL = 0xFF14B8A6
    private const val C_EMERALD = 0xFF10B981
    private const val C_AMBER = 0xFFF59E0B
    private const val C_ORANGE = 0xFFF97316
    private const val C_RED = 0xFFEF4444
    private const val C_ROSE = 0xFFF43F5E
    private const val C_PURPLE = 0xFF8B5CF6
    private const val C_INDIGO = 0xFF6366F1
    private const val C_SLATE = 0xFF64748B
    private const val C_BROWN = 0xFFB45309
    private const val C_PINK = 0xFFEC4899

    val allPuzzles: List<PuzzleDefinition> = listOf(
        // =========================================================================
        // EASY (10 Puzzles)
        // =========================================================================
        PuzzleDefinition(
            id = "easy_01",
            title = "Wolf, Goat & Cabbage",
            difficulty = Difficulty.EASY,
            story = "Help the farmer ferry a wolf, a goat, and a cabbage safely across the river.",
            rulesSummary = listOf(
                "Boat holds 2; only the Farmer can row.",
                "Wolf and Goat cannot be left together without the Farmer.",
                "Goat and Cabbage cannot be left together without the Farmer."
            ),
            characters = listOf(
                CharacterDef("farmer", "Farmer", "🧑‍🌾", C_EMERALD, canRow = true),
                CharacterDef("wolf", "Wolf", "🐺", C_SLATE, canRow = false),
                CharacterDef("goat", "Goat", "🐐", C_AMBER, canRow = false),
                CharacterDef("cabbage", "Cabbage", "🥬", C_TEAL, canRow = false)
            ),
            boatCapacity = 2,
            rules = listOf(
                Rule.ForbiddenTogether(
                    aId = "wolf",
                    bId = "goat",
                    guardianIds = setOf("farmer"),
                    message = "The Wolf ate the Goat while the Farmer was away!"
                ),
                Rule.ForbiddenTogether(
                    aId = "goat",
                    bId = "cabbage",
                    guardianIds = setOf("farmer"),
                    message = "The Goat ate the Cabbage while the Farmer was away!"
                )
            )
        ),

        PuzzleDefinition(
            id = "easy_02",
            title = "Two & Two Crossing",
            difficulty = Difficulty.EASY,
            story = "Two explorers and two rival bandits must cross without the explorers being outnumbered.",
            rulesSummary = listOf(
                "Boat holds 2; everyone can row.",
                "On either bank, Bandits may never outnumber Explorers (if any Explorer is present)."
            ),
            characters = listOf(
                CharacterDef("e1", "Explorer 1", "🧭", C_BLUE, group = "explorer"),
                CharacterDef("e2", "Explorer 2", "🧭", C_BLUE, group = "explorer"),
                CharacterDef("b1", "Bandit 1", "🏴‍☠️", C_RED, group = "bandit"),
                CharacterDef("b2", "Bandit 2", "🏴‍☠️", C_RED, group = "bandit")
            ),
            boatCapacity = 2,
            rules = listOf(
                Rule.NoOutnumber(
                    majorityGroup = "bandit",
                    minorityGroup = "explorer",
                    message = "Bandits outnumbered the Explorers!"
                )
            )
        ),

        PuzzleDefinition(
            id = "easy_03",
            title = "Dusk Lantern",
            difficulty = Difficulty.EASY,
            story = "Three hikers share one lantern to cross a rickety bridge before nightfall in 8 minutes.",
            rulesSummary = listOf(
                "Boat/bridge holds 2; crossing speed matches the slower traveler.",
                "Total crossing time must not exceed 8 minutes."
            ),
            characters = listOf(
                CharacterDef("runner", "Runner", "🏃", C_EMERALD, crossTime = 1),
                CharacterDef("hiker", "Hiker", "🥾", C_BLUE, crossTime = 2),
                CharacterDef("elder", "Elder", "🦯", C_PURPLE, crossTime = 5)
            ),
            boatCapacity = 2,
            maxTime = 8
        ),

        PuzzleDefinition(
            id = "easy_04",
            title = "Twin Weight Run",
            difficulty = Difficulty.EASY,
            story = "Two adults and two kids need to cross in a tiny dinghy with a strict 100 kg limit.",
            rulesSummary = listOf(
                "Boat holds up to 2 passengers and at most 100 kg.",
                "Everyone knows how to row."
            ),
            characters = listOf(
                CharacterDef("dad", "Dad", "👨", C_BLUE, weight = 80),
                CharacterDef("mom", "Mom", "👩", C_PURPLE, weight = 80),
                CharacterDef("kid1", "Leo", "🧒", C_EMERALD, weight = 40),
                CharacterDef("kid2", "Maya", "👧", C_TEAL, weight = 40)
            ),
            boatCapacity = 2,
            maxBoatWeight = 100
        ),

        PuzzleDefinition(
            id = "easy_05",
            title = "Two Protective Pairs",
            difficulty = Difficulty.EASY,
            story = "Two noble knights and their partners must cross without leaving any partner with a rival knight.",
            rulesSummary = listOf(
                "Boat holds 2; everyone can row.",
                "A Lady cannot share a bank with the other Knight unless her own Knight is present."
            ),
            characters = listOf(
                CharacterDef("k1", "Red Knight", "🛡️", C_RED, group = "knight"),
                CharacterDef("l1", "Red Lady", "👑", C_ROSE, group = "lady"),
                CharacterDef("k2", "Blue Knight", "🛡️", C_BLUE, group = "knight"),
                CharacterDef("l2", "Blue Lady", "👑", C_INDIGO, group = "lady")
            ),
            boatCapacity = 2,
            rules = listOf(
                Rule.PartnerProtection(
                    protectedId = "l1",
                    protectorId = "k1",
                    dangerGroup = "knight",
                    message = "Red Lady was left with Blue Knight without Red Knight!"
                ),
                Rule.PartnerProtection(
                    protectedId = "l2",
                    protectorId = "k2",
                    dangerGroup = "knight",
                    message = "Blue Lady was left with Red Knight without Blue Knight!"
                )
            )
        ),

        PuzzleDefinition(
            id = "easy_06",
            title = "Guard & Pickpocket",
            difficulty = Difficulty.EASY,
            story = "A town guard escorts a pickpocket alongside two wary merchants.",
            rulesSummary = listOf(
                "Boat holds 2; everyone can row.",
                "The Pickpocket cannot share a bank with any Merchant unless the Guard is there."
            ),
            characters = listOf(
                CharacterDef("guard", "Guard", "👮", C_BLUE, group = "guard"),
                CharacterDef("thief", "Pickpocket", "🦝", C_RED, group = "thief"),
                CharacterDef("m1", "Baker", "🥖", C_AMBER, group = "merchant"),
                CharacterDef("m2", "Jeweler", "💎", C_PURPLE, group = "merchant")
            ),
            boatCapacity = 2,
            rules = listOf(
                Rule.CannotBeAloneWithOthers(
                    actorId = "thief",
                    guardianId = "guard",
                    message = "The Pickpocket robbed a merchant without the Guard watching!"
                )
            )
        ),

        PuzzleDefinition(
            id = "easy_07",
            title = "Harbor Cargo",
            difficulty = Difficulty.EASY,
            story = "Move the crew and a heavy supply crate across on a 100 kg skiff.",
            rulesSummary = listOf(
                "Boat holds up to 2 and at most 100 kg.",
                "The Supply Crate cannot row by itself."
            ),
            characters = listOf(
                CharacterDef("captain", "Captain", "⚓", C_INDIGO, canRow = true, weight = 70),
                CharacterDef("mate", "First Mate", "🧭", C_BLUE, canRow = true, weight = 45),
                CharacterDef("scout", "Scout", "🔭", C_TEAL, canRow = true, weight = 45),
                CharacterDef("crate", "Crate", "📦", C_BROWN, canRow = false, weight = 50)
            ),
            boatCapacity = 2,
            maxBoatWeight = 100
        ),

        PuzzleDefinition(
            id = "easy_08",
            title = "Farmyard Helpers",
            difficulty = Difficulty.EASY,
            story = "The farmer and a helper must transport a hound, a hare, and carrots.",
            rulesSummary = listOf(
                "Boat holds 2; only Farmer and Helper can row.",
                "Hound & Hare need the Farmer nearby.",
                "Hare & Carrots need either Farmer or Helper nearby."
            ),
            characters = listOf(
                CharacterDef("farmer", "Farmer", "🧑‍🌾", C_EMERALD, canRow = true),
                CharacterDef("helper", "Helper", "🧑‍🔧", C_BLUE, canRow = true),
                CharacterDef("hound", "Hound", "🐕", C_BROWN, canRow = false),
                CharacterDef("hare", "Hare", "🐇", C_PINK, canRow = false),
                CharacterDef("carrots", "Carrots", "🥕", C_ORANGE, canRow = false)
            ),
            boatCapacity = 2,
            rules = listOf(
                Rule.ForbiddenTogether(
                    aId = "hound",
                    bId = "hare",
                    guardianIds = setOf("farmer"),
                    message = "The Hound chased the Hare without the Farmer there!"
                ),
                Rule.ForbiddenTogether(
                    aId = "hare",
                    bId = "carrots",
                    guardianIds = setOf("farmer", "helper"),
                    message = "The Hare nibbled the Carrots unattended!"
                )
            )
        ),

        PuzzleDefinition(
            id = "easy_09",
            title = "Stepping Stone Island",
            difficulty = Difficulty.EASY,
            story = "Use the mid-river island to help a keeper move a fox, a duck, and corn.",
            rulesSummary = listOf(
                "Boat holds 2; only the Keeper can row.",
                "You may stop at the mid-river Island!",
                "Fox & Duck, or Duck & Corn, cannot stay together without the Keeper."
            ),
            characters = listOf(
                CharacterDef("keeper", "Keeper", "🧢", C_EMERALD, canRow = true),
                CharacterDef("fox", "Fox", "🦊", C_ORANGE, canRow = false),
                CharacterDef("duck", "Duck", "🦆", C_AMBER, canRow = false),
                CharacterDef("corn", "Corn", "🌽", C_TEAL, canRow = false)
            ),
            boatCapacity = 2,
            hasIsland = true,
            rules = listOf(
                Rule.ForbiddenTogether(
                    aId = "fox",
                    bId = "duck",
                    guardianIds = setOf("keeper"),
                    message = "The Fox pounced on the Duck without the Keeper!"
                ),
                Rule.ForbiddenTogether(
                    aId = "duck",
                    bId = "corn",
                    guardianIds = setOf("keeper"),
                    message = "The Duck ate the Corn without the Keeper!"
                )
            )
        ),

        PuzzleDefinition(
            id = "easy_10",
            title = "Sunrise Sprint",
            difficulty = Difficulty.EASY,
            story = "Four travelers cross a fog-shrouded river before the ferry closes in 19 minutes.",
            rulesSummary = listOf(
                "Boat holds 2; crossing speed matches the slower traveler.",
                "Finish in 19 minutes or less."
            ),
            characters = listOf(
                CharacterDef("p1", "Sprite", "⚡", C_EMERALD, crossTime = 1),
                CharacterDef("p2", "Guide", "🧭", C_BLUE, crossTime = 2),
                CharacterDef("p3", "Baker", "🥨", C_AMBER, crossTime = 5),
                CharacterDef("p4", "Mayor", "🎩", C_PURPLE, crossTime = 10)
            ),
            boatCapacity = 2,
            maxTime = 19
        ),

        // =========================================================================
        // MEDIUM (10 Puzzles)
        // =========================================================================
        PuzzleDefinition(
            id = "med_01",
            title = "Three & Three Classic",
            difficulty = Difficulty.MEDIUM,
            story = "Three missionaries and three cannibals must cross without missionaries ever being outnumbered.",
            rulesSummary = listOf(
                "Boat holds 2; everyone can row.",
                "Cannibals may never outnumber Missionaries on any bank where a Missionary is present."
            ),
            characters = listOf(
                CharacterDef("m1", "Missionary 1", "🕊️", C_BLUE, group = "missionary"),
                CharacterDef("m2", "Missionary 2", "🕊️", C_BLUE, group = "missionary"),
                CharacterDef("m3", "Missionary 3", "🕊️", C_BLUE, group = "missionary"),
                CharacterDef("c1", "Cannibal 1", "🎭", C_RED, group = "cannibal"),
                CharacterDef("c2", "Cannibal 2", "🎭", C_RED, group = "cannibal"),
                CharacterDef("c3", "Cannibal 3", "🎭", C_RED, group = "cannibal")
            ),
            boatCapacity = 2,
            rules = listOf(
                Rule.NoOutnumber(
                    majorityGroup = "cannibal",
                    minorityGroup = "missionary",
                    message = "Cannibals outnumbered the Missionaries!"
                )
            )
        ),

        PuzzleDefinition(
            id = "med_02",
            title = "Midnight Bridge",
            difficulty = Difficulty.MEDIUM,
            story = "The classic 17-minute torch puzzle! Sending the fastest person back every time won't work.",
            rulesSummary = listOf(
                "Boat/bridge holds 2; crossing time equals the slower passenger.",
                "Reach the far side in 17 minutes or less."
            ),
            characters = listOf(
                CharacterDef("t1", "Dash", "💨", C_EMERALD, crossTime = 1),
                CharacterDef("t2", "Swift", "🦊", C_BLUE, crossTime = 2),
                CharacterDef("t3", "Steady", "🐢", C_AMBER, crossTime = 5),
                CharacterDef("t4", "Heavy", "🐻", C_RED, crossTime = 10)
            ),
            boatCapacity = 2,
            maxTime = 17
        ),

        PuzzleDefinition(
            id = "med_03",
            title = "Three Jealous Couples",
            difficulty = Difficulty.MEDIUM,
            story = "Three royal couples refuse to leave their partner in the company of another suitor.",
            rulesSummary = listOf(
                "Boat holds 2; everyone can row.",
                "No Queen may share a bank with another King unless her own King is present."
            ),
            characters = listOf(
                CharacterDef("k1", "Red King", "🤴", C_RED, group = "king"),
                CharacterDef("q1", "Red Queen", "👸", C_ROSE, group = "queen"),
                CharacterDef("k2", "Blue King", "🤴", C_BLUE, group = "king"),
                CharacterDef("q2", "Blue Queen", "👸", C_INDIGO, group = "queen"),
                CharacterDef("k3", "Green King", "🤴", C_EMERALD, group = "king"),
                CharacterDef("q3", "Green Queen", "👸", C_TEAL, group = "queen")
            ),
            boatCapacity = 2,
            rules = listOf(
                Rule.PartnerProtection("q1", "k1", "king", "Red Queen was left with another King!"),
                Rule.PartnerProtection("q2", "k2", "king", "Blue Queen was left with another King!"),
                Rule.PartnerProtection("q3", "k3", "king", "Green Queen was left with another King!")
            )
        ),

        PuzzleDefinition(
            id = "med_04",
            title = "Family Weight Limit",
            difficulty = Difficulty.MEDIUM,
            story = "A family of four and their dog must cross in a raft rated for 100 kg.",
            rulesSummary = listOf(
                "Boat holds up to 2 passengers and max 100 kg.",
                "The Dog cannot row."
            ),
            characters = listOf(
                CharacterDef("dad", "Dad", "👨", C_BLUE, canRow = true, weight = 90),
                CharacterDef("mom", "Mom", "👩", C_PURPLE, canRow = true, weight = 80),
                CharacterDef("son", "Son", "👦", C_EMERALD, canRow = true, weight = 45),
                CharacterDef("daughter", "Daughter", "👧", C_TEAL, canRow = true, weight = 40),
                CharacterDef("dog", "Dog", "🐶", C_AMBER, canRow = false, weight = 20)
            ),
            boatCapacity = 2,
            maxBoatWeight = 100
        ),

        PuzzleDefinition(
            id = "med_05",
            title = "The One-Oar Bandit",
            difficulty = Difficulty.MEDIUM,
            story = "Three guards and three bandits must cross, but only ONE bandit knows how to row!",
            rulesSummary = listOf(
                "Boat holds 2; all 3 Guards and only the Captain Bandit can row.",
                "Bandits may never outnumber Guards on any bank with a Guard."
            ),
            characters = listOf(
                CharacterDef("g1", "Guard 1", "🛡️", C_BLUE, canRow = true, group = "guard"),
                CharacterDef("g2", "Guard 2", "🛡️", C_BLUE, canRow = true, group = "guard"),
                CharacterDef("g3", "Guard 3", "🛡️", C_BLUE, canRow = true, group = "guard"),
                CharacterDef("b1", "Bandit Capt", "🏴‍☠️", C_ORANGE, canRow = true, group = "bandit"),
                CharacterDef("b2", "Bandit 2", "🗡️", C_RED, canRow = false, group = "bandit"),
                CharacterDef("b3", "Bandit 3", "🗡️", C_RED, canRow = false, group = "bandit")
            ),
            boatCapacity = 2,
            rules = listOf(
                Rule.NoOutnumber(
                    majorityGroup = "bandit",
                    minorityGroup = "guard",
                    message = "Bandits outnumbered the Guards!"
                )
            )
        ),

        PuzzleDefinition(
            id = "med_06",
            title = "Strict Chaperone",
            difficulty = Difficulty.MEDIUM,
            story = "An officer, a thief, parents, and their two young kids must cross safely.",
            rulesSummary = listOf(
                "Boat holds 2; only Officer, Dad, and Mom can row.",
                "The Thief cannot share a bank with anyone else without the Officer."
            ),
            characters = listOf(
                CharacterDef("officer", "Officer", "👮", C_BLUE, canRow = true),
                CharacterDef("thief", "Thief", "🦹", C_RED, canRow = false),
                CharacterDef("dad", "Dad", "👨", C_INDIGO, canRow = true),
                CharacterDef("mom", "Mom", "👩", C_PURPLE, canRow = true),
                CharacterDef("kid1", "Kid 1", "🧒", C_EMERALD, canRow = false),
                CharacterDef("kid2", "Kid 2", "👧", C_TEAL, canRow = false)
            ),
            boatCapacity = 2,
            rules = listOf(
                Rule.CannotBeAloneWithOthers(
                    actorId = "thief",
                    guardianId = "officer",
                    message = "The Thief caused trouble without the Officer present!"
                )
            )
        ),

        PuzzleDefinition(
            id = "med_07",
            title = "Campfire Dash",
            difficulty = Difficulty.MEDIUM,
            story = "Four campers must get across before the rain hits in 18 minutes.",
            rulesSummary = listOf(
                "Boat holds 2; crossing time equals the slower passenger.",
                "Finish in 18 minutes or less."
            ),
            characters = listOf(
                CharacterDef("c1", "Spark", "🔥", C_EMERALD, crossTime = 1),
                CharacterDef("c2", "Trail", "🥾", C_BLUE, crossTime = 3),
                CharacterDef("c3", "Timber", "🪵", C_AMBER, crossTime = 6),
                CharacterDef("c4", "Boulder", "🪨", C_RED, crossTime = 8)
            ),
            boatCapacity = 2,
            maxTime = 18
        ),

        PuzzleDefinition(
            id = "med_08",
            title = "Expedition Relic",
            difficulty = Difficulty.MEDIUM,
            story = "Carry a priceless relic across on a 100 kg raft without tempting the greedy scout.",
            rulesSummary = listOf(
                "Boat holds 2 and max 100 kg; Relic & Gear cannot row.",
                "The Scout cannot be left with the Relic unless the Explorer is present."
            ),
            characters = listOf(
                CharacterDef("explorer", "Explorer", "🤠", C_EMERALD, canRow = true, weight = 60),
                CharacterDef("guide", "Guide", "🧭", C_BLUE, canRow = true, weight = 55),
                CharacterDef("scout", "Scout", "🕵️", C_AMBER, canRow = true, weight = 45),
                CharacterDef("relic", "Relic", "🏺", C_PURPLE, canRow = false, weight = 40),
                CharacterDef("crate", "Gear", "🎒", C_BROWN, canRow = false, weight = 35)
            ),
            boatCapacity = 2,
            maxBoatWeight = 100,
            rules = listOf(
                Rule.ForbiddenTogether(
                    aId = "scout",
                    bId = "relic",
                    guardianIds = setOf("explorer"),
                    message = "The Scout ran off with the Relic without the Explorer!"
                )
            )
        ),

        PuzzleDefinition(
            id = "med_09",
            title = "Island Outpost (4 & 4)",
            difficulty = Difficulty.MEDIUM,
            story = "Four missionaries and four cannibals! Impossible directly with a 2-seat boat—unless you use the Island.",
            rulesSummary = listOf(
                "Boat holds 2; everyone can row. Use the mid-river Island!",
                "Cannibals may never outnumber Missionaries on any bank or on the Island."
            ),
            characters = listOf(
                CharacterDef("m1", "Missionary 1", "🕊️", C_BLUE, group = "missionary"),
                CharacterDef("m2", "Missionary 2", "🕊️", C_BLUE, group = "missionary"),
                CharacterDef("m3", "Missionary 3", "🕊️", C_BLUE, group = "missionary"),
                CharacterDef("m4", "Missionary 4", "🕊️", C_BLUE, group = "missionary"),
                CharacterDef("c1", "Cannibal 1", "🎭", C_RED, group = "cannibal"),
                CharacterDef("c2", "Cannibal 2", "🎭", C_RED, group = "cannibal"),
                CharacterDef("c3", "Cannibal 3", "🎭", C_RED, group = "cannibal"),
                CharacterDef("c4", "Cannibal 4", "🎭", C_RED, group = "cannibal")
            ),
            boatCapacity = 2,
            hasIsland = true,
            rules = listOf(
                Rule.NoOutnumber(
                    majorityGroup = "cannibal",
                    minorityGroup = "missionary",
                    message = "Cannibals outnumbered the Missionaries!"
                )
            )
        ),

        PuzzleDefinition(
            id = "med_10",
            title = "Menagerie Ferry",
            difficulty = Difficulty.MEDIUM,
            story = "A ranger must ferry five feisty animals and grain across in a 3-seat boat.",
            rulesSummary = listOf(
                "Boat holds 3; only the Ranger can row.",
                "Without Ranger: Hound attacks Fox & Cat; Fox & Cat chase Duck; Duck eats Corn."
            ),
            characters = listOf(
                CharacterDef("ranger", "Ranger", "🧑‍🌾", C_EMERALD, canRow = true),
                CharacterDef("hound", "Hound", "🐕", C_BROWN, canRow = false),
                CharacterDef("fox", "Fox", "🦊", C_ORANGE, canRow = false),
                CharacterDef("cat", "Cat", "🐈", C_PURPLE, canRow = false),
                CharacterDef("duck", "Duck", "🦆", C_AMBER, canRow = false),
                CharacterDef("corn", "Corn", "🌽", C_TEAL, canRow = false)
            ),
            boatCapacity = 3,
            hasIsland = false,
            rules = listOf(
                Rule.ForbiddenTogether("hound", "fox", setOf("ranger"), "The Hound chased the Fox!"),
                Rule.ForbiddenTogether("hound", "cat", setOf("ranger"), "The Hound chased the Cat!"),
                Rule.ForbiddenTogether("fox", "duck", setOf("ranger"), "The Fox grabbed the Duck!"),
                Rule.ForbiddenTogether("cat", "duck", setOf("ranger"), "The Cat pounced on the Duck!"),
                Rule.ForbiddenTogether("duck", "corn", setOf("ranger"), "The Duck ate the Corn!")
            )
        ),

        // =========================================================================
        // HARD (10 Puzzles)
        // =========================================================================
        PuzzleDefinition(
            id = "hard_01",
            title = "The Great Family Crossing",
            difficulty = Difficulty.HARD,
            story = "The legendary 8-person logic test! Every family tension and the thief must be balanced.",
            rulesSummary = listOf(
                "Boat holds 2; only Officer, Dad, and Mom can row.",
                "Thief cannot stay with any family member without the Officer.",
                "Dad cannot stay with Daughters without Mom; Mom cannot stay with Sons without Dad."
            ),
            characters = listOf(
                CharacterDef("officer", "Officer", "👮", C_BLUE, canRow = true, group = "officer"),
                CharacterDef("thief", "Thief", "🦹", C_RED, canRow = false, group = "thief"),
                CharacterDef("dad", "Dad", "👨", C_INDIGO, canRow = true, group = "dad"),
                CharacterDef("mom", "Mom", "👩", C_PURPLE, canRow = true, group = "mom"),
                CharacterDef("son1", "Son 1", "👦", C_EMERALD, canRow = false, group = "son"),
                CharacterDef("son2", "Son 2", "👦", C_EMERALD, canRow = false, group = "son"),
                CharacterDef("dau1", "Daughter 1", "👧", C_PINK, canRow = false, group = "daughter"),
                CharacterDef("dau2", "Daughter 2", "👧", C_PINK, canRow = false, group = "daughter")
            ),
            boatCapacity = 2,
            rules = listOf(
                Rule.CannotBeAloneWithOthers(
                    actorId = "thief",
                    guardianId = "officer",
                    message = "The Thief harmed the family without the Officer!"
                ),
                Rule.ForbiddenGroupWithoutGuardian(
                    actorGroup = "dad",
                    victimGroup = "daughter",
                    guardianGroup = "mom",
                    message = "Dad upset a Daughter without Mom present!"
                ),
                Rule.ForbiddenGroupWithoutGuardian(
                    actorGroup = "mom",
                    victimGroup = "son",
                    guardianGroup = "dad",
                    message = "Mom upset a Son without Dad present!"
                )
            )
        ),

        PuzzleDefinition(
            id = "hard_02",
            title = "Five-Person Storm Bridge",
            difficulty = Difficulty.HARD,
            story = "Five hikers must cross before the storm washes the bridge away in exactly 29 minutes.",
            rulesSummary = listOf(
                "Boat/bridge holds 2; crossing speed equals the slower person.",
                "Total time must not exceed 29 minutes."
            ),
            characters = listOf(
                CharacterDef("h1", "Bolt", "⚡", C_EMERALD, crossTime = 1),
                CharacterDef("h2", "Fox", "🦊", C_TEAL, crossTime = 3),
                CharacterDef("h3", "Stag", "🦌", C_BLUE, crossTime = 6),
                CharacterDef("h4", "Ox", "🐂", C_AMBER, crossTime = 8),
                CharacterDef("h5", "Mammoth", "🦣", C_RED, crossTime = 12)
            ),
            boatCapacity = 2,
            maxTime = 29
        ),

        PuzzleDefinition(
            id = "hard_03",
            title = "Four Couples & An Island",
            difficulty = Difficulty.HARD,
            story = "Four jealous couples cannot cross directly in a 2-seat boat—the Island is your only hope!",
            rulesSummary = listOf(
                "Boat holds 2; everyone can row. Mid-river Island available.",
                "No Queen may share any bank or the Island with another King without her own King."
            ),
            characters = listOf(
                CharacterDef("k1", "Red King", "🤴", C_RED, group = "king"),
                CharacterDef("q1", "Red Queen", "👸", C_ROSE, group = "queen"),
                CharacterDef("k2", "Blue King", "🤴", C_BLUE, group = "king"),
                CharacterDef("q2", "Blue Queen", "👸", C_INDIGO, group = "queen"),
                CharacterDef("k3", "Green King", "🤴", C_EMERALD, group = "king"),
                CharacterDef("q3", "Green Queen", "👸", C_TEAL, group = "queen"),
                CharacterDef("k4", "Gold King", "🤴", C_AMBER, group = "king"),
                CharacterDef("q4", "Gold Queen", "👸", C_ORANGE, group = "queen")
            ),
            boatCapacity = 2,
            hasIsland = true,
            rules = listOf(
                Rule.PartnerProtection("q1", "k1", "king", "Red Queen was left with another King!"),
                Rule.PartnerProtection("q2", "k2", "king", "Blue Queen was left with another King!"),
                Rule.PartnerProtection("q3", "k3", "king", "Green Queen was left with another King!"),
                Rule.PartnerProtection("q4", "k4", "king", "Gold Queen was left with another King!")
            )
        ),

        PuzzleDefinition(
            id = "hard_04",
            title = "Four & Four (Big Boat)",
            difficulty = Difficulty.HARD,
            story = "Four missionaries and four cannibals cross in a 3-seat raft with no island.",
            rulesSummary = listOf(
                "Boat holds up to 3; everyone can row.",
                "Cannibals may never outnumber Missionaries on either bank."
            ),
            characters = listOf(
                CharacterDef("m1", "Missionary 1", "🕊️", C_BLUE, group = "missionary"),
                CharacterDef("m2", "Missionary 2", "🕊️", C_BLUE, group = "missionary"),
                CharacterDef("m3", "Missionary 3", "🕊️", C_BLUE, group = "missionary"),
                CharacterDef("m4", "Missionary 4", "🕊️", C_BLUE, group = "missionary"),
                CharacterDef("c1", "Cannibal 1", "🎭", C_RED, group = "cannibal"),
                CharacterDef("c2", "Cannibal 2", "🎭", C_RED, group = "cannibal"),
                CharacterDef("c3", "Cannibal 3", "🎭", C_RED, group = "cannibal"),
                CharacterDef("c4", "Cannibal 4", "🎭", C_RED, group = "cannibal")
            ),
            boatCapacity = 3,
            rules = listOf(
                Rule.NoOutnumber(
                    majorityGroup = "cannibal",
                    minorityGroup = "missionary",
                    message = "Cannibals outnumbered the Missionaries!"
                )
            )
        ),

        PuzzleDefinition(
            id = "hard_05",
            title = "The Two Ferrymen",
            difficulty = Difficulty.HARD,
            story = "Three missionaries and three cannibals, but only ONE from each group knows how to row!",
            rulesSummary = listOf(
                "Boat holds 2; ONLY Lead Missionary and Lead Cannibal can row.",
                "Cannibals may never outnumber Missionaries on either bank."
            ),
            characters = listOf(
                CharacterDef("m1", "Lead Monk", "⛵", C_BLUE, canRow = true, group = "missionary"),
                CharacterDef("m2", "Monk 2", "🕊️", C_INDIGO, canRow = false, group = "missionary"),
                CharacterDef("m3", "Monk 3", "🕊️", C_INDIGO, canRow = false, group = "missionary"),
                CharacterDef("c1", "Lead Raider", "🚣", C_ORANGE, canRow = true, group = "cannibal"),
                CharacterDef("c2", "Raider 2", "🎭", C_RED, canRow = false, group = "cannibal"),
                CharacterDef("c3", "Raider 3", "🎭", C_RED, canRow = false, group = "cannibal")
            ),
            boatCapacity = 2,
            rules = listOf(
                Rule.NoOutnumber(
                    majorityGroup = "cannibal",
                    minorityGroup = "missionary",
                    message = "Raiders outnumbered the Monks!"
                )
            )
        ),

        PuzzleDefinition(
            id = "hard_06",
            title = "Royal Caravan",
            difficulty = Difficulty.HARD,
            story = "Escort the royal family and their treasure chest across a 115 kg ferry.",
            rulesSummary = listOf(
                "Boat holds 2 and max 115 kg; Treasure Chest cannot row.",
                "Neither Prince nor Princess can be with the Chest without King or Queen."
            ),
            characters = listOf(
                CharacterDef("king", "King", "👑", C_AMBER, canRow = true, weight = 90),
                CharacterDef("queen", "Queen", "👸", C_PURPLE, canRow = true, weight = 75),
                CharacterDef("knight", "Knight", "🛡️", C_BLUE, canRow = true, weight = 80),
                CharacterDef("prince", "Prince", "🤴", C_EMERALD, canRow = true, weight = 45),
                CharacterDef("princess", "Princess", "🎀", C_PINK, canRow = true, weight = 40),
                CharacterDef("chest", "Chest", "💰", C_BROWN, canRow = false, weight = 35)
            ),
            boatCapacity = 2,
            maxBoatWeight = 115,
            rules = listOf(
                Rule.ForbiddenTogether(
                    aId = "prince",
                    bId = "chest",
                    guardianIds = setOf("king", "queen"),
                    message = "The Prince opened the Royal Chest without King or Queen!"
                ),
                Rule.ForbiddenTogether(
                    aId = "princess",
                    bId = "chest",
                    guardianIds = setOf("king", "queen"),
                    message = "The Princess opened the Royal Chest without King or Queen!"
                )
            )
        ),

        PuzzleDefinition(
            id = "hard_07",
            title = "Five-Link Food Chain",
            difficulty = Difficulty.HARD,
            story = "A wildlife warden must cross with five rival species on a 3-seat boat—every pairing matters!",
            rulesSummary = listOf(
                "Boat holds 3; only the Warden can row.",
                "Without Warden: Lion hunts Wolf & Rabbit; Wolf hunts Goat & Rabbit; Goat butts Rabbit; Rabbit eats Carrots."
            ),
            characters = listOf(
                CharacterDef("warden", "Warden", "🧑‍🌾", C_EMERALD, canRow = true),
                CharacterDef("lion", "Lion", "🦁", C_AMBER, canRow = false),
                CharacterDef("wolf", "Wolf", "🐺", C_SLATE, canRow = false),
                CharacterDef("goat", "Goat", "🐐", C_BROWN, canRow = false),
                CharacterDef("rabbit", "Rabbit", "🐇", C_PINK, canRow = false),
                CharacterDef("carrots", "Carrots", "🥕", C_ORANGE, canRow = false)
            ),
            boatCapacity = 3,
            rules = listOf(
                Rule.ForbiddenTogether("lion", "wolf", setOf("warden"), "The Lion attacked the Wolf!"),
                Rule.ForbiddenTogether("lion", "rabbit", setOf("warden"), "The Lion caught the Rabbit!"),
                Rule.ForbiddenTogether("wolf", "goat", setOf("warden"), "The Wolf ate the Goat!"),
                Rule.ForbiddenTogether("wolf", "rabbit", setOf("warden"), "The Wolf caught the Rabbit!"),
                Rule.ForbiddenTogether("goat", "rabbit", setOf("warden"), "The Goat scared off the Rabbit!"),
                Rule.ForbiddenTogether("rabbit", "carrots", setOf("warden"), "The Rabbit ate the Carrots!")
            )
        ),

        PuzzleDefinition(
            id = "hard_08",
            title = "Midnight Convoy",
            difficulty = Difficulty.HARD,
            story = "Five night-couriers must cross in exactly 23 minutes with a single lantern.",
            rulesSummary = listOf(
                "Boat/bridge holds 2; crossing speed matches the slower traveler.",
                "Finish in 23 minutes or less."
            ),
            characters = listOf(
                CharacterDef("n1", "Flash", "⚡", C_EMERALD, crossTime = 1),
                CharacterDef("n2", "Hawk", "🦅", C_TEAL, crossTime = 2),
                CharacterDef("n3", "Wolf", "🐺", C_BLUE, crossTime = 4),
                CharacterDef("n4", "Bear", "🐻", C_AMBER, crossTime = 7),
                CharacterDef("n5", "Moose", "🫎", C_RED, crossTime = 11)
            ),
            boatCapacity = 2,
            maxTime = 23
        ),

        PuzzleDefinition(
            id = "hard_09",
            title = "Prisoner Transfer",
            difficulty = Difficulty.HARD,
            story = "Two guards escort two prisoners alongside two civilians using the river island.",
            rulesSummary = listOf(
                "Boat holds 2; everyone can row. Mid-river Island available.",
                "Prisoners may never outnumber Guards on any shore with a Guard.",
                "Prisoners may never share a shore with Civilians unless a Guard is present."
            ),
            characters = listOf(
                CharacterDef("g1", "Guard 1", "👮", C_BLUE, group = "guard"),
                CharacterDef("g2", "Guard 2", "👮", C_BLUE, group = "guard"),
                CharacterDef("p1", "Prisoner 1", "⛓️", C_RED, group = "prisoner"),
                CharacterDef("p2", "Prisoner 2", "⛓️", C_RED, group = "prisoner"),
                CharacterDef("v1", "Civilian 1", "🧑", C_EMERALD, group = "civilian"),
                CharacterDef("v2", "Civilian 2", "👩", C_TEAL, group = "civilian")
            ),
            boatCapacity = 2,
            hasIsland = true,
            rules = listOf(
                Rule.NoOutnumber(
                    majorityGroup = "prisoner",
                    minorityGroup = "guard",
                    message = "Prisoners overpowered a Guard!"
                ),
                Rule.ForbiddenGroupWithoutGuardian(
                    actorGroup = "prisoner",
                    victimGroup = "civilian",
                    guardianGroup = "guard",
                    message = "A Prisoner was left with a Civilian without a Guard!"
                )
            )
        ),

        PuzzleDefinition(
            id = "hard_10",
            title = "Grandmaster Crossing",
            difficulty = Difficulty.HARD,
            story = "Weight limits, non-rowers, a bandit, a gold safe, AND an island—the ultimate river challenge!",
            rulesSummary = listOf(
                "Boat holds 2 and max 110 kg. Mid-river Island available.",
                "Bandit & Gold Safe cannot row.",
                "Bandit cannot be with anyone else without the Warden.",
                "Apprentice cannot be with the Gold Safe without Captain or Engineer."
            ),
            characters = listOf(
                CharacterDef("captain", "Captain", "⚓", C_INDIGO, canRow = true, weight = 80),
                CharacterDef("warden", "Warden", "👮", C_BLUE, canRow = true, weight = 65),
                CharacterDef("engineer", "Engineer", "🔧", C_TEAL, canRow = true, weight = 55),
                CharacterDef("apprentice", "Apprentice", "🧢", C_EMERALD, canRow = true, weight = 45),
                CharacterDef("bandit", "Bandit", "🦹", C_RED, canRow = false, weight = 45),
                CharacterDef("safe", "Gold Safe", "🔐", C_AMBER, canRow = false, weight = 40)
            ),
            boatCapacity = 2,
            maxBoatWeight = 110,
            hasIsland = true,
            rules = listOf(
                Rule.CannotBeAloneWithOthers(
                    actorId = "bandit",
                    guardianId = "warden",
                    message = "The Bandit struck without the Warden present!"
                ),
                Rule.ForbiddenTogether(
                    aId = "apprentice",
                    bId = "safe",
                    guardianIds = setOf("captain", "engineer"),
                    message = "The Apprentice tampered with the Gold Safe unsupervised!"
                )
            )
        )
    )

    fun byDifficulty(difficulty: Difficulty): List<PuzzleDefinition> =
        allPuzzles.filter { it.difficulty == difficulty }

    fun byId(id: String): PuzzleDefinition? =
        allPuzzles.find { it.id == id }
}
