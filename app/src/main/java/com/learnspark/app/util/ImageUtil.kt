package com.learnspark.app.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream

object ImageUtil {

    /**
     * Loads [uri] from the content resolver, downsizes it to at most ~1024px on
     * the long edge, JPEG-compresses it, and returns an OpenAI-vision compatible
     * `data:image/jpeg;base64,...` data URI.
     *
     * Returns null on any failure (callers should treat that as "no image").
     */
    fun uriToDataUri(context: Context, uri: Uri, maxEdge: Int = 1024, quality: Int = 80): String? {
        return runCatching {
            val resolver = context.contentResolver

            // 1) Read bounds only
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                ?: return null

            // 2) Compute sample size
            var sample = 1
            var w = bounds.outWidth
            var h = bounds.outHeight
            while (maxOf(w, h) / sample > maxEdge) sample *= 2

            // 3) Decode downsampled
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            val bmp = resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            } ?: return null

            // 4) Compress to JPEG
            val out = ByteArrayOutputStream()
            bmp.compress(Bitmap.CompressFormat.JPEG, quality, out)
            bmp.recycle()

            val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            "data:image/jpeg;base64,$b64"
        }.getOrNull()
    }
}
