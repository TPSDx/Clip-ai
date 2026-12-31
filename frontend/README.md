# CLIP AI Web

React + TypeScript + Vite frontend for the personal CLIP AI workspace.

## Development
```bash
npm install
npm run dev
```

## Production build
```bash
npm ci
npm run build
```

Set `VITE_API_URL` to the deployed FastAPI backend URL when metadata inspection is needed. The frontend never stores Twitch or AI secrets. The current backend endpoint only verifies public VOD metadata; it does not download media, perform AI analysis, or export MP4.
