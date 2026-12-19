from pathlib import Path
from gtts import gTTS

quizzes = Path("assets/data/fill-quizzes.tsv").read_text(encoding="utf-8").splitlines()
out_dir = Path("assets/audio/pronunciation")
out_dir.mkdir(parents=True, exist_ok=True)

count = 0
for line in quizzes:
    if not line.strip():
        continue
    fields = line.split("\t")
    kanji, reading = fields[2], fields[3]
    target = out_dir / f"{ord(kanji):05x}.mp3"
    if not target.exists():
        gTTS(text=reading, lang="ja").save(str(target))
    count += 1
    print(f"[{count}/39] {kanji} ({reading}) -> {target.name}")

print("Selesai! Semua audio pengucapan berhasil dibuat.")