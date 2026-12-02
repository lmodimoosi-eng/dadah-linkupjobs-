package com.example.ui.components

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.media.PhotoStorageHelper
import kotlinx.coroutines.launch
import java.io.File

private enum class CameraTarget {
    PROFILE_PHOTO,
    POST_PHOTOS
}

private enum class GalleryTarget {
    PROFILE_PHOTO,
    POST_PHOTOS
}

class PhotoPickerController(
    val launchProfileCamera: () -> Unit,
    val launchProfileGallery: () -> Unit,
    val launchPostCamera: () -> Unit,
    val launchPostGalleryMultiple: () -> Unit
)

@Composable
fun rememberPhotoPickerController(
    onProfilePhotoCaptured: (String) -> Unit,
    onPostPhotosAdded: (List<String>) -> Unit,
    onMessage: (String) -> Unit
): PhotoPickerController {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var pendingCameraTarget by remember { mutableStateOf<CameraTarget?>(null) }
    var pendingTempFile by remember { mutableStateOf<File?>(null) }
    var pendingGalleryTarget by remember { mutableStateOf<GalleryTarget?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val file = pendingTempFile
        val target = pendingCameraTarget
        pendingTempFile = null
        pendingCameraTarget = null
        if (success && file != null) {
            scope.launch {
                val persisted = PhotoStorageHelper.persistCameraFile(context, file)
                if (persisted != null) {
                    when (target) {
                        CameraTarget.PROFILE_PHOTO -> onProfilePhotoCaptured(persisted)
                        CameraTarget.POST_PHOTOS, null -> onPostPhotosAdded(listOf(persisted))
                    }
                } else {
                    onMessage("Could not save captured photo.")
                }
            }
        } else {
            file?.delete()
        }
    }

    fun startCameraCapture(target: CameraTarget) {
        runCatching {
            val (tempFile, uri) = PhotoStorageHelper.createCameraTempUri(context)
            pendingCameraTarget = target
            pendingTempFile = tempFile
            takePictureLauncher.launch(uri)
        }.onFailure {
            pendingTempFile = null
            pendingCameraTarget = null
            onMessage("Camera unavailable.")
        }
    }

    val galleryActivityLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val target = pendingGalleryTarget
        pendingGalleryTarget = null
        if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult

        val data = result.data ?: return@rememberLauncherForActivityResult
        val pickedUris = buildList<Uri> {
            data.clipData?.let { clip ->
                for (i in 0 until clip.itemCount) {
                    clip.getItemAt(i).uri?.let(::add)
                }
            }
            if (isEmpty()) {
                data.data?.let(::add)
            }
        }
        if (pickedUris.isEmpty()) return@rememberLauncherForActivityResult

        scope.launch {
            val persistedList = pickedUris.mapNotNull { PhotoStorageHelper.persistPhotoUri(context, it) }
            if (persistedList.isEmpty()) {
                onMessage("Could not load selected photo.")
                return@launch
            }
            when (target) {
                GalleryTarget.PROFILE_PHOTO -> onProfilePhotoCaptured(persistedList.first())
                GalleryTarget.POST_PHOTOS, null -> onPostPhotosAdded(persistedList)
            }
        }
    }

    fun openGalleryDirectly(target: GalleryTarget, allowMultiple: Boolean) {
        pendingGalleryTarget = target
        val directGalleryIntent = Intent(Intent.ACTION_PICK).apply {
            setDataAndType(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, "image/*")
            if (allowMultiple) {
                putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
            }
            putExtra(Intent.EXTRA_LOCAL_ONLY, true)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val launched = runCatching {
            galleryActivityLauncher.launch(directGalleryIntent)
        }.isSuccess

        if (!launched) {
            val fallbackIntent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "image/*"
                addCategory(Intent.CATEGORY_OPENABLE)
                if (allowMultiple) {
                    putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                }
                putExtra(Intent.EXTRA_LOCAL_ONLY, true)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            runCatching {
                galleryActivityLauncher.launch(fallbackIntent)
            }.onFailure {
                pendingGalleryTarget = null
                onMessage("Gallery unavailable.")
            }
        }
    }

    return remember {
        PhotoPickerController(
            launchProfileCamera = { startCameraCapture(CameraTarget.PROFILE_PHOTO) },
            launchProfileGallery = { openGalleryDirectly(GalleryTarget.PROFILE_PHOTO, allowMultiple = false) },
            launchPostCamera = { startCameraCapture(CameraTarget.POST_PHOTOS) },
            launchPostGalleryMultiple = { openGalleryDirectly(GalleryTarget.POST_PHOTOS, allowMultiple = true) }
        )
    }
}
