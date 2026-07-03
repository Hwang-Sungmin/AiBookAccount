package com.sungmin.ai.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import java.io.InputStream

object ImageUtils {

    fun cropBitmap(bitmap: Bitmap, xPct: Float, yPct: Float, widthPct: Float, heightPct: Float): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        
        val x = (width * xPct).toInt()
        val y = (height * yPct).toInt()
        val w = (width * widthPct).toInt()
        val h = (height * heightPct).toInt()
        
        return Bitmap.createBitmap(bitmap, x, y, w, h)
    }

    fun decodeAndFixRotation(inputStream: InputStream): Bitmap? {
        val bytes = inputStream.readBytes()
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
        
        val exif = ExifInterface(bytes.inputStream())
        val orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            else -> return bitmap
        }
        
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
}
