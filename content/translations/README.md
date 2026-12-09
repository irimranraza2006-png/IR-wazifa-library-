# Modular Kanz-ul-Iman Para Translation Format

To add future Paras (`para_02.json` .. `para_30.json`) so they automatically unlock in **Read with Translation (By Para & By Surah)** and **Tap-to-Translate**:

1. Place `para_XX.json` in `content/translations/` (and optionally `app/src/main/assets/quran/translations/` for bundled offline builds) using this modular structure:
```json
{
  "para": 2,
  "source": {
    "bn": "কানযুল ঈমান (আ'লা হযরত ইমাম আহমদ রেযা খান রহ.)",
    "ur": "کنز الایمان (اعلیٰ حضرت امام احمد رضا خان رحمۃ اللہ علیہ)",
    "en": "Kanz-ul-Iman (Imam Ahmad Raza Khan)"
  },
  "surahs": [],
  "ayahs": [
    {
      "k": "2:142",
      "s": 2,
      "a": 142,
      "ar": "سَیَقُوْلُ السُّفَهَآءُ...",
      "tr": { "bn": "...", "ur": "...", "en": "..." },
      "sn": { "bn": "", "ur": "", "en": "" }
    }
  ]
}
```
2. Add the Para number to `content/translations/manifest.json`:
```json
{
  "version": 3,
  "availableParas": [1, 2]
}
```
3. Push to `main`. The app automatically unlocks the newly added Para and its Surahs!
