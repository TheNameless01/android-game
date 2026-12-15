package com.omar.boyandnimo.model

enum class Language(val code: String, val isRtl: Boolean) {
    EN("en", false),
    AR("ar", true)
}

enum class GraphicsQuality {
    HIGH,
    BALANCED
}

enum class TextSizeOption(val scale: Float) {
    SMALL(0.88f),
    MEDIUM(1.0f),
    LARGE(1.16f)
}

enum class ChapterId(
    val number: Int,
    val titleKey: String,
    val implemented: Boolean
) {
    CH1_MYSTERIOUS_NIGHT(1, "ch1.title", true),
    CH2_MAGICAL_JUNGLE(2, "ch2.title", false),
    CH3_MYSTERIOUS_EGG(3, "ch3.title", false),
    CH4_FIRST_HUNGER(4, "ch4.title", false),
    CH5_SQUISHY_SQUIRREL(5, "ch5.title", false),
    CH6_WORM_AND_MOLI(6, "ch6.title", false),
    CH7_DOCTOR_STOE(7, "ch7.title", false),
    CH8_NIMO(8, "ch8.title", false),
    CH9_UNCLE_TOTO(9, "ch9.title", false),
    CH10_TREASURE_SHELL(10, "ch10.title", false),
    CH11_BACK_INTO_JUNGLE(11, "ch11.title", false);

    fun next(): ChapterId? = entries.getOrNull(ordinal + 1)

    companion object {
        fun fromNumber(num: Int): ChapterId =
            entries.firstOrNull { it.number == num } ?: CH1_MYSTERIOUS_NIGHT
    }
}

enum class SceneId(val chapter: ChapterId) {
    CH1_BEDROOM(ChapterId.CH1_MYSTERIOUS_NIGHT),
    CH1_RAVENS_DREAM(ChapterId.CH1_MYSTERIOUS_NIGHT)
}

enum class ItemId(
    val nameKey: String,
    val descKey: String,
    val iconPath: String
) {
    GOLDEN_EGG("item.golden_egg.name", "item.golden_egg.desc", "original/key_objects_egg.png"),
    LEAF_MESSAGE("item.leaf_message.name", "item.leaf_message.desc", "original/key_objects_leaf.png"),
    BERRIES_FIVE("item.berries.name", "item.berries.desc", "original/key_objects_berries.png"),
    SQUIRREL_BOOK("item.squirrel_book.name", "item.squirrel_book.desc", "original/key_objects_squirrel_book.png"),
    MOLI_NOTEBOOK("item.moli_notebook.name", "item.moli_notebook.desc", "original/key_objects_mole_notebook.png"),
    WORM("item.worm.name", "item.worm.desc", "original/key_objects_worm.png"),
    STOE_FEATHER("item.stoe_feather.name", "item.stoe_feather.desc", "original/key_objects_feather.png"),
    FEATHER_BAG("item.feather_bag.name", "item.feather_bag.desc", "original/key_objects_feather_bag.png"),
    ROSE("item.rose.name", "item.rose.desc", "original/key_objects_rose.png"),
    TREASURE_SHELL("item.treasure_shell.name", "item.treasure_shell.desc", "original/key_objects_treasure_shell.png")
}

enum class PuzzleId(val canonicalAnswer: String) {
    P1_SHADOW_ANIMAL("SQUIRREL"),
    P1B_BERRY_MATH("5"),
    P2_WORM_RIDDLE("WORM"),
    P3_MOLE_ACROSTIC("MOLE"),
    P4_LIMO_FISH("SALMON")
}

data class SettingsData(
    var language: String = Language.EN.code,
    var masterVolume: Float = 0.85f,
    var musicVolume: Float = 0.75f,
    var sfxVolume: Float = 0.90f,
    var textSize: String = TextSizeOption.MEDIUM.name,
    var hintsEnabled: Boolean = true,
    var graphicsQuality: String = GraphicsQuality.HIGH.name
) {
    fun currentLanguage(): Language =
        if (language == Language.AR.code) Language.AR else Language.EN

    fun currentTextSize(): TextSizeOption =
        TextSizeOption.entries.firstOrNull { it.name == textSize } ?: TextSizeOption.MEDIUM

    fun currentGraphicsQuality(): GraphicsQuality =
        GraphicsQuality.entries.firstOrNull { it.name == graphicsQuality } ?: GraphicsQuality.HIGH
}

data class GameSaveData(
    var schemaVersion: Int = 1,
    var hasActiveSave: Boolean = false,
    var currentChapterNumber: Int = 1,
    var currentSceneName: String = SceneId.CH1_BEDROOM.name,
    var boyX: Float = 440f,
    var boyY: Float = 165f,
    var boyFacingRight: Boolean = true,
    var inventoryItems: ArrayList<String> = arrayListOf(),
    var solvedPuzzles: ArrayList<String> = arrayListOf(),
    var completedObjectives: ArrayList<String> = arrayListOf(),
    var unlockedChapters: ArrayList<Int> = arrayListOf(1),
    var completedChapters: ArrayList<Int> = arrayListOf(),
    var interactionFlags: HashMap<String, Boolean> = hashMapOf(),
    var savedAtEpochMs: Long = 0L
) {
    fun currentChapter(): ChapterId = ChapterId.fromNumber(currentChapterNumber)

    fun currentScene(): SceneId =
        SceneId.entries.firstOrNull { it.name == currentSceneName } ?: SceneId.CH1_BEDROOM

    fun isChapterUnlocked(chapterNumber: Int): Boolean =
        chapterNumber == 1 || unlockedChapters.contains(chapterNumber)

    fun isChapterCompleted(chapterNumber: Int): Boolean =
        completedChapters.contains(chapterNumber)

    fun unlockChapter(chapterNumber: Int) {
        if (!unlockedChapters.contains(chapterNumber)) {
            unlockedChapters.add(chapterNumber)
            unlockedChapters.sort()
        }
    }

    fun markChapterCompleted(chapterNumber: Int) {
        if (!completedChapters.contains(chapterNumber)) {
            completedChapters.add(chapterNumber)
            completedChapters.sort()
        }
    }

    fun setFlag(key: String, value: Boolean = true) {
        interactionFlags[key] = value
    }

    fun getFlag(key: String): Boolean = interactionFlags[key] == true

    fun markObjective(objectiveId: String) {
        if (!completedObjectives.contains(objectiveId)) {
            completedObjectives.add(objectiveId)
        }
    }

    fun hasObjective(objectiveId: String): Boolean = completedObjectives.contains(objectiveId)
}
