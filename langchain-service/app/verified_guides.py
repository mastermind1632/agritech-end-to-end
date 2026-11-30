"""Answer questions covered by a verified AgriTech guide with the guide's own sentences.

Small local models paraphrase guidance unreliably (they drift to earlier topics or ignore the
source). When the best retrieved source is one of these curated guides, the farmer gets the
matching sentences verbatim, so the answer is exact, instant and cited.
"""
import re

VERIFIED_GUIDES = {"guide:pests", "guide:planting", "guide:compliance", "guide:soil"}
STOP = set("""a an and are as at be by can do does for from how i if in is it my of on or should the to
what when where which who why will with you your me we our there this that these those need want
about get grow growing plant planting""".split())
MAX_SENTENCES = 4


def _words(text):
    words = set()
    for word in re.findall(r"[a-z0-9]+", text.lower()):
        if word in STOP or len(word) < 3:
            continue
        words.add(word)
        # light stemming so "tomatoes" matches "tomato", "acidic" matches "acid", "pests" matches "pest"
        for suffix in ("es", "s", "ic", "ity", "ing"):
            if word.endswith(suffix) and len(word) - len(suffix) >= 3:
                words.add(word[: -len(suffix)])
    return words


def _sentences(content):
    return [s.strip() for s in re.split(r"(?<=[.!?])\s+(?=[A-Z])", content) if s.strip()]


def guide_reply(question, sources):
    """Return a verified answer when the top source is a curated guide that matches the question."""
    if not sources or sources[0]["id"] not in VERIFIED_GUIDES:
        return None
    guide = sources[0]
    wanted = _words(question)
    sentences = _sentences(guide["content"])
    scored = [(len(wanted & _words(sentence)), index) for index, sentence in enumerate(sentences)]
    matches = [index for score, index in sorted(scored, key=lambda item: (-item[0], item[1])) if score > 0]
    if not matches:
        return None
    chosen = sorted({0, *matches[: MAX_SENTENCES - 1]})
    return " ".join(sentences[index] for index in chosen)
