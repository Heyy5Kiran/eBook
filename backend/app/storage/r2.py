import hashlib
import uuid
from typing import Tuple

import boto3
from fastapi import HTTPException, UploadFile, status

from app.config import get_settings

ALLOWED_MIME_TYPES = {"application/pdf", "application/x-pdf", "application/octet-stream"}
PDF_MAGIC_HEADER = b"%PDF-"


def validate_and_read_pdf(upload: UploadFile, content: bytes) -> Tuple[str, int]:
    """Strictly validates PDF extension, MIME type, size limit, and %PDF- signature."""
    settings = get_settings()
    filename = (upload.filename or "").strip()
    if not filename.lower().endswith(".pdf"):
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="Only .pdf files are accepted.",
        )
    mime = (upload.content_type or "").lower().split(";")[0].strip()
    if mime and mime not in ALLOWED_MIME_TYPES:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="Invalid MIME type. Expected application/pdf.",
        )
    size = len(content)
    if size == 0:
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="Uploaded file is empty.")
    if size > settings.max_pdf_bytes:
        raise HTTPException(
            status_code=status.HTTP_413_REQUEST_ENTITY_TOO_LARGE,
            detail=f"PDF exceeds maximum allowed size of {settings.max_pdf_bytes // (1024 * 1024)} MB.",
        )
    if not content.startswith(PDF_MAGIC_HEADER):
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="File signature verification failed (missing %PDF- header).",
        )
    sha256 = hashlib.sha256(content).hexdigest()
    return sha256, size


class R2StorageClient:
    """Private Cloudflare R2 storage client generating short-lived signed URLs."""

    def _s3_client(self):
        settings = get_settings()
        if not settings.is_r2_configured:
            raise HTTPException(
                status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
                detail="Cloudflare R2 credentials are not configured on this server.",
            )
        endpoint = f"https://{settings.r2_account_id}.r2.cloudflarestorage.com"
        return boto3.client(
            "s3",
            endpoint_url=endpoint,
            aws_access_key_id=settings.r2_access_key_id,
            aws_secret_access_key=settings.r2_secret_access_key,
            region_name="auto",
        )

    def generate_object_key(self) -> str:
        # Never use untrusted user filenames in object storage paths
        return f"books/{uuid.uuid4()}.pdf"

    def upload_pdf(self, object_key: str, content: bytes, sha256_hex: str) -> None:
        settings = get_settings()
        s3 = self._s3_client()
        s3.put_object(
            Bucket=settings.r2_bucket_name,
            Key=object_key,
            Body=content,
            ContentType="application/pdf",
            Metadata={"sha256": sha256_hex},
        )

    def generate_signed_read_url(self, object_key: str) -> Tuple[str, int]:
        settings = get_settings()
        s3 = self._s3_client()
        url = s3.generate_presigned_url(
            "get_object",
            Params={"Bucket": settings.r2_bucket_name, "Key": object_key},
            ExpiresIn=settings.r2_signed_url_ttl,
        )
        return url, settings.r2_signed_url_ttl

    def delete_object(self, object_key: str) -> None:
        settings = get_settings()
        s3 = self._s3_client()
        s3.delete_object(Bucket=settings.r2_bucket_name, Key=object_key)


r2_storage = R2StorageClient()
