package com.example.wallpapers.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.wallpapers.data.FavoritesStore
import com.example.wallpapers.data.WallpaperRepository
import com.example.wallpapers.model.Wallpaper
import com.example.wallpapers.model.WallpaperCategory
import com.example.wallpapers.ui.screens.CategoriesScreen
import com.example.wallpapers.ui.screens.ExploreScreen
import com.example.wallpapers.ui.screens.FavoritesScreen
import com.example.wallpapers.ui.screens.MawlidCelebrationScreen
import com.example.wallpapers.ui.screens.SettingsScreen
import com.example.wallpapers.ui.screens.WallpaperDetailScreen
import com.example.wallpapers.ui.theme.AccentPrimary
import com.example.wallpapers.ui.theme.BackgroundDark
import com.example.wallpapers.ui.theme.SurfaceDark
import com.example.wallpapers.ui.theme.TextPrimary
import com.example.wallpapers.ui.theme.TextSecondary
import com.example.wallpapers.util.RemoteWallpaperLoader

private enum class AppTab(val label: String, val icon: ImageVector) {
    EXPLORE("استكشاف", Icons.Rounded.Explore),
    CATEGORIES("التصنيفات", Icons.Rounded.Category),
    FAVORITES("المفضلة", Icons.Rounded.Favorite),
    SETTINGS("الإعدادات", Icons.Rounded.Settings)
}

@Composable
fun MainScreen() {
    val context = LocalContext.current
    val favoritesStore = remember { FavoritesStore(context) }

    var currentTab by remember { mutableStateOf(AppTab.EXPLORE) }
    var selectedCategory by remember { mutableStateOf(WallpaperCategory.ALL) }
    var favoriteIds by remember { mutableStateOf(favoritesStore.loadFavorites()) }
    var openedWallpaper by remember { mutableStateOf<Wallpaper?>(null) }
    var showCelebration by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val remote = RemoteWallpaperLoader.fetchRemoteWallpapers(context)
        if (remote.isNotEmpty()) {
            WallpaperRepository.mergeRemoteWallpapers(remote)
        }
    }

    val toggleFavorite: (String) -> Unit = { id ->
        val updated = if (favoriteIds.contains(id)) favoriteIds - id else favoriteIds + id
        favoriteIds = updated
        favoritesStore.saveFavorites(updated)
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = BackgroundDark,
                bottomBar = {
                    NavigationBar(
                        containerColor = SurfaceDark,
                        contentColor = TextPrimary
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = tab == currentTab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = TextPrimary,
                                    selectedTextColor = TextPrimary,
                                    indicatorColor = AccentPrimary,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }
            ) { paddingValues ->
                Crossfade(targetState = currentTab, label = "tab_fade") { tab ->
                    when (tab) {
                        AppTab.EXPLORE -> ExploreScreen(
                            selectedCategory = selectedCategory,
                            onCategorySelected = { selectedCategory = it },
                            favoriteIds = favoriteIds,
                            onToggleFavorite = toggleFavorite,
                            onWallpaperClick = { openedWallpaper = it },
                            onOpenCelebration = { showCelebration = true },
                            contentPadding = paddingValues
                        )

                        AppTab.CATEGORIES -> CategoriesScreen(
                            onCategoryClick = { category ->
                                selectedCategory = category
                                currentTab = AppTab.EXPLORE
                            },
                            contentPadding = paddingValues
                        )

                        AppTab.FAVORITES -> FavoritesScreen(
                            favoriteIds = favoriteIds,
                            onToggleFavorite = toggleFavorite,
                            onWallpaperClick = { openedWallpaper = it },
                            contentPadding = paddingValues
                        )

                        AppTab.SETTINGS -> SettingsScreen(
                            contentPadding = paddingValues
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = showCelebration && openedWallpaper == null,
                enter = fadeIn(tween(450)) + scaleIn(
                    initialScale = 0.86f,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 240f)
                ),
                exit = fadeOut(tween(300)) + scaleOut(targetScale = 0.94f)
            ) {
                BackHandler { showCelebration = false }
                MawlidCelebrationScreen(
                    onBack = { showCelebration = false },
                    onOpenWallpaper = { wp -> openedWallpaper = wp }
                )
            }

            AnimatedVisibility(
                visible = openedWallpaper != null,
                enter = fadeIn(tween(300)) + scaleIn(initialScale = 0.95f),
                exit = fadeOut(tween(220)) + scaleOut(targetScale = 0.97f)
            ) {
                openedWallpaper?.let { wp ->
                    BackHandler { openedWallpaper = null }
                    WallpaperDetailScreen(
                        wallpaper = wp,
                        isFavorite = favoriteIds.contains(wp.id),
                        onBack = { openedWallpaper = null },
                        onToggleFavorite = { toggleFavorite(wp.id) }
                    )
                }
            }
        }
    }
}
