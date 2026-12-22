package com.example.wallpapers.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.example.wallpapers.model.Wallpaper
import com.example.wallpapers.model.WallpaperCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

object RemoteWallpaperLoader {

    const val FEED_URL =
        "https://raw.githubusercontent.com/abb3s31/wallpapers/main/wallpapers.json"

    private const val PREFS_NAME = "wallpapers_remote_cache"
    private const val KEY_JSON = "cached_wallpapers_json"

    private val memoryCache = ConcurrentHashMap<String, Bitmap>()

    suspend fun fetchRemoteWallpapers(context: Context): List<Wallpaper> =
        withContext(Dispatchers.IO) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val jsonString = runCatching {
                val conn = (URL(FEED_URL).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000
                    readTimeout = 8000
                    requestMethod = "GET"
                }
                conn.inputStream.bufferedReader().use { it.readText() }
                    .also { prefs.edit().putString(KEY_JSON, it).apply() }
            }.getOrElse {
                prefs.getString(KEY_JSON, null) ?: return@withContext emptyList()
            }

            parseWallpapersJson(jsonString)
        }

    private fun parseWallpapersJson(jsonString: String): List<Wallpaper> = runCatching {
        val root = JSONObject(jsonString)
        val array = root.optJSONArray("wallpapers") ?: return@runCatching emptyList()
        buildList {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optString("id").trim()
                val title = obj.optString("title").trim()
                val imageUrl = obj.optString("imageUrl").trim()
                if (id.isEmpty() || imageUrl.isEmpty()) continue

                val accentStr = obj.optString("accentHex", "#7C5CFF").removePrefix("#")
                val accentHex = accentStr.toLongOrNull(16)?.let { 0xFF000000L or it } ?: 0xFF7C5CFFL

                add(
                    Wallpaper(
                        id = id,
                        title = title.ifEmpty { id },
                        subtitle = obj.optString("subtitle", ""),
                        category = WallpaperCategory.fromId(obj.optString("category", "imam_ali")),
                        imageRes = null,
                        imageUrl = imageUrl,
                        resolution = obj.optString("resolution", "1440 × 2560"),
                        accentHex = accentHex,
                        isFeatured = obj.optBoolean("isFeatured", false)
                    )
                )
            }
        }
    }.getOrDefault(emptyList())

    suspend fun loadBitmap(context: Context, wallpaper: Wallpaper): Bitmap? =
        withContext(Dispatchers.IO) {
            wallpaper.imageRes?.let { resId ->
                return@withContext BitmapFactory.decodeResource(context.resources, resId)
            }
            val url = wallpaper.imageUrl ?: return@withContext null
            memoryCache[url]?.let { return@withContext it }

            val cacheDir = File(context.cacheDir, "remote_wallpapers").apply { mkdirs() }
            val cacheFile = File(cacheDir, "${url.hashCode().toUInt()}.img")

            if (cacheFile.exists() && cacheFile.length() > 0L) {
                BitmapFactory.decodeFile(cacheFile.absolutePath)?.let { bmp ->
                    memoryCache[url] = bmp
                    return@withContext bmp
                }
            }

            runCatching {
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10000
                    readTimeout = 15000
                    instanceFollowRedirects = true
                }
                val bytes = conn.inputStream.use { it.readBytes() }
                FileOutputStream(cacheFile).use { it.write(bytes) }
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.also { bmp ->
                    memoryCache[url] = bmp
                }
            }.getOrNull()
        }
}
