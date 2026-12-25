import json
from datetime import datetime, timezone
from typing import List, Optional

from fastapi import Depends, FastAPI, File, Form, HTTPException, Query, Request, UploadFile, status
from fastapi.middleware.cors import CORSMiddleware
from sqlalchemy import func, or_
from sqlalchemy.orm import Session

from app.auth import (
    check_rate_limit,
    client_ip,
    create_token,
    decode_token,
    get_current_user,
    hash_password,
    require_roles,
    verify_password,
)
from app.config import get_settings
from app.database import Base, SessionLocal, engine, get_db
from app.models import (
    AdminAuditLog,
    AppSetting,
    Book,
    BookCategory,
    Bookmark,
    DeviceToken,
    DownloadLog,
    JobCategory,
    JobCircular,
    NewsImport,
    NewsSource,
    Notification,
    ReadingHistory,
    User,
)
from app.schemas import (
    AuthResponse,
    BookUpdateRequest,
    DeviceTokenRequest,
    ForgotPasswordRequest,
    JobCreateRequest,
    LoginRequest,
    ManualNewsSubmitRequest,
    NewsReviewRequest,
    NotificationCreateRequest,
    PaginatedBooksOut,
    PaginatedJobsOut,
    RefreshRequest,
    RegisterRequest,
    SettingUpdateRequest,
    UserOut,
    UserStatusRequest,
)
from app.services.news_importer import fetch_rss_candidates, validate_allowed_news_url
from app.storage.r2 import r2_storage, validate_and_read_pdf

settings = get_settings()

app = FastAPI(
    title="Chakrir Bazar API",
    description="REST API for Chakrir Bazar (চাকরির বাজার) User App, Admin App, and Web Admin Panel.",
    version="1.0.0",
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=settings.allowed_origins,
    allow_credentials=False,
    allow_methods=["GET", "POST", "PUT", "DELETE", "OPTIONS"],
    allow_headers=["Authorization", "Content-Type", "Accept"],
)


def _record_audit(
    db: Session,
    actor_id: Optional[str],
    action: str,
    target_type: str,
    target_id: Optional[str],
    ip: str,
    details: Optional[dict] = None,
) -> None:
    db.add(
        AdminAuditLog(
            actor_user_id=actor_id,
            action=action,
            target_type=target_type,
            target_id=target_id,
            details=json.dumps(details or {}),
            ip_address=ip,
        )
    )


def _serialize_user(user: User) -> UserOut:
    return UserOut(
        id=user.id,
        full_name=user.full_name,
        email=user.email,
        role=user.role_slug,
        is_active=user.is_active,
    )


def _serialize_job(j: JobCircular) -> dict:
    return {
        "id": j.id,
        "circular_code": j.circular_code,
        "title": j.title,
        "title_bn": j.title_bn,
        "organization": j.organization,
        "category_slug": j.category_slug,
        "published_date": j.published_date,
        "deadline": j.deadline,
        "vacancies": j.vacancies,
        "salary": j.salary,
        "description": j.description,
        "qualifications": j.qualifications,
        "apply_instructions": j.apply_instructions,
        "official_url": j.official_url,
        "source_reference": j.source_reference,
        "is_featured": j.is_featured,
        "is_published": j.is_published,
        "view_count": j.view_count,
    }


def _serialize_book(b: Book) -> dict:
    return {
        "id": b.id,
        "title": b.title,
        "title_bn": b.title_bn,
        "author": b.author,
        "category_slug": b.category_slug,
        "description": b.description,
        "file_size_bytes": b.file_size_bytes,
        "page_count": b.page_count,
        "sha256_checksum": b.sha256_checksum,
        "upload_date": b.upload_date,
        "download_available": b.download_available,
        "is_published": b.is_published,
        "is_popular": b.is_popular,
        "view_count": b.view_count,
        "download_count": b.download_count,
    }


