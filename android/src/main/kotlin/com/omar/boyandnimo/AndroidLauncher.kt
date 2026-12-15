package com.omar.boyandnimo

import android.os.Bundle
import android.view.KeyEvent
import com.badlogic.gdx.backends.android.AndroidApplication
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration

/**
 * Android 10+ (minSdk 29) landscape launcher for The Boy & Nimo: Lost in the Jungle.
 * Completely offline: zero internet calls, zero ads, immersive mode enabled.
 */
class AndroidLauncher : AndroidApplication() {
    private var gameInstance: BoyAndNimoGame? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val config = AndroidApplicationConfiguration().apply {
            useAccelerometer = false
            useCompass = false
            useGyroscope = false
            useImmersiveMode = true
            numSamples = 2
        }

        val game = BoyAndNimoGame(AndroidTextBridge())
        gameInstance = game
        initialize(game, config)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            val handled = gameInstance?.handleAndroidBack() == true
            if (handled) return true
        }
        return super.onKeyDown(keyCode, event)
    }
}
