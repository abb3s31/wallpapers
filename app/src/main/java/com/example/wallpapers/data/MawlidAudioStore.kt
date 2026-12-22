package com.example.wallpapers.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class MawlidAudioConfig(
    val sourcePathOrUrl: String,
    val title: String,
    val isCachedFile: Boolean
)

class MawlidAudioStore(private val context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): MawlidAudioConfig? {
        val source = prefs.getString(KEY_SOURCE, null)?.trim().orEmpty()
        if (source.isEmpty()) return null
        val isCached = prefs.getBoolean(KEY_IS_CACHED, false)
        if (isCached && !File(source).exists()) {
            clear()
            return null
        }
        val title = prefs.getString(KEY_TITLE, "قصيدة / مولد الإمام علي (ع)")
            ?: "قصيدة / مولد الإمام علي (ع)"
        return MawlidAudioConfig(sourcePathOrUrl = source, title = title, isCachedFile = isCached)
    }

    suspend fun cacheFromUri(uri: Uri): Result<MawlidAudioConfig> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "mawlid_audio").apply { mkdirs() }
            val destFile = File(dir, "selected_mawlid.mp3")
            val input = context.contentResolver.openInputStream(uri)
                ?: error("تعذّر قراءة الملف الصوتي")
            input.use { inStream ->
                FileOutputStream(destFile).use { outStream ->
                    inStream.copyTo(outStream)
                }
            }
            val displayName = resolveDisplayName(uri) ?: "قصيدة / مولد الإمام علي (ع)"
            prefs.edit()
                .putString(KEY_SOURCE, destFile.absolutePath)
                .putString(KEY_TITLE, displayName)
                .putBoolean(KEY_IS_CACHED, true)
                .apply()
            MawlidAudioConfig(destFile.absolutePath, displayName, isCachedFile = true)
        }
    }

    fun saveUrl(url: String, title: String = "قصيدة / مولد عبر الرابط"): MawlidAudioConfig {
        val trimmed = url.trim()
        prefs.edit()
            .putString(KEY_SOURCE, trimmed)
            .putString(KEY_TITLE, title)
            .putBoolean(KEY_IS_CACHED, false)
            .apply()
        return MawlidAudioConfig(trimmed, title, isCachedFile = false)
    }

    fun clear() {
        val oldSource = prefs.getString(KEY_SOURCE, null)
        if (prefs.getBoolean(KEY_IS_CACHED, false) && oldSource != null) {
            runCatching { File(oldSource).delete() }
        }
        prefs.edit().clear().apply()
    }

    private fun resolveDisplayName(uri: Uri): String? = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    cursor.getString(0)?.substringBeforeLast('.')
                } else null
            }
    }.getOrNull()

    companion object {
        private const val PREFS_NAME = "mawlid_audio_prefs"
        private const val KEY_SOURCE = "audio_source"
        private const val KEY_TITLE = "audio_title"
        private const val KEY_IS_CACHED = "audio_is_cached"
    }
}
