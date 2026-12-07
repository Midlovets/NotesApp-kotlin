package com.example.notesapp.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.*

data class LoginRequest(val email: String, val password: String)
data class RegisterRequest(val name: String, val email: String, val password: String)

data class LoginResponse(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("token_type") val tokenType: String,
    val userId: Long,
    val name: String,
    val email: String
)

data class UserDto(val id: Long, val name: String, val email: String)
data class ProfileRequest(val name: String)
data class PasswordChangeRequest(val currentPassword: String, val newPassword: String)

data class CategoryDto(val id: Long, val name: String)
data class CategoryRequest(val name: String)

/** Note as the server returns it. */
data class NoteDto(
    val id: Long,
    val userId: Long,
    val categoryId: Long?,
    val title: String,
    val content: String,
    val isFavorite: Boolean,
    val isDeleted: Boolean,
    val createdAt: Long,
    val updatedAt: Long
)

/** Full note state sent to POST /notes and PUT /notes/{id}; null categoryId clears the category. */
data class NoteRequest(
    val categoryId: Long?,
    val title: String,
    val content: String,
    val isFavorite: Boolean,
    val isDeleted: Boolean,
    val createdAt: Long?,
    val updatedAt: Long?
)

interface ApiService {
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): UserDto

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @PUT("users/me")
    suspend fun updateProfile(@Body request: ProfileRequest): UserDto

    @POST("auth/change-password")
    suspend fun changePassword(@Body request: PasswordChangeRequest): Response<Unit>

    @GET("notes")
    suspend fun getNotes(@Query("include_deleted") includeDeleted: Boolean = true): List<NoteDto>

    @POST("notes")
    suspend fun createNote(@Body note: NoteRequest): NoteDto

    @PUT("notes/{note_id}")
    suspend fun updateNote(@Path("note_id") noteId: Long, @Body note: NoteRequest): NoteDto

    @DELETE("notes/{note_id}")
    suspend fun deleteNote(@Path("note_id") noteId: Long): Response<Unit>

    @GET("categories")
    suspend fun getCategories(): List<CategoryDto>

    @POST("categories")
    suspend fun createCategory(@Body category: CategoryRequest): CategoryDto

    @DELETE("categories/{id}")
    suspend fun deleteCategory(@Path("id") id: Long): Response<Unit>
}
