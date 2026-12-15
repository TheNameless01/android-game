# Asset & Audio Manifest (`/android/android/src/main/assets/`)

All game assets under `/android/android/src/main/assets/generated/` are separated strictly from the preserved original book illustrations in `/src/assets/images/` (all 82 original files remain intact).

## Generated Visual Assets (`generated/`)

### Backgrounds (`generated/backgrounds/`) — 1920×1080 PNG
- `ch1_bedroom_bg.png` — Boy's empty dark-blue moonlit bedroom (rocking chair, locked wooden chest, crescent-moon window, wooden bed with plaid blanket, bedside lamp, plush teddy bear).
- `ch1_ravens_dream_bg.png` — Left bedroom dissolving via swirling pale-blue mist into jungle foliage silhouette on the right.

### UI & Launcher Artwork (`generated/ui/`, `generated/icons/`, `res/mipmap-*`)
- `menu_bg_jungle.png` (1920×1080) — Enchanted starry jungle clearing backdrop for Main Menu, Chapter Select, Settings.
- `credits_boy_nimo_finale.png` (1920×1080) — Explorer Boy and Nimo resting together in the glowing night jungle for Credits & Dedication.
- `icons/playstore_icon_512.png` (512×512) + `res/mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher*.png` — Play Store & Android launcher icons.

### Animated Sprite Sheets (`generated/sprites/`) — Transparent RGBA PNG
- `boy_pajama_sheet.png` (1536×384, 6 × 256×384) — Light-blue pajama barefoot Boy: `[0: Idle, 1..4: Walk Cycle, 5: Interact Gesture]`.
- `boy_pajama_sleeping.png` (440×340) — Boy asleep in light-blue pajamas on pillow under plaid blanket.
- `boy_explorer_sheet.png` (1536×384, 6 × 256×384) — Explorer Boy (red hoodie with animal emblem, olive shorts, backpack, sneakers): `[0: Idle, 1..4: Walk Cycle, 5: Cheerful Wave]`.
- `nimo_companion_sheet.png` (1024×256, 4 × 256×256) — Pastel turquoise-cream baby bird Nimo flutter strip.
- `ravens_red_eyes_sheet.png` (1024×256, 4 × 256×256) — Mysterious black ravens with glowing red eyes.

## Placeholder Offline Audio Assets (`audio/`)
**IMPORTANT:** The audio files currently bundled under `audio/` are **synthesized procedural placeholders** created offline via Python + FFmpeg so the game has genuine functioning offline `Music` and `Sound` playback without crashing or shipping silent gaps. Replace them with studio recordings/compositions before final release.

### Music Loops (`audio/music/`, Ogg Vorbis)
- `menu_magical_jungle.ogg` *(Placeholder)* — Needs final warm storybook orchestral/acoustic enchanted-jungle theme loop (~60–90s seamless loop).
- `ch1_bedroom_night.ogg` *(Placeholder)* — Needs final gentle lullaby music-box + warm nocturnal pad loop (~45–60s).
- `ch1_ravens_dream.ogg` *(Placeholder)* — Needs final mysterious dreamy wind/chime + subtle suspense swell loop (~30–45s).

### Sound Effects (`audio/sfx/`, 16-bit PCM WAV)
- `ui_tap.wav` *(Placeholder)* — Needs final crisp warm wooden/parchment button tap.
- `footstep_wood.wav` *(Placeholder)* — Needs final barefoot-on-wooden-floorboards soft steps.
- `lamp_click.wav` *(Placeholder)* — Needs final tactile bedside lamp pull/toggle switch click.
- `curio_chime.wav` *(Placeholder)* — Needs final subtle storybook inspection sparkle.
- `raven_mysterious.wav` *(Placeholder)* — Needs final distant echoing raven call & soft wing flutter.
- `hint_lightbulb.wav` *(Placeholder)* — Needs final warm lightbulb clue chime.
- `chapter_complete.wav` *(Placeholder)* — Needs final uplifting storybook chapter fanfare chime.

### Future Audio Needed for Chapters 2–11 (Not Yet Produced)
- Ambient jungle daytime/night/riverbed/cavern loops (`ch2_jungle_day.ogg`, `ch6_underground_tunnel.ogg`, `ch9_river_crossing.ogg`, `ch11_moonlit_clearing.ogg`).
- Character & world SFX (`egg_crack.wav`, `nimo_chirp.wav`, `squirrel_chatter.wav`, `mole_dig.wav`, `stork_wing_flap.wav`, `river_splash.wav`, `turtle_shell_open.wav`, `monkey_rustle.wav`, `item_pickup.wav`, `puzzle_solved.wav`, `puzzle_wrong.wav`).
