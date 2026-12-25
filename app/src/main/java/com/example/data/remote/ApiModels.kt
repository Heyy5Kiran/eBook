package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LoginRequest(
    val email: String,
    val password: String
)

@JsonClass(generateAdapter = true)
data class RegisterRequest(
    @Json(name = "full_name") val fullName: String,
    val email: String,
    val password: String
)

@JsonClass(generateAdapter = true)
data class RefreshRequest(
    @Json(name = "refresh_token") val refreshToken: String
)

@JsonClass(generateAdapter = true)
data class ForgotPasswordRequest(
    val email: String
)

@JsonClass(generateAdapter = true)
data class AuthResponse(
    @Json(name = "access_token") val accessToken: String,
    @Json(name = "refresh_token") val refreshToken: String? = null,
    @Json(name = "token_type") val tokenType: String = "bearer",
    val user: UserDto
)

@JsonClass(generateAdapter = true)
data class UserDto(
    val id: String,
    @Json(name = "full_name") val fullName: String,
    val email: String,
    val role: String = "user",
    @Json(name = "is_active") val isActive: Boolean = true
)

@JsonClass(generateAdapter = true)
data class JobDto(
    val id: String,
    val title: String,
    @Json(name = "title_bn") val titleBn: String? = null,
    val organization: String,
    @Json(name = "category_slug") val categorySlug: String,
    @Json(name = "published_date") val publishedDate: String,
    val deadline: String,
    val vacancies: String? = null,
    val salary: String? = null,
    val description: String,
    val qualifications: String,
    @Json(name = "apply_instructions") val applyInstructions: String,
    @Json(name = "official_url") val officialUrl: String,
    @Json(name = "source_reference") val sourceReference: String,
    @Json(name = "circular_code") val circularCode: String? = null,
    @Json(name = "is_featured") val isFeatured: Boolean = false
)

@JsonClass(generateAdapter = true)
data class BookDto(
    val id: String,
    val title: String,
    @Json(name = "title_bn") val titleBn: String? = null,
    val author: String,
    @Json(name = "category_slug") val categorySlug: String,
    @Json(name = "file_size_bytes") val fileSizeBytes: Long,
    @Json(name = "page_count") val pageCount: Int = 1,
    @Json(name = "upload_date") val uploadDate: String,
    val description: String,
    @Json(name = "download_available") val downloadAvailable: Boolean = true,
    @Json(name = "is_popular") val isPopular: Boolean = false,
    @Json(name = "sha256_checksum") val sha256Checksum: String? = null
)

@JsonClass(generateAdapter = true)
data class SignedUrlResponse(
    @Json(name = "signed_url") val signedUrl: String,
    @Json(name = "expires_in_seconds") val expiresInSeconds: Int = 300,
    @Json(name = "sha256_checksum") val sha256Checksum: String? = null
)

@JsonClass(generateAdapter = true)
data class MessageResponse(
    val message: String
)

@JsonClass(generateAdapter = true)
data class HealthResponse(
    val status: String,
    val service: String = "chakrir-bazar-api"
)

@JsonClass(generateAdapter = true)
data class PaginatedJobsResponse(
    val items: List<JobDto>,
    val total: Int,
    val page: Int,
    val size: Int
)

@JsonClass(generateAdapter = true)
data class PaginatedBooksResponse(
    val items: List<BookDto>,
    val total: Int,
    val page: Int,
    val size: Int
)

@JsonClass(generateAdapter = true)
data class DeviceTokenRequest(
    val token: String,
    val platform: String = "android"
)
