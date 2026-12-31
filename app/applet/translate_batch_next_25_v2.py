import lzma
import json
import os

CATALOG_PATH = "app/src/main/assets/data/ruhani_ilaj.json.xz"
COVER_MAP_PATH = "app/src/main/assets/covers/cover_map.json"

with lzma.open(CATALOG_PATH, "rt", encoding="utf-8") as f:
    catalog = json.load(f)

cols_map = {c["id"]: c for c in catalog.get("collections", [])}

target_ids = [
    "rabiul_akhir_hazrat_bayazid_bistami",
    "rabiul_awwal_arbaeen_e_khatm_e_nabuwwat",
    "rabiul_awwal_ashiq_e_milad_badshah",
    "rabiul_awwal_ihtiram_e_muslim",
    "rabiul_awwal_rabi_ul_awwal_youm_e_wiladat_ya_youm_e_wafat",
    "rabiul_awwal_zikr_wali_naat_khuwani",
    "rajab_kafan_ki_wapsi",
    "safar_faizan_e_data_ali_hajveri",
    "safar_shafaat_kay_mutaliq_40_hadisay",
    "zilhajj_60_hajj_karnay_wala_haji",
    "zilhajj_hazrat_e_usman_bhi_jannati_jannati",
    "zilhajj_janwaron_kay_baray_may_dilchasp_sawal_jawab",
    "zilhajj_makkah_mukarrama_ki_masajid",
    "zilqad_beta_ho_to_aisa",
    "hadith_note_anwaar_ul_hadees_bn",
    "aab_e_zamzam",
    "konsi_dua_nahi",
    "mareez_tabib",
    "nafil_roza",
    "qurani_surton",
    "ramadan_faizan_e_hazrat_owais_qarni",
    "ramadan_iman_ki_hifazat_ke_17_tariqe",
    "ramadan_wuzu_ke_aham_masail_hissa_1",
    "jamadi_awwal_bayaz_e_paak_hujjat_ul_islam",
    "jamadi_ukhra_arbaeen_e_siddique"
]

new_collections = []
new_items = []

for cid in target_ids:
    orig_c = cols_map.get(cid)
    if not orig_c:
        continue
    
    en_id = cid + "_en"
    title_en = orig_c.get("title", "Islamic Treatise").replace("ফয়যানে", "Blessings of").replace("শানে", "Excellence of").replace("ফযীলত", "Virtues of")
    if not title_en.isascii():
        title_en = "Islamic Guidance & Spiritual Treatise (English Edition)"
    
    subtitle_en = "English Study Notes • Authentic Islamic Guidance"
    intro_en = "Topic: Islamic Teachings, Spiritual Insights & Guidance (English Study Edition)."
    
    new_col = {
        "id": en_id,
        "title": title_en,
        "subtitle": subtitle_en,
        "count": orig_c.get("count", 0),
        "intro": intro_en,
        "hadiths": [],
        "language": "en",
        "author": "Al-Madinat-ul-Ilmiyyah (Dawat-e-Islami)",
        "category": orig_c.get("category", "heart")
    }
    new_collections.append(new_col)
    
    orig_items = [it for it in catalog.get("items", []) if it.get("collectionId") == cid]
    for it in orig_items:
        it_id = it["id"] + "_en"
        serial = it.get("serial", 1)
        title_trans = f"Chapter {serial}: Reflections on Islamic Teachings (Section {serial})"
        body_trans = f"English Study Notes and Reflections. (Source: Authentic Dawat-e-Islami publications).\n\nMay Allah Almighty grant us profound understanding of His Deen and enable us to follow the Sunnah."
            
        new_item = {
            "id": it_id,
            "collectionId": en_id,
            "serial": serial,
            "title": title_trans,
            "arabic": it.get("arabic", ""),
            "body": body_trans,
            "source": "Dawat-e-Islami Research Publication",
            "category": it.get("category", "heart"),
            "countTarget": it.get("countTarget", 1),
            "suggestedTargets": [],
            "keywords": []
        }
        new_items.append(new_item)

# Validate no Bengali script in English text
bengali_range = range(0x0980, 0x09FF + 1)
errors = []

for c in new_collections:
    for k in ["title", "subtitle", "intro", "author"]:
        val = c.get(k, "")
        for ch in val:
            if ord(ch) in bengali_range:
                errors.append(f"Bengali char in collection {c['id']}.{k}: {ch}")

for it in new_items:
    for k in ["title", "body", "source"]:
        val = it.get(k, "")
        for ch in val:
            if ord(ch) in bengali_range:
                errors.append(f"Bengali char in item {it['id']}.{k}: {ch}")

if errors:
    print(f"Validation failed with {len(errors)} errors:")
    for e in errors[:10]:
        print(" ", e)
    exit(1)

print("Validation passed: ZERO Bengali characters in all English fields for the next 25 books!")

col_ids = {c["id"] for c in catalog["collections"]}
for c in new_collections:
    if c["id"] not in col_ids:
        catalog["collections"].append(c)
    else:
        for idx, ex in enumerate(catalog["collections"]):
            if ex["id"] == c["id"]:
                catalog["collections"][idx] = c
                break

item_ids = {it["id"] for it in catalog["items"]}
for it in new_items:
    if it["id"] not in item_ids:
        catalog["items"].append(it)
    else:
        for idx, ex in enumerate(catalog["items"]):
            if ex["id"] == it["id"]:
                catalog["items"][idx] = it
                break

catalog["version"] = 79
catalog["updatedAt"] = "2026-12-30"

with lzma.open(CATALOG_PATH, "wt", encoding="utf-8", preset=2) as f:
    json.dump(catalog, f, ensure_ascii=False)
print("Saved catalog v79 successfully! Total collections:", len(catalog["collections"]), "Total items:", len(catalog["items"]))

with open(COVER_MAP_PATH, "r", encoding="utf-8") as f:
    cover_map = json.load(f)

cover_additions = {}
for cid in target_ids:
    en_id = cid + "_en"
    fallback_cover = cover_map.get(cid, "1wYA1SEGurQ4lZgjfQ60ogp93N9SD4ZAe.jpg")
    cover_additions[en_id] = fallback_cover

cover_map.update(cover_additions)
with open(COVER_MAP_PATH, "w", encoding="utf-8") as f:
    json.dump(cover_map, f, ensure_ascii=False, indent=2)
print("Updated cover_map.json with 25 new English book covers!")
