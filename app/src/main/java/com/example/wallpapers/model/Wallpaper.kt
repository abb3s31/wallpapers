package com.example.wallpapers.model

import androidx.annotation.DrawableRes

enum class WallpaperCategory(val id: String, val labelAr: String, val labelEn: String) {
    ALL("all", "الكل", "All"),
    IMAM_ALI("imam_ali", "الإمام علي", "Imam Ali"),
    SPACE("space", "فضاء", "Space"),
    NATURE("nature", "طبيعة", "Nature"),
    ABSTRACT("abstract", "تجريدي", "Abstract"),
    ARCHITECTURE("architecture", "عمارة", "Architecture"),
    DARK("dark", "داكنة", "AMOLED");

    companion object {
        fun fromId(id: String): WallpaperCategory =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: IMAM_ALI
    }
}

data class Wallpaper(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: WallpaperCategory,
    @DrawableRes val imageRes: Int? = null,
    val imageUrl: String? = null,
    val resolution: String = "1440 × 2560",
    val accentHex: Long = 0xFF7C5CFF,
    val isFeatured: Boolean = false
)