@app.on_event("startup")
def on_startup() -> None:
    Base.metadata.create_all(bind=engine)
    db = SessionLocal()
    try:
        job_cats = [
            ("government", "Government Jobs", "সরকারি চাকরি"),
            ("bank", "Bank Jobs", "ব্যাংক চাকরি"),
            ("ngo", "NGO Jobs", "এনজিও চাকরি"),
            ("private", "Private Jobs", "বেসরকারি চাকরি"),
            ("defence", "Defence Jobs", "প্রতিরক্ষা চাকরি"),
            ("education", "Education Jobs", "শিক্ষা চাকরি"),
            ("healthcare", "Healthcare Jobs", "স্বাস্থ্যসেবা চাকরি"),
            ("other", "Other Jobs", "অন্যান্য চাকরি"),
        ]
        for slug, en, bn in job_cats:
            if not db.query(JobCategory).filter_by(slug=slug).first():
                db.add(JobCategory(slug=slug, name_en=en, name_bn=bn))

        book_cats = [
            ("govt_prep", "Government Job Preparation", "সরকারি চাকরি প্রস্তুতি"),
            ("bank_prep", "Bank Job Preparation", "ব্যাংক চাকরি প্রস্তুতি"),
            ("ngo_prep", "NGO Job Preparation", "এনজিও চাকরি প্রস্তুতি"),
            ("gk", "General Knowledge", "সাধারণ জ্ঞান"),
            ("bangla", "Bangla", "বাংলা"),
            ("english", "English", "ইংরেজি"),
            ("math", "Mathematics", "গণিত"),
            ("ict", "ICT", "আইসিটি"),
            ("science", "Science", "বিজ্ঞান"),
            ("prev_questions", "Previous Questions", "বিগত প্রশ্ন"),
            ("model_tests", "Model Tests", "মডেল টেস্ট"),
            ("other", "Other", "অন্যান্য"),
        ]
        for slug, en, bn in book_cats:
            if not db.query(BookCategory).filter_by(slug=slug).first():
                db.add(BookCategory(slug=slug, name_en=en, name_bn=bn))

        sources = [
            ("BD Govt Job Net", "https://bdgovtjob.net/", "https://bdgovtjob.net/feed/"),
            ("BD Govt Info", "https://bdgovt.info/", "https://bdgovt.info/feed/"),
        ]
        for name, base_url, feed_url in sources:
            if not db.query(NewsSource).filter_by(base_url=base_url).first():
                db.add(NewsSource(name=name, base_url=base_url, feed_url=feed_url))

        db.commit()
    finally:
        db.close()


# ---- Health ----
@app.get("/health", tags=["System"])
def health_check():
    return {
        "status": "ok",
        "service": "chakrir-bazar-api",
        "r2_configured": settings.is_r2_configured,
    }


# ---- Authentication ----
@app.post("/api/auth/register", response_model=AuthResponse, tags=["Auth"])
def register(payload: RegisterRequest, request: Request, db: Session = Depends(get_db)):
    check_rate_limit(f"register:{client_ip(request)}", max_requests=10, window_seconds=60)
    normalized_email = payload.email.lower().strip()
    if db.query(User).filter(User.email == normalized_email).first():
        raise HTTPException(status_code=409, detail="Email address is already registered.")
    user = User(
        email=normalized_email,
        full_name=payload.full_name.strip(),
        password_hash=hash_password(payload.password),
        role_slug="user",
        is_active=True,
    )
    db.add(user)
    db.commit()
    db.refresh(user)
    return AuthResponse(
        access_token=create_token(user.id, user.role_slug, "access"),
        refresh_token=create_token(user.id, user.role_slug, "refresh"),
        user=_serialize_user(user),
    )


@app.post("/api/auth/login", response_model=AuthResponse, tags=["Auth"])
def login(payload: LoginRequest, request: Request, db: Session = Depends(get_db)):
    ip = client_ip(request)
    check_rate_limit(f"login:{ip}", max_requests=15, window_seconds=60)
    user = db.query(User).filter(User.email == payload.email.lower().strip()).first()
    if not user or not verify_password(user.password_hash, payload.password):
        raise HTTPException(status_code=401, detail="Invalid email or password.")
    if not user.is_active:
        raise HTTPException(status_code=403, detail="Account has been suspended.")
    if user.role_slug in {"super_admin", "admin", "moderator", "editor"}:
        _record_audit(db, user.id, "admin_login", "user", user.id, ip)
        db.commit()
    return AuthResponse(
        access_token=create_token(user.id, user.role_slug, "access"),
        refresh_token=create_token(user.id, user.role_slug, "refresh"),
        user=_serialize_user(user),
    )


