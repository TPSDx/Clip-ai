# CLIP AI

Android application for creating vertical clips from video recordings you have permission to use.

## Current milestone — 0.1.0
- Kotlin + Jetpack Compose Android shell
- Dark purple visual system
- Home, import, analysis placeholder, moments demo, editor mockup, templates, projects and settings screens
- Launcher icon artwork
- GitHub Actions debug APK workflow

## Backend foundation
A FastAPI service now verifies Twitch VOD metadata through the official Twitch Helix API:
- accepts both `/videos/ID` and legacy `/channel/v/ID` links;
- obtains an app token server-side and checks whether the VOD is publicly viewable;
- keeps Twitch credentials out of the Android APK;
- includes automated URL-parser tests.

See [backend/README.md](backend/README.md). The server requires `TWITCH_CLIENT_ID` and `TWITCH_CLIENT_SECRET` environment variables.

## Build
The GitHub Actions workflow builds the Android debug APK and runs backend tests on pushes to `main`. The Android artifact is named `CLIP-AI-debug`.

## Current limitation
The Android screen currently validates the URL locally; it is not yet connected to a deployed backend. The backend can verify Twitch metadata, but Twitch Helix does not provide the VOD media stream. Gemini highlight detection, transcription, authorized media ingestion, and MP4 rendering are not yet connected. Demo moments are illustrative only. Process only recordings you own or are authorized to use.
