package com.example.wallpapers.data

import android.content.Context

class FavoritesStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadFavorites(): Set<String> =
        prefs.getStringSet(KEY_FAVORITES, emptySet())?.toSet() ?: emptySet()

    fun saveFavorites(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_FAVORITES, ids).apply()
    }

    companion object {
        private const val PREFS_NAME = "wallpapers_prefs"
        private const val KEY_FAVORITES = "favorite_ids"
    }
}
