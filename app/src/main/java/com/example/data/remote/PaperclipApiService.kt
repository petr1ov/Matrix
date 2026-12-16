package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class PaperclipIssueDto(
    @Json(name = "id") val id: String? = null,
    @Json(name = "title") val title: String? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "status") val status: String? = null,
    @Json(name = "priority") val priority: String? = null,
    @Json(name = "assignee") val assignee: String? = null,
    @Json(name = "project") val project: String? = null
)

@JsonClass(generateAdapter = true)
data class CreateIssueRequest(
    @Json(name = "title") val title: String,
    @Json(name = "description") val description: String,
    @Json(name = "assignee") val assignee: String,
    @Json(name = "project") val project: String,
    @Json(name = "status") val status: String = "todo",
    @Json(name = "priority") val priority: String = "high"
)

@JsonClass(generateAdapter = true)
data class PaperclipAgentDto(
    @Json(name = "id") val id: String? = null,
    @Json(name = "name") val name: String? = null,
    @Json(name = "status") val status: String? = null,
    @Json(name = "model") val model: String? = null
)

@JsonClass(generateAdapter = true)
data class UpdateAgentRequest(
    @Json(name = "id") val id: String,
    @Json(name = "status") val status: String,
    @Json(name = "model") val model: String
)

@JsonClass(generateAdapter = true)
data class PaperclipActivityDto(
    @Json(name = "from") val from: String? = null,
    @Json(name = "to") val to: String? = null,
    @Json(name = "summary") val summary: String? = null,
    @Json(name = "status") val status: String? = null
)

interface PaperclipApiService {
    @GET("api/issues")
    suspend fun getIssues(): List<PaperclipIssueDto>

    @POST("api/issues")
    suspend fun createIssue(@Body request: CreateIssueRequest): PaperclipIssueDto

    @GET("api/agents")
    suspend fun getAgents(): List<PaperclipAgentDto>

    @POST("api/agents")
    suspend fun upsertAgent(@Body request: UpdateAgentRequest): PaperclipAgentDto

    @GET("api/activity-log")
    suspend fun getActivityLog(): List<PaperclipActivityDto>

    companion object {
        fun create(baseUrl: String, token: String): PaperclipApiService {
            val normalizedUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
            val client = OkHttpClient.Builder()
                .connectTimeout(6, TimeUnit.SECONDS)
                .readTimeout(8, TimeUnit.SECONDS)
                .writeTimeout(8, TimeUnit.SECONDS)
                .addInterceptor { chain ->
                    val builder = chain.request().newBuilder()
                        .header("Accept", "application/json")
                    if (token.isNotBlank()) {
                        builder.header("Authorization", "Bearer ${token.trim()}")
                    }
                    chain.proceed(builder.build())
                }
                .build()

            val moshi = Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()

            return Retrofit.Builder()
                .baseUrl(normalizedUrl)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(PaperclipApiService::class.java)
        }
    }
}
