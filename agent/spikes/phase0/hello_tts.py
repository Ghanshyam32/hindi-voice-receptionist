import base64
import os

import requests
from dotenv import load_dotenv

load_dotenv()

API_KEY = os.getenv("SARVAM_API_KEY")

text = "नमस्ते, शर्मा क्लिनिक से बोल रही हूँ। बताइए, क्या मदद कर सकती हूँ?"

response = requests.post(
    "https://api.sarvam.ai/text-to-speech",
    headers={"api-subscription-key": API_KEY},
    json={
        "text": text,
        "target_language_code": "hi-IN",
        "model": "bulbul:v3",
        "speaker": "priya",
    },
    timeout=30,
)


print("status", response.status_code)
if response.status_code != 200:
    print(response.text)
    raise SystemExit(1)

audio_b64 = response.json()["audios"][0]
with open("hello.wav", "wb") as f:
    f.write(base64.b64decode(audio_b64))

print("Saved hello.wav, open it and listen")
