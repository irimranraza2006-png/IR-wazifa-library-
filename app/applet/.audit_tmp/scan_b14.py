import gzip
import json
import os
import re

DATA_PATH = "app/src/main/assets/data/ruhani_ilaj.json.gz"
with gzip.open(DATA_PATH, "rt", encoding="utf-8") as f:
    data = json.load(f)

print("Version:", data.get("version"))
print("Total collections:", len(data["collections"]))

batch = data["collections"][136:150]
print(f"\n--- Batch 14 (Indices 136..149, Collections 137..150): {len(batch)} collections ---")

total_items = 0
for idx, c in enumerate(batch, 137):
    items = c["items"]
    total_items += len(items)
    print(f"[{idx}] {c['id']} | {c['title']} ({len(items)} items)")

print(f"Total items in Batch 14: {total_items}\n")

with open(".audit_tmp/batch14_raw.json", "w", encoding="utf-8") as f:
    json.dump(batch, f, ensure_ascii=False, indent=2)

# Audit items for issues
synthetic_pattern = re.compile(r'^\s*\((\d+)\)\s*$|^\s*\((\d+)\)\.\.\((\d+)\)\s*$', re.MULTILINE)
ellipsis_pattern = re.compile(r'(\.\.\.|…)\s*$')
colon_pattern = re.compile(r'[:：]\s*$')

issues = []
for ci, c in enumerate(batch, 137):
    cid = c["id"]
    for i, item in enumerate(c["items"]):
        iid = item.get("id", f"{cid}_{i}")
        t = item.get("title", "").strip()
        body = item.get("body", "")
        arabic = item.get("arabic", "")
        
        # Check title
        if ellipsis_pattern.search(t):
            issues.append(f"[{ci}] {iid} Title ends with ellipsis: {t}")
        if colon_pattern.search(t):
            issues.append(f"[{ci}] {iid} Title ends with colon: {t}")
        if t in ["উত্তর", "প্রশ্ন", "(কবিতার চরণ)", "(পূর্বের সংখ্যার পর)", "بِسْمِ اللّٰهِ...", "প্রথম বিষয়", ""]:
            issues.append(f"[{ci}] {iid} Weak/generic title: {t}")
            
        # Check synthetic chunks in body
        chunks = synthetic_pattern.findall(body)
        if chunks:
            issues.append(f"[{ci}] {iid} Synthetic chunk headers found: {chunks}")
            
        # Check common Bijoy corruption / typos
        for typo in ["র্কোস", "হাইর্কোট", "প্রান ", "উচিৎ", "ব্যতিত", "ধৈর্যয", "দুবর্ল", "সুনিদির্ষ্ট", "পূনর্বার", "তৈরী"]:
            if typo in body or typo in t:
                issues.append(f"[{ci}] {iid} Typo found '{typo}'")
                
        # Check broken Arabic clusters
        if re.search(r'[\u0600-\u06FF]\s+[\u064B-\u065F]', body + arabic):
            issues.append(f"[{ci}] {iid} Disconnected Arabic diacritics found")

print(f"Found {len(issues)} preliminary issue flags:")
for iss in issues[:30]:
    print("  *", iss)
if len(issues) > 30:
    print(f"  ... and {len(issues) - 30} more.")
