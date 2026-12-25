import os
import secrets
from functools import lru_cache
from typing import List


class Settings:
    """Environment-driven settings with zero hardcoded secrets."""

    def __init__(self) -> None:
        self.database_url: str = os.getenv("DATABASE_URL", "sqlite:///./chakrir_bazar_dev.db")
        # Ephemeral fallback ensures local dev works without committing secrets.
        # Production on Render MUST set JWT_SECRET_KEY via environment variables.
        self.jwt_secret_key: str = os.getenv("JWT_SECRET_KEY") or secrets.token_urlsafe(48)
        self.jwt_algorithm: str = "HS256"
        self.access_token_expire_minutes: int = int(os.getenv("JWT_ACCESS_EXPIRE_MINUTES", "30"))
        self.refresh_token_expire_days: int = int(os.getenv("JWT_REFRESH_EXPIRE_DAYS", "7"))

        self.r2_account_id: str = os.getenv("R2_ACCOUNT_ID", "")
        self.r2_access_key_id: str = os.getenv("R2_ACCESS_KEY_ID", "")
        self.r2_secret_access_key: str = os.getenv("R2_SECRET_ACCESS_KEY", "")
        self.r2_bucket_name: str = os.getenv("R2_BUCKET_NAME", "")
        self.r2_signed_url_ttl: int = int(os.getenv("R2_SIGNED_URL_TTL_SECONDS", "300"))
        self.max_pdf_bytes: int = int(os.getenv("MAX_PDF_MB", "25")) * 1024 * 1024

        raw_origins = os.getenv(
            "ALLOWED_ORIGINS",
            "http://localhost:8080,http://127.0.0.1:8080,http://localhost:3000",
        )
        self.allowed_origins: List[str] = [o.strip() for o in raw_origins.split(",") if o.strip()]

    @property
    def is_r2_configured(self) -> bool:
        return all([
            self.r2_account_id,
            self.r2_access_key_id,
            self.r2_secret_access_key,
            self.r2_bucket_name,
        ])


@lru_cache(maxsize=1)
def get_settings() -> Settings:
    return Settings()
