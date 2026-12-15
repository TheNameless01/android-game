package com.omar.boyandnimo.l10n

import com.omar.boyandnimo.model.Language

/**
 * Authoritative English and Arabic localization dictionary for the shared foundation
 * and Chapter 1 vertical slice. Preserves original book wording, credits, and
 * English StarB dedication.
 */
object LocalizationManager {

    fun text(key: String, language: Language): String {
        val map = if (language == Language.AR) AR else EN
        return map[key] ?: EN[key] ?: key
    }

    fun format(key: String, language: Language, vararg args: Any): String {
        var result = text(key, language)
        args.forEachIndexed { idx, arg ->
            result = result.replace("{$idx}", arg.toString())
        }
        return result
    }

    val STARB_DEDICATION_ENGLISH: String = """
        For StarB ❤️

        A Little World, Made With Love

        To StarB,

        Thank you for being part of this little adventure, for your support, your inspiration, and for making the journey more beautiful.

        Some stories are written with imagination. Others are made even more special by the people who inspire them.

        This little world carries a piece of my heart, and a little piece of you.

        With love, Omar.
    """.trimIndent()

    private val EN: Map<String, String> = mapOf(
        "game.title" to "The Boy & Nimo",
        "game.subtitle" to "Lost in the Jungle",

        // Main Menu
        "menu.new_game" to "New Game",
        "menu.continue" to "Continue",
        "menu.chapters" to "Chapters",
        "menu.settings" to "Settings",
        "menu.credits" to "Credits",
        "menu.confirm_new_title" to "Start a New Adventure?",
        "menu.confirm_new_body" to "Starting a new game will erase your saved chapter progress and inventory.",
        "menu.confirm_yes" to "Yes, Start New",
        "menu.confirm_cancel" to "Cancel",
        "menu.confirm_exit_title" to "Leave the Jungle?",
        "menu.confirm_exit_body" to "Your progress is saved automatically. Press Exit to close the game.",
        "menu.exit" to "Exit",

        // Chapters (all 11 canonical chapters)
        "chapters.header" to "Select Chapter",
        "chapters.unlocked" to "Play",
        "chapters.replay" to "Replay",
        "chapters.locked" to "Locked",
        "chapters.in_production" to "Coming in Next Phase",
        "chapters.back" to "Back",
        "ch1.title" to "Chapter 1: The Mysterious Night",
        "ch2.title" to "Chapter 2: The Magical Jungle",
        "ch3.title" to "Chapter 3: The Mysterious Egg",
        "ch4.title" to "Chapter 4: The First Hunger",
        "ch5.title" to "Chapter 5: Squishy the Squirrel",
        "ch6.title" to "Chapter 6: The Worm and Moli Moli",
        "ch7.title" to "Chapter 7: Doctor Stoe the Stork",
        "ch8.title" to "Chapter 8: Nimo!",
        "ch9.title" to "Chapter 9: Uncle Toto and the River",
        "ch10.title" to "Chapter 10: The Turtle Treasure Shell",
        "ch11.title" to "Chapter 11: Back Into the Jungle",

        // Settings
        "settings.header" to "Settings",
        "settings.language" to "Language",
        "settings.lang_en" to "English",
        "settings.lang_ar" to "العربية",
        "settings.master_vol" to "Master Volume",
        "settings.music_vol" to "Music Volume",
        "settings.sfx_vol" to "Sound Effects",
        "settings.text_size" to "Dialogue Text Size",
        "settings.size_small" to "Small",
        "settings.size_medium" to "Medium",
        "settings.size_large" to "Large",
        "settings.hints" to "Hint Lightbulb",
        "settings.on" to "Enabled",
        "settings.off" to "Hidden",
        "settings.graphics" to "Graphics Quality",
        "settings.gfx_high" to "High",
        "settings.gfx_balanced" to "Balanced",
        "settings.reset_progress" to "Reset Saved Progress",
        "settings.reset_confirm" to "Erase all saved progress and unlocked chapters?",
        "settings.reset_done" to "Saved progress cleared.",

        // Pause
        "pause.header" to "Game Paused",
        "pause.resume" to "Resume",
        "pause.settings" to "Settings",
        "pause.restart_scene" to "Restart Scene",
        "pause.main_menu" to "Main Menu",

        // Credits
        "credits.header" to "Credits",
        "credits.role_creator" to "Created, written and developed by:",
        "credits.author" to "MOUSSAOUI OMAR",
        "credits.ai_note" to "With AI assistance.",
        "credits.special_thanks" to "Special thanks to:",
        "credits.starb" to "StarB ❤️",
        "credits.dedication_btn" to "Read StarB Dedication",
        "credits.back_menu" to "Return to Main Menu",

        // HUD & Inventory
        "hud.hint" to "Hint",
        "hud.pause" to "Pause",
        "hud.inventory_empty" to "Inventory Empty",
        "hud.tap_to_continue" to "Tap to continue...",
        "hud.skip_cutscene" to "Tap to Skip",
        "hud.saved" to "Progress Saved",
        "hud.incompatible_combine" to "Hmm... sticking those together won't do much!",
        "hud.hint_level" to "Hint {0} of 3",
        "hud.hints_disabled" to "Hints are turned off in Settings.",

        // Canonical Items (Foundation definitions for Ch. 3-10)
        "item.golden_egg.name" to "Golden-Lined Egg",
        "item.golden_egg.desc" to "A smooth beige egg traced with delicate golden lines.",
        "item.leaf_message.name" to "Leaf Message",
        "item.leaf_message.desc" to "A leaf-shaped paper covered in ancient symbols.",
        "item.berries.name" to "Five Forest Berries",
        "item.berries.desc" to "Five bright berries counted out by Squishy.",
        "item.squirrel_book.name" to "Squishy's Squirrel Book",
        "item.squirrel_book.desc" to "An illustrated field book about four kinds of squirrels.",
        "item.moli_notebook.name" to "Moli Moli's Explorer Notebook",
        "item.moli_notebook.desc" to "A treasured family notebook filled with mole notes.",
        "item.worm.name" to "Earthworm",
        "item.worm.desc" to "A wiggly worm gifted by Moli Moli.",
        "item.stoe_feather.name" to "Doctor Stoe's Feather",
        "item.stoe_feather.desc" to "A crisp white-and-black stork flight feather.",
        "item.feather_bag.name" to "Feather Collector Bag",
        "item.feather_bag.desc" to "A small drawstring bag for studying bird feathers.",
        "item.rose.name" to "Red Rose",
        "item.rose.desc" to "A lovely rose brought by Nimo for Uncle Toto.",
        "item.treasure_shell.name" to "Turtle Treasure Shell",
        "item.treasure_shell.desc" to "Uncle Toto's ornate shell with three fish cards.",

        // Chapter 1 — The Mysterious Night (Canonical Bedroom & Ravens' Circle)
        "ch1.epigraph" to "Sometimes, an ordinary night opens into a mysterious world.",
        "ch1.speaker.narrator" to "Narrator",
        "ch1.speaker.boy" to "The Boy",
        "ch1.bedroom.intro_1" to "The boy's bedroom was simple, quiet, and washed in deep dark blue. Through the window drifted a soft glow from the moon and stars.",
        "ch1.bedroom.obj_window" to "The crescent moon and stars glow softly outside. The night air feels strangely still.",
        "ch1.bedroom.obj_lamp_on" to "The little bedside lamp casts a warm golden pool across the pillow.",
        "ch1.bedroom.obj_lamp_off" to "Clicking the lamp off leaves only cool moonlight streaming across the floor.",
        "ch1.bedroom.obj_bear" to "A quiet plush bear sits by the bed, keeping watch in the blue shadows.",
        "ch1.bedroom.obj_chest" to "An old wooden chest tucked under the window, closed tight for the night.",
        "ch1.bedroom.obj_chair" to "A small wooden rocking chair stands peacefully in the corner.",
        "ch1.bedroom.sleep_1" to "Cozy under his blanket, the boy closed his eyes and fell fast asleep.",
        "ch1.dream.ravens_1" to "As soon as he fell asleep, mysterious black ravens appeared in the room. Their eyes glowed a bright, eerie red.",
        "ch1.dream.ravens_2" to "They flew in slow circles above the sleeping boy's head, leaving faded-red trails of light behind them as they moved.",
        "ch1.dream.ravens_3" to "Their strange sounds filled the mysterious air—and somehow, the boy found himself in an imaginary world.",

        // Chapter 1 Hints (3 progressive levels)
        "ch1.hint.1" to "Look around the quiet blue bedroom—the moonlight, the bedside lamp, or the cozy bed.",
        "ch1.hint.2" to "It is late at night, and the boy looks ready to rest under his warm plaid blanket.",
        "ch1.hint.3" to "Tap the wooden bed to tuck the boy in and fall asleep.",

        // Chapter 1 Completion Bridge
        "ch1.complete.title" to "End of Chapter 1",
        "ch1.complete.subtitle" to "Chapter 2 (The Magical Jungle) is now unlocked!",
        "ch1.complete.note" to "Chapter 1 vertical slice complete. Chapter 2 will be built in the next production phase.",
        "ch1.complete.replay" to "Replay Chapter 1",
        "ch1.complete.chapters" to "Chapter Select"
    )

