package com.pixelboxlite

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlin.math.max

/**
 * Decodifica imágenes grandes en una resolución de trabajo limitada.
 * Evita cargar fotos de cámara de decenas de megapíxeles completas en RAM.
 */
internal fun decodePixelboxBitmap(
    context: Context,
    uri: Uri,
    maxDimension: Int = 2048,
    maxPixels: Long = 4_194_304L
): Bitmap? {
    require(maxDimension in 256..4096)
    require(maxPixels in 65_536L..16_777_216L)
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, bounds)
    } ?: return null
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    var sample = 1
    while (true) {
        val width = bounds.outWidth.toLong() / sample
        val height = bounds.outHeight.toLong() / sample
        if (width <= maxDimension && height <= maxDimension && width * height <= maxPixels) break
        if (sample > (1 shl 29)) return null
        sample *= 2
    }

    val options = BitmapFactory.Options().apply {
        inSampleSize = sample
        inPreferredConfig = Bitmap.Config.ARGB_8888
        inDither = true
    }
    return context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, options)
    }
}
