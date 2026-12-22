package com.example.wallpapers.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.wallpapers.data.WallpaperRepository
import com.example.wallpapers.model.Wallpaper
import com.example.wallpapers.ui.theme.TextSecondary

@Composable
fun FavoritesScreen(
    favoriteIds: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onWallpaperClick: (Wallpaper) -> Unit,
    contentPadding: PaddingValues
) {
    val favorites = remember(favoriteIds) {
        WallpaperRepository.allWallpapers.filter { favoriteIds.contains(it.id) }
    }
    val rows = remember(favorites) { favorites.chunked(2) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 20.dp,
            start = 16.dp,
            end = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(bottom = 4.dp)) {
                Text(
                    text = "المفضلة",
                    style = MaterialTheme.typography.headlineLarge
                )
                Text(
                    text = if (favorites.isEmpty()) "احفظ الخلفيات اللي تحبها هنا"
                    else "${favorites.size} خلفية محفوظة",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        if (rows.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 80.dp, horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(56.dp)
                    )
                    Text(
                        text = "ما عندك خلفيات مفضلة بعد",
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "اضغط على أيقونة القلب على أي خلفية حتى ترجع لها بسرعة",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(rows) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { wp ->
                        WallpaperGridCard(
                            wallpaper = wp,
                            isFavorite = true,
                            onClick = { onWallpaperClick(wp) },
                            onToggleFavorite = { onToggleFavorite(wp.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
