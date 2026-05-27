package com.bangkit.storyapp.utils.retrofit

import com.bangkit.storyapp.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.http.*

interface ApiService {
    @Multipart
    @POST("stories")
    fun uploadStory(
        @Part file: MultipartBody.Part,
        @Part("description") description: RequestBody,
        @Part("lat") lat: RequestBody?,
        @Part("lon") lon: RequestBody?,
    ): Call<Result>

    @GET("stories")
    suspend fun getStoriesWithQuery(
        @Query("page") page: Int,
        @Query("size") size: Int,
        @Query("location") location: Int?
    ): StoryResult

    @GET("stories?location=1")
    fun getStoriesWithLocation():Call<StoryResult>

    @POST("register")
    fun register(
        @Body registerRequest: RegisterRequest
    ): Call<Result>

    @POST("login")
    fun login(
        @Body loginRequest: LoginRequest
    ): Call<LoginResult>
}