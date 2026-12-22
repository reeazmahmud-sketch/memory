FILE: voice-assistant-setup.md
DATE: 12-22-2026
CREATED BY: Claude Sonnet 4.6
PROJECT: The Weaver Engine
VERSION: 1.0.0
================================================================================

Description:
Setup and run guide for the Siri-like voice assistant front-door bot.
Run this on your Mac to give The Weaver Engine a voice interface.

================================================================================

# Voice Assistant — Setup & Run Guide

## What it does

Sits in the background on your Mac. You say the wake word ("Zeus" by default),
it listens for your command, routes it to the Weaver Engine Gateway (TITANS at
127.0.0.1:8766), and speaks the response back — just like Siri.

## Install (Mac, one time only)

```bash
brew install portaudio
pip install SpeechRecognition pyaudio pyttsx3 requests
```

## Run

```bash
cd ~/THE-WEAVER-ENGINE-WORKSPACE/...
python agents/voice-assistant.py
```

Or with custom options:

```bash
# Custom wake word
python agents/voice-assistant.py --wake-word zeus

# Different language (Bengali)
python agents/voice-assistant.py --lang bn-IN

# Point at a different gateway
python agents/voice-assistant.py --gateway http://127.0.0.1:8766

# Debug mode (see everything)
python agents/voice-assistant.py --debug
```

## Environment variables (alternative to flags)

```bash
export WEAVER_WAKE_WORD=zeus
export WEAVER_GATEWAY_URL=http://127.0.0.1:8766
export WEAVER_LANG=en-US
python agents/voice-assistant.py
```

## How it works

1. Says "The Weaver Engine is ready. Say Zeus to begin."
2. Continuously listens for the wake word
3. When heard: says "Yes?" and starts listening for your command
4. Captures your spoken command (up to 15 seconds)
5. Sends it to the Gateway at 127.0.0.1:8766 as a JSON request
6. Speaks the response back
7. Returns to listening

## Gateway request format

Every command is sent as:

```json
{
  "trace_id": "<uuid>",
  "timestamp": "<ISO-8601 UTC>",
  "source": "voice-assistant",
  "wake_word": "zeus",
  "modality": "voice",
  "command": "what you said"
}
```

The gateway returns `{ "response": "spoken answer" }`.

## Offline mode

If the TITANS gateway is down (as it has been since Nov 24 2026), the
assistant still works — it just echoes your command back and logs it.
No crash, no data loss.

## Stop

Press Ctrl-C. It says goodbye and shuts down cleanly.

================================================================================
