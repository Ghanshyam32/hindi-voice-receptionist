import base64
import os
import time
from pathlib import Path

import requests
from dotenv import load_dotenv

load_dotenv()

API_KEY = os.getenv("SARVAM_API_KEY")
OUT = Path("out/voices")
OUT.mkdir(parents=True, exist_ok=True)

LINES = [
    "नमस्ते, शर्मा क्लिनिक से बोल रही हूँ। बताइए, क्या मदद कर सकती हूँ?",
    "जी, एक सेकंड देख लेती हूँ।",
    "कल शाम को साढ़े चार बजे और पाँच बजे का time खाली है। कौन सा ठीक रहेगा?",
    "तो मैं confirm कर दूँ — राहुल जी, कल शाम पाँच बजे, dental checkup — ठीक है?",
    "ठीक है जी, आपका appointment book हो गया। WhatsApp पर confirmation आ जाएगा। धन्यवाद!",
    "माफ़ कीजिए, आवाज़ थोड़ी साफ़ नहीं आई। एक बार फिर से बताएँगे?",
]


FEMALE = ["priya", "suhani", "kavya", "neha"]
MALE = ["shubh", "ashutosh"]


def masculine(text: str) -> str:
    """Hindi verbs change with gender: a male voice saying 'बोल रही हूँ' sounds wrong."""
    return (
        text.replace("रही हूँ", "रहा हूँ")
        .replace("सकती हूँ", "सकता हूँ")
        .replace("लेती हूँ", "लेता हूँ")
    )


def tts(text: str, speaker: str) -> bytes:
    """One TTS call. Returns WAV bytes."""
    response = requests.post(
        "https://api.sarvam.ai/text-to-speech",
        headers={"api-subscription-key": API_KEY},
        json={
            "text": text,
            "target_language_code": "hi-IN",
            "model": "bulbul:v3",
            "speaker": speaker,
        },
        timeout=30,
    )
    response.raise_for_status()
    return base64.b64decode(response.json()["audios"][0])


def main():
    rows_html = ""
    total_chars = 0

    for speaker in FEMALE + MALE:
        cells = ""
        for i, line in enumerate(LINES, start=1):
            text = line if speaker in FEMALE else masculine(line)
            total_chars += len(text)

            start = time.perf_counter()
            audio = tts(text, speaker)
            took = time.perf_counter() - start

            filename = f"{speaker}_{i}.wav"
            (OUT / filename).write_bytes(audio)
            print(f"{speaker:10} line {i} {took:.2f}s")
            cells += f"<td><audio controls src='{filename}'></audio><br><small>{took:.2f}s</small></td>"

        rows_html += f"<tr><th>{speaker}</th>{cells}</tr>"

    headers = "".join(f"<th>{i}. {l}</th>" for i, l in enumerate(LINES, 1))

    page = f"""<!doctype html><meta charset="utf-8">
<style>body{{font-family:sans-serif}} td,th{{border:1px solid #ccc;padding:6px;font-size:13px}}
table{{border-collapse:collapse}} audio{{width:190px}}</style>
<h2>Which voice sounds like a real receptionist?</h2>
<table><tr><th>Voice</th>{headers}</tr>{rows_html}</table>"""
    (OUT / "index.html").write_text(page, encoding="utf-8")

    print(f"\n{total_chars} chars ≈ ₹{total_chars / 10000 * 30:.2f}")
    print(f"Open {OUT / 'index.html'} in your browser")


if __name__ == "__main__":
    main()
