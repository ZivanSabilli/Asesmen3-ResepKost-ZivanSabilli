package com.zivansabilli3153.resepkost.network

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

private const val BASE_URL = "https://gh.d3ifcool.org/"

interface RecipeApiService {

    @GET("hewan.php")
    suspend fun getRecipes(
        @Header("Authorization") userId: String
    ): List<RecipeApiModel>

    @Multipart
    @POST("hewan.php")
    suspend fun postRecipe(
        @Part("userId") userId: RequestBody,
        @Part("nama") title: RequestBody,
        @Part("namaLatin") description: RequestBody,
        @Part image: MultipartBody.Part
    ): ApiResponse

    @DELETE("hewan.php")
    suspend fun deleteRecipe(
        @Header("Authorization") userId: String,
        @Query("id") id: String
    ): ApiResponse
}

object RecipeApi {

    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .baseUrl(BASE_URL)
        .build()

    val service: RecipeApiService by lazy {
        retrofit.create(RecipeApiService::class.java)
    }

    fun getImageUrl(imageId: String): String {
        return if (imageId.isBlank()) {
            ""
        } else {
            "${BASE_URL}image.php?id=$imageId"
        }
    }
}

enum class ApiStatus {
    LOADING,
    SUCCESS,
    FAILED
}