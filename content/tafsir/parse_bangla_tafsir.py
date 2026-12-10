#!/usr/bin/env python3
"""
Reusable parser for Bangla Tafsir Sirat-ul-Jinan 3-Para volume text files.

Handles mixed Bangla/Urdu headings present in Bangla Jild 01..05 (Para 1..15)
and outputs clean modular JSON bundles in:
  - app/src/main/assets/quran/tafsir/bn_jild_XX_para_YY_ZZ.json
  - content/tafsir/bn_jild_XX_para_YY_ZZ.json
"""

import argparse
import glob
import json
import os
import re
from collections import OrderedDict

DIGIT_TRANS = str.maketrans(
    "০১২৩৪৫৬৭৮৯۰۱۲۳۴۵۶۷۸۹٠١٢٣٤٥٦٧٨٩",
    "012345678901234567890123456789",
)
DIG = r"[0-9০-৯۰-۹٠-٩]+"

# Single & Range Ayah headers (Bangla, Urdu, Persian, mixed, decomposed Alif+Maddah)
AYAH_RANGE_RE = re.compile(
    rf"^(?:আয়াতসমূহ|আয়াতসমূহ|আয়াত|আয়াত|আیت|آয়াত|آیات|آیات|آیت|آیت|شماره\s*آیه)\s*(?:নম্বর|নাম্বার|نمبر)?\s*[:：]?\s*({DIG})\s*(?:থেকে|হতে|تا|[-–—]|ی)\s*({DIG})\s*$"
)
AYAH_HEADER_RE = re.compile(
    rf"^(?:(?:আয়াত|আয়াত|আیت|آয়াত|آیت|آیت)\s*(?:নম্বর|নাম্বার|نمبر)|شماره\s*آیه)\s*[:：]\s*({DIG})(?:\s*permitAll)?\s*$"
)
SURAH_AYAH_RANGE_RE = re.compile(
    rf"^(?:সূরা|সুরা|سورۃ|سورہ|سورة)[^:：,،\n]{{1,35}}[,،:：]\s*(?:আয়াত|আয়াত|আیت|آয়াত|آیت|آیت|آیات|آیات)\s*(?:নম্বর|নাম্বার|نمبر)?\s*[:：]?\s*({DIG})\s*(?:[-–—]|থেকে|تا)\s*({DIG})\s*$"
)
SURAH_AYAH_SINGLE_RE = re.compile(
    rf"^(?:সূরা|সুরা|سورۃ|سورہ|سورة)[^:：,،\n]{{1,35}}[,،:：]\s*(?:আয়াত|আয়াত|আیت|آয়াত|آیت|آیت)\s*(?:নম্বর|নাম্বার|نمبر)?\s*[:：]?\s*({DIG})(?:\s*کا\s*تفس[یي]ر)?\s*$"
)

PARA_LINE_RE = re.compile(
    r"^(?:পারা\s*(?:নম্বর|নাম্বার)?[\s.:…ঃ-]*|پارہ\s*نمبر|پہلا\s*پارہ|دوسرا\s*پارہ|تیسرا\s*پارہ|چوتھا\s*پارہ|"
    r"پانچواں\s*پارہ|چھٹا\s*پارہ|ساتواں\s*پارہ|آٹھواں\s*پارہ|نواں\s*پارہ|"
    r"دسواں\s*پارہ|گیارہواں\s*پارہ|بارہواں\s*پارہ|تیرہواں\s*پارہ|چودہواں\s*پارہ|"
    r"پندرہواں\s*پارہ|سولہواں\s*پارہ|سترہواں\s*پارہ|اٹھارہواں\s*پارہ|انیسواں\s*پارہ|"
    r"بیسواں\s*پارہ|اکیسواں\s*پارہ|بائیسواں\s*پارہ|تئیسواں\s*پارہ|چوبیسواں\s*پارہ|"
    r"پچیسواں\s*پارہ|چھبیسواں\s*پارہ|ستائیسواں\s*پارہ|اٹھائیسواں\s*پارہ|"
    r"انتیسواں\s*پارہ|تیسواں\s*پارہ)"
)
PARA_VERSE_END_RE = re.compile(rf"^(?:পারা|پارہ).*\(\s*({DIG})\s*\)\s*$")
INLINE_VERSE_END_RE = re.compile(rf"\(\s*({DIG})\s*\)\s*$")

