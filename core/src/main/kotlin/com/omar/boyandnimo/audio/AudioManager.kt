package com.omar.boyandnimo.audio

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.audio.Music
import com.badlogic.gdx.audio.Sound
import com.badlogic.gdx.utils.Disposable
import com.omar.boyandnimo.model.SettingsData

enum class MusicTrack(val assetPath: String, val isPlaceholderAudio: Boolean) {
    MAIN_MENU("audio/music/menu_magical_jungle.ogg", true),
    CH1_BEDROOM("audio/music/ch1_bedroom_night.ogg", true),
    CH1_RAVENS_DREAM("audio/music/ch1_ravens_dream.ogg", true)
}

enum class SfxCue(val assetPath: String, val isPlaceholderAudio: Boolean) {
    UI_TAP("audio/sfx/ui_tap.wav", true),
    FOOTSTEP_WOOD("audio/sfx/footstep_wood.wav", true),
    LAMP_CLICK("audio/sfx/lamp_click.wav", true),
    CURIO_CHIME("audio/sfx/curio_chime.wav", true),
    RAVEN_CAW("audio/sfx/raven_mysterious.wav", true),
    HINT_PING("audio/sfx/hint_lightbulb.wav", true),
    CHAPTER_COMPLETE("audio/sfx/chapter_complete.wav", true)
}

/**
 * Offline Music & Sound Effect controller supporting smooth volume scaling,
 * pause/resume lifecycle hooks, and explicit tracking of placeholder vs final audio.
 */
class AudioManager(private val settingsProvider: () -> SettingsData) : Disposable {
    private var currentTrack: MusicTrack? = null
    private var currentMusic: Music? = null
    private val sfxCache = HashMap<SfxCue, Sound>()
    private var mutedByLifecycle = false

    fun playMusic(track: MusicTrack, looping: Boolean = true) {
        if (currentTrack == track && currentMusic != null) {
            updateVolumes()
            if (!mutedByLifecycle && currentMusic?.isPlaying == false) {
                currentMusic?.play()
            }
            return
        }

        stopMusic()
        val file = Gdx.files.internal(track.assetPath)
        if (!file.exists()) return

        try {
            val music = Gdx.audio.newMusic(file)
            music.isLooping = looping
            music.volume = effectiveMusicVolume()
            if (!mutedByLifecycle) {
                music.play()
            }
            currentMusic = music
            currentTrack = track
        } catch (_: Exception) {
            currentMusic = null
            currentTrack = null
        }
    }

    fun stopMusic() {
        currentMusic?.stop()
        currentMusic?.dispose()
        currentMusic = null
        currentTrack = null
    }

    fun playSfx(cue: SfxCue, pitch: Float = 1.0f) {
        val vol = effectiveSfxVolume()
        if (vol <= 0.001f || mutedByLifecycle) return

        val sound = sfxCache[cue] ?: run {
            val file = Gdx.files.internal(cue.assetPath)
            if (!file.exists()) return
            try {
                Gdx.audio.newSound(file).also { sfxCache[cue] = it }
            } catch (_: Exception) {
                return
            }
        }
        sound.play(vol, pitch, 0f)
    }

    fun updateVolumes() {
        currentMusic?.volume = effectiveMusicVolume()
    }

    fun onAppPause() {
        mutedByLifecycle = true
        currentMusic?.pause()
    }

    fun onAppResume() {
        mutedByLifecycle = false
        currentMusic?.let {
            it.volume = effectiveMusicVolume()
            it.play()
        }
    }

    private fun effectiveMusicVolume(): Float {
        val s = settingsProvider()
        return (s.masterVolume * s.musicVolume).coerceIn(0f, 1f)
    }

    private fun effectiveSfxVolume(): Float {
        val s = settingsProvider()
        return (s.masterVolume * s.sfxVolume).coerceIn(0f, 1f)
    }

    override fun dispose() {
        stopMusic()
        sfxCache.values.forEach { it.dispose() }
        sfxCache.clear()
    }
}
