package com.example.wallpapers.util

import android.app.WallpaperManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.wallpapers.model.Wallpaper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

enum class WallpaperTarget {
    HOME,
    LOCK,
    BOTH
}

object WallpaperActions {

    suspend fun applyWallpaper(
        context: Context,
        wallpaper: Wallpaper,
        target: WallpaperTarget
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = RemoteWallpaperLoader.loadBitmap(context, wallpaper)
                ?: error("تعذّر تحميل صورة الخلفية")
            val manager = WallpaperManager.getInstance(context)
            val flags = when (target) {
                WallpaperTarget.HOME -> WallpaperManager.FLAG_SYSTEM
                WallpaperTarget.LOCK -> WallpaperManager.FLAG_LOCK
                WallpaperTarget.BOTH -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
            }
            manager.setBitmap(bitmap, null, true, flags)
            if (wallpaper.imageRes != null) bitmap.recycle()
        }
    }

    suspend fun saveToGallery(
        context: Context,
        wallpaper: Wallpaper
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = RemoteWallpaperLoader.loadBitmap(context, wallpaper)
                ?: error("تعذّر تحميل صورة الخلفية")
            val fileName = "wallpaper_${wallpaper.id}_${System.currentTimeMillis()}.jpg"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    put(
                        MediaStore.Images.Media.RELATIVE_PATH,
                        "${Environment.DIRECTORY_PICTURES}/Wallpapers"
                    )
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val uri = context.contentResolver.insert(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    values
                ) ?: error("تعذّر إنشاء الملف في المعرض")

                context.contentResolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 96, out)
                } ?: error("تعذّر حفظ الصورة")

                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                context.contentResolver.update(uri, values, null, null)
            } else {
                @Suppress("DEPRECATION")
                val dir = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                    "Wallpapers"
                ).apply { mkdirs() }
                val file = File(dir, fileName)
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 96, out)
                }
            }
            if (wallpaper.imageRes != null) bitmap.recycle()
        }
    }

    suspend fun shareWallpaper(
        context: Context,
        wallpaper: Wallpaper
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = RemoteWallpaperLoader.loadBitmap(context, wallpaper)
                ?: error("تعذّر تحميل صورة الخلفية")
            val shareDir = File(context.cacheDir, "shared_wallpapers").apply { mkdirs() }
            val file = File(shareDir, "${wallpaper.id}.jpg")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
            }
            if (wallpaper.imageRes != null) bitmap.recycle()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, "خلفية «${wallpaper.title}» من تطبيق Wallpapers")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            withContext(Dispatchers.Main) {
                context.startActivity(Intent.createChooser(intent, "مشاركة الخلفية"))
            }
        }
    }
}
