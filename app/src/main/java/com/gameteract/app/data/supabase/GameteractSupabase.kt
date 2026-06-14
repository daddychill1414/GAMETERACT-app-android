package com.gameteract.app.data.supabase

import com.gameteract.app.BuildConfig
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage

/**
 * Singleton Supabase client for the GAMETERACT app.
 * Initialized with URL + anon key from BuildConfig (injected via local.properties).
 *
 * Installs all required plugins:
 * - Auth (GoTrue email/password authentication)
 * - Postgrest (database CRUD)
 * - Storage (avatar file uploads)
 * - Realtime (live subscriptions for chat + matches)
 */
object GameteractSupabase {

    val client = createSupabaseClient(
        supabaseUrl = BuildConfig.SUPABASE_URL,
        supabaseKey = BuildConfig.SUPABASE_ANON_KEY
    ) {
        install(Auth)
        install(Postgrest)
        install(Storage)
        install(Realtime)
    }
}