TRAILING_INDEX_RE = re.compile(
    r"^\{(?:عقائد و نظریات|انبیاء،?\s*صحابہ|معجزات|تعارف اور\s*حکایات|متفرقات|فرشتے|انسان|کفار|تلاوتِ?\s*قرآن|تلاوتِ?\s*قرآن|قیامت|جنت|گناہ\s*و\s*توبہ|دُعا\s*واِستغفار)"
)
INDEX_HEADER_RE = re.compile(r"عنوان\s+صفحہ")
JS_ARTIFACT_RE = re.compile(
    r"\$&\s*['\"];?\s*\)\s*;?\s*container\.innerHTML\s*=\s*innerHTML\s*;?\s*\}?"
)
STRAY_CJK_HANGUL_RE = re.compile(r"[\u4E00-\u9FFF\uAC00-\uD7AF\u3040-\u30FF]+")
BRACE_PHRASE_RE = re.compile(r"^\{([^:}]+?)(?:\s*[:：]|})")
MISSING_OPEN_BRACE_RE = re.compile(r"^[^\{\}]{2,160}[:：][^\{]*\}")

SURAH_PREFIX_UR = r"(?:سورۃُ|سورۃٔ|سورۃ|سورہ\s*ٔ|سورہ|سورة|سُوْرَۃُ|سُوْرَۃ|سُورَۃُ|سُورَۃ|سُورَةُ|سُورَة)"
SURAH_PREFIX_BN = r"(?:সূরাতুল|সূরাতুত|সূরাতু|সুরাতুল|সুরাতুত|সূরা|সুরা)"
SURAH_PREFIX_ANY = rf"(?:{SURAH_PREFIX_BN}|{SURAH_PREFIX_UR})"

SURAH_INTRO_HEADING_RE = re.compile(
    rf"^(?:{SURAH_PREFIX_UR}\s*(.+?)\s*کا\s*تعارف|{SURAH_PREFIX_BN}\s*(.+?)(?:র|এর|-এর)?\s*পরিচিতি)\s*$"
)
SURAH_MUNASABAT_HEADING_RE = re.compile(
    rf"^(?:{SURAH_PREFIX_UR}\s*(.+?)\s+کے\s+ساتھ\s+مناسبت|{SURAH_PREFIX_BN}\s*(.+?)(?:র|এর|-এর)?\s+সাথে\s+(?:সামঞ্জস্য|সঙ্গতি|মিল))\s*[:：]?\s*$"
)
TRAILING_SURAH_RE = re.compile(
    rf"^(.*?)[\s۔।.]+\s*({SURAH_PREFIX_ANY}\s*[^\s.۔।]+(?:\s+[^\s.۔।]+)?)\s*$"
)

AR_DIACRITICS_RE = re.compile(
    r"[\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06ED\u0640\u06E5\u06E6\u06DF-\u06E4\u06EA-\u06ED\u200C\u200D]"
)


def norm_arabic(text: str) -> str:
    t = AR_DIACRITICS_RE.sub("", text)
    t = t.replace("أ", "ا").replace("إ", "ا").replace("آ", "ا").replace("ٱ", "ا").replace("ٲ", "ا").replace("ٰ", "")
    t = t.replace("ی", "ي").replace("ى", "ي").replace("ئ", "ي").replace("ے", "ي")
    t = t.replace("ک", "ك")
    t = t.replace("ۃ", "ه").replace("ة", "ه").replace("ہ", "ه").replace("ھ", "ه").replace("ۂ", "ه")
    t = t.replace("ؤ", "و")
    t = t.replace("ٔ", "").replace("ء", "")
    t = re.sub(r"[^\u0621-\u064A]+", "", t)
    return t


