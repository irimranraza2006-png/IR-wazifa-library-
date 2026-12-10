#!/usr/bin/env python3
"""
Reusable parser for Urdu Tafsir Sirat-ul-Jinan 3-Para volume text files.

Converts a raw Urdu Tafsir .txt file (e.g., Urdu_Jild_01_Para_01_to_03.txt) into
the modular JSON schema used by the Android app in:
  - app/src/main/assets/quran/tafsir/<id>.json
  - content/tafsir/<id>.json

Usage example:
  python3 content/tafsir/parse_urdu_tafsir.py \
      --input public/assets/aistudio/Urdu_Jild_01_Para_01_to_03_37f6452c.txt \
      --output app/src/main/assets/quran/tafsir/jild_01_para_01_03.json \
      --jild 1 --paras 1,2,3
"""

import argparse
import glob
import json
import os
import re
from collections import OrderedDict

DIGIT_TRANS = str.maketrans("۰۱۲۳۴۵۶۷۸۹٠١٢٣٤٥٦٧٨٩", "01234567890123456789")

AYAH_HEADER_RE = re.compile(r"^آیت\s*نمبر\s*[:：]\s*([۰-۹٠-٩0-9]+)\s*$")
AYAH_RANGE_RE = re.compile(
    r"^آیات\s*نمبر\s*[:：]\s*([۰-۹٠-٩0-9]+)\s*تا\s*([۰-۹٠-٩0-9]+)\s*$"
)
PARA_LINE_RE = re.compile(
    r"^(?:پارہ\s*نمبر|پہلا\s*پارہ|دوسرا\s*پارہ|تیسرا\s*پارہ|چوتھا\s*پارہ|"
    r"پانچواں\s*پارہ|چھٹا\s*پارہ|ساتواں\s*پارہ|آٹھواں\s*پارہ|نواں\s*پارہ|"
    r"دسواں\s*پارہ|گیارہواں\s*پارہ|بارہواں\s*پارہ|تیرہواں\s*پارہ|چودہواں\s*پارہ|"
    r"پندرہواں\s*پارہ|سولہواں\s*پارہ|سترہواں\s*پارہ|اٹھارہواں\s*پارہ|انیسواں\s*پارہ|"
    r"بیسواں\s*پارہ|اکیسواں\s*پارہ|بائیسواں\s*پارہ|تئیسواں\s*پارہ|چوبیسواں\s*پارہ|"
    r"پچیسواں\s*پارہ|چھبیسواں\s*پارہ|ستائیسواں\s*پارہ|اٹھائیسواں\s*پارہ|"
    r"انتیسواں\s*پارہ|تیسواں\s*پارہ)"
)
PARA_VERSE_END_RE = re.compile(r"^پارہ\s*نمبر.*\(\s*([۰-۹٠-٩0-9]+)\s*\)\s*$")
INLINE_VERSE_END_RE = re.compile(r"\(\s*([۰-۹٠-٩0-9]+)\s*\)\s*$")
TRAILING_INDEX_RE = re.compile(
    r"^\{(?:عقائد و نظریات|انبیاء،?\s*صحابہ|معجزات|تعارف اور\s*حکایات|متفرقات|فرشتے|انسان|کفار|تلاوتِ?\s*قرآن|تلاوتِ?\s*قرآن|قیامت|جنت|گناہ\s*و\s*توبہ|دُعا\s*واِستغفار)"
)
INDEX_HEADER_RE = re.compile(r"عنوان\s+صفحہ")
JS_ARTIFACT_RE = re.compile(
    r"\$&\s*['\"];?\s*\)\s*;?\s*container\.innerHTML\s*=\s*innerHTML\s*;?\s*\}?"
)
BRACE_PHRASE_RE = re.compile(r"^\{([^:}]+?)(?:\s*[:：]|})")
MISSING_OPEN_BRACE_RE = re.compile(r"^[^\{\}]{2,140}[:：][^\{]*\}")
SURAH_PREFIX_PATTERN = r"(?:سورۃُ|سورۃٔ|سورۃ|سورہ\s*ٔ|سورہ|سورة|سُوْرَۃُ|سُوْرَۃ|سُورَۃُ|سُورَۃ|سُورَةُ|سُورَة)"
SURAH_INTRO_HEADING_RE = re.compile(
    rf"^{SURAH_PREFIX_PATTERN}\s*(.+?)\s*کا\s*تعارف\s*$"
)
SURAH_MUNASABAT_HEADING_RE = re.compile(
    rf"^{SURAH_PREFIX_PATTERN}\s*(.+?)\s+کے\s+ساتھ\s+مناسبت\s*[:：]?\s*$"
)
TRAILING_SURAH_RE = re.compile(
    rf"^(.*?)[\s۔.]+\s*({SURAH_PREFIX_PATTERN}\s*[^\s.۔]+(?:\s+[^\s.۔]+)?)\s*$"
)
TRAILING_SURAH_INTRO_RE = re.compile(
    rf"^(.*?[۔.)])\s*(?:{SURAH_PREFIX_PATTERN}\s*[^\s.۔]+(?:\s+[^\s.۔]+)?\s+)?({SURAH_PREFIX_PATTERN}\s*(.+?)\s*کا\s*تعارف)\s*$"
)
INLINE_SURAH_RUKU_INTRO_RE = re.compile(
    r"^(.*?)(\s*(?:رکوع اور (?:آ|آ)یات کی تعداد\s*[:：]\s*)?اس\s+سورت\s+میں\s+رکوع\s+اور\s+(?:آ|آ)یتیں\s+ہیں[۔.]\s*’’\s*([^‘‘’’]+?)\s*‘‘\s*نام\s+رکھنے\s+کی\s+وجہ\s*[:：].*)$"
)

