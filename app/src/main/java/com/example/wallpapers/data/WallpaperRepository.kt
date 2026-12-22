package com.example.wallpapers.data

import com.example.wallpapers.R
import com.example.wallpapers.model.Wallpaper
import com.example.wallpapers.model.WallpaperCategory

object WallpaperRepository {
    private val bundledWallpapers: List<Wallpaper> = listOf(
        Wallpaper(
            id = "ali_user_1",
            title = "يا علي (ع) — 1",
            subtitle = "تصميم مبارك بمناسبة مولد أمير المؤمنين",
            category = WallpaperCategory.IMAM_ALI,
            imageRes = R.drawable.wp_ali_user_1,
            accentHex = 0xFFD4AF37,
            isFeatured = true
        ),
        Wallpaper(
            id = "ali_user_2",
            title = "يا علي (ع) — 2",
            subtitle = "تصميم مبارك بمناسبة مولد أمير المؤمنين",
            category = WallpaperCategory.IMAM_ALI,
            imageRes = R.drawable.wp_ali_user_2,
            accentHex = 0xFFD4AF37,
            isFeatured = true
        ),
        Wallpaper(
            id = "ali_user_3",
            title = "يا علي (ع) — 3",
            subtitle = "خلفية مباركة للإمام علي بن أبي طالب عليه السلام",
            category = WallpaperCategory.IMAM_ALI,
            imageRes = R.drawable.wp_ali_user_3,
            accentHex = 0xFFD4AF37
        ),
        Wallpaper(
            id = "ali_user_4",
            title = "يا علي (ع) — 4",
            subtitle = "خلفية مباركة للإمام علي بن أبي طالب عليه السلام",
            category = WallpaperCategory.IMAM_ALI,
            imageRes = R.drawable.wp_ali_user_4,
            accentHex = 0xFFD4AF37
        ),
        Wallpaper(
            id = "ali_user_5",
            title = "يا علي (ع) — 5",
            subtitle = "خلفية مباركة للإمام علي بن أبي طالب عليه السلام",
            category = WallpaperCategory.IMAM_ALI,
            imageRes = R.drawable.wp_ali_user_5,
            accentHex = 0xFFD4AF37
        ),
        Wallpaper(
            id = "ali_user_6",
            title = "يا علي (ع) — 6",
            subtitle = "خلفية مباركة للإمام علي بن أبي طالب عليه السلام",
            category = WallpaperCategory.IMAM_ALI,
            imageRes = R.drawable.wp_ali_user_6,
            accentHex = 0xFFD4AF37
        ),
        Wallpaper(
            id = "ali_user_7",
            title = "يا علي (ع) — 7",
            subtitle = "خلفية مباركة للإمام علي بن أبي طالب عليه السلام",
            category = WallpaperCategory.IMAM_ALI,
            imageRes = R.drawable.wp_ali_user_7,
            accentHex = 0xFFD4AF37
        ),
        Wallpaper(
            id = "ali_user_8",
            title = "يا علي (ع) — 8",
            subtitle = "خلفية مباركة للإمام علي بن أبي طالب عليه السلام",
            category = WallpaperCategory.IMAM_ALI,
            imageRes = R.drawable.wp_ali_user_8,
            accentHex = 0xFFD4AF37
        ),
        Wallpaper(
            id = "ali_user_9",
            title = "يا علي (ع) — 9",
            subtitle = "خلفية مباركة للإمام علي بن أبي طالب عليه السلام",
            category = WallpaperCategory.IMAM_ALI,
            imageRes = R.drawable.wp_ali_user_9,
            accentHex = 0xFFD4AF37
        ),
        Wallpaper(
            id = "ali_user_10",
            title = "يا علي (ع) — 10",
            subtitle = "خلفية مباركة للإمام علي بن أبي طالب عليه السلام",
            category = WallpaperCategory.IMAM_ALI,
            imageRes = R.drawable.wp_ali_user_10,
            accentHex = 0xFFD4AF37
        ),
        Wallpaper(
            id = "ali_user_11",
            title = "يا علي (ع) — 11",
            subtitle = "خلفية مباركة للإمام علي بن أبي طالب عليه السلام",
            category = WallpaperCategory.IMAM_ALI,
            imageRes = R.drawable.wp_ali_user_11,
            accentHex = 0xFFD4AF37
        ),
        Wallpaper(
            id = "ali_user_12",
            title = "يا علي (ع) — 12",
            subtitle = "خلفية مباركة للإمام علي بن أبي طالب عليه السلام",
            category = WallpaperCategory.IMAM_ALI,
            imageRes = R.drawable.wp_ali_user_12,
            accentHex = 0xFFD4AF37
        ),
        Wallpaper(
            id = "ali_najaf_night",
            title = "العتبة العلوية ليلاً",
            subtitle = "القبة والمنارتان الذهبيتان في النجف الأشرف",
            category = WallpaperCategory.IMAM_ALI,
            imageRes = R.drawable.wp_ali_najaf_night,
            accentHex = 0xFFD4AF37,
            isFeatured = true
        ),
        Wallpaper(
            id = "ali_zulfiqar_minimal",
            title = "ذو الفقار",
            subtitle = "تصميم فاخر للسيف بلمسة ذهبية على خلفية داكنة",
            category = WallpaperCategory.IMAM_ALI,
            imageRes = R.drawable.wp_ali_zulfiqar_minimal,
            accentHex = 0xFFD4AF37,
            isFeatured = true
        ),
        Wallpaper(
            id = "ali_golden_pattern",
            title = "زخرفة علوية ذهبية",
            subtitle = "نجمة إسلامية هندسية بخلفية AMOLED سوداء",
            category = WallpaperCategory.IMAM_ALI,
            imageRes = R.drawable.wp_ali_golden_pattern,
            accentHex = 0xFFEAB308,
            isFeatured = true
        ),
        Wallpaper(
            id = "ali_emerald_arch",
            title = "القبة الزمردية",
            subtitle = "فسيفساء إسلامية خضراء وذهبية بأشعة نور",
            category = WallpaperCategory.IMAM_ALI,
            imageRes = R.drawable.wp_ali_emerald_arch,
            accentHex = 0xFF10B981
        ),
        Wallpaper(
            id = "ali_lantern_night",
            title = "نور الصحن الشريف",
            subtitle = "فانوس نحاسي مضيء بأجواء روحانية هادئة",
            category = WallpaperCategory.IMAM_ALI,
            imageRes = R.drawable.wp_ali_lantern_night,
            accentHex = 0xFFF59E0B
        ),
        Wallpaper(
            id = "nebula_night",
            title = "سديم الليل",
            subtitle = "أعماق الفضاء بألوان البنفسجي والأزرق",
            category = WallpaperCategory.SPACE,
            imageRes = R.drawable.wp_nebula_night,
            accentHex = 0xFF8B5CF6,
            isFeatured = true
        ),
        Wallpaper(
            id = "abstract_silk",
            title = "حرير طيفي",
            subtitle = "موجات ثلاثية الأبعاد بلمسة داكنة",
            category = WallpaperCategory.ABSTRACT,
            imageRes = R.drawable.wp_abstract_silk,
            accentHex = 0xFF38BDF8,
            isFeatured = true
        ),
        Wallpaper(
            id = "desert_dunes",
            title = "كثبان ذهبية",
            subtitle = "غروب هادئ فوق الصحراء العربية",
            category = WallpaperCategory.NATURE,
            imageRes = R.drawable.wp_desert_dunes,
            accentHex = 0xFFF59E0B,
            isFeatured = true
        ),
        Wallpaper(
            id = "amoled_gold",
            title = "سواد وذهب",
            subtitle = "تصميم AMOLED فاخر بتفاصيل ذهبية",
            category = WallpaperCategory.DARK,
            imageRes = R.drawable.wp_amoled_gold,
            accentHex = 0xFFD4AF37,
            isFeatured = true
        ),
        Wallpaper(
            id = "aurora_sky",
            title = "الشفق القطبي",
            subtitle = "أضواء زمردية تنعكس على بحيرة جبلية",
            category = WallpaperCategory.SPACE,
            imageRes = R.drawable.wp_aurora_sky,
            accentHex = 0xFF10B981
        ),
        Wallpaper(
            id = "emerald_mountains",
            title = "قمم الضباب",
            subtitle = "جبال خضراء هادئة عند الفجر",
            category = WallpaperCategory.NATURE,
            imageRes = R.drawable.wp_emerald_mountains,
            accentHex = 0xFF34D399
        ),
        Wallpaper(
            id = "ocean_calm",
            title = "موجة هادئة",
            subtitle = "التقاء الفيروزي بالرمال البركانية",
            category = WallpaperCategory.NATURE,
            imageRes = R.drawable.wp_ocean_calm,
            accentHex = 0xFF06B6D4
        ),
        Wallpaper(
            id = "minimal_arch",
            title = "هندسة الضوء",
            subtitle = "عمارة حديثة بظلال درامية دافئة",
            category = WallpaperCategory.ARCHITECTURE,
            imageRes = R.drawable.wp_minimal_arch,
            accentHex = 0xFFEAB308
        )
    )

    private val remoteWallpapers = androidx.compose.runtime.mutableStateListOf<Wallpaper>()

    val allWallpapers: List<Wallpaper>
        get() = bundledWallpapers + remoteWallpapers

    val featuredWallpapers: List<Wallpaper>
        get() = allWallpapers.filter { it.isFeatured }

    fun mergeRemoteWallpapers(remote: List<Wallpaper>) {
        val existingIds = bundledWallpapers.map { it.id }.toSet()
        remoteWallpapers.clear()
        remoteWallpapers.addAll(remote.filter { it.id !in existingIds })
    }

    fun byCategory(category: WallpaperCategory): List<Wallpaper> =
        if (category == WallpaperCategory.ALL) allWallpapers
        else allWallpapers.filter { it.category == category }

    fun search(query: String, category: WallpaperCategory): List<Wallpaper> {
        val base = byCategory(category)
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return base
        return base.filter {
            it.title.contains(trimmed, ignoreCase = true) ||
                it.subtitle.contains(trimmed, ignoreCase = true) ||
                it.category.labelAr.contains(trimmed, ignoreCase = true) ||
                it.category.labelEn.contains(trimmed, ignoreCase = true)
        }
    }
}
