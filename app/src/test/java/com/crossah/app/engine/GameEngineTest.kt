package com.crossah.app.engine

import com.crossah.app.data.PuzzleCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineTest {

    @Test
    fun blocksCrossingWithoutRower() {
        val wgc = PuzzleCatalog.byId("easy_01")!!
        var state = GameEngine.initialState(wgc)
        state = GameEngine.boardCharacter(wgc, state, "wolf").first
        val res = GameEngine.executeCrossing(wgc, state, Bank.RIGHT)
        assertTrue(res is CrossingResult.Blocked)
        assertTrue((res as CrossingResult.Blocked).reason.contains("row", ignoreCase = true))
    }

    @Test
    fun blocksOverweightCrossing() {
        val twin = PuzzleCatalog.byId("easy_04")!!
        var state = GameEngine.initialState(twin)
        state = GameEngine.boardCharacter(twin, state, "dad").first
        val (overweightState, warn) = GameEngine.boardCharacter(twin, state, "mom")
        assertNotNull(warn)
        val res = GameEngine.executeCrossing(twin, overweightState, Bank.RIGHT)
        assertTrue(res is CrossingResult.Blocked)
        assertTrue((res as CrossingResult.Blocked).reason.contains("heavy", ignoreCase = true))
    }

    @Test
    fun blocksCrossingWhenTimeExceeded() {
        val dusk = PuzzleCatalog.byId("easy_03")!! // maxTime = 8
        var state = GameEngine.initialState(dusk)
        state = GameEngine.boardCharacter(dusk, state, "runner").first
        state = GameEngine.boardCharacter(dusk, state, "elder").first // 5m
        state = (GameEngine.executeCrossing(dusk, state, Bank.RIGHT) as CrossingResult.Success).newState
        assertEquals(5, state.elapsedTime)

        // Elder returning alone takes 5m -> 10m > 8m, should be blocked!
        state = GameEngine.boardCharacter(dusk, state, "elder").first
        val blocked = GameEngine.executeCrossing(dusk, state, Bank.LEFT)
        assertTrue(blocked is CrossingResult.Blocked)
        assertTrue((blocked as CrossingResult.Blocked).reason.contains("slow", ignoreCase = true))
    }

    @Test
    fun unboardingRemovesPassengerCleanly() {
        val wgc = PuzzleCatalog.byId("easy_01")!!
        var state = GameEngine.initialState(wgc)
        val (s1, err) = GameEngine.boardCharacter(wgc, state, "farmer")
        assertNull(err)
        assertTrue("farmer" in s1.boatPassengers)
        val s2 = GameEngine.unboardCharacter(s1, "farmer")
        assertTrue(s2.boatPassengers.isEmpty())
        assertTrue("farmer" in s2.charactersOnBank(Bank.LEFT))
    }
}