def norm_bangla(text: str) -> str:
    t = text.strip()
    t = re.sub(r"[\s\-–—'’‘`.,:ঃ()]+", "", t)
    t = t.replace("য়", "য়").replace("ড়", "ড়").replace("ঢ়", "ঢ়")
    # Strip trailing Bengali genitive suffixes for intro/heading matching
    for suf in ("এর", "য়ের", "র"):
        if t.endswith(suf) and len(t) > len(suf) + 2:
            t = t[:-len(suf)]
            break
    if t.startswith("আল") and len(t) > 4:
        t = t[2:]
    elif t.startswith("আন") and len(t) > 4:
        t = t[2:]
    elif t.startswith("আত") and len(t) > 4:
        t = t[2:]
    elif t.startswith("আস") and len(t) > 4:
        t = t[2:]
    elif t.startswith("আর") and len(t) > 4:
        t = t[2:]
    return t


def norm_arabic_variants(text: str) -> list[str]:
    v1 = norm_arabic(text)
    expanded = re.sub(r"(?<![اأإآٱ])ٰ", "ا", text)
    v2 = norm_arabic(expanded)
    if v2 and v2 != v1:
        return [v1, v2]
    return [v1] if v1 else []


def to_ascii_int(s: str) -> int:
    return int(s.translate(DIGIT_TRANS))


def load_quran_metadata(repo_root: str):
    meta_path = os.path.join(repo_root, "app/src/main/assets/quran/meta.json")
    meta = json.load(open(meta_path, encoding="utf-8"))

    surah_max = {}
    name_to_surah = {}
    bn_name_to_surah = {}
    for ch in meta["chapters"]:
        sid = ch["id"]
        surah_max[sid] = ch["ayahs"]
        for raw_name in (ch.get("ar", ""), ch.get("ur", "")):
            if not raw_name:
                continue
            n = norm_arabic(raw_name)
            name_to_surah[n] = sid
            if n.startswith("ال") and len(n) > 3:
                name_to_surah[n[2:]] = sid
        bn_raw = ch.get("bn", "")
        if bn_raw:
            bn_clean = re.sub(r"^(?:সূরা|সুরা)\s*", "", bn_raw).strip()
            bn_name_to_surah[norm_bangla(bn_clean)] = sid

    ur_aliases = {
        "فاتحه": 1, "الفاتحه": 1,
        "بقره": 2, "البقره": 2,
        "العمران": 3, "العمراں": 3,
        "نساء": 4, "النساء": 4, "النسآء": 4,
        "مائده": 5, "المائده": 5, "المائدہ": 5,
        "انعام": 6, "الانعام": 6,
        "اعراف": 7, "الاعراف": 7,
        "انفال": 8, "الانفال": 8,
        "توبه": 9, "التوبه": 9,
        "يونس": 10, "هود": 11, "يوسف": 12,
        "رعد": 13, "الرعد": 13,
        "ابراهيم": 14,
        "حجر": 15, "الحجر": 15,
        "نحل": 16, "النحل": 16,
        "بنياسرائيل": 17, "الاسراء": 17, "اسراء": 17,
        "كهف": 18, "الكهف": 18,
    }
    for k, v in ur_aliases.items():
        name_to_surah.setdefault(norm_arabic(k), v)

    bn_aliases = {
        "ফাতিহা": 1, "ফাতেহা": 1, "আলফাতিহা": 1,
        "বাকারা": 2, "বাকারাহ": 2, "আলবাকারা": 2,
        "আলেইমরান": 3, "আলইমরান": 3, "ইমরান": 3,
        "নিসা": 4, "আন্নিসা": 4,
        "মায়েদা": 5, "মায়িদা": 5, "মাইদা": 5, "মায়িদাহ": 5,
        "আনআম": 6, "আনয়াম": 6,
        "আরাফ": 7, "আ’রাফ": 7,
        "আনফাল": 8,
        "তাওবা": 9, "তাওবাহ": 9, "তওবা": 9, "তওবাহ": 9,
        "ইউনুস": 10, "ইউনুছ": 10,
        "হুদ": 11, "হূদ": 11,
        "ইউসুফ": 12, "ইউছুফ": 12,
        "রাদ": 13, "রা’দ": 13, "আররাদ": 13,
        "ইবরাহীম": 14, "ইবরাহিম": 14, "ইব্রাহীম": 14, "ইব্রাহিম": 14,
        "হিজর": 15, "হিজর": 15,
        "নহল": 16, "নাহল": 16, "আননহল": 16, "আননাহল": 16,
        "বনিইসরাইল": 17, "বনীইসরাঈল": 17, "বনীইসরাইল": 17, "বনিইসরাঈল": 17, "ইসরা": 17, "ইসরাঈল": 17,
        "কাহফ": 18, "কাহাফ": 18,
    }
    for k, v in bn_aliases.items():
        bn_name_to_surah[norm_bangla(k)] = v

    ref_arabic = {}
    tr_glob = os.path.join(repo_root, "app/src/main/assets/quran/translations/para_*.json")
    for p in sorted(glob.glob(tr_glob)):
        d = json.load(open(p, encoding="utf-8"))
        for a in d.get("ayahs", []):
            ref_arabic[(a["s"], a["a"])] = norm_arabic(a.get("ar", ""))

    return surah_max, name_to_surah, bn_name_to_surah, ref_arabic


