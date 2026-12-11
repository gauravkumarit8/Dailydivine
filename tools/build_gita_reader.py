#!/usr/bin/env python3
"""Builds the Gita corpus and its translation packs for the in-app reader (Round AK).

  assets/gita/gita_corpus.json          chapters and passages: the key, label, speaker and the Sanskrit
  assets/gita/tr/<pack id>.json         one translation per file: metadata (language, kind, translator,
                                        licence, credit, status, origin, reviewer) and {key: text}
  assets/gita/tr/index.json             the list of packs the app loads

Packs: en-besant-1922 (Annie Besant's English, 1922, public domain, all verses), en-dailydivine and
hi-dailydivine (DailyDivine's own plain-words meanings in English and Hindi, reviewed by the project owner,
for the verses that have them). A new language is a new pack file; no code changes.

Inputs
  tools/gita/besant_1922.json  (tools/gita/parse_besant.py, from English Wikisource, CC BY-SA 4.0)
  tools/gita/gita_pilot.json   (our own reviewed meanings)
  gita/gita data/verse.json    (github.com/gita/gita, Unlicense): only the Sanskrit text is used
Usage: python3 tools/build_gita_reader.py /path/to/gita/data/verse.json

Numbering: the standard 700-verse numbering of printed Gitas. Besant and the dataset both count Arjuna's
question as chapter 13 verse 1, so their chapter-13 numbers are one higher; the passage that holds
that question is labelled "Introduction" (id 13.0) and later chapter-13 verses are numbered n-1.
"""
import glob, json, os, re, sys
HERE = os.path.dirname(os.path.abspath(__file__))
OUT_DIR = os.path.join(HERE, '..', 'app', 'src', 'main', 'assets', 'gita')
besant = json.load(open(os.path.join(HERE, 'gita', 'besant_1922.json'), encoding='utf-8'))
pilot = {r['ref']: r for r in json.load(open(os.path.join(HERE, 'gita', 'gita_pilot.json'), encoding='utf-8'))}
dataset = {(int(x['chapter_number']), int(x['verse_number'])): x['text']
           for x in json.load(open(sys.argv[1], encoding='utf-8'))}
def dataset_ref(std):
    """Batch files use the standard 700-verse numbering; the corpus builder uses Besant's and the dataset's (chapter 13 is one higher)."""
    c, n = std.split('.')
    return f'{c}.{int(n) + 1}' if c == '13' else std


for _fn in sorted(glob.glob(os.path.join(HERE, 'gita', 'gita_batch*.json'))):
    _b = json.load(open(_fn, encoding='utf-8'))
    assert _b['numbering'] == 'standard', _fn
    for _e in _b['verses']:
        _r = dataset_ref(_e['ref'])
        assert _r not in pilot, f'{_e["ref"]} is already in another meanings file'
        pilot[_r] = {'ref': _r, 'english': _e['english'], 'hindi': _e['hindi']}

NO_OWN_MEANING = {'3.35'}  # "dharma" = one's own duty can be misread as "stay in your own religion"

# Transcription typos in Wikisource's text that are certain (a non-word or nonsense in context). Every other
# disagreement with a second copy stays as Wikisource has it and is on besant_proofread_list.md for a scan check.
FIXES = [
    (3, 20, 'welfare of he world', 'welfare of the world'),
    (6, 43, 'belonging to this former body', 'belonging to his former body'),
    (9, 16, 'I the ablation;', 'I the oblation;'),
    (10, 26, 'of all tree;', 'of all trees;'),
    (11, 25, 'Mercy, O God! re of all the worlds!', 'Mercy, O God! Refuge of all the worlds!'),
]
TITLE_FIX = {'INDESCTRUCTIBLE': 'INDESTRUCTIBLE'}
SMALL = {'of', 'the', 'and', 'by', 'in', 'between', 'from', 'to', 'for', 'a', 'an'}
SPEAKERS = r'(श्री ?भगवानुवाच|अर्जुन उवाच|धृतराष्ट्र उवाच|सञ्जय उवाच|संजय उवाच)'
JOIN_FIXES = {(2, 20): ('कदाचि न्नायं', 'कदाचिन्नायं'), (2, 22): ('जीर्णा न्यन्यानि', 'जीर्णान्यन्यानि')}


