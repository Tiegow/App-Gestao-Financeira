package br.ufrn.gerfin.app.data

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.serializer.KotlinXSerializer
import kotlinx.serialization.json.Json

val supabase =
    createSupabaseClient(
        supabaseUrl = "https://camrvlqvziwgutazhpqz.supabase.co",
        supabaseKey = "sb_publishable_h29grU9nQDVSRrPij9PBeQ_NcQ-bGAo",
    ) {
        defaultSerializer =
            KotlinXSerializer(
                Json {
                    ignoreUnknownKeys = true
                },
            )
        install(Auth)
        install(Postgrest)
    }