def resolve_surah_name(raw_name: str, name_to_surah: dict, bn_name_to_surah: dict) -> int | None:
    rest = re.sub(r"\(.*?\)", "", raw_name).strip()
    if re.search(r"[\u0980-\u09FF]", rest):
        bk = norm_bangla(rest)
        if bk in bn_name_to_surah:
            return bn_name_to_surah[bk]
    key = norm_arabic(rest)
    if key in name_to_surah:
        return name_to_surah[key]
    if key.startswith("ال") and key[2:] in name_to_surah:
        return name_to_surah[key[2:]]
    return None


def detect_surah_header(line: str, name_to_surah: dict, bn_name_to_surah: dict) -> int | None:
    s = line.strip()
    if not s or len(s) > 48:
        return None
    if any(w in s for w in (
        "تعارف", "فضائل", "مضامین", "مناسبت", "مسائل", "آیت", "آیت", "کی ", "کے ", "کا ", "میں ", ":", "：",
        "পরিচিতি", "ফজিলত", "বিষয়বস্তু", "বিষয়বস্তু", "সামঞ্জস্য", "সঙ্গতি", "সম্পর্কিত", "আয়াত", "আয়াত", ",", "،", "মিল"
    )):
        return None
    m = re.match(rf"^{SURAH_PREFIX_ANY}(?:\s+|(?=[اأإآٱت]))(.+)$", s)
    if not m:
        return None
    return resolve_surah_name(m.group(1), name_to_surah, bn_name_to_surah)


def clean_paragraph(text: str) -> str:
    t = JS_ARTIFACT_RE.sub("", text)
    t = STRAY_CJK_HANGUL_RE.sub("", t)
    t = t.replace("ਨੋਟ:", "নোট:")
    t = re.sub(r"\s*permitAll\b", "", t)
    # Remove empty stray brackets like () or [] or {}
    t = re.sub(r"\(\s*\)", "", t)
    t = re.sub(r"\[\s*\]", "", t)
    t = re.sub(r"[ \t]{2,}", " ", t).strip()
    return t


def normalize_commentary_line(line: str) -> str:
    s = line.strip()
    if s and not s.startswith("{") and MISSING_OPEN_BRACE_RE.match(s):
        return "{" + s
    return s


def extract_brace_variants(paragraph: str) -> list[str]:
    m = BRACE_PHRASE_RE.match(paragraph.strip())
    if not m:
        return []
    return norm_arabic_variants(m.group(1))


def phrase_matches_ayah(norm_phrase: str, norm_ayah_ar: str) -> bool:
    if not norm_phrase or not norm_ayah_ar:
        return False
    if len(norm_phrase) >= 3 and norm_phrase in norm_ayah_ar:
        return True
    if len(norm_phrase) >= 6:
        if norm_phrase[:6] in norm_ayah_ar or norm_phrase[-6:] in norm_ayah_ar:
            return True
    return False


def variants_match_ayah(variants: list[str], norm_ayah_ar: str) -> bool:
    return any(phrase_matches_ayah(v, norm_ayah_ar) for v in variants)


def parse_ayah_header(line: str):
    """Return ('range', a1, a2) or ('single', a1, a1) or None."""
    s = line.strip()
    m = AYAH_RANGE_RE.match(s)
    if m:
        return ("range", to_ascii_int(m.group(1)), to_ascii_int(m.group(2)))
    m = SURAH_AYAH_RANGE_RE.match(s)
    if m:
        return ("range", to_ascii_int(m.group(1)), to_ascii_int(m.group(2)))
    m = AYAH_HEADER_RE.match(s)
    if m:
        v = to_ascii_int(m.group(1))
        return ("single", v, v)
    m = SURAH_AYAH_SINGLE_RE.match(s)
    if m:
        v = to_ascii_int(m.group(1))
        return ("single", v, v)
    return None


