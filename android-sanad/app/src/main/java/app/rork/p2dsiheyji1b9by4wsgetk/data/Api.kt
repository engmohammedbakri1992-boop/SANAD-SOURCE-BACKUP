package app.rork.p2dsiheyji1b9by4wsgetk.data

import android.content.Context
import app.rork.p2dsiheyji1b9by4wsgetk.Config
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.header
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.contentOrNull

class ApiException(val status: Int, message: String) : Exception(message)

@Serializable
data class Session(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val email: String?,
    val expiresAt: Long,
)

val SanadJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
    encodeDefaults = true
    coerceInputValues = true
}

/** Thin Supabase REST client: auth (/auth/v1), tables (/rest/v1) and functions (/rest/v1/rpc). */
class Api(context: Context) {
    private val prefs = context.getSharedPreferences("sanad_session", Context.MODE_PRIVATE)
    private val base = Config.EXPO_PUBLIC_SUPABASE_URL.trimEnd('/')
    private val anonKey = Config.EXPO_PUBLIC_SUPABASE_ANON_KEY
    private val http = HttpClient(Android) { expectSuccess = false }

    var session: Session? = prefs.getString("session", null)?.let {
        runCatching { SanadJson.decodeFromString(Session.serializer(), it) }.getOrNull()
    }
        private set

    val isConfigured: Boolean get() = base.isNotBlank() && anonKey.isNotBlank()

    private fun saveSession(s: Session?) {
        session = s
        prefs.edit().apply {
            if (s == null) remove("session") else putString("session", SanadJson.encodeToString(Session.serializer(), s))
        }.apply()
    }

    private fun parseSession(body: JsonElement): Session? {
        val o = body as? JsonObject ?: return null
        val token = o["access_token"]?.jsonPrimitive?.contentOrNull ?: return null
        val user = o["user"]?.jsonObject ?: return null
        val expiresIn = o["expires_in"]?.jsonPrimitive?.contentOrNull?.toLongOrNull() ?: 3600L
        return Session(
            accessToken = token,
            refreshToken = o["refresh_token"]?.jsonPrimitive?.contentOrNull ?: "",
            userId = user["id"]!!.jsonPrimitive.content,
            email = user["email"]?.jsonPrimitive?.contentOrNull,
            expiresAt = System.currentTimeMillis() / 1000 + expiresIn,
        )
    }

    private suspend fun raw(
        method: HttpMethod,
        path: String,
        body: JsonElement? = null,
        auth: Boolean = true,
        extra: HttpRequestBuilder.() -> Unit = {},
    ): Pair<Int, String> {
        val res = http.request(base + path) {
            this.method = method
            header("apikey", anonKey)
            val token = if (auth) session?.accessToken else null
            header("Authorization", "Bearer ${token ?: anonKey}")
            if (body != null) {
                contentType(ContentType.Application.Json)
                setBody(body.toString())
            }
            extra()
        }
        return res.status.value to res.bodyAsText()
    }

    private fun errorOf(status: Int, text: String): ApiException {
        val msg = runCatching {
            val o = SanadJson.parseToJsonElement(text).jsonObject
            (o["message"] ?: o["msg"] ?: o["error_description"] ?: o["error"])?.jsonPrimitive?.contentOrNull
        }.getOrNull()
        return ApiException(status, msg ?: "http_$status")
    }

    private suspend fun call(
        method: HttpMethod,
        path: String,
        body: JsonElement? = null,
        extra: HttpRequestBuilder.() -> Unit = {},
    ): JsonElement {
        ensureFresh()
        var (status, text) = raw(method, path, body, extra = extra)
        if (status == 401 && session != null && refresh()) {
            val again = raw(method, path, body, extra = extra)
            status = again.first; text = again.second
        }
        if (status !in 200..299) throw errorOf(status, text)
        if (text.isBlank()) return JsonNull
        return SanadJson.parseToJsonElement(text)
    }

    private suspend fun ensureFresh() {
        val s = session ?: return
        if (s.expiresAt - System.currentTimeMillis() / 1000 < 60) refresh()
    }

    suspend fun refresh(): Boolean {
        val s = session ?: return false
        val (status, text) = raw(
            HttpMethod.Post, "/auth/v1/token?grant_type=refresh_token",
            buildJsonObject { put("refresh_token", s.refreshToken) }, auth = false,
        )
        if (status !in 200..299) {
            if (status in 400..499) saveSession(null)
            return false
        }
        val ns = parseSession(SanadJson.parseToJsonElement(text)) ?: return false
        saveSession(ns)
        return true
    }

    // ---------------- auth

    suspend fun signUp(email: String, password: String): Session? {
        val (status, text) = raw(
            HttpMethod.Post, "/auth/v1/signup",
            buildJsonObject { put("email", email); put("password", password) }, auth = false,
        )
        if (status !in 200..299) throw errorOf(status, text)
        val s = parseSession(SanadJson.parseToJsonElement(text))
        if (s != null) saveSession(s)
        return s
    }

    suspend fun signIn(email: String, password: String): Session {
        val (status, text) = raw(
            HttpMethod.Post, "/auth/v1/token?grant_type=password",
            buildJsonObject { put("email", email); put("password", password) }, auth = false,
        )
        if (status !in 200..299) throw errorOf(status, text)
        val s = parseSession(SanadJson.parseToJsonElement(text)) ?: throw ApiException(status, "invalid_session")
        saveSession(s)
        return s
    }

    suspend fun recover(email: String) {
        val (status, text) = raw(HttpMethod.Post, "/auth/v1/recover", buildJsonObject { put("email", email) }, auth = false)
        if (status !in 200..299) throw errorOf(status, text)
    }

    suspend fun signOut() {
        runCatching { raw(HttpMethod.Post, "/auth/v1/logout") }
        saveSession(null)
    }

    fun clearSession() = saveSession(null)

    // ---------------- data

    suspend fun get(pathAndQuery: String): JsonElement = call(HttpMethod.Get, "/rest/v1/$pathAndQuery")

    suspend fun insert(table: String, body: JsonElement): JsonElement =
        call(HttpMethod.Post, "/rest/v1/$table", body) { header("Prefer", "return=representation") }

    suspend fun upsert(table: String, body: JsonElement, onConflict: String): JsonElement =
        call(HttpMethod.Post, "/rest/v1/$table?on_conflict=$onConflict", body) {
            header("Prefer", "return=representation,resolution=merge-duplicates")
        }

    suspend fun update(table: String, filter: String, body: JsonElement): JsonElement =
        call(HttpMethod.Patch, "/rest/v1/$table?$filter", body) { header("Prefer", "return=representation") }

    suspend fun delete(table: String, filter: String) {
        call(HttpMethod.Delete, "/rest/v1/$table?$filter")
    }

    suspend fun rpc(name: String, args: JsonObject = JsonObject(emptyMap())): JsonElement =
        call(HttpMethod.Post, "/rest/v1/rpc/$name", args)
}
