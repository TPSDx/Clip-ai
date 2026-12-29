import pytest
from main import extract_vod_id


@pytest.mark.parametrize(
    ("url", "expected"),
    [
        ("https://www.twitch.tv/videos/2972148402?sr=a", "2972148402"),
        ("https://www.twitch.tv/drakeoffc/v/2972148402?sr=a", "2972148402"),
        ("https://m.twitch.tv/videos/123456", "123456"),
    ],
)
def test_extract_vod_id_accepts_twitch_vod_formats(url, expected):
    assert extract_vod_id(url) == expected


@pytest.mark.parametrize(
    "url",
    [
        "https://example.com/videos/123456",
        "https://twitch.tv/channel/other/123456",
        "https://twitch.tv/videos/not-a-number",
        "javascript://twitch.tv/videos/123456",
    ],
)
def test_extract_vod_id_rejects_invalid_urls(url):
    with pytest.raises(ValueError):
        extract_vod_id(url)