def parse_bangla_tafsir_file(
    input_path: str,
    repo_root: str,
    start_surah: int | None = None,
    start_after_ayah: int = 0,
):
    surah_max, name_to_surah, bn_name_to_surah, ref_arabic = load_quran_metadata(repo_root)
    raw_lines = open(input_path, encoding="utf-8-sig").read().splitlines()

    content_lines = []
    truncated = False
    for line in raw_lines:
        s = line.strip()
        if TRAILING_INDEX_RE.match(s):
            truncated = True
            break
        if len(content_lines) > 100 and INDEX_HEADER_RE.search(s):
            truncated = True
            break
        if "container.innerHTML" in s:
            s = clean_paragraph(s)
            if not s:
                continue
        content_lines.append(s)

    if truncated:
        while content_lines:
            tail = content_lines[-1]
            if not tail:
                content_lines.pop()
                continue
            if not tail.startswith("{") and not tail.endswith(("۔", "।", ".", ")", "!", "؟", "?", "}", "‘‘", "’’")):
                content_lines.pop()
                continue
            break

    surah_intros = OrderedDict()
    blocks = []

    current_surah = start_surah
    last_ayah = start_after_ayah
    current_block = None
    in_intro = False
    started_body = start_surah is None

    def block_has_commentary(blk) -> bool:
        return any(
            normalize_commentary_line(l).startswith("{") or len(clean_paragraph(l)) > 40
            for l in blk["lines"]
        )

    def flush_block():
        nonlocal current_block
        if current_block is not None:
            blines = [normalize_commentary_line(l) for l in current_block["lines"]]
            first_brace = next((idx for idx, l in enumerate(blines) if l.startswith("{")), None)
            if first_brace is not None and first_brace <= 2:
                # Only strip leading raw verse/translation lines if commentary starts right after
                if all(len(blines[k]) < 180 and not re.search(r"[:：]", blines[k]) for k in range(first_brace)):
                    blines = blines[first_brace:]
            blines = [clean_paragraph(l) for l in blines if clean_paragraph(l)]
            if blines:
                current_block["lines"] = blines
                blocks.append(current_block)
            current_block = None

    # Pre-scan ayah headers and surah boundaries
    ayah_header_positions = []
    surah_boundary_positions = []
    for idx_l, ln in enumerate(content_lines):
        if detect_surah_header(ln, name_to_surah, bn_name_to_surah) is not None or SURAH_INTRO_HEADING_RE.match(ln):
            surah_boundary_positions.append(idx_l)
            continue
        parsed = parse_ayah_header(ln)
        if parsed:
            _, a1, a2 = parsed
            ayah_header_positions.append((idx_l, a1))
            if a2 != a1:
                ayah_header_positions.append((idx_l, a2))

    def upcoming_ayah_pos(from_idx: int, target_ayah: int, window: int = 80) -> int | None:
        max_pos = from_idx + window
        for bpos in surah_boundary_positions:
            if bpos > from_idx:
                if bpos < max_pos:
                    max_pos = bpos
                break
        for pos, val in ayah_header_positions:
            if pos <= from_idx:
                continue
            if pos >= max_pos:
                break
            if val == target_ayah:
                return pos
        return None

    def start_new_ayah_range(a_from: int, a_to: int):
        nonlocal current_block, last_ayah, in_intro
        in_intro = False
        if (
            a_from == a_to
            and current_block is not None
            and current_block["surah"] == current_surah
            and not block_has_commentary(current_block)
            and a_from == current_block["to"] + 1
        ):
            current_block["lines"] = []
            current_block["to"] = a_to
            last_ayah = a_to
        else:
            flush_block()
            current_block = {
                "surah": current_surah,
                "from": a_from,
                "to": a_to,
                "lines": [],
            }
            last_ayah = a_to

    last_rejected_quote_ayah = None
    last_rejected_quote_idx = -999

    for line_idx, line in enumerate(content_lines):
        if not line:
            continue

        # Para header
        if PARA_LINE_RE.match(line):
            started_body = True
            if current_surah is not None:
                pm = PARA_VERSE_END_RE.match(line)
                if pm:
                    num = to_ascii_int(pm.group(1))
                    max_a = surah_max.get(current_surah, 300)
                    is_valid = (1 <= num <= max_a) and (num > last_ayah) and (num <= last_ayah + 4)
                    if is_valid and num > last_ayah + 1:
                        if upcoming_ayah_pos(line_idx, last_ayah + 1, window=80) is not None:
                            is_valid = False
                    if is_valid:
                        start_new_ayah_range(num, num)
                elif current_block is None and last_ayah >= 0:
                    # Jild starting directly with Para header + verse text (e.g. Para 13 = Yusuf 53)
                    next_a = last_ayah + 1
                    max_a = surah_max.get(current_surah, 300)
                    if 1 <= next_a <= max_a and upcoming_ayah_pos(line_idx, next_a, window=6) is None:
                        start_new_ayah_range(next_a, next_a)
            continue

        if not started_body:
            continue

        # Standalone Surah header
        new_surah = detect_surah_header(line, name_to_surah, bn_name_to_surah)
        if new_surah is not None and (current_surah is None or new_surah == current_surah + 1):
            flush_block()
            current_surah = new_surah
            last_ayah = 0
            in_intro = True
            last_rejected_quote_ayah = None
            surah_intros.setdefault(current_surah, [])
            continue

        if current_surah is None:
            continue

        # Intro heading fallback (`সূরা ... পরিচিতি` / `سورۂ ... کا تعارف`)
        if not in_intro:
            im = SURAH_INTRO_HEADING_RE.match(line)
            if im:
                raw_n = im.group(1) or im.group(2)
                next_s = resolve_surah_name(raw_n, name_to_surah, bn_name_to_surah)
                if next_s == current_surah + 1:
                    flush_block()
                    current_surah = next_s
                    last_ayah = 0
                    in_intro = True
                    last_rejected_quote_ayah = None
                    surah_intros.setdefault(current_surah, [clean_paragraph(line)])
                    continue
            mm = SURAH_MUNASABAT_HEADING_RE.match(line)
            if mm and current_surah < 114:
                raw_n = mm.group(1) or mm.group(2)
                prev_s = resolve_surah_name(raw_n, name_to_surah, bn_name_to_surah)
                if prev_s == current_surah and last_ayah > 0:
                    flush_block()
                    current_surah = current_surah + 1
                    last_ayah = 0
                    in_intro = True
                    last_rejected_quote_ayah = None
                    surah_intros.setdefault(current_surah, [clean_paragraph(line)])
                    continue

        # Ayah header (single or range)
        parsed_ah = parse_ayah_header(line)
        if parsed_ah is not None:
            kind, a_start, a_end = parsed_ah
            max_a = surah_max.get(current_surah, 300)
            if kind == "range":
                valid_range = (
                    1 <= a_start <= a_end <= max_a
                    and a_start > last_ayah
                    and a_start <= last_ayah + 5
                    and (a_end - a_start) <= 12
                )
                if valid_range and a_start > last_ayah + 1:
                    if upcoming_ayah_pos(line_idx, last_ayah + 1, window=80) is not None:
                        valid_range = False
                if valid_range:
                    last_rejected_quote_ayah = None
                    start_new_ayah_range(a_start, a_end)
                    continue
                valid_end = (1 <= a_end <= max_a) and (a_end > last_ayah) and (a_end <= last_ayah + 4)
                if valid_end and a_end > last_ayah + 1:
                    if upcoming_ayah_pos(line_idx, last_ayah + 1, window=80) is not None:
                        valid_end = False
                if valid_end:
                    last_rejected_quote_ayah = None
                    start_new_ayah_range(a_end, a_end)
                continue
            else:
                num = a_start
                is_valid_next = (1 <= num <= max_a) and (num > last_ayah) and (num <= last_ayah + 12)
                if (
                    last_rejected_quote_ayah is not None
                    and num == last_rejected_quote_ayah + 1
                    and (line_idx - last_rejected_quote_idx) <= 4
                ):
                    is_valid_next = False
                if is_valid_next and num > last_ayah + 1:
                    if upcoming_ayah_pos(line_idx, last_ayah + 1, window=80) is not None:
                        is_valid_next = False
                if is_valid_next:
                    last_rejected_quote_ayah = None
                    start_new_ayah_range(num, num)
                else:
                    if num != last_ayah:
                        last_rejected_quote_ayah = num
                        last_rejected_quote_idx = line_idx
                continue

        # Trailing Surah title attached to end of paragraph
        if not in_intro and current_block is not None:
            tm = TRAILING_SURAH_RE.match(line)
            if tm:
                prefix, tail = tm.group(1).strip(), tm.group(2).strip()
                det = detect_surah_header(tail, name_to_surah, bn_name_to_surah)
                if det == current_surah + 1:
                    if prefix:
                        current_block["lines"].append(prefix)
                    flush_block()
                    current_surah = det
                    last_ayah = 0
                    in_intro = True
                    last_rejected_quote_ayah = None
                    surah_intros.setdefault(current_surah, [])
                    continue

        # Regular content line
        if in_intro:
            norm_line = normalize_commentary_line(line)
            if last_ayah == 0 and norm_line.startswith("{"):
                pvs = extract_brace_variants(norm_line)
                a1_ar = ref_arabic.get((current_surah, 1), "")
                if pvs and a1_ar and (
                    variants_match_ayah(pvs, a1_ar)
                    or any(len(ph) >= 2 and a1_ar.startswith(ph) for ph in pvs)
                ):
                    start_new_ayah_range(1, 1)
                    current_block["lines"].append(line)
                    continue
            cleaned = clean_paragraph(line)
            if cleaned:
                surah_intros.setdefault(current_surah, []).append(cleaned)
        elif current_block is not None:
            current_block["lines"].append(line)

    flush_block()

    # Step 3: Gap recovery (split combined commentary lines using exact reference Quran Arabic)
    by_surah = OrderedDict()
    for b in blocks:
        by_surah.setdefault(b["surah"], []).append(b)

    def matches_exclusively(variants, target_ar, other_ar):
        if not variants or not target_ar:
            return False
        for ph in variants:
            if len(ph) >= 3 and ph in target_ar and ph not in other_ar:
                return True
            if len(ph) >= 2 and target_ar.startswith(ph) and not other_ar.startswith(ph) and ph not in other_ar:
                return True
            if phrase_matches_ayah(ph, target_ar) and not phrase_matches_ayah(ph, other_ar):
                return True
        return False

    final_blocks = []
    for sid, sblocks in by_surah.items():
        if sblocks and sblocks[0]["from"] in (2, 3):
            first = sblocks[0]
            lead_ar = "".join(ref_arabic.get((sid, a), "") for a in range(1, first["from"]))
            rest_ar = "".join(ref_arabic.get((sid, a), "") for a in range(first["from"], first["to"] + 1))
            first_pvs = extract_brace_variants(first["lines"][0]) if first["lines"] else []
            if first_pvs and lead_ar and (variants_match_ayah(first_pvs, lead_ar) or any(ph == lead_ar for ph in first_pvs)):
                split_idx = None
                for idx in range(1, len(first["lines"])):
                    if matches_exclusively(extract_brace_variants(first["lines"][idx]), rest_ar, lead_ar):
                        split_idx = idx
                        break
                if split_idx is not None:
                    sblocks.insert(0, {"surah": sid, "from": 1, "to": first["from"] - 1, "lines": first["lines"][:split_idx]})
                    first["lines"] = first["lines"][split_idx:]

        resolved = []
        for blk in sblocks:
            if resolved:
                prev = resolved[-1]
                gap_start = prev["to"] + 1
                gap_end = blk["from"] - 1
                if gap_start <= gap_end and (gap_end - gap_start) <= 10:
                    for missing_a in range(gap_start, gap_end + 1):
                        m_ar = ref_arabic.get((sid, missing_a), "")
                        prev_ar = "".join(ref_arabic.get((sid, a), "") for a in range(prev["from"], prev["to"] + 1))
                        blk_ar = "".join(ref_arabic.get((sid, a), "") for a in range(blk["from"], blk["to"] + 1))

                        split_in_prev = None
                        for li in range(1, len(prev["lines"])):
                            pvs = extract_brace_variants(prev["lines"][li])
                            if matches_exclusively(pvs, m_ar, prev_ar):
                                split_in_prev = li
                                break
                        if split_in_prev is not None:
                            new_blk = {"surah": sid, "from": missing_a, "to": missing_a, "lines": prev["lines"][split_in_prev:]}
                            prev["lines"] = prev["lines"][:split_in_prev]
                            resolved.append(new_blk)
                            prev = new_blk
                            continue

                        if blk["lines"] and matches_exclusively(extract_brace_variants(blk["lines"][0]), m_ar, blk_ar):
                            split_in_blk = None
                            for li in range(1, len(blk["lines"])):
                                if matches_exclusively(extract_brace_variants(blk["lines"][li]), blk_ar, m_ar):
                                    split_in_blk = li
                                    break
                            if split_in_blk is not None:
                                new_blk = {"surah": sid, "from": missing_a, "to": missing_a, "lines": blk["lines"][:split_in_blk]}
                                blk["lines"] = blk["lines"][split_in_blk:]
                                resolved.append(new_blk)
                                prev = new_blk
                                continue
                            elif missing_a == blk["from"] - 1:
                                blk["from"] = missing_a
                                continue
            resolved.append(blk)
        final_blocks.extend(resolved)

    return surah_intros, final_blocks


