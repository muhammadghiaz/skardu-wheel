package pk.skarduwheel.app

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.UUID
import java.util.concurrent.TimeUnit

/**
 * Talks to the Supabase backend (database + photo storage) over its plain HTTP API.
 * Using HTTP directly instead of an SDK keeps the app small.
 */
class AdRepository(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("skardu_wheel", Context.MODE_PRIVATE)
    private val baseUrl = BuildConfig.SUPABASE_URL.trim().trimEnd('/')
    private val apiKey = BuildConfig.SUPABASE_KEY.trim()

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(90, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private fun request(path: String): Request.Builder {
        if (baseUrl.isEmpty() || apiKey.isEmpty()) {
            throw IOException("The app is not connected to a server yet.")
        }
        val builder = Request.Builder().url(baseUrl + path).header("apikey", apiKey)
        // Older Supabase "anon" keys are JWTs and also go in the Authorization header.
        // Newer "sb_publishable_" keys only go in the apikey header.
        if (apiKey.startsWith("eyJ")) builder.header("Authorization", "Bearer $apiKey")
        return builder
    }

    /** Ads saved from the last successful load, so the app shows something offline. */
    fun cachedAds(): List<Ad> =
        prefs.getString(KEY_CACHE, null)?.let { runCatching { parseAds(it) }.getOrNull() }
            ?: emptyList()

    suspend fun fetchAds(): List<Ad> = withContext(Dispatchers.IO) {
        val req = request("/rest/v1/ads?select=*&order=created_at.desc&limit=300").get().build()
        client.newCall(req).execute().use { res ->
            val body = res.body?.string().orEmpty()
            if (!res.isSuccessful) throw IOException("Server error (${res.code}). Please try again.")
            val ads = parseAds(body)
            prefs.edit().putString(KEY_CACHE, body).apply()
            ads
        }
    }

    suspend fun publish(draft: AdDraft) = withContext(Dispatchers.IO) {
        val (full, thumb) = ImageUtil.prepare(appContext, draft.photo)
        val name = "${System.currentTimeMillis()}-${UUID.randomUUID().toString().take(8)}"
        val imageUrl = upload("$name.jpg", full)
        val thumbUrl = upload("$name-t.jpg", thumb)

        val json = JSONObject().apply {
            put("vehicle_type", draft.type)
            put("title", draft.title)
            put("year", draft.year)
            put("price", draft.price)
            put("location", draft.location)
            put("phone", draft.phone)
            put("image_url", imageUrl)
            put("thumb_url", thumbUrl)
        }
        val req = request("/rest/v1/ads")
            .header("Prefer", "return=minimal")
            .post(json.toString().toRequestBody(JSON))
            .build()
        client.newCall(req).execute().use { res ->
            if (!res.isSuccessful) throw IOException("Could not save the ad (${res.code}). Please try again.")
        }
    }

    private fun upload(fileName: String, bytes: ByteArray): String {
        val req = request("/storage/v1/object/$BUCKET/$fileName")
            .header("x-upsert", "false")
            .post(bytes.toRequestBody(JPEG))
            .build()
        client.newCall(req).execute().use { res ->
            if (!res.isSuccessful) throw IOException("Photo upload failed (${res.code}). Please try again.")
        }
        return "$baseUrl/storage/v1/object/public/$BUCKET/$fileName"
    }

    companion object {
        const val BUCKET = "vehicle-photos"
        private const val KEY_CACHE = "ads_cache"
        private val JSON = "application/json".toMediaType()
        private val JPEG = "image/jpeg".toMediaType()
    }
}
