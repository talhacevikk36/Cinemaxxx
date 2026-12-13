package com.cinemaxx.tv

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class Item(
    val id: Int,
    val title: String,
    val overview: String,
    val poster: String?,
    val backdrop: String?,
    val rating: Double,
    val year: String,
    val isTv: Boolean,
)

object Tmdb {
    private const val BASE = "https://api.themoviedb.org/3"
    const val REGION = "TR"

    fun img(path: String?, size: String = "w500"): String? =
        path?.let { "https://image.tmdb.org/t/p/$size$it" }

    private fun get(path: String, params: Map<String, String> = emptyMap()): JSONObject {
        val all = params + mapOf("api_key" to BuildConfig.TMDB_API_KEY, "language" to "tr-TR")
        val q = all.entries.joinToString("&") { it.key + "=" + URLEncoder.encode(it.value, "UTF-8") }
        val c = URL("$BASE$path?$q").openConnection() as HttpURLConnection
        c.connectTimeout = 10000
        c.readTimeout = 15000
        return try {
            if (c.responseCode == 401) error("TMDB API anahtarı geçersiz")
            JSONObject(c.inputStream.bufferedReader().readText())
        } finally {
            c.disconnect()
        }
    }

    private fun parse(arr: JSONArray, tv: Boolean): List<Item> =
        (0 until arr.length()).map { arr.getJSONObject(it) }
            .filter { !it.isNull("poster_path") }
            .map { o ->
                Item(
                    id = o.getInt("id"),
                    title = o.optString(if (tv) "name" else "title"),
                    overview = o.optString("overview"),
                    poster = o.optString("poster_path"),
                    backdrop = o.optString("backdrop_path").ifEmpty { null },
                    rating = o.optDouble("vote_average", 0.0),
                    year = o.optString(if (tv) "first_air_date" else "release_date").take(4),
                    isTv = tv,
                )
            }

    suspend fun providerIndex(): List<Pair<Int, String>> = withContext(Dispatchers.IO) {
        val out = mutableMapOf<Int, String>()
        for (t in listOf("movie", "tv")) {
            val arr = get("/watch/providers/$t", mapOf("watch_region" to REGION)).getJSONArray("results")
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                out[o.getInt("provider_id")] = o.getString("provider_name")
            }
        }
        out.map { it.key to it.value }
    }

    suspend fun discover(tv: Boolean, providers: List<Int>, extra: Map<String, String> = emptyMap()): List<Item> =
        withContext(Dispatchers.IO) {
            val base = mapOf(
                "watch_region" to REGION,
                "with_watch_providers" to providers.joinToString("|"),
                "with_watch_monetization_types" to "flatrate",
                "sort_by" to "popularity.desc",
            )
            parse(get("/discover/" + (if (tv) "tv" else "movie"), base + extra).getJSONArray("results"), tv)
        }

    suspend fun itemProviders(item: Item): Set<Int> = withContext(Dispatchers.IO) {
        val t = if (item.isTv) "tv" else "movie"
        val r = get("/$t/${item.id}/watch/providers").optJSONObject("results")?.optJSONObject(REGION)
        val ids = mutableSetOf<Int>()
        for (k in listOf("flatrate", "free", "ads")) {
            val a = r?.optJSONArray(k) ?: continue
            for (i in 0 until a.length()) ids += a.getJSONObject(i).getInt("provider_id")
        }
        ids
    }
}
