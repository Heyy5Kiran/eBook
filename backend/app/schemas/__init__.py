from typing import List, Optional

from pydantic import BaseModel, EmailStr, Field


class RegisterRequest(BaseModel):
    full_name: str = Field(min_length=2, max_length=150)
    email: EmailStr
    password: str = Field(min_length=8, max_length=128)


class LoginRequest(BaseModel):
    email: EmailStr
    password: str = Field(min_length=1, max_length=128)


class RefreshRequest(BaseModel):
    refresh_token: str


class ForgotPasswordRequest(BaseModel):
    email: EmailStr


class UserOut(BaseModel):
    id: str
    full_name: str
    email: str
    role: str
    is_active: bool


class AuthResponse(BaseModel):
    access_token: str
    refresh_token: str
    token_type: str = "bearer"
    user: UserOut


class JobCreateRequest(BaseModel):
    title: str = Field(min_length=3, max_length=255)
    title_bn: Optional[str] = None
    organization: str = Field(min_length=2, max_length=220)
    category_slug: str
    published_date: str
    deadline: str
    vacancies: Optional[str] = None
    salary: Optional[str] = None
    description: str
    qualifications: str
    apply_instructions: str
    official_url: str
    source_reference: str
    circular_code: Optional[str] = None
    is_featured: bool = False
    is_published: bool = True


class BookUpdateRequest(BaseModel):
    title: Optional[str] = None
    title_bn: Optional[str] = None
    author: Optional[str] = None
    category_slug: Optional[str] = None
    description: Optional[str] = None
    is_published: Optional[bool] = None
    is_popular: Optional[bool] = None
    download_available: Optional[bool] = None


class UserStatusRequest(BaseModel):
    is_active: bool
    role: Optional[str] = None


class ManualNewsSubmitRequest(BaseModel):
    source_url: str
    headline: str = Field(min_length=4, max_length=255)
    summary: str = ""
    suggested_category: str = "government"


class NewsReviewRequest(BaseModel):
    status: str = Field(pattern="^(approved|rejected)$")


class DeviceTokenRequest(BaseModel):
    token: str = Field(min_length=10, max_length=512)
    platform: str = "android"


class NotificationCreateRequest(BaseModel):
    title: str = Field(min_length=3, max_length=200)
    body: str = Field(min_length=3, max_length=1000)
    topic: str = "announcements"


class SettingUpdateRequest(BaseModel):
    value: str


class PaginatedJobsOut(BaseModel):
    items: List[dict]
    total: int
    page: int
    size: int


class PaginatedBooksOut(BaseModel):
    items: List[dict]
    total: int
    page: int
    size: int