def fix_conjuncts(t):
    """The dataset sometimes stores a conjunct with its vowel sign before the second consonant
    (कश्िचद्, भक्ितयोगेन): virama + vowel sign + consonant. Correct order is virama + consonant + vowel sign
    (कश्चिद्, भक्तियोगेन). Found by scanning all 701 verses (26 places)."""
    return re.sub(r'\u094d([\u093e-\u094c\u0962\u0963])([\u0915-\u0939])', lambda m: '\u094d' + m.group(2) + m.group(1), t)


def title_case(t):
    words = [TITLE_FIX.get(w, w).lower() for w in t.split()]
    return ' '.join(w if (i and w in SMALL) else w[:1].upper() + w[1:] for i, w in enumerate(words)) \
        .replace('Sankhya', 'Sankhya')


def std(ch, n):
    """Besant/dataset number -> standard number; 0 means Arjuna's question that opens chapter 13."""
    return n - 1 if ch == 13 else n


def nbsp_danda(t):
    return t.replace(' \u0964', '\u00a0\u0964').replace(' \u0965', '\u00a0\u0965')


def spelling_key(t):
    """Besant writes the nasal conjuncts in full (सङ्ख्ये), the dataset uses the anusvara (संख्ये), and the
    avagraha is sometimes omitted: compare with those differences removed."""
    return re.sub(r'[ङञणनम]्(?=[क-ह])', 'ं', t.replace('ऽ', ''))


def sanskrit_of_verse(ch, n, reference_sa):
    """The dataset breaks a verse into its four quarter-lines. A line break is usually a word boundary, but
    sometimes falls inside a word (kadachi|nnayam); the spacing is then settled by Besant's own Sanskrit."""
    t = re.sub(r'।।\s*\d+\.\d+\s*।+', '', dataset[(ch, n)])
    t = re.sub(SPEAKERS, '\n', t)
    lines = [l.strip() for l in t.split('\n') if l.strip()]
    s = lines[0]
    ref_key = spelling_key(reference_sa)
    for nxt in lines[1:]:
        tail, head = s.rstrip('।॥ ')[-3:], nxt[:3]
        glued = spelling_key(tail + head) in ref_key and spelling_key(tail + ' ' + head) not in ref_key
        s += ('' if glued else ' ') + nxt
    if (ch, n) in JOIN_FIXES:
        old, new = JOIN_FIXES[(ch, n)]
        s = s.replace(old, new)
    s = fix_conjuncts(s)
    halves = [h.strip() for h in re.sub(r'\s+', ' ', s).split('।') if h.strip()]
    if len(halves) < 2:
        sys.exit(f'Sanskrit of {ch}.{n} did not split into two halves: {s!r}')
    return '\n'.join(h + ' ।' for h in halves[:-1]) + '\n' + halves[-1] + ' ॥'


