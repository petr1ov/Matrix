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
data class PaperclipCompanyDto(
    @Json(name = "id") val id: String? = null,
    @Json(name = "name") val name: String? = null,
    @Json(name = "issuePrefix") val issuePrefix: String? = null
)

@JsonClass(generateAdapter = true)
data class PaperclipProjectDto(
    @Json(name = "id") val id: String? = null,
    @Json(name = "name") val name: String? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "status") val status: String? = null,
    @Json(name = "updatedAt") val updatedAt: String? = null
)

@JsonClass(generateAdapter = true)
data class PaperclipIssueDto(
    @Json(name = "id") val id: String? = null,
    @Json(name = "identifier") val identifier: String? = null,
    @Json(name = "title") val title: String? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "status") val status: String? = null,
    @Json(name = "priority") val priority: String? = null,
    @Json(name = "assigneeAgentId") val assigneeAgentId: String? = null,
    @Json(name = "projectId") val projectId: String? = null,
    @Json(name = "updatedAt") val updatedAt: String? = null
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
    @Json(name = "role") val role: String? = null,
    @Json(name = "title") val title: String? = null,
    @Json(name = "status") val status: String? = null,
    @Json(name = "lifecycleState") val lifecycleState: String? = null,
    @Json(name = "errorReason") val errorReason: String? = null
)

@JsonClass(generateAdapter = true)
data class UpdateAgentRequest(
    @Json(name = "id") val id: String,
    @Json(name = "status") val status: String,
    @Json(name = "model") val model: String
)

@JsonClass(generateAdapter = true)
data class PaperclipActivityDto(
    @Json(name = "action") val action: String? = null,
    @Json(name = "entityType") val entityType: String? = null,
    @Json(name = "agentId") val agentId: String? = null,
    @Json(name = "actorId") val actorId: String? = null,
    @Json(name = "createdAt") val createdAt: String? = null
)

interface PaperclipApiService {
    @GET("api/issues")
    suspend fun getIssues(): List<PaperclipIssueDto>

    @POST("api/issues")
    suspend fun createIssue(@Body request: CreateIssueRequest): PaperclipIssueDto

    @GET("api/agents")
    suspend fun getAgents(): List<PaperclipAgentDto>

    @GET("api/companies")
    suspend fun getCompanies(): List<PaperclipCompanyDto>

    @POST("api/agents/{id}/clear-error")
    suspend fun clearAgentError(@retrofit2.http.Path("id") id: String): retrofit2.Response<Unit>

    @POST("api/agents/{id}/wakeup")
    suspend fun wakeAgent(
        @retrofit2.http.Path("id") id: String,
        @Body body: Map<String, String> = emptyMap()
    ): retrofit2.Response<Unit>

    @GET("api/companies/{companyId}/projects")
    suspend fun getCompanyProjects(@retrofit2.http.Path("companyId") companyId: String): List<PaperclipProjectDto>

    @GET("api/companies/{companyId}/issues")
    suspend fun getCompanyIssues(@retrofit2.http.Path("companyId") companyId: String): List<PaperclipIssueDto>

    @POST("api/companies/{companyId}/issues")
    suspend fun createCompanyIssue(
        @retrofit2.http.Path("companyId") companyId: String,
        @Body request: Map<String, String>
    ): PaperclipIssueDto

    @GET("api/companies/{companyId}/agents")
    suspend fun getCompanyAgents(@retrofit2.http.Path("companyId") companyId: String): List<PaperclipAgentDto>

    @GET("api/companies/{companyId}/activity")
    suspend fun getCompanyActivity(@retrofit2.http.Path("companyId") companyId: String): List<PaperclipActivityDto>

    companion object {
        fun create(baseUrl: String, token: String): PaperclipApiService {
            val normalizedUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
            val client = OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(25, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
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
