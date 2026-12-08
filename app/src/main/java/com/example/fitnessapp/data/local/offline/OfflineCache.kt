package com.example.fitnessapp.data.local.offline

import com.example.fitnessapp.data.local.SessionStore
import com.example.fitnessapp.data.network.NetworkMonitor
import com.example.fitnessapp.data.remote.ApiResult
import com.example.fitnessapp.data.remote.fitnessJson
import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.Outcome
import kotlinx.serialization.encodeToString
import retrofit2.Response

/**
 * Key-value cache of GET responses in Room.
 *
 * Keys are namespaced by the session token hash so two accounts on the same
 * device never read each other's cached data; the entry disappears with the
 * account's session on logout.
 */
internal class OfflineCache(
    private val dao: CachedResponseDao,
    private val sessionStore: SessionStore,
    private val networkMonitor: NetworkMonitor,
) {

    fun isOnline(): Boolean = networkMonitor.isOnline()

    private suspend fun scopedKey(namespace: String): String =
        "${sessionStore.currentToken()?.hashCode() ?: 0}:$namespace"

    suspend fun read(namespace: String): String? = dao.read(scopedKey(namespace))

    suspend fun save(namespace: String, body: String) {
        dao.save(
            CachedResponseEntity(
                cacheKey = scopedKey(namespace),
                body = body,
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    /** Drops every cached GET whose namespace starts with [prefix]. */
    suspend fun invalidate(prefix: String) {
        dao.clearByPrefix(scopedKey(prefix))
    }

    /** Drops every cached GET for the current session (after a mutation). */
    suspend fun invalidateAll() {
        dao.clearByPrefix("${sessionStore.currentToken()?.hashCode() ?: 0}:")
    }

    suspend fun clearAll() {
        dao.clearAll()
    }
}

/**
 * Runs a GET, saving the raw JSON on success and replaying the last saved copy
 * when the network is unreachable.
 *
 * When the device is already offline the network call is skipped entirely, so
 * a cached profile/session restores instantly instead of waiting for a timeout.
 * The DTO must be `kotlinx.serialization`-serializable, which every wire DTO in
 * this app is.
 */
internal suspend inline fun <reified T, R> runCached(
    cache: OfflineCache,
    cacheKey: String,
    noinline map: (T) -> R,
    noinline call: suspend () -> Response<T>,
): Outcome<R> {
    if (!cache.isOnline()) {
        val cached = cache.read(cacheKey)?.let { raw ->
            runCatching { fitnessJson.decodeFromString<T>(raw) }.getOrNull()
        }
        return if (cached != null) Outcome.Success(map(cached)) else Outcome.Failure(AuthFailure.Network)
    }

    val outcome = ApiResult.runRaw(call)
    return when (outcome) {
        is Outcome.Success -> {
            runCatching { cache.save(cacheKey, fitnessJson.encodeToString(outcome.value)) }
            Outcome.Success(map(outcome.value))
        }

        is Outcome.Failure -> {
            if (outcome.failure is AuthFailure.Network) {
                val decoded = cache.read(cacheKey)?.let { raw ->
                    runCatching { fitnessJson.decodeFromString<T>(raw) }.getOrNull()
                }
                if (decoded != null) return Outcome.Success(map(decoded))
            }
            outcome
        }
    }
}
