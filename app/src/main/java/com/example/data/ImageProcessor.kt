package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.media.ExifInterface
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object ImageProcessor {

    fun createTempCameraUri(context: Context): Pair<Uri, File> {
        val dir = File(context.cacheDir, "camera").apply { mkdirs() }
        val file = File(dir, "capture_${System.currentTimeMillis()}.jpg")
        val uri = androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return uri to file
    }

    /**
     * Decodes a source Uri (camera file or photo picker), corrects EXIF orientation,
     * crops a centered square focused on face/torso (slightly biased toward upper-center),
     * scales to 512x512, applies the chosen editorial filter, and returns the saved file path.
     */
    suspend fun processAndSaveFighterPhoto(
        context: Context,
        sourceUri: Uri,
        filterMode: String
    ): String? = withContext(Dispatchers.IO) {
        runCatching {
            val decoded = decodeSampledBitmap(context, sourceUri, 1024, 1024) ?: return@withContext null
            val oriented = applyExifOrientation(context, sourceUri, decoded)
            val squareCropped = cropSquareTorsoCentered(oriented, 512)
            val filtered = applyFilter(squareCropped, filterMode)

            val outDir = File(context.filesDir, "fighters").apply { mkdirs() }
            val outFile = File(outDir, "fighter_${UUID.randomUUID()}.jpg")
            FileOutputStream(outFile).use { fos ->
                filtered.compress(Bitmap.CompressFormat.JPEG, 90, fos)
            }

            if (oriented != decoded) decoded.recycle()
            if (squareCropped != oriented) oriented.recycle()
            if (filtered != squareCropped) squareCropped.recycle()
            filtered.recycle()

            outFile.absolutePath
        }.getOrNull()
    }

    suspend fun reprocessExistingFile(
        context: Context,
        rawSourceUri: Uri,
        filterMode: String
    ): String? = processAndSaveFighterPhoto(context, rawSourceUri, filterMode)

    private fun decodeSampledBitmap(
        context: Context,
        uri: Uri,
        reqWidth: Int,
        reqHeight: Int
    ): Bitmap? {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, options)
        }
        var inSampleSize = 1
        val (height, width) = options.outHeight to options.outWidth
        if (height > reqHeight || width > reqWidth) {
            val halfH = height / 2
            val halfW = width / 2
            while ((halfH / inSampleSize) >= reqHeight && (halfW / inSampleSize) >= reqWidth) {
                inSampleSize *= 2
            }
        }
        val decodeOpts = BitmapFactory.Options().apply { this.inSampleSize = inSampleSize }
        return context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        }
    }

    private fun applyExifOrientation(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
        val orientation = context.contentResolver.openInputStream(uri)?.use { stream ->
            ExifInterface(stream).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        } ?: ExifInterface.ORIENTATION_NORMAL

        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    private fun cropSquareTorsoCentered(src: Bitmap, targetSize: Int): Bitmap {
        val w = src.width
        val h = src.height
        val size = minOf(w, h)
        val x = (w - size) / 2
        // Bias vertical crop slightly higher (35% from top of excess) to keep head/torso framed
        val y = if (h > size) ((h - size) * 0.32f).toInt() else 0
        val cropped = Bitmap.createBitmap(src, x, y, size, size)
        return if (size != targetSize) {
            Bitmap.createScaledBitmap(cropped, targetSize, targetSize, true).also {
                if (it != cropped) cropped.recycle()
            }
        } else {
            cropped
        }
    }

    private fun applyFilter(src: Bitmap, filterMode: String): Bitmap {
        val out = Bitmap.createBitmap(src.width, src.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val cm = ColorMatrix()

        if (filterMode == DomainUtils.FILTER_BW_EDITORIAL) {
            // Desaturate + high contrast Nike/AND1 editorial punch
            val gray = ColorMatrix().apply { setSaturation(0f) }
            val contrast = 1.38f
            val translate = (-0.5f * contrast + 0.5f) * 255f - 8f
            val contrastMatrix = ColorMatrix(
                floatArrayOf(
                    contrast, 0f, 0f, 0f, translate,
                    0f, contrast, 0f, 0f, translate,
                    0f, 0f, contrast, 0f, translate,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            cm.postConcat(gray)
            cm.postConcat(contrastMatrix)
        } else {
            // Color Nitido: crisp contrast + subtle vibrance boost
            val sat = ColorMatrix().apply { setSaturation(1.14f) }
            val contrast = 1.12f
            val translate = (-0.5f * contrast + 0.5f) * 255f
            val contrastMatrix = ColorMatrix(
                floatArrayOf(
                    contrast, 0f, 0f, 0f, translate,
                    0f, contrast, 0f, 0f, translate,
                    0f, 0f, contrast, 0f, translate,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            cm.postConcat(sat)
            cm.postConcat(contrastMatrix)
        }

        paint.colorFilter = ColorMatrixColorFilter(cm)
        canvas.drawBitmap(src, 0f, 0f, paint)
        return out
    }
}
