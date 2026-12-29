# CLIP AI backend

FastAPI service for official Twitch VOD metadata verification.

## Run locally

```bash
cd backend
python -m venv .venv
# Activate the virtual environment, then:
pip install -r requirements.txt
export TWITCH_CLIENT_ID="..."
export TWITCH_CLIENT_SECRET="..."
uvicorn main:app --reload --host 0.0.0.0 --port 8000
```

On Windows PowerShell, set the variables with `$env:TWITCH_CLIENT_ID="..."` and `$env:TWITCH_CLIENT_SECRET="..."`.

## Endpoint

`POST /v1/twitch/vods/inspect`

JSON body:

```json
{"url":"https://www.twitch.tv/videos/123456789"}
```

Also accepts the legacy Twitch URL shape `https://www.twitch.tv/channel/v/123456789`.

The service obtains an app access token and calls Twitch Helix Get Videos. Secrets stay on the server and must never be placed in the Android app.

## Current limitation

Twitch Helix Get Videos returns VOD metadata, not the VOD media stream. This service deliberately does not scrape private endpoints, bypass access controls, or download recordings without permission. A separate authorized media-ingest integration is required before Gemini analysis, transcription, and MP4 rendering can run.
