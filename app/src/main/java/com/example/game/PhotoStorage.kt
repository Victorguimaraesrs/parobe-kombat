package com.example.game

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.max

object PhotoStorage {
    private val bitmapCache = ConcurrentHashMap<String, Bitmap>()

    suspend fun importAndSavePhoto(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "fighters").apply { mkdirs() }
            val outFile = File(dir, "fighter_${UUID.randomUUID()}.jpg")

            val orientation = context.contentResolver.openInputStream(uri)?.use { stream ->
                runCatching {
                    ExifInterface(stream).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
            } ?: ExifInterface.ORIENTATION_NORMAL

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null

            val maxDim = 512
            var sampleSize = 1
            while (max(bounds.outWidth, bounds.outHeight) / sampleSize > maxDim * 2) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return@runCatching null

            val rotation = when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }

            val scale = (maxDim.toFloat() / max(raw.width, raw.height).toFloat()).coerceAtMost(1f)
            val matrix = Matrix().apply {
                if (scale < 1f) postScale(scale, scale)
                if (rotation != 0f) postRotate(rotation)
            }
            val finalBitmap = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
            if (finalBitmap !== raw) raw.recycle()

            FileOutputStream(outFile).use { out ->
                finalBitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
            }
            bitmapCache[outFile.absolutePath] = finalBitmap
            outFile.absolutePath
        }.getOrNull()
    }

    fun loadCachedBitmap(path: String?): Bitmap? {
        if (path.isNullOrBlank()) return null
        bitmapCache[path]?.let { if (!it.isRecycled) return it }
        if (path.startsWith("res:")) return null
        val file = File(path)
        if (!file.exists()) return null
        val decoded = runCatching { BitmapFactory.decodeFile(path) }.getOrNull() ?: return null
        bitmapCache[path] = decoded
        return decoded
    }

    fun preloadBundledResources(context: Context, resMap: Map<String, Int>) {
        resMap.forEach { (key, resId) ->
            if (bitmapCache[key]?.isRecycled != false) {
                runCatching { BitmapFactory.decodeResource(context.resources, resId) }
                    .getOrNull()
                    ?.let { bitmapCache[key] = it }
            }
        }
    }

    suspend fun preloadPaths(paths: List<String?>) = withContext(Dispatchers.IO) {
        paths.filterNotNull().distinct().forEach { loadCachedBitmap(it) }
    }
}
