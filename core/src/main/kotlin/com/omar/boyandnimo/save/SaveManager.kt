package com.omar.boyandnimo.save

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.files.FileHandle
import com.badlogic.gdx.utils.Json
import com.badlogic.gdx.utils.JsonWriter
import com.omar.boyandnimo.model.GameSaveData
import com.omar.boyandnimo.model.SettingsData

/**
 * Handles one automatic local save slot with atomic write + backup recovery,
 * plus separate settings persistence so language switches never wipe story progress.
 */
class SaveManager(
    private val saveDirResolver: () -> FileHandle = { Gdx.files.local("save") }
) {
    private val json = Json().apply {
        setOutputType(JsonWriter.OutputType.json)
        setUsePrototypes(false)
    }

    private fun saveFile(): FileHandle = saveDirResolver().child("save_slot.json")
    private fun saveBackupFile(): FileHandle = saveDirResolver().child("save_slot.bak.json")
    private fun saveTempFile(): FileHandle = saveDirResolver().child("save_slot.tmp.json")
    private fun settingsFile(): FileHandle = saveDirResolver().child("settings.json")

    fun loadSettings(): SettingsData {
        val file = settingsFile()
        if (!file.exists()) return SettingsData()
        return try {
            json.fromJson(SettingsData::class.java, file.readString("UTF-8")) ?: SettingsData()
        } catch (_: Exception) {
            SettingsData()
        }
    }

    fun saveSettings(settings: SettingsData) {
        val dir = saveDirResolver()
        if (!dir.exists()) dir.mkdirs()
        settingsFile().writeString(json.prettyPrint(settings), false, "UTF-8")
    }

    fun hasSaveGame(): Boolean {
        val loaded = loadGame()
        return loaded.hasActiveSave
    }

    fun loadGame(): GameSaveData {
        val primary = saveFile()
        val backup = saveBackupFile()

        parseSave(primary)?.let { return it }
        parseSave(backup)?.let { recovered ->
            // Restore recovered backup into primary slot
            writeAtomic(recovered)
            return recovered
        }
        return GameSaveData()
    }

    fun saveGame(state: GameSaveData) {
        state.hasActiveSave = true
        state.savedAtEpochMs = System.currentTimeMillis()
        writeAtomic(state)
    }

    fun resetProgress(): GameSaveData {
        val fresh = GameSaveData(hasActiveSave = false)
        val primary = saveFile()
        val backup = saveBackupFile()
        val temp = saveTempFile()
        if (primary.exists()) primary.delete()
        if (backup.exists()) backup.delete()
        if (temp.exists()) temp.delete()
        return fresh
    }

    private fun parseSave(handle: FileHandle): GameSaveData? {
        if (!handle.exists()) return null
        return try {
            val content = handle.readString("UTF-8")
            if (content.isBlank()) return null
            val parsed = json.fromJson(GameSaveData::class.java, content)
            if (parsed != null && parsed.unlockedChapters.isEmpty()) {
                parsed.unlockedChapters.add(1)
            }
            parsed
        } catch (_: Exception) {
            null
        }
    }

    private fun writeAtomic(state: GameSaveData) {
        val dir = saveDirResolver()
        if (!dir.exists()) dir.mkdirs()

        val primary = saveFile()
        val backup = saveBackupFile()
        val temp = saveTempFile()

        val serialized = json.prettyPrint(state)
        temp.writeString(serialized, false, "UTF-8")

        if (primary.exists()) {
            backup.writeString(primary.readString("UTF-8"), false, "UTF-8")
        }
        primary.writeString(serialized, false, "UTF-8")
        if (temp.exists()) temp.delete()
    }
}
