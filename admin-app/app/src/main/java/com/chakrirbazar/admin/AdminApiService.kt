package com.chakrirbazar.admin

import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path

data class AdminLoginRequest(val email: String, val password: String)
data class AdminUser(val id: String, val full_name: String, val email: String, val role: String, val is_active: Boolean)
data class AdminAuthResponse(val access_token: String, val refresh_token: String, val user: AdminUser)
data class DashboardStats(
    val total_users: Int,
    val total_books: Int,
    val total_jobs: Int,
    val total_downloads: Int,
    val total_pdf_views: Int,
    val pending_news: Int,
    val storage_used_bytes: Long,
    val r2_configured: Boolean
)
data class AuditLogItem(val id: String, val action: String, val target_type: String, val target_id: String?, val ip_address: String?, val created_at: String)
data class NewsReviewItem(val id: String, val source_url: String, val headline: String, val status: String)
data class NewsDecisionRequest(val status: String)
data class UserStatusPayload(val is_active: Boolean)

interface AdminApiService {
    @POST("api/auth/login")
    suspend fun login(@Body req: AdminLoginRequest): Response<AdminAuthResponse>

    @GET("api/admin/dashboard")
    suspend fun dashboard(): Response<DashboardStats>

    @Multipart
    @POST("api/admin/books/bulk-upload")
    suspend fun bulkUploadBooks(
        @Part("category_slug") categorySlug: RequestBody,
        @Part("author") author: RequestBody,
        @Part files: List<MultipartBody.Part>
    ): Response<Map<String, Any>>

    @DELETE("api/admin/books/{id}")
    suspend fun deleteBook(@Path("id") id: String): Response<Map<String, String>>

    @GET("api/admin/news")
    suspend fun listNews(): Response<List<NewsReviewItem>>

    @PUT("api/admin/news/{id}")
    suspend fun reviewNews(@Path("id") id: String, @Body body: NewsDecisionRequest): Response<Map<String, String>>

    @GET("api/admin/users")
    suspend fun listUsers(): Response<List<AdminUser>>

    @PUT("api/admin/users/{id}/status")
    suspend fun updateUserStatus(@Path("id") id: String, @Body body: UserStatusPayload): Response<AdminUser>

    @GET("api/admin/audit-logs")
    suspend fun auditLogs(): Response<List<AuditLogItem>>

    companion object {
        fun create(baseUrl: String, tokenProvider: () -> String?): AdminApiService {
            val normalized = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
            val client = OkHttpClient.Builder()
                .addInterceptor { chain ->
                    val token = tokenProvider()
                    val req = if (!token.isNullOrBlank()) {
                        chain.request().newBuilder().header("Authorization", "Bearer $token").build()
                    } else chain.request()
                    chain.proceed(req)
                }
                .build()
            return Retrofit.Builder()
                .baseUrl(normalized)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()
                .create(AdminApiService::class.java)
        }
    }
}
