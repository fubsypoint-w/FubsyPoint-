package com.example.data.cache

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import coil.Coil
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Configures Coil with a bounded memory & disk cache optimized for low-end Android phones and tablets.
 */
object ImageCacheConfig {
    @Volatile
    private var configured = false

    fun ensureConfigured(context: Context) {
        if (configured) return
        synchronized(this) {
            if (configured) return
            val appCtx = context.applicationContext
            val loader = ImageLoader.Builder(appCtx)
                .memoryCache {
                    MemoryCache.Builder(appCtx)
                        .maxSizePercent(0.20)
                        .build()
                }
                .diskCache {
                    DiskCache.Builder()
                        .directory(appCtx.cacheDir.resolve("fubsy_image_cache"))
                        .maxSizeBytes(50L * 1024L * 1024L) // 50 MB bounded disk cache
                        .build()
                }
                .crossfade(true)
                .respectCacheHeaders(false)
                .build()
            Coil.setImageLoader(loader)
            configured = true
        }
    }
}

data class CompressedImageResult(
    val bitmap: Bitmap,
    val jpegBytes: ByteArray,
    val width: Int,
    val height: Int,
)

/**
 * Client-side Bitmap downscaling & JPEG compression for fast AI OCR, AI Photo Enhancement,
 * official upload prep, and OOM prevention on low-end Android devices.
 */
object ImageOptimizer {

    fun decodeAndOptimize(
        context: Context,
        uri: Uri,
        maxDimensionPx: Int = 1280,
        maxBytes: Int = 850_000,
    ): Result<CompressedImageResult> = runCatching {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        } ?: error("Unable to open selected image.")

        val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxDimensionPx)
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: error("Unable to decode image.")

        val compressed = optimizeBitmap(decoded, maxDimensionPx, maxBytes)
        if (compressed.bitmap !== decoded) {
            decoded.recycle()
        }
        compressed
    }

    fun optimizeBitmap(
        source: Bitmap,
        maxDimensionPx: Int = 1280,
        maxBytes: Int = 850_000,
    ): CompressedImageResult {
        val safeMax = maxDimensionPx.coerceIn(64, 4096)
        val maxSide = max(source.width, source.height)
        val scaled = if (maxSide > safeMax && maxSide > 0) {
            val ratio = safeMax.toFloat() / maxSide.toFloat()
            val targetW = (source.width * ratio).roundToInt().coerceAtLeast(1)
            val targetH = (source.height * ratio).roundToInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(source, targetW, targetH, true)
        } else {
            source
        }

        var quality = 90
        var bytes = compressJpeg(scaled, quality)
        while (bytes.size > maxBytes && quality > 35) {
            quality -= 10
            bytes = compressJpeg(scaled, quality)
        }

        return CompressedImageResult(
            bitmap = scaled,
            jpegBytes = bytes,
            width = scaled.width,
            height = scaled.height,
        )
    }

    private fun compressJpeg(bitmap: Bitmap, quality: Int): ByteArray {
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
        return out.toByteArray()
    }

    fun calculateInSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var inSampleSize = 1
        if (width <= 0 || height <= 0 || maxDim <= 0) return 1
        while ((width / inSampleSize) > maxDim * 2 || (height / inSampleSize) > maxDim * 2) {
            inSampleSize *= 2
        }
        return inSampleSize
    }
}