def main():
    parser = argparse.ArgumentParser(description="Parse Bangla Tafsir Sirat-ul-Jinan text into modular JSON.")
    parser.add_argument("--input", required=True)
    parser.add_argument("--output", required=True)
    parser.add_argument("--mirror", default="")
    parser.add_argument("--id", default="")
    parser.add_argument("--jild", type=int, default=1)
    parser.add_argument("--paras", default="1,2,3")
    parser.add_argument("--start-surah", type=int, default=None)
    parser.add_argument("--start-after-ayah", type=int, default=0)
    args = parser.parse_args()

    repo_root = os.getcwd()
    surah_intros, blocks = parse_bangla_tafsir_file(
        input_path=args.input,
        repo_root=repo_root,
        start_surah=args.start_surah,
        start_after_ayah=args.start_after_ayah,
    )

    paras_list = [int(p.strip()) for p in args.paras.split(",") if p.strip()]
    bundle_id = args.id or os.path.splitext(os.path.basename(args.output))[0]

    payload = {
        "id": bundle_id,
        "lang": "bn",
        "jild": args.jild,
        "paras": paras_list,
        "source": {
            "bn": "তাফসীরে সিরাতুল জিনান",
            "ur": "تفسیر صراط الجنان (بنگالی)",
            "en": "Tafsir Sirat-ul-Jinan (Bangla)",
        },
        "surahIntros": [
            {"s": sid, "bn": "\n\n".join(lines)}
            for sid, lines in surah_intros.items()
            if lines
        ],
        "entries": [
            (
                {"s": b["surah"], "a": b["from"], "to": b["to"], "bn": "\n\n".join(b["lines"])}
                if b["to"] > b["from"]
                else {"s": b["surah"], "a": b["from"], "bn": "\n\n".join(b["lines"])}
            )
            for b in blocks
            if b["lines"]
        ],
    }

    for out_path in [args.output, args.mirror]:
        if not out_path:
            continue
        os.makedirs(os.path.dirname(out_path), exist_ok=True)
        with open(out_path, "w", encoding="utf-8") as f:
            json.dump(payload, f, ensure_ascii=False, separators=(",", ":"))

    covered = {}
    for e in payload["entries"]:
        s = e["s"]
        a_from = e["a"]
        a_to = e.get("to", a_from)
        covered.setdefault(s, set()).update(range(a_from, a_to + 1))

    print(f"Generated {args.output} ({os.path.getsize(args.output):,} bytes)")
    print(f"Surah Intros: {[x['s'] for x in payload['surahIntros']]}")
    print(f"Total Tafsir blocks: {len(payload['entries'])}")
    for s, aset in sorted(covered.items()):
        mn, mx = min(aset), max(aset)
        missing = sorted(set(range(mn, mx + 1)) - aset)
        print(f"  Surah {s}: ayahs {mn}..{mx} ({len(aset)} covered), missing inside range: {missing[:15]} (total {len(missing)})")


if __name__ == "__main__":
    main()
