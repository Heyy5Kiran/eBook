# Testing & Verification Report — Chakrir Bazar

## Verified in Build Environment
1. **User Android App (`com.chakrirbazar.app`, `:app`)**:
   - Compiled successfully via Gradle (`compile_applet` → **Build succeeded**).
   - Verified debug APK exists on disk: `app/build/outputs/apk/debug/app-debug.apk` (24 MB).
   - Ran `:app:testDebugUnitTest` → **BUILD SUCCESSFUL** (22s).
   - Custom adaptive launcher icon (`#0D2139` background, centered 66dp foreground, all 5 mipmap densities) generated and legacy `.webp` template icons removed.
   - Local Google Fonts bundled (`plus_jakarta_sans`, `noto_sans_bengali`, `jetbrains_mono`).
2. **FastAPI Backend (`/backend`)**:
   - Python syntax check (`py_compile`) passed on all backend modules and `backend/tests/test_api.py`.
   - Note: `fastapi`/`pytest` runtime packages are not pre-installed in the Android build container; run `pytest -v` in `/backend` (or automatically via `.github/workflows/ci.yml`).
3. **Web Admin Panel (`/web-admin`)**:
   - Implemented as a responsive SPA holding JWT strictly in JavaScript memory with safe DOM rendering (`createElement`/`textContent`).

## Pending External Setup / Not Compiled Here
- **Admin Android App (`com.chakrirbazar.admin`, `/admin-app`)**: Complete independent Android source project provided in `/admin-app/`. It was not compiled into a separate `.apk` inside this single-app Android preview container; build it via Android Studio or `gradle -p admin-app :app:assembleDebug` (or GitHub Actions) to produce the Admin APK.
- **Live Cloud Connections**: Supabase PostgreSQL, Cloudflare R2 private bucket, Render Web Service, live FCM server keys, and production AdMob IDs require your free-tier account credentials (see `DEPLOYMENT.md`).
