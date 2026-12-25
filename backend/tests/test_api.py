import io
import os

os.environ["DATABASE_URL"] = "sqlite:///./test_chakrir_bazar.db"
os.environ["JWT_SECRET_KEY"] = "test-secret-only-for-automated-unit-tests-123456"

from fastapi import HTTPException, UploadFile
from fastapi.testclient import TestClient

from app.main import app
from app.services.news_importer import validate_allowed_news_url
from app.storage.r2 import validate_and_read_pdf

client = TestClient(app)


def test_health_check():
    res = client.get("/health")
    assert res.status_code == 200
    assert res.json()["status"] == "ok"


def test_register_login_and_rbac_block():
    email = "student_test@chakrirbazar.app"
    reg = client.post(
        "/api/auth/register",
        json={"full_name": "Test Student", "email": email, "password": "StrongPassword123!"},
    )
    assert reg.status_code in (200, 409)
    login = client.post("/api/auth/login", json={"email": email, "password": "StrongPassword123!"})
    assert login.status_code == 200
    token = login.json()["access_token"]

    me = client.get("/api/auth/me", headers={"Authorization": f"Bearer {token}"})
    assert me.status_code == 200
    assert me.json()["role"] == "user"

    # Regular users must be blocked from admin endpoints (server-side RBAC)
    admin_res = client.get("/api/admin/dashboard", headers={"Authorization": f"Bearer {token}"})
    assert admin_res.status_code == 403


def test_pdf_signature_validation():
    fake_pdf = UploadFile(filename="notes.pdf", file=io.BytesIO(b"NOT_A_PDF"))
    try:
        validate_and_read_pdf(fake_pdf, b"NOT_A_PDF")
        assert False, "Expected HTTPException for invalid PDF signature"
    except HTTPException as exc:
        assert exc.status_code == 400

    bad_ext = UploadFile(filename="script.exe", file=io.BytesIO(b"%PDF-1.7"))
    try:
        validate_and_read_pdf(bad_ext, b"%PDF-1.7")
        assert False, "Expected HTTPException for invalid extension"
    except HTTPException as exc:
        assert exc.status_code == 400

    good_pdf = UploadFile(filename="valid.pdf", file=io.BytesIO(b"%PDF-1.7\n%%EOF"))
    sha, size = validate_and_read_pdf(good_pdf, b"%PDF-1.7\n%%EOF")
    assert len(sha) == 64
    assert size > 0


def test_ssrf_news_source_allowlist():
    assert validate_allowed_news_url("https://bdgovtjob.net/feed/") == "https://bdgovtjob.net/feed/"
    for blocked in ["http://127.0.0.1/admin", "https://169.254.169.254/latest", "https://evil.example.com/"]:
        try:
            validate_allowed_news_url(blocked)
            assert False, f"Expected SSRF block for {blocked}"
        except HTTPException as exc:
            assert exc.status_code == 400