PACK_TEXT = {'en-besant-1922': {}, 'en-dailydivine': {}, 'hi-dailydivine': {}}
chapters = []
for ch in range(1, 19):
    title = title_case(besant['chapter_titles'][str(ch)])
    passages = []
    for p in (v for v in besant['verses'] if v['chapter'] == ch):
        first, last = p['nums'][0], p['nums'][-1]
        ref_sa = re.sub(r'[\s॥।\d०-९]+', lambda m: ' ' if ' ' in m.group(0) else '', p['sanskrit'])
        sa = '\n'.join(sanskrit_of_verse(ch, n, p['sanskrit'].replace('\n', ' ')) for n in p['nums'])
        en = p['en']
        for fch, fv, old, new in FIXES:
            if fch == ch and fv == first:
                if old not in en:
                    sys.exit(f'FIX not found in {ch}.{first}: {old!r}')
                en = en.replace(old, new)
        s_first, s_last = std(ch, first), std(ch, last)
        if s_first == 0 and len(p['nums']) == 1:
            pid, label = f'{ch}.0', 'Arjuna\u2019s question'
        else:
            s_first = max(s_first, 1)
            pid = f'{ch}.{s_first}'
            label = f'Verse {s_first}' if s_first == s_last else f'Verses {s_first}\u2013{s_last}'
        item = {'id': pid, 'label': label, 'sanskrit': nbsp_danda(sa)}
        PACK_TEXT['en-besant-1922'][pid] = en
        spk = (p.get('speaker_en') or '').strip()
        if spk:
            item['speaker'] = spk
        if len(p['nums']) == 1:
            row = pilot.get(f'{ch}.{first}')
            if row and f'{ch}.{first}' not in NO_OWN_MEANING:
                PACK_TEXT['en-dailydivine'][pid] = row['english']
                PACK_TEXT['hi-dailydivine'][pid] = row['hindi']
        passages.append(item)
    ids = [x['id'] for x in passages]
    assert len(ids) == len(set(ids)), f'duplicate ids in chapter {ch}'
    chapters.append({'number': ch, 'title': title, 'passages': passages})

PACK_META = {
    'en-besant-1922': {
        'language': 'en', 'kind': 'translation', 'title': 'Besant, 1922', 'translator': 'Annie Besant',
        'origin': 'public-domain-text', 'priority': 10, 'reviewedBy': '',
        'license': 'Translation: public domain (published 1922). Transcription: CC BY-SA 4.0, English Wikisource',
        'credit': 'English translation: Annie Besant, The Bhagavad-Gita, 4th edition (1922), public domain; transcription from '
                  'English Wikisource, "Bhagavad-Gita (Besant 4th)", licensed CC BY-SA 4.0.'},
    'en-dailydivine': {
        'language': 'en', 'kind': 'plain-words', 'title': 'In simple words', 'translator': 'DailyDivine',
        'origin': 'original-work', 'priority': 20, 'reviewedBy': 'Project owner',
        'license': 'Written for DailyDivine from the Sanskrit',
        'credit': 'English plain-words meanings: written for DailyDivine from the Sanskrit and reviewed by its author.'},
    'hi-dailydivine': {
        'language': 'hi', 'kind': 'plain-words', 'title': 'In simple words', 'translator': 'DailyDivine',
        'origin': 'original-work', 'priority': 20, 'reviewedBy': 'Project owner',
        'license': 'Written for DailyDivine from the Sanskrit',
        'credit': 'Hindi plain-words meanings: written for DailyDivine from the Sanskrit and reviewed by its author.'},
}
corpus = {'version': 2,
          'source': 'Sanskrit: public domain (github.com/gita/gita, Unlicense; only the Sanskrit text is used). '
                    'Verse numbering: the standard 700-verse numbering; "13.0" is Arjuna\'s question that opens chapter 13.',
          'chapters': chapters}
os.makedirs(os.path.join(OUT_DIR, 'tr'), exist_ok=True)
def dump(path, obj):
    with open(path, 'w', encoding='utf-8') as f:
        json.dump(obj, f, ensure_ascii=False, separators=(',', ':'))
dump(os.path.join(OUT_DIR, 'gita_corpus.json'), corpus)
for pid, verses in PACK_TEXT.items():
    meta = dict(PACK_META[pid])
    dump(os.path.join(OUT_DIR, 'tr', pid + '.json'), {'id': pid, 'status': 'published', **meta, 'verses': verses})
dump(os.path.join(OUT_DIR, 'tr', 'index.json'), {'packs': list(PACK_TEXT)})
old = os.path.join(OUT_DIR, 'gita_reader.json')
if os.path.exists(old):
    os.remove(old)  # replaced by the corpus plus packs
n_pass = sum(len(c['passages']) for c in chapters)
print(f'{n_pass} passages in 18 chapters; packs: ' + ', '.join(f'{k} {len(v)}' for k, v in PACK_TEXT.items()))
