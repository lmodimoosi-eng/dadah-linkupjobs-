package com.example.media

import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.util.UUID

object PhotoStorageHelper {

    private const val PHOTOS_DIR = "dadah_photos"
    private const val CAMERA_TEMP_DIR = "camera_temp"

    fun createCameraTempUri(context: Context): Pair<File, Uri> {
        val tempDir = File(context.cacheDir, CAMERA_TEMP_DIR).apply { mkdirs() }
        val tempFile = File(tempDir, "capture_${System.currentTimeMillis()}_${UUID.randomUUID()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile
        )
        return tempFile to uri
    }

    suspend fun persistPhotoUri(context: Context, sourceUri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val destDir = File(context.filesDir, PHOTOS_DIR).apply { mkdirs() }
            val destFile = File(destDir, "img_${System.currentTimeMillis()}_${UUID.randomUUID()}.jpg")
            openStreamForUri(context, sourceUri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null

            if (destFile.length() <= 0L) {
                destFile.delete()
                null
            } else {
                Uri.fromFile(destFile).toString()
            }
        }.getOrNull()
    }

    suspend fun persistCameraFile(context: Context, tempFile: File): String? = withContext(Dispatchers.IO) {
        runCatching {
            if (!tempFile.exists() || tempFile.length() <= 0L) return@withContext null
            val destDir = File(context.filesDir, PHOTOS_DIR).apply { mkdirs() }
            val destFile = File(destDir, "cam_${System.currentTimeMillis()}_${UUID.randomUUID()}.jpg")
            tempFile.copyTo(destFile, overwrite = true)
            tempFile.delete()
            Uri.fromFile(destFile).toString()
        }.getOrNull()
    }

    suspend fun savePhotoToPhone(context: Context, photoUriString: String): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val sourceUri = Uri.parse(photoUriString)
                val fileName = "DADAH_${System.currentTimeMillis()}.jpg"

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val resolver = context.contentResolver
                    val contentValues = ContentValues().apply {
                        put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                        put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                        put(
                            MediaStore.MediaColumns.RELATIVE_PATH,
                            "${Environment.DIRECTORY_PICTURES}/DADAH LinkupJobs"
                        )
                        put(MediaStore.MediaColumns.IS_PENDING, 1)
                    }
                    val targetUri = resolver.insert(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                        contentValues
                    ) ?: error("Could not create MediaStore entry.")

                    try {
                        openStreamForUri(context, sourceUri)?.use { input ->
                            resolver.openOutputStream(targetUri)?.use { output ->
                                input.copyTo(output)
                            } ?: error("Could not open MediaStore output stream.")
                        } ?: error("Could not read source photo.")

                        contentValues.clear()
                        contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                        resolver.update(targetUri, contentValues, null, null)
                    } catch (t: Throwable) {
                        resolver.delete(targetUri, null, null)
                        throw t
                    }
                    "Photo downloaded to Pictures/DADAH LinkupJobs"
                } else {
                    val picturesDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
                        ?: File(context.filesDir, "downloads")
                    val folder = File(picturesDir, "DADAH LinkupJobs").apply { mkdirs() }
                    val outFile = File(folder, fileName)
                    openStreamForUri(context, sourceUri)?.use { input ->
                        FileOutputStream(outFile).use { output ->
                            input.copyTo(output)
                        }
                    } ?: error("Could not read source photo.")
                    MediaScannerConnection.scanFile(
                        context,
                        arrayOf(outFile.absolutePath),
                        arrayOf("image/jpeg"),
                        null
                    )
                    "Photo downloaded to ${outFile.name}"
                }
            }
        }

    private fun openStreamForUri(context: Context, uri: Uri): InputStream? {
        return when (uri.scheme) {
            "file" -> uri.path?.let { FileInputStream(File(it)) }
            else -> context.contentResolver.openInputStream(uri)
        }
    }
}
