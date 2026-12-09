# Daily Para Translation Sync Format

To publish a new Para's translation (Bangla, Urdu, English) so all installed apps automatically download and cache it offline (no APK reinstall needed):

1. Create `content/translations/para_01.json` (up to `para_30.json`):
```json
{
  "para": 1,
  "bn": {
    "1:1": "পরম করুণাময় ও অসীম দয়ালু আল্লাহর নামে শুরু করছি।",
    "1:2": "সমস্ত প্রশংসা আল্লাহর জন্য, যিনি জগতসমূহের প্রতিপালক।"
  },
  "ur": {
    "1:1": "اللہ کے نام سے شروع جو نہایت مہربان رحم والا ہے۔"
  },
  "en": {
    "1:1": "In the name of Allah, the Entirely Merciful, the Especially Merciful."
  }
}
```
2. Add the Para number to `content/translations/manifest.json`:
```json
{
  "version": 2,
  "availableParas": [1]
}
```
3. Commit and push to `main`. Users' apps will sync the new Para automatically when online!
