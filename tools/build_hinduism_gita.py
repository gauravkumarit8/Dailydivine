#!/usr/bin/env python3
"""Adds the reviewed Bhagavad Gita verses to hinduism_en.json (content version 3).

Input : tools/gita/gita_pilot.json  (Sanskrit from github.com/gita/gita verse.json, public-domain text;
        English and Hindi meanings written for DailyDivine and reviewed by the project owner)
Keeps the 46 Arnold passages (ids 1101-1146) exactly as they are, then appends the Gita verses with
ids 1147+, dayNumbers 47+, spread evenly across the four categories. English goes in translatedText,
Sanskrit in originalText. Hindi lives in tools/gita/gita_pilot.json and reaches the app as the hi-dailydivine translation pack (tools/build_gita_reader.py).
Idempotent: always rebuilds from the first 46 verses already in the file.
"""
import glob, json, os, random, re
HERE = os.path.dirname(__file__)
OUT = os.path.join(HERE, '..', 'app', 'src', 'main', 'assets', 'content', 'hinduism_en.json')
EXCLUDED = {'3.35'}   # dharma = one's own duty can be misread as "stay in your own religion"
CAT = {111: ['2.13','2.14','2.20','2.22','4.38','13.28','15.15','6.30','7.14'],
       112: ['2.38','2.40','2.47','2.48','3.19','3.21','3.27','4.18','6.16','6.17','17.15','18.46'],
       113: ['2.56','2.62','2.63','2.66','2.70','2.71','5.18','6.5','6.6','6.35','12.15','12.18','16.21','18.63'],
       114: ['4.7','4.8','4.11','8.7','9.22','9.26','9.29','9.34','10.10','12.13','12.14','18.58','18.66','18.78']}
TAGS = {'2.47': 'action,detachment', '2.48': 'balance,action', '9.22': 'trust,care', '6.5': 'self,effort',
        '18.66': 'refuge,trust', '4.7': 'dharma,hope'}
def fix_conjuncts(t):
    """The dataset sometimes stores a conjunct with its vowel sign before the second consonant
    (कश्िचद्, भक्ितयोगेन): virama + vowel sign + consonant. Correct order is virama + consonant + vowel sign
    (कश्चिद्, भक्तियोगेन). Found by scanning all 701 verses (26 places)."""
    return re.sub(r'\u094d([\u093e-\u094c\u0962\u0963])([\u0915-\u0939])', lambda m: '\u094d' + m.group(2) + m.group(1), t)


def std_ref(ref):
    """The pilot refs come from the dataset, which counts Arjuna's question at the start of chapter 13
    as an extra verse. Printed Gitas (700 verses) number chapter 13 one lower, so the app shows that."""
    c, n = ref.split('.')
    return f"{c}.{int(n) - 1}" if c == '13' and int(n) >= 2 else ref


def nbsp_danda(text):
    """Glue each danda (। ॥) to the word before it with a no-break space, so a line can never wrap
    and leave a danda alone on its own line (seen on a phone screenshot of Gita 9.29)."""
    return text.replace(' \u0964', '\u00a0\u0964').replace(' \u0965', '\u00a0\u0965')


doc = json.load(open(OUT, encoding='utf-8'))
base = [v for v in doc['verses'] if v['id'] <= 1146]
assert len(base) == 46 and [v['dayNumber'] for v in base] == list(range(1, 47)), 'Arnold block changed'
# Round AA: the Sanskrit of the Gita verse(s) each Arnold passage translates (tools/gita/extract_arnold_sanskrit.py)
arnold = json.load(open(os.path.join(HERE, 'gita', 'arnold_sanskrit.json'), encoding='utf-8'))
for v in base:
    a = arnold[str(v['id'])]
    chapter = a['refs'][0].split('.')[0]
    verses = [x.split('.')[1] for x in a['refs']]
    gita = f"Gita {chapter}.{verses[0]}" + (f"-{verses[-1]}" if len(verses) > 1 else '')
    v['originalText'] = nbsp_danda(fix_conjuncts(a['sanskrit']))
    v['sourceReference'] = re.sub(r' \u00b7 Gita .*$', '', v['sourceReference']) + ' \u00b7 ' + gita
