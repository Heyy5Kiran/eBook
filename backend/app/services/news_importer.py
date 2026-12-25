import ipaddress
import socket
from typing import Dict, List
from urllib.parse import urlparse
from urllib.robotparser import RobotFileParser

import feedparser
import httpx
from fastapi import HTTPException, status

ALLOWED_NEWS_HOSTS = {"bdgovtjob.net", "www.bdgovtjob.net", "bdgovt.info", "www.bdgovt.info"}
USER_AGENT = "ChakrirBazarBot/1.0 (+https://chakrirbazar.app; respectful RSS reader)"


def validate_allowed_news_url(raw_url: str) -> str:
    """Enforces HTTPS-only, strict host allowlist, and blocks private/loopback IPs (SSRF protection)."""
    parsed = urlparse(raw_url.strip())
    if parsed.scheme != "https":
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="Only HTTPS URLs from approved job news sources are permitted.",
        )
    host = (parsed.hostname or "").lower()
    if host not in ALLOWED_NEWS_HOSTS:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="URL host is not in the approved job news sources allowlist.",
        )
    try:
        resolved = socket.getaddrinfo(host, 443, type=socket.SOCK_STREAM)
        for entry in resolved:
            ip = ipaddress.ip_address(entry[4][0])
            if ip.is_private or ip.is_loopback or ip.is_link_local or ip.is_reserved:
                raise HTTPException(
                    status_code=status.HTTP_400_BAD_REQUEST,
                    detail="Resolved IP address is blocked.",
                )
    except socket.gaierror:
        # Allow offline validation tests to fail gracefully on fetch stage
        pass
    return raw_url.strip()


def is_allowed_by_robots(url: str) -> bool:
    parsed = urlparse(url)
    robots_url = f"{parsed.scheme}://{parsed.netloc}/robots.txt"
    rp = RobotFileParser()
    try:
        with httpx.Client(timeout=8.0, headers={"User-Agent": USER_AGENT}) as client:
            resp = client.get(robots_url)
            if resp.status_code >= 400:
                return True
            rp.parse(resp.text.splitlines())
            return rp.can_fetch(USER_AGENT, url)
    except httpx.HTTPError:
        return False


def fetch_rss_candidates(feed_url: str, max_items: int = 10) -> List[Dict[str, str]]:
    """Fetches headline + short summary + attribution URL politely for manual admin review."""
    safe_url = validate_allowed_news_url(feed_url)
    if not is_allowed_by_robots(safe_url):
        raise HTTPException(
            status_code=status.HTTP_403_FORBIDDEN,
            detail="Automated fetch disallowed by source robots.txt. Use manual URL review instead.",
        )
    with httpx.Client(timeout=12.0, headers={"User-Agent": USER_AGENT}, follow_redirects=False) as client:
        resp = client.get(safe_url)
        resp.raise_for_status()
    parsed = feedparser.parse(resp.text)
    items: List[Dict[str, str]] = []
    for entry in parsed.entries[:max_items]:
        link = str(getattr(entry, "link", "")).strip()
        title = str(getattr(entry, "title", "")).strip()[:255]
        summary = str(getattr(entry, "summary", "")).strip()[:400]
        if link and title:
            items.append({
                "source_url": link,
                "headline": title,
                "summary": summary,
            })
    return items
