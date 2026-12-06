package com.example.fitnessapp.data.remote

import kotlinx.serialization.json.Json

/**
 * The single JSON configuration used by Retrofit and by the error parser.
 *
 * `ignoreUnknownKeys` keeps the app tolerant of fields the server adds later
 * (`created_at`, `updated_at`, `activities`, …), and `explicitNulls = false`
 * keeps null optional fields out of request bodies so Laravel's
 * `prohibited_if` rules see an absent key rather than a null one.
 *
 * Kept in one place so tests can decode real payloads with exactly the settings
 * production uses.
 */
internal val fitnessJson: Json = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
}
