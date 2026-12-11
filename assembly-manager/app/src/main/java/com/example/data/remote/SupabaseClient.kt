package com.example.data.remote

import com.example.domain.model.AppRole
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

sealed class RemoteResult<out T> {
    data class Success<T>(val data: T) : RemoteResult<T>()
    data class Error(val message: String, val isNotConfigured: Boolean = false) : RemoteResult<Nothing>()
}

data class SupabaseAuthSession(
    val userId: String,
    val email: String,
    val accessToken: String,
)

data class SupabaseUserContext(
    val fullName: String,
    val congregationId: String?,
    val role: AppRole,
)

class SupabaseClient {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                // BASIC only logs request lines and response codes; no tokens or bodies are printed.
                level = HttpLoggingInterceptor.Level.BASIC
            }
        )
        .build()

    val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    fun buildGoogleOAuthUrl(redirectUri: String = "com.aistudio.assemblymanager.kmqxtr://auth-callback"): String? {
        if (!SupabaseConfig.isConfigured) return null
        val encodedRedirect = URLEncoder.encode(redirectUri, Charsets.UTF_8.name())
        return "${SupabaseConfig.url}/auth/v1/authorize?provider=google&redirect_to=$encodedRedirect"
    }

    suspend fun signInWithPassword(email: String, password: String): RemoteResult<SupabaseAuthSession> =
        withContext(Dispatchers.IO) {
            if (!SupabaseConfig.isConfigured) {
                return@withContext RemoteResult.Error(
                    message = "Supabase anon key is not configured.",
                    isNotConfigured = true,
                )
            }
            try {
                val payload = JSONObject()
                    .put("email", email)
                    .put("password", password)
                    .toString()
                val request = Request.Builder()
                    .url("${SupabaseConfig.url}/auth/v1/token?grant_type=password")
                    .addHeader("apikey", SupabaseConfig.anonKey)
                    .addHeader("Content-Type", "application/json")
                    .post(payload.toRequestBody(jsonMediaType))
                    .build()

                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        val msg = runCatching {
                            JSONObject(bodyStr).optString("error_description")
                                .ifBlank { JSONObject(bodyStr).optString("msg") }
                        }.getOrNull().orEmpty().ifBlank { "HTTP ${response.code}" }
                        return@withContext RemoteResult.Error(msg)
                    }
                    val json = JSONObject(bodyStr)
                    val accessToken = json.optString("access_token")
                    val userObj = json.optJSONObject("user")
                    val userId = userObj?.optString("id").orEmpty()
                    val userEmail = userObj?.optString("email").orEmpty().ifBlank { email }
                    if (accessToken.isBlank() || userId.isBlank()) {
                        return@withContext RemoteResult.Error("Invalid session response from Supabase")
                    }
                    RemoteResult.Success(SupabaseAuthSession(userId, userEmail, accessToken))
                }
            } catch (e: Exception) {
                RemoteResult.Error(e.message ?: "Network error")
            }
        }

    suspend fun fetchUserContext(
        userId: String,
        fallbackName: String,
        accessToken: String,
    ): SupabaseUserContext = withContext(Dispatchers.IO) {
        if (!SupabaseConfig.isConfigured) {
            return@withContext SupabaseUserContext(fallbackName, null, AppRole.PUBLISHER)
        }
        val profileName = fetchSingleArrayFirst(
            path = "/rest/v1/profiles?id=eq.$userId&select=full_name",
            accessToken = accessToken,
        )?.optString("full_name")?.takeIf { it.isNotBlank() } ?: fallbackName

        val isCentralAdmin = fetchSingleArrayFirst(
            path = "/rest/v1/platform_admins?user_id=eq.$userId&is_active=eq.true&select=id",
            accessToken = accessToken,
        ) != null

        val roleRow = fetchSingleArrayFirst(
            path = "/rest/v1/user_roles?user_id=eq.$userId&select=congregation_id,role_id&limit=1",
            accessToken = accessToken,
        )

        val resolvedRole = when {
            isCentralAdmin -> AppRole.CENTRAL_ADMIN
            roleRow != null -> AppRole.fromId(roleRow.optString("role_id"))
            else -> AppRole.PUBLISHER
        }
        val congId = roleRow?.optString("congregation_id")?.takeIf { it.isNotBlank() }
        SupabaseUserContext(profileName, congId, resolvedRole)
    }

    private fun fetchSingleArrayFirst(path: String, accessToken: String): JSONObject? {
        return runCatching {
            val request = Request.Builder()
                .url("${SupabaseConfig.url}$path")
                .addHeader("apikey", SupabaseConfig.anonKey)
                .addHeader("Authorization", "Bearer $accessToken")
                .get()
                .build()
            httpClient.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val arr = JSONArray(resp.body?.string().orEmpty())
                if (arr.length() > 0) arr.getJSONObject(0) else null
            }
        }.getOrNull()
    }

    suspend fun pushSyncRecord(
        table: String,
        payloadJson: String,
        accessToken: String,
    ): RemoteResult<Unit> = withContext(Dispatchers.IO) {
        if (!SupabaseConfig.isConfigured) {
            return@withContext RemoteResult.Error("Supabase not configured", isNotConfigured = true)
        }
        try {
            val request = Request.Builder()
                .url("${SupabaseConfig.url}/rest/v1/$table")
                .addHeader("apikey", SupabaseConfig.anonKey)
                .addHeader("Authorization", "Bearer $accessToken")
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "resolution=merge-duplicates,return=minimal")
                .post(payloadJson.toRequestBody(jsonMediaType))
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    RemoteResult.Success(Unit)
                } else {
                    RemoteResult.Error("HTTP ${response.code}: ${response.body?.string().orEmpty()}")
                }
            }
        } catch (e: Exception) {
            RemoteResult.Error(e.message ?: "Network failure")
        }
    }
}
