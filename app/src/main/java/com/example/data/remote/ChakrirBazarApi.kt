package com.example.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ChakrirBazarApi {

    @GET("health")
    suspend fun healthCheck(): Response<HealthResponse>

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("api/auth/refresh")
    suspend fun refresh(@Body request: RefreshRequest): Response<AuthResponse>

    @POST("api/auth/forgot-password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): Response<MessageResponse>

    @POST("api/auth/logout")
    suspend fun logout(): Response<MessageResponse>

    @GET("api/auth/me")
    suspend fun me(): Response<UserDto>

    @GET("api/jobs")
    suspend fun getJobs(
        @Query("category") category: String? = null,
        @Query("q") query: String? = null,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 50
    ): Response<PaginatedJobsResponse>

    @GET("api/jobs/{id}")
    suspend fun getJobDetail(@Path("id") id: String): Response<JobDto>

    @POST("api/jobs/{id}/bookmark")
    suspend fun bookmarkJob(@Path("id") id: String): Response<MessageResponse>

    @DELETE("api/jobs/{id}/bookmark")
    suspend fun removeBookmark(@Path("id") id: String): Response<MessageResponse>

    @GET("api/books")
    suspend fun getBooks(
        @Query("category") category: String? = null,
        @Query("q") query: String? = null,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 50
    ): Response<PaginatedBooksResponse>

    @GET("api/books/{id}/read")
    suspend fun getBookReadUrl(@Path("id") id: String): Response<SignedUrlResponse>

    @POST("api/books/{id}/download")
    suspend fun getBookDownloadUrl(@Path("id") id: String): Response<SignedUrlResponse>

    @POST("api/notifications/device-token")
    suspend fun registerDeviceToken(@Body request: DeviceTokenRequest): Response<MessageResponse>
}