@app.post("/api/auth/refresh", response_model=AuthResponse, tags=["Auth"])
def refresh_token(payload: RefreshRequest, db: Session = Depends(get_db)):
    decoded = decode_token(payload.refresh_token, expected_type="refresh")
    user = db.query(User).filter(User.id == decoded.get("sub")).first()
    if not user or not user.is_active:
        raise HTTPException(status_code=401, detail="Invalid refresh token.")
    return AuthResponse(
        access_token=create_token(user.id, user.role_slug, "access"),
        refresh_token=create_token(user.id, user.role_slug, "refresh"),
        user=_serialize_user(user),
    )


@app.post("/api/auth/forgot-password", tags=["Auth"])
def forgot_password(payload: ForgotPasswordRequest, request: Request):
    check_rate_limit(f"forgot:{client_ip(request)}", max_requests=5, window_seconds=60)
    # Generic message prevents email enumeration
    return {"message": "If an account exists for that email, password reset instructions have been queued."}


@app.post("/api/auth/logout", tags=["Auth"])
def logout(_: User = Depends(get_current_user)):
    return {"message": "Logged out successfully."}


@app.get("/api/auth/me", response_model=UserOut, tags=["Auth"])
def me(user: User = Depends(get_current_user)):
    return _serialize_user(user)


# ---- Jobs ----
@app.get("/api/jobs/categories", tags=["Jobs"])
def list_job_categories(db: Session = Depends(get_db)):
    return [
        {"slug": c.slug, "name_en": c.name_en, "name_bn": c.name_bn}
        for c in db.query(JobCategory).all()
    ]


@app.get("/api/jobs", response_model=PaginatedJobsOut, tags=["Jobs"])
def list_jobs(
    category: Optional[str] = None,
    q: Optional[str] = None,
    page: int = Query(default=1, ge=1),
    size: int = Query(default=20, ge=1, le=100),
    db: Session = Depends(get_db),
):
    query = db.query(JobCircular).filter(JobCircular.deleted_at.is_(None), JobCircular.is_published.is_(True))
    if category:
        query = query.filter(JobCircular.category_slug == category)
    if q:
        pattern = f"%{q.strip()}%"
        query = query.filter(or_(JobCircular.title.ilike(pattern), JobCircular.organization.ilike(pattern)))
    total = query.count()
    items = query.order_by(JobCircular.is_featured.desc(), JobCircular.deadline.asc()).offset((page - 1) * size).limit(size).all()
    return PaginatedJobsOut(items=[_serialize_job(j) for j in items], total=total, page=page, size=size)


@app.get("/api/jobs/{job_id}", tags=["Jobs"])
def get_job(job_id: str, db: Session = Depends(get_db)):
    job = db.query(JobCircular).filter(JobCircular.id == job_id, JobCircular.deleted_at.is_(None)).first()
    if not job:
        raise HTTPException(status_code=404, detail="Job circular not found.")
    job.view_count += 1
    db.commit()
    return _serialize_job(job)


@app.post("/api/jobs/{job_id}/bookmark", tags=["Jobs"])
def bookmark_job(job_id: str, user: User = Depends(get_current_user), db: Session = Depends(get_db)):
    if not db.query(JobCircular).filter(JobCircular.id == job_id).first():
        raise HTTPException(status_code=404, detail="Job circular not found.")
    existing = db.query(Bookmark).filter_by(user_id=user.id, job_id=job_id).first()
    if not existing:
        db.add(Bookmark(user_id=user.id, job_id=job_id))
        db.commit()
    return {"message": "Bookmarked."}


@app.delete("/api/jobs/{job_id}/bookmark", tags=["Jobs"])
def remove_bookmark(job_id: str, user: User = Depends(get_current_user), db: Session = Depends(get_db)):
    db.query(Bookmark).filter_by(user_id=user.id, job_id=job_id).delete()
    db.commit()
    return {"message": "Bookmark removed."}


# ---- Books ----
@app.get("/api/books/categories", tags=["Books"])
def list_book_categories(db: Session = Depends(get_db)):
    return [
        {"slug": c.slug, "name_en": c.name_en, "name_bn": c.name_bn}
        for c in db.query(BookCategory).all()
    ]


