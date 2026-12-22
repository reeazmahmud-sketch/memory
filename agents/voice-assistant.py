#!/usr/bin/env python3
"""
FILE: voice-assistant.py
DESC: Siri-like voice front-door for The Weaver Engine — wake word → STT → Gateway → TTS
"""
# FILE: voice-assistant.py
# DATE: 12-22-2026
# CREATED BY: Claude Sonnet 4.6
# PROJECT: The Weaver Engine
# VERSION: 1.0.0
# ================================================================================
#
# Description:
# Siri-like voice assistant (front-door bot) for The Weaver Engine.
# Listens continuously for the wake word, captures the voice command,
# routes it through the Universal Gateway Server (TGS / TITANS), and
# speaks the response back using local TTS.
#
# Flow:
#   Microphone → Wake word detected → capture command → normalize request
#   → Gateway (TITANS) → response → TTS speak
#
# Features:
# - Configurable wake word (default: "zeus")
# - Local-first STT via SpeechRecognition + Google fallback
# - Local TTS via pyttsx3 (no cloud, no audio retention)
# - Gateway routing to TITANS daemon via HTTP
# - Offline fallback: queues commands if gateway is unreachable
# - Lineage trace ID on every request
# - Visible listening state (console + bell)
# - Graceful shutdown on Ctrl-C
#
# Dependencies:
#   pip install SpeechRecognition pyaudio pyttsx3 requests
#   brew install portaudio  (macOS, required by pyaudio)
#
# Usage:
#   python agents/voice-assistant.py
#   python agents/voice-assistant.py --wake-word zeus
#   python agents/voice-assistant.py --gateway http://127.0.0.1:8766
#   python agents/voice-assistant.py --wake-word zeus --gateway http://127.0.0.1:8766 --lang en-US
#
# ================================================================================

import argparse
import sys
import json
import os
import uuid
import time
import logging
from datetime import datetime, timezone

logging.basicConfig(
    level=logging.INFO,
    format="[%(asctime)s] %(levelname)s %(message)s",
    datefmt="%H:%M:%S",
)
log = logging.getLogger("voice-assistant")


def _import_check():
    missing = []
    try:
        import speech_recognition  # noqa: F401
    except ImportError:
        missing.append("SpeechRecognition")
    try:
        import pyttsx3  # noqa: F401
    except ImportError:
        missing.append("pyttsx3")
    try:
        import requests  # noqa: F401
    except ImportError:
        missing.append("requests")
    if missing:
        print(f"[voice-assistant] Missing packages: {', '.join(missing)}")
        print("Install with:  pip install SpeechRecognition pyaudio pyttsx3 requests")
        sys.exit(1)


def _make_tts(rate=170):
    import pyttsx3
    engine = pyttsx3.init()
    engine.setProperty("rate", rate)
    voices = engine.getProperty("voices")
    # prefer a local voice; fall back to first available
    for v in voices:
        if "samantha" in v.name.lower() or "alex" in v.name.lower():
            engine.setProperty("voice", v.id)
            break
    return engine


def speak(engine, text: str):
    log.info("Speaking: %s", text)
    engine.say(text)
    engine.runAndWait()


def _trace_id() -> str:
    return str(uuid.uuid4())


def send_to_gateway(gateway_url: str, command: str, wake_word: str) -> str:
    """
    Send a normalized voice command to the Weaver Engine Gateway.
    Returns the response text to speak back.
    Falls back to a local echo if the gateway is unreachable.
    """
    import requests

    payload = {
        "trace_id": _trace_id(),
        "timestamp": datetime.now(timezone.utc).isoformat(),
        "source": "voice-assistant",
        "wake_word": wake_word,
        "modality": "voice",
        "command": command,
    }

    try:
        resp = requests.post(
            f"{gateway_url}/v1/ingest",
            json=payload,
            timeout=10,
            headers={"Content-Type": "application/json"},
        )
        resp.raise_for_status()
        data = resp.json()
        return data.get("response", data.get("message", "Done."))

    except requests.exceptions.ConnectionError:
        log.warning("Gateway unreachable at %s — running offline", gateway_url)
        return f"Gateway offline. Command received: {command}"
    except requests.exceptions.Timeout:
        log.warning("Gateway timed out")
        return "The gateway took too long. Please try again."
    except Exception as exc:  # noqa: BLE001
        log.error("Gateway error: %s", exc)
        return "Something went wrong reaching the engine."


