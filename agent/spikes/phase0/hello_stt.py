# import base64
# import os

# import requests
# from dotenv import load_dotenv

# load_dotenv()

# API_KEY = os.getenv("SARVAM_API_KEY")

# text = "नमस्ते, शर्मा क्लिनिक से बोल रही हूँ। बताइए, क्या मदद कर सकती हूँ?"

# response = requests.post(
#     "https://api.sarvam.ai/text-to-speech",
#     headers={"api-subscription-key": API_KEY},
#     json={
#         "text": text,
#         "target_language_code": "hi-IN",
#         "model": "bulbul:v3",
#         "speaker": "priya",
#     },
#     timeout=30,
# )


# print("status", response.status_code)
# if response.status_code != 200:
#     print(response.text)
#     raise SystemExit(1)

# audio_b64 = response.json()["audios"][0]
# with open("hello.wav", "wb") as f:
#     f.write(base64.b64decode(audio_b64))

# print("Saved hello.wav, open it and listen")


import os
import sys
import time

import requests
from dotenv import load_dotenv
from pathlib import Path

load_dotenv()

API_KEY = os.getenv("SARVAM_API_KEY")
MIME_TYPES = {
    ".m4a": "audio/x-m4a",
    ".mp3": "audio/mpeg",
    ".wav": "audio/wav",
    ".ogg": "audio/ogg",
    ".opus": "audio/opus",
    ".aac": "audio/aac",
    ".flac": "audio/flac",
    ".webm": "audio/webm",
}


def stt(path: str) -> str:
    """Audio file in → Hindi text out."""
    with open(path, "rb") as f:
        response = requests.post(
            "https://api.sarvam.ai/speech-to-text",
            headers={"api-subscription-key": API_KEY},
            # Note: this is multipart/form-data (file upload), NOT JSON like TTS
            data={
                "model": "saaras:v4",
                "mode": "transcribe",
                "language_code": "hi-IN",
            },
            files={
                "file": (
                    Path(path).name,
                    f,
                    MIME_TYPES.get(
                        Path(path).suffix.lower(), "application/octet-stream"
                    ),
                )
            },
            timeout=60,
        )
    if response.status_code != 200:
        raise RuntimeError(f"{response.status_code}: {response.text}")
    return response.json()["transcript"]


if __name__ == "__main__":
    path = sys.argv[1] if len(sys.argv) > 1 else "clips/test1.m4a"
    start = time.perf_counter()
    text = stt(path)
    print(f"Took {time.perf_counter() - start:.2f}s")
    print("Transcript", text)
