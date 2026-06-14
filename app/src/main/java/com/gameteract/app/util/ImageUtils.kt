package com.gameteract.app.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

object ImageUtils {

    /**
     * Compresses an image from a URI and saves it to a temporary file.
     * Returns the URI of the compressed file.
     */
    fun compressImage(context: Context, uri: Uri, maxWidth: Int = 1080, maxHeight: Int = 1080, quality: Int = 80): Uri? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val options = BitmapFactory.Options()
            options.inJustDecodeBounds = true
            BitmapFactory.decodeStream(inputStream, null, options)
            inputStream.close()

            // Calculate inSampleSize
            var inSampleSize = 1
            if (options.outHeight > maxHeight || options.outWidth > maxWidth) {
                val halfHeight: Int = options.outHeight / 2
                val halfWidth: Int = options.outWidth / 2
                while (halfHeight / inSampleSize >= maxHeight && halfWidth / inSampleSize >= maxWidth) {
                    inSampleSize *= 2
                }
            }

            // Decode bitmap with inSampleSize set
            val optionsDecode = BitmapFactory.Options()
            optionsDecode.inSampleSize = inSampleSize
            val inputStream2 = context.contentResolver.openInputStream(uri) ?: return null
            val bitmap = BitmapFactory.decodeStream(inputStream2, null, optionsDecode)
            inputStream2.close()

            if (bitmap == null) return null

            // Write to a temp file
            val tempFile = File(context.cacheDir, "compressed_avatar_${System.currentTimeMillis()}.jpg")
            val fos = FileOutputStream(tempFile)
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, fos)
            fos.flush()
            fos.close()

            Uri.fromFile(tempFile)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
