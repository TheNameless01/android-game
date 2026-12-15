package com.omar.boyandnimo.hint

import com.omar.boyandnimo.model.GameSaveData
import com.omar.boyandnimo.model.SceneId

/**
 * Three-tier progressive hint system (1: subtle nudge, 2: clearer clue, 3: direct next action).
 * Never reveals puzzle answers automatically.
 */
class HintManager {
    private var currentLevel = 0
    private var lastContextKey = ""

    fun resetForScene() {
        currentLevel = 0
        lastContextKey = ""
    }

    fun nextHintKey(scene: SceneId, save: GameSaveData): Pair<Int, String> {
        val contextKey = "${scene.name}:${save.completedObjectives.size}"
        if (contextKey != lastContextKey) {
            currentLevel = 0
            lastContextKey = contextKey
        }
        currentLevel = (currentLevel % 3) + 1

        val key = when (scene) {
            SceneId.CH1_BEDROOM -> "ch1.hint.$currentLevel"
            SceneId.CH1_RAVENS_DREAM -> "ch1.hint.3"
        }
        return currentLevel to key
    }
}