rows = {r['ref']: r for r in json.load(open(os.path.join(HERE, 'gita', 'gita_pilot.json'), encoding='utf-8'))}
used = [r for c in CAT.values() for r in c]
assert len(used) == len(set(used)), 'duplicate ref in category map'
assert set(used) == set(rows) - EXCLUDED, (set(used) ^ (set(rows) - EXCLUDED))
keyed = []
for cat, refs in CAT.items():
    refs = refs[:]; random.Random(11 + cat).shuffle(refs)
    for i, r in enumerate(refs): keyed.append(((i + 0.5) / len(refs), cat, r))
keyed.sort()
vs = list(base)
for n, (_, cat, r) in enumerate(keyed, 47):
    row = rows[r]
    assert row['english'].strip() and row['sanskrit'].strip()
    vs.append({'id': 1100 + n, 'categoryId': cat, 'dayNumber': n, 'originalText': nbsp_danda(fix_conjuncts(row['sanskrit'])),
               'translatedText': row['english'], 'sourceReference': f'Bhagavad Gita {std_ref(r)}',
               'tags': TAGS.get(r, 'gita')})
# ---- Batches of further meanings (tools/gita/gita_batch*.json): appended AFTER the frozen rows, ids continue.
# Sanskrit comes from the reader corpus (tools/build_gita_reader.py must have run first).
corpus = json.load(open(os.path.join(os.path.dirname(OUT), '..', 'gita', 'gita_corpus.json'), encoding='utf-8'))
sanskrit_of = {p['id']: p['sanskrit'] for c in corpus['chapters'] for p in c['passages']}
for _bn, _fn in enumerate(sorted(glob.glob(os.path.join(HERE, 'gita', 'gita_batch*.json'))), 1):
    _b = json.load(open(_fn, encoding='utf-8'))
    assert _b['numbering'] == 'standard', _fn
    _entries = [e for e in _b['verses'] if e.get('daily', True)]  # "daily": false = reader only, no daily-verse row
    _keyed = []
    for _cat in sorted({e['category'] for e in _entries}):
        _items = [e for e in _entries if e['category'] == _cat]
        random.Random(31 + _cat + _bn).shuffle(_items)
        for _i, _e in enumerate(_items):
            _keyed.append(((_i + 0.5) / len(_items), _cat, _e))
    _keyed.sort(key=lambda x: (x[0], x[1]))
    for _, _cat, _e in _keyed:
        assert _cat in CAT, _cat
        assert _e['ref'] in sanskrit_of, f'{_e["ref"]} is not in the corpus'
        vs.append({'id': max(v['id'] for v in vs) + 1, 'categoryId': _cat, 'dayNumber': max(v['dayNumber'] for v in vs) + 1,
                   'originalText': sanskrit_of[_e['ref']], 'translatedText': _e['english'],
                   'sourceReference': f'Bhagavad Gita {_e["ref"]}', 'tags': _e.get('tags', 'gita')})

counts = {}
for v in vs: counts[v['categoryId']] = counts.get(v['categoryId'], 0) + 1
for c in doc['categories']: c['verseCount'] = counts[c['id']]
doc['verses'] = vs
doc['version'] = 11  # 11: batch 8 added (10: batch 7; 9: batch 6, reader-only flag; 8: batch 5; 7: batch 4; 6: batch 3; 5: Sanskrit conjunct spelling fixed, batch 2)
doc['source'] = ('The Song Celestial (Bhagavad-Gita), tr. Sir Edwin Arnold, 1885 (public domain; Project Gutenberg #2388), '
                 'plus Bhagavad Gita verses: Sanskrit text (public domain) with English meanings written for DailyDivine.')
json.dump(doc, open(OUT, 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
print(len(vs), 'verses', counts)
# The Hindi meanings are no longer an overlay file: tools/build_gita_reader.py writes them, with the English meanings and
# Besant's English, as translation packs in app/src/main/assets/gita/tr/ (Round AK/AL).
