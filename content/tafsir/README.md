# Modular Quran Tafsir Format (3-Para Batches)

To add future 3-Para Tafsir batches (e.g., Paras 4–6, 7–9, ..., 28–30) without modifying any existing Arabic text, translations, Shan-e-Nuzul, or Kotlin code:

1. Convert the source `.txt` file using the reusable parser:
```bash
python3 content/tafsir/parse_urdu_tafsir.py \
  --input <path_to_Urdu_Jild_02_Para_04_to_06.txt> \
  --output app/src/main/assets/quran/tafsir/jild_02_para_04_06.json \
  --mirror content/tafsir/jild_02_para_04_06.json \
  --jild 2 --paras 4,5,6 --start-surah 3 --start-after-ayah 90
```
*(Pass `--start-surah` and `--start-after-ayah` only when a volume starts mid-Surah without repeating the Surah header.)*

2. Add the new filename (`"jild_02_para_04_06.json"`) to `content/tafsir/manifest.json`.

3. The Android app automatically discovers and merges all `*.json` files inside `app/src/main/assets/quran/tafsir/` (and synced files) by `(surahNumber, ayahNumber)` — preserving Surah continuity seamlessly across Para and Volume boundaries.