@app.get("/api/books", response_model=PaginatedBooksOut, tags=["Books"])
def list_books(
    category: Optional[str] = None,
    q: Optional[str] = None,
    page: int = Query(default=1, ge=1),
    size: int = Query(default=20, ge=1, le=100),
    db: Session = Depends(get_db),
):
    query = db.query(Book).filter(Book.deleted_at.is_(None), Book.is_published.is_(True))
    if category:
        query = query.filter(Book.category_slug == category)
    if q:
        pattern = f"%{q.strip()}%"
        query = query.filter(or_(Book.title.ilike(pattern), Book.author.ilike(pattern)))
    total = query.count()
    items = query.order_by(Book.is_popular.desc(), Book.created_at.desc()).offset((page - 1) * size).limit(size).all()
    return PaginatedBooksOut(items=[_serialize_book(b) for b in items], total=total, page=page, size=size)


@app.get("/api/books/{book_id}", tags=["Books"])
def get_book(book_id: str, db: Session = Depends(get_db)):
    book = db.query(Book).filter(Book.id == book_id, Book.deleted_at.is_(None)).first()
    if not book:
        raise HTTPException(status_code=404, detail="Book not found.")
    return _serialize_book(book)


@app.get("/api/books/{book_id}/read", tags=["Books"])
def get_book_read_url(book_id: str, db: Session = Depends(get_db)):
    book = db.query(Book).filter(Book.id == book_id, Book.deleted_at.is_(None), Book.is_published.is_(True)).first()
    if not book:
        raise HTTPException(status_code=404, detail="Book not found.")
    book.view_count += 1
    db.commit()
    url, ttl = r2_storage.generate_signed_read_url(book.pdf_object_key)
    return {"signed_url": url, "expires_in_seconds": ttl, "sha256_checksum": book.sha256_checksum}