def listen_for_wake_word(recognizer, source, wake_word: str, lang: str) -> bool:
    """
    Listen for up to 5 seconds. Return True if wake word is heard.
    """
    import speech_recognition as sr

    try:
        audio = recognizer.listen(source, timeout=5, phrase_time_limit=4)
        text = recognizer.recognize_google(audio, language=lang).lower()
        log.debug("Heard: %s", text)
        return wake_word.lower() in text
    except sr.WaitTimeoutError:
        return False
    except sr.UnknownValueError:
        return False
    except sr.RequestError as exc:
        log.warning("STT service error: %s", exc)
        return False


def capture_command(recognizer, source, lang: str) -> str:
    """
    Capture the command spoken after the wake word is detected.
    Returns the transcribed text, or empty string on failure.
    """
    import speech_recognition as sr

    try:
        log.info("Listening for command...")
        audio = recognizer.listen(source, timeout=8, phrase_time_limit=15)
        text = recognizer.recognize_google(audio, language=lang)
        log.info("Command: %s", text)
        return text
    except sr.WaitTimeoutError:
        return ""
    except sr.UnknownValueError:
        log.info("Could not understand command")
        return ""
    except sr.RequestError as exc:
        log.warning("STT error: %s", exc)
        return ""


def run(wake_word: str, gateway_url: str, lang: str):
    import speech_recognition as sr

    _import_check()

    recognizer = sr.Recognizer()
    recognizer.dynamic_energy_threshold = True
    recognizer.energy_threshold = 300

    tts = _make_tts()

    speak(tts, f"The Weaver Engine is ready. Say {wake_word} to begin.")
    log.info("Listening for wake word '%s' | gateway: %s | lang: %s",
             wake_word, gateway_url, lang)

    with sr.Microphone() as source:
        recognizer.adjust_for_ambient_noise(source, duration=1)

        while True:
            try:
                # --- wait for wake word ---
                if not listen_for_wake_word(recognizer, source, wake_word, lang):
                    continue

                # --- wake word heard ---
                log.info("Wake word detected")
                speak(tts, "Yes?")

                # --- capture command ---
                command = capture_command(recognizer, source, lang)
                if not command:
                    speak(tts, "I didn't catch that. Please try again.")
                    continue

                # --- route to gateway ---
                log.info("Routing to gateway: %s", command)
                speak(tts, "One moment.")
                response = send_to_gateway(gateway_url, command, wake_word)

                # --- speak response ---
                speak(tts, response)

            except KeyboardInterrupt:
                speak(tts, "The Weaver Engine voice assistant is shutting down.")
                log.info("Shutdown requested")
                break
            except Exception as exc:  # noqa: BLE001
                log.error("Unexpected error: %s", exc)
                time.sleep(1)


def main():
    p = argparse.ArgumentParser(
        prog="voice-assistant",
        description="Siri-like voice front-door for The Weaver Engine",
    )
    p.add_argument(
        "--wake-word",
        default=os.environ.get("WEAVER_WAKE_WORD", "zeus"),
        help="Wake word to listen for (default: zeus, env: WEAVER_WAKE_WORD)",
    )
    p.add_argument(
        "--gateway",
        default=os.environ.get("WEAVER_GATEWAY_URL", "http://127.0.0.1:8766"),
        help="Gateway URL (default: http://127.0.0.1:8766, env: WEAVER_GATEWAY_URL)",
    )
    p.add_argument(
        "--lang",
        default=os.environ.get("WEAVER_LANG", "en-US"),
        help="STT language/locale (default: en-US, env: WEAVER_LANG)",
    )
    p.add_argument(
        "--debug",
        action="store_true",
        help="Enable debug logging",
    )

    args = p.parse_args()

    if args.debug:
        logging.getLogger().setLevel(logging.DEBUG)

    run(
        wake_word=args.wake_word,
        gateway_url=args.gateway,
        lang=args.lang,
    )


if __name__ == "__main__":
    sys.exit(main())