# Arabic/Urdu diacritics and decorative marks for fuzzy matching
AR_DIACRITICS_RE = re.compile(
    r"[\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06ED\u0640\u06E5\u06E6\u06DF-\u06E4\u06EA-\u06ED\u200C\u200D]"
)


NEXT_AYAH_SUMMARY_RE = re.compile(
    r"اس\s*(?:آ|آ)یت\s*اور\s*ا\s*س\s*کے\s*بعد\s*والی\s*(?:آ|آ)یت"
)


def norm_arabic(text: str) -> str:
    """Normalize Arabic/Urdu letters and strip diacritics & punctuation for matching."""
    t = AR_DIACRITICS_RE.sub("", text)
    t = t.replace("أ", "ا").replace("إ", "ا").replace("آ", "ا").replace("ٱ", "ا").replace("ٲ", "ا").replace("ٰ", "")
    t = t.replace("ی", "ي").replace("ى", "ي").replace("ئ", "ي").replace("ے", "ي")
    t = t.replace("ک", "ك")
    t = t.replace("ۃ", "ه").replace("ة", "ه").replace("ہ", "ه").replace("ھ", "ه").replace("ۂ", "ه")
    t = t.replace("ؤ", "و")
    t = t.replace("ٔ", "").replace("ء", "")
    t = re.sub(r"[^\u0621-\u064A]+", "", t)
    return t


def norm_arabic_variants(text: str) -> list[str]:
    """Return normalized Arabic forms with and without expanding Indo-Pak dagger alif (`ٰ` -> `ا`)."""
    v1 = norm_arabic(text)
    expanded = re.sub(r"(?<![اأإآٱ])ٰ", "ا", text)
    v2 = norm_arabic(expanded)
    if v2 and v2 != v1:
        return [v1, v2]
    return [v1] if v1 else []


def to_ascii_int(s: str) -> int:
    return int(s.translate(DIGIT_TRANS))


def load_quran_metadata(repo_root: str):
    """Load all 114 Surah names, ayah counts, and reference Arabic text from bundled assets."""
    meta_path = os.path.join(repo_root, "app/src/main/assets/quran/meta.json")
    meta = json.load(open(meta_path, encoding="utf-8"))

    surah_max = {}
    name_to_surah = {}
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

    # Common Urdu spelling variants for Surah names
    extra_aliases = {
        "فاتحه": 1, "الفاتحه": 1,
        "بقره": 2, "البقره": 2,
        "العمران": 3, "العمراں": 3,
        "نساء": 4, "النساء": 4, "النسآء": 4,
        "مائده": 5, "المائده": 5, "المائدہ": 5,
        "انعام": 6, "الانعام": 6,
        "اعراف": 7, "الاعراف": 7,
        "انفال": 8, "الانفال": 8,
        "توبه": 9, "التوبه": 9,
        "بنياسرائيل": 17, "الاسراء": 17, "اسراء": 17,
        "حممومن": 40, "المومن": 40, "مومن": 40, "غافر": 40,
        "حمسجده": 41, "حمالسجده": 41, "حم السجدہ": 41, "فصلت": 41,
        "ق": 50,
        "الدهر": 76, "دهر": 76, "الانسان": 76, "انسان": 76,
        "والضحي": 93, "الضحي": 93, "ضحي": 93,
        "الم نشرح": 94, "النشرح": 94, "الشرح": 94, "شرح": 94,
        "والتين": 95, "التين": 95, "تين": 95,
        "زلزال": 99, "الزلزال": 99,
        "المسجد": 111, "لهب": 111, "تبت": 111, "المسد": 111, "ابولهب": 111, "ابي لهب": 111,
    }
    for k, v in extra_aliases.items():
        name_to_surah.setdefault(norm_arabic(k), v)

    # Load reference Arabic ayahs from bundled translation JSONs
    ref_arabic = {}
    tr_glob = os.path.join(repo_root, "app/src/main/assets/quran/translations/para_*.json")
    for p in sorted(glob.glob(tr_glob)):
        d = json.load(open(p, encoding="utf-8"))
        for a in d.get("ayahs", []):
            ref_arabic[(a["s"], a["a"])] = norm_arabic(a.get("ar", ""))

    return surah_max, name_to_surah, ref_arabic


