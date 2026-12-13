package com.example.shijian.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

object AvatarStore {

    private const val MAX_SIDE = 512

    fun fileFor(context: Context, userId: Int): File {
        return File(context.filesDir, "avatar_$userId.jpg")
    }

    fun save(context: Context, userId: Int, uri: Uri): Boolean {
        return try {
            // 先量一下图片多大,不读进内存
            val bounds = BitmapFactory.Options()
            bounds.inJustDecodeBounds = true
            val firstStream = context.contentResolver.openInputStream(uri)
            if (firstStream == null) {
                return false
            }
            BitmapFactory.decodeStream(firstStream, null, bounds)
            firstStream.close()
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return false
            }

            // 再按比例读出来,大图直接读会卡
            val options = BitmapFactory.Options()
            options.inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight)
            val secondStream = context.contentResolver.openInputStream(uri)
            if (secondStream == null) {
                return false
            }
            val decoded = BitmapFactory.decodeStream(secondStream, null, options)
            secondStream.close()
            if (decoded == null) {
                return false
            }

            // 照片方向可能不对,按文件里的标记转一下
            val upright = applyExifOrientation(context, uri, decoded)
            if (upright !== decoded) {
                decoded.recycle()
            }

            // 缩到 512 以内再存
            val scale = MAX_SIDE.toFloat() / maxOf(upright.width, upright.height)
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    upright,
                    (upright.width * scale).toInt().coerceAtLeast(1),
                    (upright.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                upright
            }

            FileOutputStream(fileFor(context, userId)).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            if (scaled !== upright) {
                upright.recycle()
            }
            scaled.recycle()
            true
        } catch (e: Exception) {
            false
        }
    }

    fun load(context: Context, userId: Int): Bitmap? {
        val file = fileFor(context, userId)
        if (!file.exists()) {
            return null
        }
        return try {
            BitmapFactory.decodeFile(file.absolutePath)
        } catch (e: Exception) {
            null
        }
    }

    private fun applyExifOrientation(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
        var orientation = ExifInterface.ORIENTATION_NORMAL
        try {
            val stream = context.contentResolver.openInputStream(uri)
            if (stream != null) {
                orientation = ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
                stream.close()
            }
        } catch (e: Exception) {
            orientation = ExifInterface.ORIENTATION_NORMAL
        }
        if (orientation == ExifInterface.ORIENTATION_NORMAL) {
            return bitmap
        }

        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.setScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.setRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.setRotate(-90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(-90f)
            else -> return bitmap
        }

        return try {
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        } catch (e: Exception) {
            bitmap
        }
    }

    private fun sampleSize(width: Int, height: Int): Int {
        var sample = 1
        while (width / (sample * 2) >= MAX_SIDE && height / (sample * 2) >= MAX_SIDE) {
            sample *= 2
        }
        return sample
    }
}
