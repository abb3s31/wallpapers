package com.example.wallpapers.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wallpapers.model.Wallpaper
import com.example.wallpapers.ui.theme.AccentFavorite
import com.example.wallpapers.ui.theme.AccentPrimary
import com.example.wallpapers.ui.theme.SurfaceDark
import com.example.wallpapers.ui.theme.SurfaceElevated
import com.example.wallpapers.ui.theme.TextPrimary
import com.example.wallpapers.ui.theme.TextSecondary
import com.example.wallpapers.util.WallpaperActions
import com.example.wallpapers.util.WallpaperTarget
import kotlinx.coroutines.launch

@Composable
fun WallpaperDetailScreen(
    wallpaper: Wallpaper,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showChrome by remember { mutableStateOf(true) }
    var showClockPreview by remember { mutableStateOf(false) }
    var showSetDialog by remember { mutableStateOf(false) }
    var isBusy by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { showChrome = !showChrome }
    ) {
        Image(
            painter = painterResource(id = wallpaper.imageRes),
            contentDescription = wallpaper.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Optional lock screen clock preview
        AnimatedVisibility(
            visible = showClockPreview,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 68.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "الثلاثاء، 22 ديسمبر",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "09:41",
                    color = Color.White,
                    fontSize = 72.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-2).sp
                )
            }
        }

        // Top bar
        AnimatedVisibility(
            visible = showChrome,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassCircleButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "رجوع",
                    onClick = onBack
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassCircleButton(
                        icon = Icons.Rounded.Lock,
                        contentDescription = "معاينة شاشة القفل",
                        tint = if (showClockPreview) AccentPrimary else Color.White,
                        onClick = { showClockPreview = !showClockPreview }
                    )
                    GlassCircleButton(
                        icon = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "مفضلة",
                        tint = if (isFavorite) AccentFavorite else Color.White,
                        onClick = onToggleFavorite
                    )
                }
            }
        }

        // Bottom info + floating actions
        AnimatedVisibility(
            visible = showChrome,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.72f),
                                Color.Black.copy(alpha = 0.92f)
                            )
                        )
                    )
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "${wallpaper.category.labelAr} • ${wallpaper.resolution}",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = wallpaper.title,
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = wallpaper.subtitle,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassCircleButton(
                        icon = Icons.Rounded.Download,
                        contentDescription = "حفظ بالمعرض",
                        onClick = {
                            if (isBusy) return@GlassCircleButton
                            isBusy = true
                            scope.launch {
                                val res = WallpaperActions.saveToGallery(context, wallpaper)
                                isBusy = false
                                val msg = if (res.isSuccess) "تم حفظ الخلفية بالمعرض"
                                else "تعذّر الحفظ: ${res.exceptionOrNull()?.message}"
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        }
                    )

                    GlassCircleButton(
                        icon = Icons.Rounded.Share,
                        contentDescription = "مشاركة",
                        onClick = {
                            scope.launch {
                                WallpaperActions.shareWallpaper(context, wallpaper)
                            }
                        }
                    )

                    Button(
                        onClick = { showSetDialog = true },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Wallpaper,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = "تعيين كخلفية",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSetDialog) {
        AlertDialog(
            onDismissRequest = { showSetDialog = false },
            containerColor = SurfaceDark,
            title = {
                Text(
                    text = "تعيين الخلفية",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TargetOptionRow(
                        icon = Icons.Rounded.Home,
                        label = "الشاشة الرئيسية",
                        onClick = {
                            showSetDialog = false
                            isBusy = true
                            scope.launch {
                                val res = WallpaperActions.applyWallpaper(
                                    context,
                                    wallpaper,
                                    WallpaperTarget.HOME
                                )
                                isBusy = false
                                val msg = if (res.isSuccess) "تم تعيين خلفية الشاشة الرئيسية"
                                else "تعذّر التعيين: ${res.exceptionOrNull()?.message}"
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                    TargetOptionRow(
                        icon = Icons.Rounded.Lock,
                        label = "شاشة القفل",
                        onClick = {
                            showSetDialog = false
                            isBusy = true
                            scope.launch {
                                val res = WallpaperActions.applyWallpaper(
                                    context,
                                    wallpaper,
                                    WallpaperTarget.LOCK
                                )
                                isBusy = false
                                val msg = if (res.isSuccess) "تم تعيين خلفية شاشة القفل"
                                else "تعذّر التعيين: ${res.exceptionOrNull()?.message}"
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                    TargetOptionRow(
                        icon = Icons.Rounded.Smartphone,
                        label = "الشاشتين معاً",
                        onClick = {
                            showSetDialog = false
                            isBusy = true
                            scope.launch {
                                val res = WallpaperActions.applyWallpaper(
                                    context,
                                    wallpaper,
                                    WallpaperTarget.BOTH
                                )
                                isBusy = false
                                val msg = if (res.isSuccess) "تم تعيين الخلفية للشاشة الرئيسية والقفل"
                                else "تعذّر التعيين: ${res.exceptionOrNull()?.message}"
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showSetDialog = false }) {
                    Text(text = "إلغاء", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun GlassCircleButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color = Color.White,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(50.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.45f))
            .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun TargetOptionRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceElevated)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = AccentPrimary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            color = TextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
