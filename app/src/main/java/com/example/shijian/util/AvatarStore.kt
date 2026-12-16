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

    // 头像最长边 512,太大了占地方
    private const val MAX_SIDE = 512

    fun fileFor(context: Context, userId: Int): File {
        return File(context.filesDir, "avatar_$userId.jpg")
    }

    fun save(context: Context, userId: Int, uri: Uri): Boolean {
        return try {
            val bitmap = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it)
            } ?: return false

            // 照片方向可能不对,先转正
            val fixed = fixRotation(context, uri, bitmap)
            val scaled = scale(fixed)

            FileOutputStream(fileFor(context, userId)).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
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

    // 有些照片是竖着拍的,方向记在文件里,要转一下
    private fun fixRotation(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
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

        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        if (degrees == 0f) {
            return bitmap
        }

        val matrix = Matrix()
        matrix.setRotate(degrees)
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    // 缩到 512 以内
    private fun scale(bitmap: Bitmap): Bitmap {
        val max = maxOf(bitmap.width, bitmap.height)
        if (max <= MAX_SIDE) {
            return bitmap
        }
        val ratio = MAX_SIDE.toFloat() / max
        return Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * ratio).toInt(),
            (bitmap.height * ratio).toInt(),
            true
        )
    }
}
