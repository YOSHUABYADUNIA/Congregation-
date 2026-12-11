package com.example.data.remote

import com.example.BuildConfig

/**
 * Resolves Supabase connection parameters from BuildConfig (injected by the Secrets Gradle
 * plugin from `.env`, falling back to `.env.example`).
 *
 * A connection is considered *configured* only when BOTH a valid HTTPS URL and a non-empty
 * anon key are present. The anon key is public client material; the service_role key must
 * never be embedded in this app.
 */
object SupabaseConfig {
    /**
     * Non-secret fallback URL used when no real project is configured. It carries no data and
     * no credentials; it exists only so connectivity checks and offline-demo behavior are
     * deterministic. Replace it through `.env` (`SUPABASE_URL`) in production.
     */
    private const val FALLBACK_DEMO_URL = "https://assembly-manager-demo.supabase.co"

    val url: String
        get() {
            val fromEnv = BuildConfig.SUPABASE_URL.trim().trimEnd('/')
            return if (fromEnv.startsWith("https://") && !fromEnv.contains("YOUR_PROJECT_REF")) {
                fromEnv
            } else {
                FALLBACK_DEMO_URL
            }
        }

    val anonKey: String
        get() = BuildConfig.SUPABASE_ANON_KEY.trim()

    val hasValidUrl: Boolean
        get() = url.startsWith("https://") && !url.contains("YOUR_PROJECT_REF")

    val hasAnonKey: Boolean
        get() = anonKey.isNotBlank() && anonKey != "YOUR_SUPABASE_ANON_KEY"

    val isConfigured: Boolean
        get() = hasValidUrl && hasAnonKey
}