def resolve_surah_name(raw_name: str, name_to_surah: dict) -> int | None:
    rest = re.sub(r"\(.*?\)", "", raw_name).strip()
    key = norm_arabic(rest)
    if key in name_to_surah:
        return name_to_surah[key]
    if key.startswith("ال") and key[2:] in name_to_surah:
        return name_to_surah[key[2:]]
    return None


def detect_surah_header(line: str, name_to_surah: dict) -> int | None:
    """Return Surah number (1..114) if `line` is a standalone Surah title header."""
    s = line.strip()
    if not s or len(s) > 48:
        return None
    # Reject intro/topic headings like "سورۂ فاتحہ کا تعارف" or "سورۂ بقرہ کے فضائل:"
    if any(w in s for w in ("تعارف", "فضائل", "مضامین", "مناسبت", "مسائل", "آیت", "آیت", "کی ", "کے ", "کا ", "میں ", ":")):
        return None
    m = re.match(rf"^{SURAH_PREFIX_PATTERN}(?:\s+|(?=[اأإآٱت]))(.+)$", s)
    if not m:
        return None
    return resolve_surah_name(m.group(1), name_to_surah)


def detect_trailing_surah_header(line: str, expected_surah: int, name_to_surah: dict):
    """If `line` ends with an inline `سورۃ <NextSurahName>` (or inline Surah intro), return (prefix_text, expected_surah, intro_heading_or_None)."""
    mi = TRAILING_SURAH_INTRO_RE.match(line)
    if mi:
        prefix, intro_heading, raw_name = mi.group(1).strip(), mi.group(2).strip(), mi.group(3).strip()
        detected = resolve_surah_name(raw_name, name_to_surah)
        if detected == expected_surah:
            return prefix, detected, intro_heading
    mr = INLINE_SURAH_RUKU_INTRO_RE.match(line)
    if mr:
        prefix, intro_tail, raw_name = mr.group(1).strip(), mr.group(2).strip(), mr.group(3).strip()
        detected = resolve_surah_name(raw_name, name_to_surah)
        if detected == expected_surah:
            if prefix.count("(") > prefix.count(")"):
                prefix = prefix.rstrip(" :") + ")"
            return prefix, detected, intro_tail
    m = TRAILING_SURAH_RE.match(line)
    if not m:
        return None
    prefix, tail = m.group(1).strip(), m.group(2).strip()
    detected = detect_surah_header(tail, name_to_surah)
    if detected == expected_surah:
        # Restore sentence ending punctuation if stripped before the trailing Surah title
        if prefix and not prefix.endswith(("۔", ".", "!", "؟", "}")):
            prefix += "۔"
        return prefix, detected, None
    return None


def clean_paragraph(text: str) -> str:
    t = JS_ARTIFACT_RE.sub("", text).strip()
    t = re.sub(r"[ \t]{2,}", " ", t)
    return t


def normalize_commentary_line(line: str) -> str:
    """Fix occasional missing opening `{` on `{Arabic: Urdu}` commentary lead-ins."""
    s = line.strip()
    if s and not s.startswith("{") and MISSING_OPEN_BRACE_RE.match(s):
        return "{" + s
    return s


def extract_brace_arabic(paragraph: str) -> str:
    m = BRACE_PHRASE_RE.match(paragraph.strip())
    if not m:
        return ""
    return norm_arabic(m.group(1))


def extract_brace_variants(paragraph: str) -> list[str]:
    m = BRACE_PHRASE_RE.match(paragraph.strip())
    if not m:
        return []
    return norm_arabic_variants(m.group(1))


def phrase_matches_ayah(norm_phrase: str, norm_ayah_ar: str) -> bool:
    """Check if a normalized Arabic commentary phrase matches a normalized Quranic ayah."""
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


def is_inline_verse_for(line: str, target_ayah: int, norm_ayah_ar: str) -> bool:
    """Detect an inline Quranic Arabic verse line ending with `(target_ayah)`."""
    if line.startswith("{"):
        return False
    m = INLINE_VERSE_END_RE.search(line)
    if not m:
        return False
    try:
        if to_ascii_int(m.group(1)) != target_ayah:
            return False
    except ValueError:
        return False
    # Confirm the line actually contains Arabic matching the target ayah (not just an Urdu footnote)
    norm_line = norm_arabic(line)
    if not norm_ayah_ar or len(norm_line) < 6:
        return False
    return (
        norm_ayah_ar[:10] in norm_line
        or norm_ayah_ar[-10:] in norm_line
        or norm_line[:10] in norm_ayah_ar
    )


def strip_leading_raw_verse(lines: list[str]) -> list[str]:
    """If a split block begins with a raw Arabic verse line followed by `{...}`, drop the raw verse line."""
    if len(lines) >= 2 and not lines[0].startswith("{") and lines[1].startswith("{"):
        return lines[1:]
    return lines


