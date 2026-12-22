package com.example.wallpapers.data

import android.content.Context

data class MawlidAudioConfig(
    val sourceUri: String,
    val title: String
)

class MawlidAudioStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): MawlidAudioConfig? {
        val uri = prefs.getString(KEY_URI, null)?.trim().orEmpty()
        if (uri.isEmpty()) return null
        val title = prefs.getString(KEY_TITLE, "قصيدة / مولد مخصص") ?: "قصيدة / مولد مخصص"
        return MawlidAudioConfig(sourceUri = uri, title = title)
    }

    fun save(uri: String, title: String) {
        prefs.edit()
            .putString(KEY_URI, uri.trim())
            .putString(KEY_TITLE, title.ifBlank { "قصيدة / مولد مخصص" })
            .apply()
    }

    fun clear() {
        prefs.edit().remove(KEY_URI).remove(KEY_TITLE).apply()
    }

    companion object {
        private const val PREFS_NAME = "mawlid_audio_prefs"
        private const val KEY_URI = "audio_uri"
        private const val KEY_TITLE = "audio_title"
    }
}
