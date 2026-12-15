package com.omar.boyandnimo.puzzle

import com.omar.boyandnimo.model.GameSaveData
import com.omar.boyandnimo.model.PuzzleId

/**
 * Canonical puzzle registry and answer validator preserving all original book puzzles
 * and their exact solutions.
 */
class PuzzleSystem(private val saveProvider: () -> GameSaveData) {

    fun isSolved(puzzleId: PuzzleId): Boolean =
        saveProvider().solvedPuzzles.contains(puzzleId.name)

    fun attemptSolve(puzzleId: PuzzleId, rawInput: String): Boolean {
        val normalized = rawInput.trim().uppercase()
        val matches = when (puzzleId) {
            PuzzleId.P1_SHADOW_ANIMAL -> normalized == "SQUIRREL" || normalized == "سنجاب"
            PuzzleId.P1B_BERRY_MATH -> normalized == "5" || normalized == "٥"
            PuzzleId.P2_WORM_RIDDLE -> normalized == "WORM" || normalized == "دودة"
            PuzzleId.P3_MOLE_ACROSTIC -> normalized == "MOLE" || normalized == "خلد"
            PuzzleId.P4_LIMO_FISH -> normalized == "SALMON" || normalized == "سلمون"
        }
        if (matches && !isSolved(puzzleId)) {
            saveProvider().solvedPuzzles.add(puzzleId.name)
        }
        return matches
    }
}
