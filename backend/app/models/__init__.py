import uuid
from datetime import datetime, timezone

from sqlalchemy import (
    BigInteger,
    Boolean,
    Column,
    DateTime,
    ForeignKey,
    Integer,
    String,
    Text,
    UniqueConstraint,
)

from app.database import Base


def _uuid() -> str:
    return str(uuid.uuid4())


def _now() -> datetime:
    return datetime.now(timezone.utc)


class User(Base):
    __tablename__ = "users"

    id = Column(String(36), primary_key=True, default=_uuid)
    email = Column(String(255), unique=True, nullable=False, index=True)
    full_name = Column(String(150), nullable=False)
    password_hash = Column(Text, nullable=False)
    role_slug = Column(String(32), nullable=False, default="user", index=True)
    is_active = Column(Boolean, nullable=False, default=True)
    preferred_language = Column(String(8), nullable=False, default="en")
    created_at = Column(DateTime(timezone=True), default=_now, nullable=False)
    updated_at = Column(DateTime(timezone=True), default=_now, onupdate=_now, nullable=False)


class BookCategory(Base):
    __tablename__ = "book_categories"

    id = Column(String(36), primary_key=True, default=_uuid)
    slug = Column(String(64), unique=True, nullable=False)
    name_en = Column(String(100), nullable=False)
    name_bn = Column(String(120), nullable=False)


class Book(Base):
    __tablename__ = "books"

    id = Column(String(36), primary_key=True, default=_uuid)
    title = Column(String(255), nullable=False)
    title_bn = Column(String(255), nullable=True)
    author = Column(String(180), nullable=False)
    category_slug = Column(String(64), nullable=False, index=True)
    description = Column(Text, nullable=False, default="")
    pdf_object_key = Column(Text, unique=True, nullable=False)
    cover_object_key = Column(Text, nullable=True)
    file_size_bytes = Column(BigInteger, nullable=False)
    page_count = Column(Integer, nullable=False, default=1)
    sha256_checksum = Column(String(64), nullable=False)
    upload_date = Column(String(32), nullable=False)
    download_available = Column(Boolean, nullable=False, default=True)
    is_published = Column(Boolean, nullable=False, default=True)
    is_popular = Column(Boolean, nullable=False, default=False)
    view_count = Column(Integer, nullable=False, default=0)
    download_count = Column(Integer, nullable=False, default=0)
    uploaded_by = Column(String(36), ForeignKey("users.id"), nullable=True)
    deleted_at = Column(DateTime(timezone=True), nullable=True)
    created_at = Column(DateTime(timezone=True), default=_now, nullable=False)
    updated_at = Column(DateTime(timezone=True), default=_now, onupdate=_now, nullable=False)


class JobCategory(Base):
    __tablename__ = "job_categories"

    id = Column(String(36), primary_key=True, default=_uuid)
    slug = Column(String(64), unique=True, nullable=False)
    name_en = Column(String(100), nullable=False)
    name_bn = Column(String(120), nullable=False)


class JobCircular(Base):
    __tablename__ = "job_circulars"

    id = Column(String(36), primary_key=True, default=_uuid)
    circular_code = Column(String(80), nullable=True)
    title = Column(String(255), nullable=False)
    title_bn = Column(String(255), nullable=True)
    organization = Column(String(220), nullable=False)
    category_slug = Column(String(64), nullable=False, index=True)
    published_date = Column(String(32), nullable=False)
    deadline = Column(String(32), nullable=False, index=True)
    vacancies = Column(String(120), nullable=True)
    salary = Column(String(160), nullable=True)
    description = Column(Text, nullable=False)
    qualifications = Column(Text, nullable=False)
    apply_instructions = Column(Text, nullable=False)
    official_url = Column(Text, nullable=False)
    source_reference = Column(String(255), nullable=False)
    is_featured = Column(Boolean, nullable=False, default=False)
    is_published = Column(Boolean, nullable=False, default=True)
    view_count = Column(Integer, nullable=False, default=0)
    created_by = Column(String(36), ForeignKey("users.id"), nullable=True)
    deleted_at = Column(DateTime(timezone=True), nullable=True)
    created_at = Column(DateTime(timezone=True), default=_now, nullable=False)
    updated_at = Column(DateTime(timezone=True), default=_now, onupdate=_now, nullable=False)


