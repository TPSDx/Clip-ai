import os
import re
from urllib.parse import urlparse

import httpx
from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field

app = FastAPI(title="CLIP AI API", version="0.1.0")

allowed_origins = [x.strip() for x in os.getenv("CORS_ORIGINS", "").split(",") if x.strip()]
if allowed_origins:
    app.add_middleware(
        CORSMiddleware,
        allow_origins=allowed_origins,
        allow_credentials=False,
        allow_methods=["GET", "POST"],
        allow_headers=["Content-Type", "Authorization"],
    )


class InspectRequest(BaseModel):
    url: str = Field(min_length=12, max_length=2048)


def extract_vod_id(value: str) -> str:
    parsed = urlparse(value.strip())
    if parsed.scheme not in ("https", "http") or parsed.hostname not in {
        "twitch.tv", "www.twitch.tv", "m.twitch.tv"
    }:
        raise ValueError("Ожидается ссылка на Twitch VOD.")

    parts = [part for part in parsed.path.split("/") if part]
    video_id = None
    if len(parts) >= 2 and parts[0] == "videos":
        video_id = parts[1]
    elif len(parts) >= 3 and parts[1] == "v":
        video_id = parts[2]

    if not video_id or not re.fullmatch(r"[0-9]{5,20}", video_id):
        raise ValueError("Не удалось найти ID записи Twitch в ссылке.")
    return video_id


async def get_app_token(client: httpx.AsyncClient, client_id: str, client_secret: str) -> str:
    response = await client.post(
        "https://id.twitch.tv/oauth2/token",
        params={
            "client_id": client_id,
            "client_secret": client_secret,
            "grant_type": "client_credentials",
        },
    )
    if response.status_code != 200:
        raise HTTPException(status_code=502, detail="Twitch OAuth не выдал токен приложения.")
    return response.json()["access_token"]


@app.get("/health")
async def health():
    return {"ok": True, "service": "clip-ai-api"}


@app.post("/v1/twitch/vods/inspect")
async def inspect_vod(body: InspectRequest):
    try:
        video_id = extract_vod_id(body.url)
    except ValueError as exc:
        raise HTTPException(status_code=422, detail=str(exc)) from exc

    client_id = os.getenv("TWITCH_CLIENT_ID", "").strip()
    client_secret = os.getenv("TWITCH_CLIENT_SECRET", "").strip()
    if not client_id or not client_secret:
        raise HTTPException(
            status_code=503,
            detail="Сервер ещё не настроен: отсутствуют Twitch Client ID и Client Secret.",
        )

    timeout = httpx.Timeout(15.0, connect=8.0)
    async with httpx.AsyncClient(timeout=timeout) as client:
        token = await get_app_token(client, client_id, client_secret)
        response = await client.get(
            "https://api.twitch.tv/helix/videos",
            params={"id": video_id},
            headers={
                "Client-Id": client_id,
                "Authorization": f"Bearer {token}",
            },
        )

    if response.status_code == 401:
        raise HTTPException(status_code=502, detail="Twitch отклонил авторизацию приложения.")
    if response.status_code == 429:
        raise HTTPException(status_code=429, detail="Twitch временно ограничил число запросов.")
    if response.status_code != 200:
        raise HTTPException(status_code=502, detail="Не удалось проверить запись через Twitch API.")

    videos = response.json().get("data", [])
    if not videos:
        raise HTTPException(status_code=404, detail="Twitch не нашёл эту запись или она недоступна.")

    video = videos[0]
    if video.get("viewable") != "public":
        raise HTTPException(status_code=403, detail="Эта запись не является общедоступной.")

    return {
        "status": "metadata_verified",
        "video": {
            "id": video.get("id"),
            "title": video.get("title"),
            "channel": video.get("user_name"),
            "channel_login": video.get("user_login"),
            "duration": video.get("duration"),
            "views": video.get("view_count"),
            "created_at": video.get("created_at"),
            "thumbnail_url": video.get("thumbnail_url"),
            "url": video.get("url"),
            "viewable": video.get("viewable"),
        },
        "processing": {
            "media_available": False,
            "ai_analysis_ready": False,
            "message": (
                "VOD подтверждён через Twitch API. Официальный Helix Get Videos "
                "возвращает метаданные, но не медиапоток записи. Анализ и экспорт "
                "будут включены после подключения разрешённого источника видео."
            ),
        },
    }
