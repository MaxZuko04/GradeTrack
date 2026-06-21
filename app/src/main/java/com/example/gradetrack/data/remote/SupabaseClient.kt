package com.example.gradetrack.data.remote

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest

object SupabaseClient {
    val client = createSupabaseClient(
        supabaseUrl = "https://knvdjbaophgtgqygwskl.supabase.co",
        supabaseKey = "sb_publishable_XIQ_6oluu_yWf_fQKHvE-Q_t1eF4x3s"
    ) {
        install(Postgrest)
        install(Auth)
    }
}