class Bookmark(Base):
    __tablename__ = "bookmarks"
    __table_args__ = (UniqueConstraint("user_id", "job_id", name="uq_user_job_bookmark"),)

    id = Column(String(36), primary_key=True, default=_uuid)
    user_id = Column(String(36), ForeignKey("users.id", ondelete="CASCADE"), nullable=False)
    job_id = Column(String(36), ForeignKey("job_circulars.id", ondelete="CASCADE"), nullable=False)
    created_at = Column(DateTime(timezone=True), default=_now, nullable=False)


class ReadingHistory(Base):
    __tablename__ = "reading_history"
    __table_args__ = (UniqueConstraint("user_id", "book_id", name="uq_user_book_history"),)

    id = Column(String(36), primary_key=True, default=_uuid)
    user_id = Column(String(36), ForeignKey("users.id", ondelete="CASCADE"), nullable=False)
    book_id = Column(String(36), ForeignKey("books.id", ondelete="CASCADE"), nullable=False)
    last_page = Column(Integer, nullable=False, default=0)
    total_pages = Column(Integer, nullable=False, default=1)
    updated_at = Column(DateTime(timezone=True), default=_now, onupdate=_now, nullable=False)


class DownloadLog(Base):
    __tablename__ = "downloads"

    id = Column(String(36), primary_key=True, default=_uuid)
    user_id = Column(String(36), ForeignKey("users.id", ondelete="SET NULL"), nullable=True)
    book_id = Column(String(36), ForeignKey("books.id", ondelete="CASCADE"), nullable=False)
    downloaded_at = Column(DateTime(timezone=True), default=_now, nullable=False)


class NewsSource(Base):
    __tablename__ = "news_sources"

    id = Column(String(36), primary_key=True, default=_uuid)
    name = Column(String(120), nullable=False)
    base_url = Column(Text, unique=True, nullable=False)
    feed_url = Column(Text, nullable=True)
    is_enabled = Column(Boolean, nullable=False, default=True)
    min_interval_minutes = Column(Integer, nullable=False, default=120)


class NewsImport(Base):
    __tablename__ = "news_imports"

    id = Column(String(36), primary_key=True, default=_uuid)
    source_url = Column(Text, unique=True, nullable=False)
    headline = Column(String(255), nullable=False)
    summary = Column(Text, nullable=False, default="")
    suggested_category = Column(String(64), default="government")
    status = Column(String(24), nullable=False, default="pending")
    reviewed_by = Column(String(36), ForeignKey("users.id"), nullable=True)
    created_at = Column(DateTime(timezone=True), default=_now, nullable=False)


class Notification(Base):
    __tablename__ = "notifications"

    id = Column(String(36), primary_key=True, default=_uuid)
    title = Column(String(200), nullable=False)
    body = Column(Text, nullable=False)
    topic = Column(String(64), nullable=False, default="announcements")
    created_at = Column(DateTime(timezone=True), default=_now, nullable=False)


class DeviceToken(Base):
    __tablename__ = "device_tokens"

    id = Column(String(36), primary_key=True, default=_uuid)
    user_id = Column(String(36), ForeignKey("users.id", ondelete="CASCADE"), nullable=True)
    token = Column(Text, unique=True, nullable=False)
    platform = Column(String(20), nullable=False, default="android")


class AdminAuditLog(Base):
    __tablename__ = "admin_audit_logs"

    id = Column(String(36), primary_key=True, default=_uuid)
    actor_user_id = Column(String(36), ForeignKey("users.id", ondelete="SET NULL"), nullable=True)
    action = Column(String(100), nullable=False)
    target_type = Column(String(64), nullable=False)
    target_id = Column(String(120), nullable=True)
    details = Column(Text, nullable=False, default="{}")
    ip_address = Column(String(64), nullable=True)
    created_at = Column(DateTime(timezone=True), default=_now, nullable=False)


class AppSetting(Base):
    __tablename__ = "app_settings"

    key = Column(String(100), primary_key=True)
    value = Column(Text, nullable=False, default="{}")
    updated_at = Column(DateTime(timezone=True), default=_now, onupdate=_now, nullable=False)
