package com.monitoracao.wear.data

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

val supabaseClient = createSupabaseClient(
    supabaseUrl = "http://10.0.2.2:3001",
    supabaseKey = "dummy-key"
) {
    install(Postgrest)
}
