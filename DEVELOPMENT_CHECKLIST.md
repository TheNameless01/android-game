# Development Checklist — The Boy & Nimo: Lost in the Jungle

## Phase A — Repository Preservation & Migration
- [x] Preserve original React/Vite/KDP book reader (`/src/`, `/index.html`, `/package.json`, `bookPages.ts`, `/public/assets/aistudio/`)
- [x] Preserve all 82 original illustrations in `/src/assets/images/` untouched
- [x] Audit canonical 11 chapters, 10 key items, puzzles, credits, and English StarB dedication

## Phase B — Shared Android + LibGDX Engine Foundation (`/android/`)
- [x] Configure multi-module Gradle workspace (`:android`, `:core`, LibGDX `1.13.1`, Kotlin `2.0.21`, Android 10 `minSdk 29` -> `targetSdk 35`)
- [x] Configure completely offline `AndroidManifest.xml` (no `INTERNET` permission, `sensorLandscape`, `supportsRtl="true"`)
- [x] Implement automatic single-slot save + atomic backup recovery + separate settings (`SaveManager.kt`)
- [x] Implement chapter-scoped asset management (`GameAssetManager.kt`)
- [x] Implement offline Audio architecture with pause/resume hooks (`AudioManager.kt`)
- [x] Implement Bilingual EN/AR localization dictionary (`LocalizationManager.kt`)
- [x] Implement Arabic RTL ligature shaping + BiDi ordering (`ArabicShaper.kt`) + Android HarfBuzz bridge (`AndroidTextBridge.kt`) + offline DejaVu fonts
- [x] Implement camera follow, walkable floor clamping, point-and-click Boy controller, hotspots, inventory & non-destructive combination, progressive 3-level hints, and adaptive performance monitor
- [x] Implement Main Menu, Chapter Select (all 11 canonical chapters), Settings (live EN/AR toggle, volumes, text sizes, hints, graphics, reset save), Pause, Credits, and English-only StarB dedication
- [x] Add core unit tests (`ArabicShaperTest`, `SaveAndInventoryTest`, `PuzzleAndHintTest`)

## Phase C — Playable Chapter 1 Vertical Slice ("The Mysterious Night")
- [x] Generate consistent pajama & explorer Boy sprite strips (clean non-overlapping 6-pose RGBA sheets), sleeping pajama sprite, Nimo idle/flutter strip, circling red-eyed ravens strip, bedroom & dream backgrounds, menu/credits backgrounds, and Android launcher/Play Store icons
- [x] Build playable Bedroom scene (`Chapter1BedroomScreen.kt`): tap-to-walk, idle/walk/interact animation, bedside lamp toggle & glow, optional furniture inspections, cozy bed sleep transition, auto-save on move/interact/pause
- [x] Build Ravens' Dream cutscene (`Chapter1DreamScreen.kt`): sleeping boy, circling red-eyed ravens with faded-red light trails moving into mist/jungle, skippable flow, unlocking Chapter 2
- [x] Synthesize labeled placeholder offline `.ogg` loops and `.wav` SFX (`AUDIO_MANIFEST` below)

## Phase D — Verification & Chapter Production Gate (PAUSED HERE PENDING REVIEW)
- [ ] Run `./gradlew :core:test` and `./gradlew :android:assembleDebug` locally (requires JDK 17 + Android SDK)
- [ ] Verify Android device testing (Android 10+, Arabic HarfBuzz ligatures, audio, touch targets)
- [ ] Chapters 2–11 full scene & puzzle production (queued until user reviews Chapter 1 report)
