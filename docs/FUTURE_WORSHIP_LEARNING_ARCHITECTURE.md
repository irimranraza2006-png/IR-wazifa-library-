# Future Professional Worship Learning Module — Architecture & Scholar Review Plan

Status: **Preparation Only** (No animation or unverified audio narration is wired into the app UI yet).  
Previous prototype (`PracticalWorship2DGuide.kt`) was cleanly removed in v2.5.1 (Build 37). All written Namaz, Wudu, Ghusl, and Taharah guides remain fully intact.

---

## 1. Visual Asset Architecture (Replacing Stick-Figure Canvas)

Target module layout (when approved assets are ready):

```text
app/src/main/assets/worship_learning/
  manifest.json                  # Step IDs, gender, durationMs, asset paths, fiqh review status
  visuals/
    namaz/
      male/                      # Vector/Lottie/WebP frames per posture
      female/                    # Separate modest visual frames per posture
    wudu/
      male/
      female/
    ghusl/
      male/
      female/
  audio/
    bn/
      namaz/
        male/01_takbeer.m4a
        male/02_qiyam.m4a
        male/03_ruku.m4a
        male/04_qawmah.m4a
        male/05_sajdah.m4a
        male/06_jalsa.m4a
        male/07_qadah.m4a
        male/08_salam.m4a
        female/01_takbeer.m4a ... 08_salam.m4a
      wudu/
        01_hands.m4a
        02_mouth_nose.m4a
        03_face.m4a
        04_arms_elbows.m4a
        05_masah_head.m4a
        06_feet_ankles.m4a
      ghusl/
        01_niyyah_prep.m4a
        02_mouth_gargle.m4a
        03_nose_rinse.m4a
        04_full_body.m4a
```

### Offline vs On-Demand Storage Strategy
- Keep `assets/worship_learning/manifest.json` lightweight inside the APK.
- Store large audio/animation packs as optional downloadable offline packs in `context.filesDir/worship_packs/` with SHA-256 verification, visible pack size, and a delete/clear option in Settings.
- Do not bundle unverified audio or placeholder animations.

---

## 2. Audio & Synchronization Controller Contract

Planned controller: `WorshipLearningPlayer` (decoupled from `QuranAudioPlayer` and `ArabicAudioPlayer`):

- **Controls**:
  - `Play / Pause`
  - `Replay current step`
  - `Previous / Next step`
  - `Speed control` (`0.75x`, `1.0x`, `1.25x`)
  - `Offline playback` (local file / `AssetFileDescriptor`)
- **Step-wise Audio Synchronization**:
  - Auto-advance fires **only** after the current step's narration finishes AND its minimum visual pose hold completes (never an arbitrary fixed timer).
  - Manual scrubbing/Prev/Next cancels pending auto-advance and seeks both visual frame and audio clip atomically.
- **Lifecycle & Cleanup**:
  - Mandatory `DisposableEffect(Unit) { onDispose { player.release() } }` inside the Composable host.
  - Stop/pause automatically on `ON_PAUSE` / `ON_STOP` lifecycle events to prevent background audio leaks.

---

## 3. Planned Curriculum Scope

### Namaz (8 Distinct Steps, Separate Male & Female Visuals)
1. Takbeer-e-Tahreema (hand elevation & ear/shoulder posture)
2. Qiyam (hand folding position & gaze direction)
3. Ruku (back angle, knees, hand grip/finger spacing)
4. Qawmah (full upright stillness)
5. Sajdah (forehead, nose, palms, elbows, toes/feet placement)
6. Jalsa (sitting between two Sajdahs)
7. Qa'dah (Tashahhud sitting, finger cue, male vs female foot posture)
8. Salam (turning head to right then left shoulder)

### Wudu (6 Steps)
1. Washing both hands up to wrists
2. Rinsing mouth & nose
3. Washing full face (hairline to chin, ear to ear)
4. Washing both arms including elbows
5. Masah of the head (and Sunnah ears/nape note)
6. Washing both feet including ankles (with finger khilal)

### Ghusl (4 Steps)
1. Niyyah & initial cleansing/preparation
2. Thorough mouth rinsing / gargling (Fard)
3. Rinsing water into the soft part of the nose (Fard)
4. Washing the entire body so no hair-width remains dry (Fard)

---

## 4. Hanafi Fiqh Scholar Review Checklist (Mandatory Before Finalizing Scripts/Art)

Every narration script and visual frame **must** be reviewed and signed off by a qualified Hanafi scholar before publishing into the app:

- [ ] **Male vs Female Differences**: Takbeer hand height, Qiyam hand placement (below navel vs chest), Ruku bend angle & finger position, Sajdah elbow/abdomen posture, Jalsa/Qa'dah sitting & foot direction.
- [ ] **Namaz Positions**: Verify exact alignment of head, spine, knees, feet, and palms in every illustration.
- [ ] **Wudu Fard vs Sunnah**: Clearly distinguish the 4 Fard acts from Sunnah acts (wrists, mouth/nose, ears, order, 3x repetition, khilal).
- [ ] **Ghusl Fard vs Sunnah**: Clearly distinguish the 3 Fard acts (mouth, nose, full body) from Sunnah preparation.
- [ ] **Hair/Braids & Nails/Cosmetics**: Confirm scholarly wording for women's Ghusl hair-wetting rules and water-barrier substances.
- [ ] **Recognized Differences of Opinion**: Where reliable Hanafi references or broader scholarly texts note minor variations, flag and label them accurately rather than presenting a disputed detail as absolute.
- [ ] **Narration Tone & Accuracy**: Verify Arabic terms, Tajweed/pronunciation, and respectful Bangla phrasing before AI or human voice generation.
