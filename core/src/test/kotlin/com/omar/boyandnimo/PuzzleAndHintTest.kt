package com.omar.boyandnimo

import com.omar.boyandnimo.hint.HintManager
import com.omar.boyandnimo.model.GameSaveData
import com.omar.boyandnimo.model.PuzzleId
import com.omar.boyandnimo.model.SceneId
import com.omar.boyandnimo.puzzle.PuzzleSystem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PuzzleAndHintTest {

    @Test
    fun canonicalBookPuzzleAnswersValidateInBothLanguages() {
        val save = GameSaveData()
        val puzzles = PuzzleSystem { save }

        assertTrue(puzzles.attemptSolve(PuzzleId.P1_SHADOW_ANIMAL, "squirrel"))
        assertTrue(puzzles.isSolved(PuzzleId.P1_SHADOW_ANIMAL))

        assertTrue(puzzles.attemptSolve(PuzzleId.P1B_BERRY_MATH, "5"))
        assertTrue(puzzles.attemptSolve(PuzzleId.P2_WORM_RIDDLE, "Worm"))
        assertTrue(puzzles.attemptSolve(PuzzleId.P3_MOLE_ACROSTIC, "MOLE"))
        assertTrue(puzzles.attemptSolve(PuzzleId.P4_LIMO_FISH, "Salmon"))
        assertFalse(puzzles.attemptSolve(PuzzleId.P4_LIMO_FISH, "Shark"))
    }

    @Test
    fun hintManagerEscalatesThroughThreeLevelsAndLoopsSafely() {
        val hints = HintManager()
        val save = GameSaveData()

        val (l1, k1) = hints.nextHintKey(SceneId.CH1_BEDROOM, save)
        val (l2, k2) = hints.nextHintKey(SceneId.CH1_BEDROOM, save)
        val (l3, k3) = hints.nextHintKey(SceneId.CH1_BEDROOM, save)
        val (l4, k4) = hints.nextHintKey(SceneId.CH1_BEDROOM, save)

        assertEquals(1, l1)
        assertEquals("ch1.hint.1", k1)
        assertEquals(2, l2)
        assertEquals("ch1.hint.2", k2)
        assertEquals(3, l3)
        assertEquals("ch1.hint.3", k3)
        assertEquals(1, l4)
        assertEquals("ch1.hint.1", k4)
    }
}
