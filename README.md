# Chakrir Bazar (চাকরির বাজার)

A complete Bangladesh job circular and PDF eBook platform designed to run on free-tier cloud services with **zero VPS required**.

## Project Components

| Component | Path | Package / Stack |
|---|---|---|
| **User Android App** | `/app` | `com.chakrirbazar.app` • Kotlin, Jetpack Compose, Material 3, Room, DataStore, Keystore AES-256-GCM, PdfRenderer, Retrofit |
| **Admin Android App** | `/admin-app` | `com.chakrirbazar.admin` • Independent Android APK project, Retrofit, Batch PDF Picker, RBAC Console |
| **Web Admin Panel** | `/web-admin` | Responsive HTML/CSS/JS SPA (JWT kept strictly in JS memory, safe DOM rendering) |
| **Cloud Backend API** | `/backend` | Python 3.12, FastAPI, SQLAlchemy, Pydantic v2, Argon2id, PyJWT, boto3 (Cloudflare R2) |
| **Database Schema** | `/supabase` | PostgreSQL 16 tables, UUID keys, FKs, indexes, soft deletes, seed categories & news sources |
| **Deployment Config** | `/render.yaml` | Render Free Web Service (FastAPI Docker) + Free Static Site (Web Admin Panel) |
| **CI Pipeline** | `/.github/workflows/ci.yml` | Backend pytest + Android User App build & unit test |

## Key Features & Safeguards

- **Built-in Protected PDF Reader**: Uses native Android `PdfRenderer` with pinch/button zoom, slider scrubbing, page bookmarking, reading history resume, full-screen reading, offline SHA-256 verified files, and `FLAG_SECURE` screen protection.
- **Secure Auth & RBAC**: Argon2id password hashing + JWT access/refresh tokens. Android stores tokens with Keystore AES-256-GCM; Web Admin holds tokens strictly in JS memory. Server enforces `super_admin`, `admin`, `moderator`, and `editor` roles on every `/api/admin/*` route.
- **Private PDF Storage**: Uploaded PDFs are validated for `.pdf` extension, MIME type, `%PDF-` signature, max file size, and SHA-256 hash before saving to private Cloudflare R2 via UUID keys. Users receive short-lived presigned URLs.
- **Respectful News Sourcing**: Checks `robots.txt`, enforces an HTTPS host allowlist (`bdgovtjob.net`, `bdgovt.info`), blocks private/loopback IP ranges, and requires manual admin review before publication.
- **Policy-Compliant AdMob Gate**: Uses official Google AdMob test unit IDs during development (1 slot before online reading, 2 slots before downloading) with zero fake impressions and never blocks essential functions when ad fill is unavailable.

## Honest Notes on Building & Running

- The primary Android app built and previewed inside AI Studio is `:app` (**Chakrir Bazar**, `com.chakrirbazar.app`).
- On first launch without a live Render backend URL configured, the User App loads a local offline catalog and generates real multi-page study PDFs in app-internal storage via Android `PdfDocument` so every reader, zoom, bookmark, download, and SHA-256 verification flow works immediately.
- Open **Profile → Cloud Backend (Render FastAPI)** to point the app to your live HTTPS Render URL.
- See [`DEPLOYMENT.md`](./DEPLOYMENT.md) for zero-VPS setup instructions, free-tier limits, and independent APK build commands for both User and Admin apps.