    private val AR: Map<String, String> = mapOf(
        "game.title" to "الفتى ونيمو",
        "game.subtitle" to "تائهان في الأدغال",

        // Main Menu
        "menu.new_game" to "لعبة جديدة",
        "menu.continue" to "متابعة",
        "menu.chapters" to "الفصول",
        "menu.settings" to "الإعدادات",
        "menu.credits" to "الاعتمادات",
        "menu.confirm_new_title" to "بدء مغامرة جديدة؟",
        "menu.confirm_new_body" to "بدء لعبة جديدة سيمسح تقدمك المحفوظ وحقيبة العناصر.",
        "menu.confirm_yes" to "نعم، ابدأ من جديد",
        "menu.confirm_cancel" to "إلغاء",
        "menu.confirm_exit_title" to "مغادرة الأدغال؟",
        "menu.confirm_exit_body" to "تم حفظ تقدمك تلقائياً. اضغط خروج لإغلاق اللعبة.",
        "menu.exit" to "خروج",

        // Chapters (all 11 canonical chapters)
        "chapters.header" to "اختر الفصل",
        "chapters.unlocked" to "ابدأ",
        "chapters.replay" to "إعادة اللعب",
        "chapters.locked" to "مقفل",
        "chapters.in_production" to "في المرحلة القادمة",
        "chapters.back" to "رجوع",
        "ch1.title" to "الفصل 1: الليلة الغامضة",
        "ch2.title" to "الفصل 2: الأدغال السحرية",
        "ch3.title" to "الفصل 3: البيضة الغامضة",
        "ch4.title" to "الفصل 4: الجوع الأول",
        "ch5.title" to "الفصل 5: السنجاب سكويشي",
        "ch6.title" to "الفصل 6: الدودة ومولي مولي",
        "ch7.title" to "الفصل 7: الدكتور ستو اللقلق",
        "ch8.title" to "الفصل 8: نيمو!",
        "ch9.title" to "الفصل 9: العم توتو والنهر",
        "ch10.title" to "الفصل 10: صدفة كنز السلحفاة",
        "ch11.title" to "الفصل 11: العودة إلى الأدغال",

        // Settings
        "settings.header" to "الإعدادات",
        "settings.language" to "اللغة",
        "settings.lang_en" to "English",
        "settings.lang_ar" to "العربية",
        "settings.master_vol" to "مستوى الصوت العام",
        "settings.music_vol" to "صوت الموسيقى",
        "settings.sfx_vol" to "المؤثرات الصوتية",
        "settings.text_size" to "حجم خط الحوار",
        "settings.size_small" to "صغير",
        "settings.size_medium" to "متوسط",
        "settings.size_large" to "كبير",
        "settings.hints" to "مصباح التلميحات",
        "settings.on" to "مفعّل",
        "settings.off" to "مخفي",
        "settings.graphics" to "جودة الرسوميات",
        "settings.gfx_high" to "عالية",
        "settings.gfx_balanced" to "متوازنة",
        "settings.reset_progress" to "إعادة تعيين التقدم المحفوظ",
        "settings.reset_confirm" to "هل تريد مسح كل التقدم والفصول المفتوحة؟",
        "settings.reset_done" to "تم مسح التقدم المحفوظ.",

        // Pause
        "pause.header" to "اللعبة متوقفة",
        "pause.resume" to "استئناف",
        "pause.settings" to "الإعدادات",
        "pause.restart_scene" to "إعادة المشهد",
        "pause.main_menu" to "القائمة الرئيسية",

        // Credits
        "credits.header" to "الاعتمادات",
        "credits.role_creator" to "التأليف والقصة والتطوير:",
        "credits.author" to "MOUSSAOUI OMAR",
        "credits.ai_note" to "بمساعدة الذكاء الاصطناعي.",
        "credits.special_thanks" to "شكر خاص إلى:",
        "credits.starb" to "StarB ❤️",
        "credits.dedication_btn" to "اقرأ إهداء StarB",
        "credits.back_menu" to "العودة إلى القائمة الرئيسية",

        // HUD & Inventory
        "hud.hint" to "تلميح",
        "hud.pause" to "إيقاف",
        "hud.inventory_empty" to "الحقيبة فارغة",
        "hud.tap_to_continue" to "المس للمتابعة...",
        "hud.skip_cutscene" to "المس للتخطي",
        "hud.saved" to "تم حفظ التقدم",
        "hud.incompatible_combine" to "همم... دمج هذين العنصرين لن يفيد كثيراً!",
        "hud.hint_level" to "تلميح {0} من 3",
        "hud.hints_disabled" to "التلميحات معطّلة في الإعدادات.",

        // Canonical Items
        "item.golden_egg.name" to "البيضة ذات الخطوط الذهبية",
        "item.golden_egg.desc" to "بيضة بيج ناعمة مرسوم عليها خطوط ذهبية دقيقة.",
        "item.leaf_message.name" to "رسالة الورقة",
        "item.leaf_message.desc" to "ورقة شجر مغطاة برموز قديمة غامضة.",
        "item.berries.name" to "خمس حبات توت",
        "item.berries.desc" to "خمس حبات توت زاهية قدّمها سكويشي.",
        "item.squirrel_book.name" to "كتاب السناجب المصوّر",
        "item.squirrel_book.desc" to "كتاب مصوّر عن أربعة أنواع من السناجب.",
        "item.moli_notebook.name" to "دفتر مستكشف عائلة مولي مولي",
        "item.moli_notebook.desc" to "دفتر عائلي ثمين مليء بملاحظات عن الخلد.",
        "item.worm.name" to "دودة أرض",
        "item.worm.desc" to "دودة صغيرة أهداها مولي مولي.",
        "item.stoe_feather.name" to "ريشة الدكتور ستو",
        "item.stoe_feather.desc" to "ريشة طيران بيضاء وسوداء أنيقة.",
        "item.feather_bag.name" to "حقيبة جمع الريش",
        "item.feather_bag.desc" to "حقيبة صغيرة برباط لدراسة ريش الطيور.",
        "item.rose.name" to "وردة حمراء",
        "item.rose.desc" to "وردة جميلة أحضرها نيمو للعم توتو.",
        "item.treasure_shell.name" to "صدفة كنز السلحفاة",
        "item.treasure_shell.desc" to "صدفة مزخرفة للعم توتو بداخلها ثلاث بطاقات أسماك.",

        // Chapter 1 — The Mysterious Night
        "ch1.epigraph" to "أحياناً، تنفتح ليلة عادية على عالم غامض.",
        "ch1.speaker.narrator" to "الراوي",
        "ch1.speaker.boy" to "الفتى",
        "ch1.bedroom.intro_1" to "كانت غرفة نوم الفتى بسيطة وهادئة، يغمرها ضوء أزرق داكن. تسلل عبر النافذة توهّج ناعم من القمر والنجوم.",
        "ch1.bedroom.obj_window" to "يتلألأ الهلال والنجوم بهدوء في الخارج، ويبدو هواء الليل ساكناً على نحو غريب.",
        "ch1.bedroom.obj_lamp_on" to "يلقي المصباح الصغير بجانب السرير ضوءاً ذهبياً دافئاً فوق الوسادة.",
        "ch1.bedroom.obj_lamp_off" to "عند إطفاء المصباح لا يبقى سوى ضوء القمر البارد ينساب فوق الأرضية.",
        "ch1.bedroom.obj_bear" to "دب قطني هادئ يجلس قرب السرير كأنه يحرس الغرفة في الظلال الزرقاء.",
        "ch1.bedroom.obj_chest" to "صندوق خشبي قديم تحت النافذة، مغلق بإحكام طوال الليل.",
        "ch1.bedroom.obj_chair" to "كرسي خشبي هزاز صغير يقف بسلام في زاوية الغرفة.",
        "ch1.bedroom.sleep_1" to "تحت غطائه الدافئ، أغمض الفتى عينيه وغطّ في نوم عميق.",
        "ch1.dream.ravens_1" to "وما إن نام حتى ظهرت في الغرفة غربان سوداء غامضة، كانت عيونها تتوهج بضوء أحمر ساطع ومخيف.",
        "ch1.dream.ravens_2" to "حلّقت في دوائر بطيئة فوق رأس الفتى النائم، تاركة خلفها خيوطاً باهتة من الضوء الأحمر أثناء طيرانها.",
        "ch1.dream.ravens_3" to "ملأت أصواتها الغريبة الأجواء الغامضة... وبطريقة ما، وجد الفتى نفسه في عالم خيالي.",

        // Chapter 1 Hints
        "ch1.hint.1" to "تفقّد الغرفة الزرقاء الهادئة: ضوء القمر، أو المصباح، أو السرير الدافئ.",
        "ch1.hint.2" to "تأخر الوقت في الليل، ويبدو الفتى مستعداً للنوم تحت غطائه المربّع.",
        "ch1.hint.3" to "المس السرير الخشبي ليستلقي الفتى وينام.",

        // Chapter 1 Completion Bridge
        "ch1.complete.title" to "نهاية الفصل الأول",
        "ch1.complete.subtitle" to "تم فتح الفصل الثاني: الأدغال السحرية!",
        "ch1.complete.note" to "اكتمل الفصل الأول بنجاح. سيتم بناء الفصل الثاني في المرحلة الإنتاجية القادمة.",
        "ch1.complete.replay" to "إعادة الفصل 1",
        "ch1.complete.chapters" to "اختيار الفصل"
    )
}