def parse_tafsir_file(
    input_path: str,
    repo_root: str,
    start_surah: int | None = None,
    start_after_ayah: int = 0,
):
    surah_max, name_to_surah, ref_arabic = load_quran_metadata(repo_root)

    raw_text = open(input_path, encoding="utf-8-sig").read()
    raw_lines = raw_text.splitlines()

    # Step 1: Truncate trailing volume index and strip any inline JS artifacts
    content_lines = []
    truncated_at_index = False
    for line in raw_lines:
        stripped = line.strip()
        if TRAILING_INDEX_RE.match(stripped):
            truncated_at_index = True
            break
        if len(content_lines) > 100 and INDEX_HEADER_RE.search(stripped):
            truncated_at_index = True
            break
        if "container.innerHTML" in stripped:
            stripped = clean_paragraph(stripped)
            if not stripped:
                continue
        content_lines.append(stripped)

    # Drop any bare non-sentence index line immediately preceding the `{قیامت}` / `{...}` index header
    if truncated_at_index:
        while content_lines:
            tail = content_lines[-1]
            if not tail:
                content_lines.pop()
                continue
            if not tail.startswith("{") and not tail.endswith(("۔", ".", ")", "!", "؟", "}", "‘‘", "’’")):
                content_lines.pop()
                continue
            break

    # Step 2: Walk lines, separating Surahs, Surah intros, and monotonic Ayah groups
    surah_intros = OrderedDict()  # surah_id -> list[str]
    blocks = []

    current_surah = start_surah
    last_ayah = start_after_ayah
    current_block = None
    in_intro = False
    # For volumes starting mid-Surah (Jild 2+), skip front-matter preface until first Para header
    started_body = start_surah is None

    def flush_block():
        nonlocal current_block
        if current_block is not None:
            blines = [normalize_commentary_line(l) for l in current_block["lines"]]
            first_brace = next((idx for idx, l in enumerate(blines) if l.startswith("{")), None)
            if first_brace is None:
                current_block = None
                return
            if first_brace > 0:
                blines = blines[first_brace:]
            blines = [clean_paragraph(l) for l in blines if clean_paragraph(l)]
            if blines:
                current_block["lines"] = blines
                blocks.append(current_block)
            current_block = None

    # Pre-scan all آیت نمبر / آیات نمبر positions and Surah boundaries for lookahead disambiguation
    ayah_header_positions = []
    surah_boundary_positions = []
    for idx_l, ln in enumerate(content_lines):
        if detect_surah_header(ln, name_to_surah) is not None or SURAH_INTRO_HEADING_RE.match(ln):
            surah_boundary_positions.append(idx_l)
            continue
        m_pre = AYAH_HEADER_RE.match(ln)
        if m_pre:
            ayah_header_positions.append((idx_l, to_ascii_int(m_pre.group(1))))
            continue
        m_rng = AYAH_RANGE_RE.match(ln)
        if m_rng:
            a1, a2 = to_ascii_int(m_rng.group(1)), to_ascii_int(m_rng.group(2))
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

    def upcoming_ayah_exists(from_idx: int, target_ayah: int, window: int = 80) -> bool:
        return upcoming_ayah_pos(from_idx, target_ayah, window) is not None

    def block_has_commentary(blk) -> bool:
        return any(normalize_commentary_line(l).startswith("{") for l in blk["lines"])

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
            # Previous header(s) only had translation/footnote fragments before the shared Tafsir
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

    def matches_current_window(variants: list[str], surah_id: int, a_from: int, a_to: int) -> bool:
        if not variants:
            return False
        max_a = surah_max.get(surah_id, 300)
        for a in range(max(1, a_from), min(max_a, a_to) + 1):
            if variants_match_ayah(variants, ref_arabic.get((surah_id, a), "")):
                return True
        return False

    def find_foreign_surah_for_ayah(variants: list[str], ayah_num: int, exclude_surah: int) -> int | None:
        long_variants = [v for v in variants if len(v) >= 6]
        if not long_variants:
            return None
        for sid in range(1, 115):
            if sid == exclude_surah:
                continue
            ar = ref_arabic.get((sid, ayah_num), "")
            if ar and variants_match_ayah(long_variants, ar):
                return sid
        return None

    last_rejected_quote_ayah = None
    last_rejected_quote_idx = -999
    in_foreign_splice = False
    foreign_surah = None

    for line_idx, line in enumerate(content_lines):
        if not line:
            continue

        # Handle Para headers (and extract opening verse ayah number on `پارہ نمبر…N ... (ayah)`)
        if PARA_LINE_RE.match(line):
            started_body = True
            if current_surah is not None:
                pm = PARA_VERSE_END_RE.match(line)
                if pm:
                    num = to_ascii_int(pm.group(1))
                    max_a = surah_max.get(current_surah, 300)
                    is_valid = (1 <= num <= max_a) and (num > last_ayah) and (num <= last_ayah + 4)
                    if is_valid and num > last_ayah + 1:
                        if upcoming_ayah_exists(line_idx, last_ayah + 1, window=80):
                            is_valid = False
                    if is_valid:
                        in_foreign_splice = False
                        foreign_surah = None
                        start_new_ayah_range(num, num)
            continue

        if not started_body:
            continue

        # Check for standalone Surah title header (strictly monotonic when current_surah is active)
        new_surah = detect_surah_header(line, name_to_surah)
        if new_surah is not None and (current_surah is None or new_surah == current_surah + 1):
            flush_block()
            current_surah = new_surah
            last_ayah = 0
            in_intro = True
            last_rejected_quote_ayah = None
            in_foreign_splice = False
            foreign_surah = None
            surah_intros.setdefault(current_surah, [])
            continue

        if current_surah is None:
            continue

        # Fallback: `سورۂ <NextSurah> کا تعارف` or `سورۂ <CurrentSurah> کے ساتھ مناسبت:` if standalone title was missed
        if not in_intro:
            im = SURAH_INTRO_HEADING_RE.match(line)
            if im:
                next_s = resolve_surah_name(im.group(1), name_to_surah)
                if next_s == current_surah + 1:
                    flush_block()
                    current_surah = next_s
                    last_ayah = 0
                    in_intro = True
                    last_rejected_quote_ayah = None
                    in_foreign_splice = False
                    foreign_surah = None
                    surah_intros.setdefault(current_surah, [clean_paragraph(line)])
                    continue
            mm = SURAH_MUNASABAT_HEADING_RE.match(line)
            if mm and current_surah < 114:
                prev_s = resolve_surah_name(mm.group(1), name_to_surah)
                if prev_s == current_surah:
                    flush_block()
                    current_surah = current_surah + 1
                    last_ayah = 0
                    in_intro = True
                    last_rejected_quote_ayah = None
                    in_foreign_splice = False
                    foreign_surah = None
                    surah_intros.setdefault(current_surah, [clean_paragraph(line)])
                    continue

        # Check for plural range header `آیات نمبر: X تا Y`
        rm = AYAH_RANGE_RE.match(line)
        if rm:
            a_start = to_ascii_int(rm.group(1))
            a_end = to_ascii_int(rm.group(2))
            max_a = surah_max.get(current_surah, 300)
            # Case 1: Genuine monotonic range (e.g. `آیات نمبر: ۱۱ تا ۱۲`)
            valid_range = (
                1 <= a_start <= a_end <= max_a
                and a_start > last_ayah
                and a_start <= last_ayah + 4
                and (a_end - a_start) <= 10
            )
            if valid_range and a_start > last_ayah + 1:
                if upcoming_ayah_exists(line_idx, last_ayah + 1, window=80):
                    valid_range = False
            if valid_range:
                in_foreign_splice = False
                foreign_surah = None
                start_new_ayah_range(a_start, a_end)
                continue

            # Case 2: OCR-glitched footnote prefix (e.g. `1 تا ۱۳۰` -> `130`, `۲۵۰۴ تا ۵۵` -> `55`)
            valid_end = (1 <= a_end <= max_a) and (a_end > last_ayah) and (a_end <= last_ayah + 4)
            if valid_end and a_end > last_ayah + 1:
                if upcoming_ayah_exists(line_idx, last_ayah + 1, window=80):
                    valid_end = False
            if valid_end:
                in_foreign_splice = False
                foreign_surah = None
                start_new_ayah_range(a_end, a_end)
            continue

        # Check for single ayah header `آیت نمبر: N`
        am = AYAH_HEADER_RE.match(line)
        if am:
            num = to_ascii_int(am.group(1))
            max_a = surah_max.get(current_surah, 300)
            is_valid_next = (1 <= num <= max_a) and (num > last_ayah) and (num <= last_ayah + 4)
            # Reject continuation of an active consecutive quoted sequence (e.g. Surah Muddathir 39..46 inside 7:45)
            if (
                last_rejected_quote_ayah is not None
                and num == last_rejected_quote_ayah + 1
                and (line_idx - last_rejected_quote_idx) <= 4
            ):
                is_valid_next = False
            if is_valid_next and num > last_ayah + 1:
                if upcoming_ayah_exists(line_idx, last_ayah + 1, window=80):
                    is_valid_next = False
            # Reject a quoted cross-reference that happens to equal `last_ayah + 1`
            # when the real `آیت نمبر: num` appears right below (unless `num+1` or `{current_surah, num}` occurs first).
            next_same_pos = upcoming_ayah_pos(line_idx, num, window=45) if is_valid_next else None
            if is_valid_next and next_same_pos is not None:
                next_nonempty = next(
                    (content_lines[k] for k in range(line_idx + 1, min(len(content_lines), line_idx + 5)) if content_lines[k]),
                    "",
                )
                cur_ar = ref_arabic.get((current_surah, num), "")
                next_ar = ref_arabic.get((current_surah, num + 1), "")
                if next_nonempty and not next_nonempty.startswith("{") and not AYAH_HEADER_RE.match(next_nonempty):
                    next_inc_pos = upcoming_ayah_pos(line_idx, num + 1, window=next_same_pos - line_idx)
                    has_cur_brace = any(
                        normalize_commentary_line(content_lines[k]).startswith("{")
                        and variants_match_ayah(extract_brace_variants(normalize_commentary_line(content_lines[k])), cur_ar)
                        for k in range(line_idx + 1, next_same_pos)
                    )
                    if next_inc_pos is None and not has_cur_brace:
                        is_valid_next = False
                elif next_nonempty and current_block is not None and block_has_commentary(current_block) and (next_same_pos - line_idx) <= 16:
                    nm = AYAH_HEADER_RE.match(next_nonempty)
                    if nm and to_ascii_int(nm.group(1)) == num + 1 and upcoming_ayah_pos(next_same_pos, num + 1, window=5) is not None:
                        pair_ar = cur_ar + next_ar
                        has_pair_brace = any(
                            normalize_commentary_line(content_lines[k]).startswith("{")
                            and variants_match_ayah(extract_brace_variants(normalize_commentary_line(content_lines[k])), pair_ar)
                            for k in range(line_idx + 1, next_same_pos)
                        )
                        if not has_pair_brace:
                            is_valid_next = False
            if is_valid_next:
                last_rejected_quote_ayah = None
                in_foreign_splice = False
                foreign_surah = None
                start_new_ayah_range(num, num)
            elif (
                num == last_ayah
                and current_block is not None
                and current_block["surah"] == current_surah
                and current_block["from"] < num
                and block_has_commentary(current_block)
                and upcoming_ayah_exists(line_idx, num + 1, window=5)
            ):
                # Repeated boundary ayah header starting the next consecutive group (e.g. 14:13..14 then 14:15..17)
                current_block["to"] = num - 1
                last_rejected_quote_ayah = None
                in_foreign_splice = False
                foreign_surah = None
                start_new_ayah_range(num, num)
            else:
                if num != last_ayah:
                    last_rejected_quote_ayah = num
                    last_rejected_quote_idx = line_idx
            continue

        # Check for inline trailing Surah title appended to the end of a paragraph (e.g. `...ہو سکتا۔ سورۃ الانعام`)
        if not in_intro and current_block is not None:
            trailing = detect_trailing_surah_header(line, current_surah + 1, name_to_surah)
            if trailing is not None:
                prefix_text, next_s, intro_heading = trailing
                if prefix_text and not in_foreign_splice:
                    current_block["lines"].append(prefix_text)
                flush_block()
                current_surah = next_s
                last_ayah = 0
                in_intro = True
                last_rejected_quote_ayah = None
                in_foreign_splice = False
                foreign_surah = None
                initial_intro = [clean_paragraph(intro_heading)] if intro_heading else []
                surah_intros.setdefault(current_surah, initial_intro)
                continue

        # Regular content line
        if in_intro:
            norm_line = normalize_commentary_line(line)
            if current_surah != 1 and last_ayah == 0 and norm_line.startswith("{"):
                pvs = extract_brace_variants(norm_line)
                a1_ar = ref_arabic.get((current_surah, 1), "")
                if pvs and a1_ar and (
                    variants_match_ayah(pvs, a1_ar)
                    or any(len(ph) >= 2 and a1_ar.startswith(ph) for ph in pvs)
                ):
                    intro_lines = surah_intros.get(current_surah)
                    if (
                        intro_lines
                        and len(intro_lines[-1]) < 120
                        and intro_lines[-1].startswith(("کے ", "کی ", "کو ", "میں ", "پر ", "سے "))
                    ):
                        intro_lines.pop()
                    start_new_ayah_range(1, 1)
                    current_block["lines"].append(line)
                    continue
            cleaned = clean_paragraph(line)
            if cleaned:
                surah_intros.setdefault(current_surah, []).append(cleaned)
        elif current_block is not None:
            norm_line = normalize_commentary_line(line)
            if in_foreign_splice:
                # Stay in foreign-splice skip mode unless a `{...}` line clearly resumes `current_surah`
                if norm_line.startswith("{"):
                    pvs = extract_brace_variants(norm_line)
                    max_a = surah_max.get(current_surah, 300)
                    foreign_ar = (
                        ref_arabic.get((foreign_surah, last_rejected_quote_ayah), "")
                        if foreign_surah is not None and last_rejected_quote_ayah is not None
                        else ""
                    )
                    if pvs and (not foreign_ar or not variants_match_ayah(pvs, foreign_ar)):
                        resumed_ayah = None
                        for cand in range(last_ayah + 1, min(max_a, last_ayah + 5) + 1):
                            cand_ar = ref_arabic.get((current_surah, cand), "")
                            if cand_ar and variants_match_ayah(pvs, cand_ar):
                                resumed_ayah = cand
                                break
                        if resumed_ayah is not None:
                            if not block_has_commentary(current_block):
                                current_block["lines"] = []
                            in_foreign_splice = False
                            foreign_surah = None
                            last_rejected_quote_ayah = None
                            start_new_ayah_range(resumed_ayah, resumed_ayah)
                            current_block["lines"].append(line)
                continue

            # Detect entry into a foreign-Surah splice right after a rejected out-of-sequence `آیت نمبر:`
            if (
                norm_line.startswith("{")
                and last_rejected_quote_ayah is not None
                and (line_idx - last_rejected_quote_idx) <= 12
            ):
                pvs = extract_brace_variants(norm_line)
                if pvs and not matches_current_window(pvs, current_surah, current_block["from"], last_ayah + 4):
                    fsid = find_foreign_surah_for_ayah(pvs, last_rejected_quote_ayah, current_surah)
                    if fsid is not None:
                        if not block_has_commentary(current_block):
                            current_block["lines"] = []
                        in_foreign_splice = True
                        foreign_surah = fsid
                        continue

            current_block["lines"].append(line)

    flush_block()

    def matches_target_exclusively(variants: list[str], target_ar: str, other_ar: str) -> bool:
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

    # Step 3: Recover any missing ayahs whose header was omitted in the source text
    # using the exact reference Arabic text from bundled Quran translations.
    by_surah = OrderedDict()
    for b in blocks:
        by_surah.setdefault(b["surah"], []).append(b)

    surah_ids = list(by_surah.keys())
    final_blocks = []
    for s_idx, sid in enumerate(surah_ids):
        sblocks = by_surah[sid]

        # Pass A: Check if the FIRST block starts at ayah 2 or 3 with leading Huruf Muqatta'at (e.g. 2:1, 7:1, 28:1, 36:1, 40:1, 41:1, 42:1..2) at its top
        if sblocks and sblocks[0]["from"] in (2, 3):
            first = sblocks[0]
            lead_end = first["from"] - 1
            lead_ar = "".join(ref_arabic.get((sid, a), "") for a in range(1, first["from"]))
            rest_ar = "".join(ref_arabic.get((sid, a), "") for a in range(first["from"], first["to"] + 1))
            split_idx = None
            first_pvs = extract_brace_variants(first["lines"][0]) if first["lines"] else []
            matches_lead = bool(first_pvs and lead_ar) and (
                variants_match_ayah(first_pvs, lead_ar)
                or (len(lead_ar) >= 2 and any(ph == lead_ar for ph in first_pvs))
            )
            if matches_lead:
                for idx in range(1, len(first["lines"])):
                    pvs = extract_brace_variants(first["lines"][idx])
                    if matches_target_exclusively(pvs, rest_ar, lead_ar):
                        split_idx = idx
                        break
            if split_idx is not None:
                b1 = {
                    "surah": sid,
                    "from": 1,
                    "to": lead_end,
                    "lines": first["lines"][:split_idx],
                }
                first["lines"] = first["lines"][split_idx:]
                sblocks.insert(0, b1)

        # Pass B: General gap recovery between consecutive blocks
        resolved = []
        for blk in sblocks:
            if resolved:
                prev = resolved[-1]
                gap_start = prev["to"] + 1
                gap_end = blk["from"] - 1
                if gap_start <= gap_end and (gap_end - gap_start) <= 5:
                    for missing_a in range(gap_start, gap_end + 1):
                        m_ar = ref_arabic.get((sid, missing_a), "")
                        prev_ar = "".join(ref_arabic.get((sid, a), "") for a in range(prev["from"], prev["to"] + 1))
                        blk_ar = "".join(ref_arabic.get((sid, a), "") for a in range(blk["from"], blk["to"] + 1))

                        # Case 1: Missing ayah commentary is appended to the tail of `prev`
                        split_in_prev = None
                        for li in range(1, len(prev["lines"])):
                            line_i = prev["lines"][li]
                            if (
                                is_inline_verse_for(line_i, missing_a, m_ar)
                                and any(l.startswith("{") for l in prev["lines"][li + 1:])
                            ):
                                split_in_prev = li
                                break
                            pvs = extract_brace_variants(line_i)
                            if matches_target_exclusively(pvs, m_ar, prev_ar):
                                split_in_prev = li
                                break

                        # Case 1b: Missing ayah opens with a short verb (e.g. `{قَالَ:...}`) appearing in a later
                        # paragraph of a multi-ayah / combined-summary `prev` block where earlier lead-in differs.
                        if split_in_prev is None and prev["lines"]:
                            first_pvs = set(extract_brace_variants(prev["lines"][0]))
                            prev_covered_multi = (
                                prev["to"] > prev["from"]
                                or bool(NEXT_AYAH_SUMMARY_RE.search(prev["lines"][0]))
                            )
                            if prev_covered_multi:
                                for li in range(1, len(prev["lines"])):
                                    pvs = extract_brace_variants(prev["lines"][li])
                                    if any(
                                        len(ph) >= 3
                                        and m_ar.startswith(ph)
                                        and ph not in first_pvs
                                        for ph in pvs
                                    ):
                                        split_in_prev = li
                                        break

                        if split_in_prev is not None:
                            new_lines = strip_leading_raw_verse(prev["lines"][split_in_prev:])
                            new_blk = {
                                "surah": sid,
                                "from": missing_a,
                                "to": missing_a,
                                "lines": new_lines,
                            }
                            prev["lines"] = prev["lines"][:split_in_prev]
                            resolved.append(new_blk)
                            prev = new_blk
                            continue

                        # Case 1c: Single-ayah `prev` explicitly summarizes "this ayah and the next ayah"
                        if (
                            missing_a == prev["to"] + 1
                            and prev["from"] == prev["to"]
                            and prev["lines"]
                            and NEXT_AYAH_SUMMARY_RE.search(prev["lines"][0])
                        ):
                            prev["to"] = missing_a
                            continue

                        # Case 2: Missing ayah commentary is prepended to the head of `blk`
                        if blk["lines"]:
                            first_pvs = extract_brace_variants(blk["lines"][0])
                            if (
                                is_inline_verse_for(blk["lines"][0], missing_a, m_ar)
                                or matches_target_exclusively(first_pvs, m_ar, blk_ar)
                            ):
                                split_in_blk = None
                                for li in range(1, len(blk["lines"])):
                                    pvs = extract_brace_variants(blk["lines"][li])
                                    if matches_target_exclusively(pvs, blk_ar, m_ar):
                                        split_in_blk = li
                                        break
                                if split_in_blk is not None:
                                    new_blk = {
                                        "surah": sid,
                                        "from": missing_a,
                                        "to": missing_a,
                                        "lines": strip_leading_raw_verse(blk["lines"][:split_in_blk]),
                                    }
                                    blk["lines"] = blk["lines"][split_in_blk:]
                                    resolved.append(new_blk)
                                    prev = new_blk
                                    continue
                                elif missing_a == blk["from"] - 1:
                                    # Combined single-block commentary covering missing_a..blk["to"] (e.g., 3:162..163, 3:173..174, 8:20..21)
                                    blk["from"] = missing_a
                                    continue
            resolved.append(blk)

        # Pass C: If another Surah follows in this file, recover any final Surah ayah(s) tucked at the tail of the last block
        if resolved and s_idx < len(surah_ids) - 1:
            max_a = surah_max.get(sid, 0)
            while resolved[-1]["to"] < max_a and (max_a - resolved[-1]["to"]) <= 3:
                prev = resolved[-1]
                missing_a = prev["to"] + 1
                m_ar = ref_arabic.get((sid, missing_a), "")
                prev_ar = "".join(ref_arabic.get((sid, a), "") for a in range(prev["from"], prev["to"] + 1))
                split_idx = None
                for li in range(1, len(prev["lines"])):
                    line_i = prev["lines"][li]
                    if is_inline_verse_for(line_i, missing_a, m_ar):
                        split_idx = li
                        break
                    pvs = extract_brace_variants(line_i)
                    if pvs and variants_match_ayah(pvs, m_ar) and not variants_match_ayah(pvs, prev_ar):
                        split_idx = li
                        break
                if split_idx is None:
                    break
                new_blk = {
                    "surah": sid,
                    "from": missing_a,
                    "to": missing_a,
                    "lines": strip_leading_raw_verse(prev["lines"][split_idx:]),
                }
                prev["lines"] = prev["lines"][:split_idx]
                resolved.append(new_blk)

        final_blocks.extend(resolved)

    return surah_intros, final_blocks


