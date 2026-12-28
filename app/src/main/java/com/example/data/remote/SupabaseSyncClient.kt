package com.example.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

data class SupabaseConfig(
    val url: String = "",
    val anonKey: String = "",
    val accessToken: String = "",
) {
    val isConfigured: Boolean get() = url.startsWith("https://") && anonKey.length > 20
}

/**
 * Real OkHttp REST client for syncing profiles, auto-saved test attempts/answers,
 * and calling Supabase Edge Functions once SUPABASE_URL and SUPABASE_ANON_KEY are configured.
 */
class SupabaseSyncClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun postEdgeFunction(
        config: SupabaseConfig,
        functionName: String,
        jsonBody: String,
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            require(config.isConfigured) { "Supabase URL और Anon Key अभी सेट नहीं हैं।" }
            val endpoint = "${config.url.trimEnd('/')}/functions/v1/$functionName"
            val bearer = config.accessToken.ifBlank { config.anonKey }
            val request = Request.Builder()
                .url(endpoint)
                .addHeader("apikey", config.anonKey)
                .addHeader("Authorization", "Bearer $bearer")
                .addHeader("Content-Type", "application/json")
                .post(jsonBody.toRequestBody(jsonMediaType))
                .build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IllegalStateException("Supabase HTTP ${response.code}: $body")
                }
                body
            }
        }
    }

    suspend fun upsertTableRow(
        config: SupabaseConfig,
        table: String,
        jsonBody: String,
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            require(config.isConfigured) { "Supabase कनेक्शन कॉन्फ़िगर नहीं है।" }
            val endpoint = "${config.url.trimEnd('/')}/rest/v1/$table"
            val bearer = config.accessToken.ifBlank { config.anonKey }
            val request = Request.Builder()
                .url(endpoint)
                .addHeader("apikey", config.anonKey)
                .addHeader("Authorization", "Bearer $bearer")
                .addHeader("Prefer", "resolution=merge-duplicates,return=minimal")
                .addHeader("Content-Type", "application/json")
                .post(jsonBody.toRequestBody(jsonMediaType))
                .build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IllegalStateException("Supabase REST ${response.code}: $body")
                }
                body
            }
        }
    }
}
