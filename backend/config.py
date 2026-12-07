"""Application settings. Values come from NOTESAPP_* environment variables or from a .env file."""
from typing import List

from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    model_config = SettingsConfigDict(
        env_prefix="NOTESAPP_", env_file=".env", env_file_encoding="utf-8", extra="ignore"
    )

    # The key must be supplied through the environment (or .env) in production.
    secret_key: str = "dev-only-secret-change-me-before-deploy"
    algorithm: str = "HS256"
    access_token_expire_minutes: int = 60 * 24 * 7  # 7 days
    database_url: str = "sqlite:///./notes_app.db"
    # Same four categories, in the same order, as the Android client creates locally.
    default_categories: List[str] = ["Загальне", "Навчання", "Робота", "Особисте"]


settings = Settings()