@app.post("/api/books/{book_id}/download", tags=["Books"])
def get_book_download_url(
    book_id: str,
    user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    book = db.query(Book).filter(Book.id == book_id, Book.deleted_at.is_(None), Book.is_published.is_(True)).first()
    if not book or not book.download_available:
        raise HTTPException(status_code=404, detail="Download unavailable for this book.")
    book.download_count += 1
    db.add(DownloadLog(user_id=user.id, book_id=book.id))
    db.commit()
    url, ttl = r2_storage.generate_signed_read_url(book.pdf_object_key)
    return {"signed_url": url, "expires_in_seconds": ttl, "sha256_checksum": book.sha256_checksum}


# ---- User Profile ----
@app.get("/api/user/profile", response_model=UserOut, tags=["User"])
def get_user_profile(user: User = Depends(get_current_user)):
    return _serialize_user(user)


@app.get("/api/user/bookmarks", tags=["User"])
def get_user_bookmarks(user: User = Depends(get_current_user), db: Session = Depends(get_db)):
    rows = (
        db.query(JobCircular)
        .join(Bookmark, Bookmark.job_id == JobCircular.id)
        .filter(Bookmark.user_id == user.id)
        .all()
    )
    return [_serialize_job(j) for j in rows]


@app.get("/api/user/downloads", tags=["User"])
def get_user_downloads(user: User = Depends(get_current_user), db: Session = Depends(get_db)):
    logs = db.query(DownloadLog).filter(DownloadLog.user_id == user.id).order_by(DownloadLog.downloaded_at.desc()).all()
    return [{"book_id": d.book_id, "downloaded_at": d.downloaded_at.isoformat()} for d in logs]


@app.get("/api/user/reading-history", tags=["User"])
def get_user_reading_history(user: User = Depends(get_current_user), db: Session = Depends(get_db)):
    rows = db.query(ReadingHistory).filter(ReadingHistory.user_id == user.id).all()
    return [
        {"book_id": r.book_id, "last_page": r.last_page, "total_pages": r.total_pages}
        for r in rows
    ]


@app.post("/api/notifications/device-token", tags=["Notifications"])
def register_device_token(
    payload: DeviceTokenRequest,
    user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    existing = db.query(DeviceToken).filter_by(token=payload.token).first()
    if existing:
        existing.user_id = user.id
    else:
        db.add(DeviceToken(user_id=user.id, token=payload.token, platform=payload.platform))
    db.commit()
    return {"message": "Device token registered."}


# ---- Admin RBAC Protected Routes ----
ADMIN_READ = require_roles({"super_admin", "admin", "moderator", "editor"})
CONTENT_WRITE = require_roles({"super_admin", "admin", "editor"})
MOD_WRITE = require_roles({"super_admin", "admin", "moderator"})
SUPER_ADMIN = require_roles({"super_admin", "admin"})


@app.get("/api/admin/dashboard", tags=["Admin"])
def admin_dashboard(_: User = Depends(ADMIN_READ), db: Session = Depends(get_db)):
    return {
        "total_users": db.query(User).count(),
        "total_books": db.query(Book).filter(Book.deleted_at.is_(None)).count(),
        "total_jobs": db.query(JobCircular).filter(JobCircular.deleted_at.is_(None)).count(),
        "total_downloads": db.query(DownloadLog).count(),
        "total_pdf_views": db.query(func.coalesce(func.sum(Book.view_count), 0)).scalar() or 0,
        "pending_news": db.query(NewsImport).filter(NewsImport.status == "pending").count(),
        "storage_used_bytes": db.query(func.coalesce(func.sum(Book.file_size_bytes), 0)).scalar() or 0,
        "r2_configured": settings.is_r2_configured,
    }


@app.post("/api/admin/books", tags=["Admin"])
async def admin_upload_book(
    request: Request,
    title: str = Form(...),
    author: str = Form(...),
    category_slug: str = Form(...),
    description: str = Form(""),
    title_bn: str = Form(""),
    file: UploadFile = File(...),
    admin: User = Depends(CONTENT_WRITE),
    db: Session = Depends(get_db),
):
    content = await file.read()
    sha256, size = validate_and_read_pdf(file, content)
    object_key = r2_storage.generate_object_key()
    r2_storage.upload_pdf(object_key, content, sha256)

    book = Book(
        title=title.strip()[:255],
        title_bn=title_bn.strip()[:255] or None,
        author=author.strip()[:180],
        category_slug=category_slug.strip(),
        description=description.strip(),
        pdf_object_key=object_key,
        file_size_bytes=size,
        page_count=1,
        sha256_checksum=sha256,
        upload_date=datetime.now(timezone.utc).date().isoformat(),
        uploaded_by=admin.id,
    )
    db.add(book)
    db.flush()
    _record_audit(db, admin.id, "pdf_upload", "book", book.id, client_ip(request), {"sha256": sha256, "bytes": size})
    db.commit()
    return _serialize_book(book)


@app.post("/api/admin/books/bulk-upload", tags=["Admin"])
async def admin_bulk_upload_books(
    request: Request,
    category_slug: str = Form(...),
    author: str = Form("Chakrir Bazar Editorial"),
    files: List[UploadFile] = File(...),
    admin: User = Depends(CONTENT_WRITE),
    db: Session = Depends(get_db),
):
    uploaded = []
    for f in files[:20]:
        content = await f.read()
        sha256, size = validate_and_read_pdf(f, content)
        object_key = r2_storage.generate_object_key()
        r2_storage.upload_pdf(object_key, content, sha256)
        safe_title = (f.filename or "Untitled PDF").rsplit(".", 1)[0].replace("_", " ").replace("-", " ")[:255]
        book = Book(
            title=safe_title,
            author=author.strip()[:180],
            category_slug=category_slug.strip(),
            description="Batch uploaded study PDF",
            pdf_object_key=object_key,
            file_size_bytes=size,
            sha256_checksum=sha256,
            upload_date=datetime.now(timezone.utc).date().isoformat(),
            uploaded_by=admin.id,
        )
        db.add(book)
        db.flush()
        uploaded.append(_serialize_book(book))
    _record_audit(db, admin.id, "pdf_bulk_upload", "book", None, client_ip(request), {"count": len(uploaded)})
    db.commit()
    return {"uploaded_count": len(uploaded), "books": uploaded}


@app.put("/api/admin/books/{book_id}", tags=["Admin"])
def admin_update_book(
    book_id: str,
    payload: BookUpdateRequest,
    request: Request,
    admin: User = Depends(CONTENT_WRITE),
    db: Session = Depends(get_db),
):
    book = db.query(Book).filter(Book.id == book_id, Book.deleted_at.is_(None)).first()
    if not book:
        raise HTTPException(status_code=404, detail="Book not found.")
    for field, value in payload.model_dump(exclude_none=True).items():
        setattr(book, field, value)
    _record_audit(db, admin.id, "pdf_update", "book", book.id, client_ip(request))
    db.commit()
    return _serialize_book(book)


@app.delete("/api/admin/books/{book_id}", tags=["Admin"])
def admin_delete_book(
    book_id: str,
    request: Request,
    admin: User = Depends(SUPER_ADMIN),
    db: Session = Depends(get_db),
):
    book = db.query(Book).filter(Book.id == book_id, Book.deleted_at.is_(None)).first()
    if not book:
        raise HTTPException(status_code=404, detail="Book not found.")
    book.deleted_at = datetime.now(timezone.utc)
    if settings.is_r2_configured:
        try:
            r2_storage.delete_object(book.pdf_object_key)
        except Exception:
            pass
    _record_audit(db, admin.id, "pdf_delete", "book", book.id, client_ip(request))
    db.commit()
    return {"message": "Book soft-deleted."}


@app.post("/api/admin/jobs", tags=["Admin"])
def admin_create_job(
    payload: JobCreateRequest,
    request: Request,
    admin: User = Depends(CONTENT_WRITE),
    db: Session = Depends(get_db),
):
    if not payload.official_url.startswith(("https://", "http://")):
        raise HTTPException(status_code=400, detail="Official URL must start with https:// or http://.")
    job = JobCircular(**payload.model_dump(), created_by=admin.id)
    db.add(job)
    db.flush()
    _record_audit(db, admin.id, "job_publish", "job_circular", job.id, client_ip(request), {"title": job.title})
    db.commit()
    return _serialize_job(job)


@app.put("/api/admin/jobs/{job_id}", tags=["Admin"])
def admin_update_job(
    job_id: str,
    payload: JobCreateRequest,
    request: Request,
    admin: User = Depends(CONTENT_WRITE),
    db: Session = Depends(get_db),
):
    job = db.query(JobCircular).filter(JobCircular.id == job_id, JobCircular.deleted_at.is_(None)).first()
    if not job:
        raise HTTPException(status_code=404, detail="Job circular not found.")
    for field, value in payload.model_dump().items():
        setattr(job, field, value)
    _record_audit(db, admin.id, "job_update", "job_circular", job.id, client_ip(request))
    db.commit()
    return _serialize_job(job)


@app.delete("/api/admin/jobs/{job_id}", tags=["Admin"])
def admin_delete_job(
    job_id: str,
    request: Request,
    admin: User = Depends(SUPER_ADMIN),
    db: Session = Depends(get_db),
):
    job = db.query(JobCircular).filter(JobCircular.id == job_id, JobCircular.deleted_at.is_(None)).first()
    if not job:
        raise HTTPException(status_code=404, detail="Job circular not found.")
    job.deleted_at = datetime.now(timezone.utc)
    _record_audit(db, admin.id, "job_delete", "job_circular", job.id, client_ip(request))
    db.commit()
    return {"message": "Job circular soft-deleted."}


@app.get("/api/admin/users", tags=["Admin"])
def admin_list_users(_: User = Depends(SUPER_ADMIN), db: Session = Depends(get_db)):
    users = db.query(User).order_by(User.created_at.desc()).limit(200).all()
    return [_serialize_user(u) for u in users]


@app.put("/api/admin/users/{user_id}/status", tags=["Admin"])
def admin_update_user_status(
    user_id: str,
    payload: UserStatusRequest,
    request: Request,
    admin: User = Depends(SUPER_ADMIN),
    db: Session = Depends(get_db),
):
    target = db.query(User).filter(User.id == user_id).first()
    if not target:
        raise HTTPException(status_code=404, detail="User not found.")
    target.is_active = payload.is_active
    if payload.role and payload.role in {"user", "editor", "moderator", "admin", "super_admin"}:
        if admin.role_slug != "super_admin":
            raise HTTPException(status_code=403, detail="Only Super Admin may modify roles.")
        target.role_slug = payload.role
    _record_audit(
        db, admin.id, "user_status_update", "user", target.id, client_ip(request),
        {"is_active": target.is_active, "role": target.role_slug},
    )
    db.commit()
    return _serialize_user(target)


@app.get("/api/admin/news", tags=["Admin"])
def admin_list_news(_: User = Depends(MOD_WRITE), db: Session = Depends(get_db)):
    items = db.query(NewsImport).order_by(NewsImport.created_at.desc()).all()
    return [
        {
            "id": n.id,
            "source_url": n.source_url,
            "headline": n.headline,
            "summary": n.summary,
            "suggested_category": n.suggested_category,
            "status": n.status,
        }
        for n in items
    ]


@app.post("/api/admin/news/manual", tags=["Admin"])
def admin_submit_news_url(
    payload: ManualNewsSubmitRequest,
    admin: User = Depends(MOD_WRITE),
    db: Session = Depends(get_db),
):
    safe_url = validate_allowed_news_url(payload.source_url)
    item = NewsImport(
        source_url=safe_url,
        headline=payload.headline.strip(),
        summary=payload.summary.strip()[:500],
        suggested_category=payload.suggested_category,
        status="pending",
    )
    db.add(item)
    db.commit()
    return {"id": item.id, "status": item.status, "source_url": safe_url}


@app.post("/api/admin/news/import-rss", tags=["Admin"])
def admin_import_rss(
    feed_url: str = Query(...),
    admin: User = Depends(MOD_WRITE),
    db: Session = Depends(get_db),
):
    entries = fetch_rss_candidates(feed_url)
    added = 0
    for e in entries:
        if not db.query(NewsImport).filter_by(source_url=e["source_url"]).first():
            db.add(NewsImport(source_url=e["source_url"], headline=e["headline"], summary=e["summary"]))
            added += 1
    db.commit()
    return {"imported_count": added}


@app.put("/api/admin/news/{news_id}", tags=["Admin"])
def admin_review_news(
    news_id: str,
    payload: NewsReviewRequest,
    request: Request,
    admin: User = Depends(MOD_WRITE),
    db: Session = Depends(get_db),
):
    item = db.query(NewsImport).filter_by(id=news_id).first()
    if not item:
        raise HTTPException(status_code=404, detail="News item not found.")
    item.status = payload.status
    item.reviewed_by = admin.id
    _record_audit(db, admin.id, f"news_{payload.status}", "news_import", item.id, client_ip(request))
    db.commit()
    return {"id": item.id, "status": item.status}


@app.post("/api/admin/notifications", tags=["Admin"])
def admin_create_notification(
    payload: NotificationCreateRequest,
    request: Request,
    admin: User = Depends(SUPER_ADMIN),
    db: Session = Depends(get_db),
):
    notice = Notification(title=payload.title, body=payload.body, topic=payload.topic)
    db.add(notice)
    _record_audit(db, admin.id, "notification_send", "notification", None, client_ip(request), {"topic": payload.topic})
    db.commit()
    return {"message": "Notification queued.", "id": notice.id}


@app.get("/api/admin/analytics", tags=["Admin"])
def admin_analytics(_: User = Depends(ADMIN_READ), db: Session = Depends(get_db)):
    top_books = db.query(Book).filter(Book.deleted_at.is_(None)).order_by(Book.download_count.desc()).limit(10).all()
    top_jobs = db.query(JobCircular).filter(JobCircular.deleted_at.is_(None)).order_by(JobCircular.view_count.desc()).limit(10).all()
    return {
        "popular_books": [{"id": b.id, "title": b.title, "views": b.view_count, "downloads": b.download_count} for b in top_books],
        "most_viewed_jobs": [{"id": j.id, "title": j.title, "views": j.view_count} for j in top_jobs],
    }


@app.get("/api/admin/audit-logs", tags=["Admin"])
def admin_audit_logs(_: User = Depends(SUPER_ADMIN), db: Session = Depends(get_db)):
    logs = db.query(AdminAuditLog).order_by(AdminAuditLog.created_at.desc()).limit(150).all()
    return [
        {
            "id": l.id,
            "actor_user_id": l.actor_user_id,
            "action": l.action,
            "target_type": l.target_type,
            "target_id": l.target_id,
            "ip_address": l.ip_address,
            "created_at": l.created_at.isoformat(),
        }
        for l in logs
    ]


@app.put("/api/admin/settings/{key}", tags=["Admin"])
def admin_update_setting(
    key: str,
    payload: SettingUpdateRequest,
    request: Request,
    admin: User = Depends(SUPER_ADMIN),
    db: Session = Depends(get_db),
):
    setting = db.query(AppSetting).filter_by(key=key).first()
    if setting:
        setting.value = payload.value
    else:
        db.add(AppSetting(key=key, value=payload.value))
    _record_audit(db, admin.id, "setting_update", "app_setting", key, client_ip(request))
    db.commit()
    return {"key": key, "updated": True}
