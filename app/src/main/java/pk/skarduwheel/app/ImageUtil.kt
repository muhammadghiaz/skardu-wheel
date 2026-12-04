package pk.skarduwheel.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import java.io.ByteArrayOutputStream
import java.io.IOException
import kotlin.math.max
import kotlin.math.min

/**
 * Shrinks a phone photo (often 4-12 MB) before upload, so posting works on slow connections
 * and buyers download small images. Produces a ~1280px photo and a ~480px thumbnail for the list.
 */
object ImageUtil {
    private const val FULL_SIZE = 1280
    private const val THUMB_SIZE = 480

    fun prepare(context: Context, uri: Uri): Pair<ByteArray, ByteArray> {
        val full = try {
            loadScaled(context, uri, FULL_SIZE)
        } catch (e: OutOfMemoryError) {
            throw IOException("This photo is too large. Please choose another one.")
        }
        val thumbScale = THUMB_SIZE.toFloat() / max(full.width, full.height)
        val thumb = if (thumbScale < 1f) {
            Bitmap.createScaledBitmap(
                full,
                (full.width * thumbScale).toInt().coerceAtLeast(1),
                (full.height * thumbScale).toInt().coerceAtLeast(1),
                true,
            )
        } else full
        return toJpeg(full, 75) to toJpeg(thumb, 70)
    }

    private fun loadScaled(context: Context, uri: Uri, maxDim: Int): Bitmap {
        val resolver = context.contentResolver

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            throw IOException("Could not read this photo. Please choose another one.")
        }

        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxDim) sample *= 2

        val decoded = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: throw IOException("Could not read this photo. Please choose another one.")

        val orientation = try {
            resolver.openInputStream(uri)?.use {
                ExifInterface(it).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL,
                )
            } ?: ExifInterface.ORIENTATION_NORMAL
        } catch (e: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }
        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }

        val scale = min(1f, maxDim.toFloat() / max(decoded.width, decoded.height))
        if (scale >= 1f && degrees == 0f) return decoded

        val matrix = Matrix()
        if (scale < 1f) matrix.postScale(scale, scale)
        if (degrees != 0f) matrix.postRotate(degrees)
        return Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
    }

    private fun toJpeg(bitmap: Bitmap, quality: Int): ByteArray {
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
        return out.toByteArray()
    }
}