def main():
    parser = argparse.ArgumentParser(description="Parse Urdu Tafsir Sirat-ul-Jinan text into modular JSON.")
    parser.add_argument("--input", required=True, help="Path to source Urdu .txt file")
    parser.add_argument("--output", required=True, help="Path to output .json file")
    parser.add_argument("--mirror", default="", help="Optional second output path (e.g., content/tafsir/...)")
    parser.add_argument("--id", default="", help="Bundle ID (defaults to output filename stem)")
    parser.add_argument("--jild", type=int, default=1, help="Volume (Jild) number")
    parser.add_argument("--paras", default="1,2,3", help="Comma-separated Para numbers covered")
    parser.add_argument("--start-surah", type=int, default=None, help="Starting Surah if file begins mid-Surah")
    parser.add_argument("--start-after-ayah", type=int, default=0, help="Last ayah before this file if mid-Surah")
    args = parser.parse_args()

    repo_root = os.getcwd()
    surah_intros, blocks = parse_tafsir_file(
        input_path=args.input,
        repo_root=repo_root,
        start_surah=args.start_surah,
        start_after_ayah=args.start_after_ayah,
    )

    paras_list = [int(p.strip()) for p in args.paras.split(",") if p.strip()]
    bundle_id = args.id or os.path.splitext(os.path.basename(args.output))[0]

    payload = {
        "id": bundle_id,
        "jild": args.jild,
        "paras": paras_list,
        "source": {
            "bn": "তাফসীর সিরাতুল জিনান (উর্দু)",
            "ur": "تفسیر صراط الجنان",
            "en": "Tafsir Sirat-ul-Jinan (Urdu)",
        },
        "surahIntros": [
            {
                "s": sid,
                "ur": "\n\n".join(lines),
            }
            for sid, lines in surah_intros.items()
            if lines
        ],
        "entries": [
            (
                {
                    "s": b["surah"],
                    "a": b["from"],
                    "to": b["to"],
                    "ur": "\n\n".join(b["lines"]),
                }
                if b["to"] > b["from"]
                else {
                    "s": b["surah"],
                    "a": b["from"],
                    "ur": "\n\n".join(b["lines"]),
                }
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

    # Print verification summary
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
        print(f"  Surah {s}: ayahs {mn}..{mx} ({len(aset)} covered), missing inside range: {missing}")


if __name__ == "__main__":
    main()
