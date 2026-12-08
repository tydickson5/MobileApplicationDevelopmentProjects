package edu.virginia.cs4720.caravyn.Post.Views

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import edu.virginia.cs4720.caravyn.Post.CreatePostViewModel
import edu.virginia.cs4720.caravyn.location.fetchLocation
import edu.virginia.cs4720.caravyn.location.hasLocationPermission
import java.io.File

@Composable
private fun CameraCapture(onPhoto: (File) -> Unit, onClose: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val controller = remember {
        LifecycleCameraController(context).apply {
            setEnabledUseCases(CameraController.IMAGE_CAPTURE)
        }
    }
    LaunchedEffect(Unit) { controller.bindToLifecycle(lifecycleOwner) }

    Box(Modifier.fillMaxSize()) {
        //build camera screen
        AndroidView(
            factory = {
                PreviewView(it).apply {
                    this.controller = controller
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        TextButton(
            onClick = onClose,
            modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
        ) { Text("Cancel") }

        Button(
            onClick = {
                val dir = File(context.cacheDir, "photos").apply { mkdirs() }
                val file = File.createTempFile("post_", ".jpg", dir)
                controller.takePicture(
                    ImageCapture.OutputFileOptions.Builder(file).build(),
                    ContextCompat.getMainExecutor(context),
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                            onPhoto(file)
                        }
                        override fun onError(e: ImageCaptureException) {
                            Log.e("Camera", "Capture failed", e)
                        }
                    }
                )
            },
            modifier = Modifier.align(Alignment.BottomCenter).padding(32.dp),
            shape = RoundedCornerShape(8.dp)
        ) { Text("Take photo") }
    }
}

@Composable
fun CreatePostScreen(
    onPosted: () -> Unit,
    onDenied: () -> Unit,
    vm: CreatePostViewModel = viewModel()
) {
    val context = LocalContext.current

    // Saved across recreation. A file path is small, unlike a Bitmap
    var photoPath by rememberSaveable { mutableStateOf<String?>(null) }
    var showCamera by rememberSaveable { mutableStateOf(false) }
    var caption by rememberSaveable { mutableStateOf("") }

    var error by remember { mutableStateOf<String?>(null) }
    var location by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var locationFailed by remember { mutableStateOf(false) }
    var locationDenied by remember { mutableStateOf(false) }

    val posting by vm.posting.collectAsStateWithLifecycle()

    val cameraPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> showCamera = granted }

    fun openCamera() {
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.CAMERA
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        if (granted) showCamera = true else cameraPermission.launch(Manifest.permission.CAMERA)
    }

    LaunchedEffect(Unit) {
        if (hasLocationPermission(context)) {
            locationDenied = false
            fetchLocation(context) { result ->
                location = result
                locationFailed = result == null
            }
            if (photoPath == null) openCamera()
        } else {
            locationDenied = true
        }
    }

    if (showCamera) {
        CameraCapture(
            onPhoto = { file ->
                photoPath = file.absolutePath
                showCamera = false
            },
            onClose = { showCamera = false }
        )
        return
    }

    Box(Modifier.fillMaxSize()) {
        val path = photoPath

        if (locationDenied) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Location permission is needed to post.", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", context.packageName, null)
                            )
                        )
                    },
                    shape = RoundedCornerShape(8.dp)
                ) { Text("Open settings") }
                TextButton(onClick = onDenied) { Text("Back to map") }
            }
        } else if (path == null) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Take a picture to create your post.")
                Button(onClick = { openCamera() }, shape = RoundedCornerShape(8.dp)) {
                    Text("Open camera")
                }
                TextButton(onClick = onDenied) { Text("Back to map") }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().imePadding().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AsyncImage(
                    model = File(path),
                    contentDescription = "Captured post image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                )

                TextField(
                    value = caption,
                    onValueChange = { caption = it },
                    label = { Text("Caption") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    when {
                        location != null -> "Location ready"
                        locationFailed -> "Couldn't get location"
                        else -> "Getting location..."
                    }
                )

                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { openCamera() },
                        enabled = !posting,
                        shape = RoundedCornerShape(8.dp)
                    ) { Text("Retake") }

                    Button(
                        enabled = !posting && location != null,
                        shape = RoundedCornerShape(8.dp),
                        onClick = {
                            val loc = location ?: return@Button
                            error = null
                            vm.createPost(
                                photoUri = Uri.fromFile(File(path)),
                                caption = caption.trim(),
                                latitude = loc.first,
                                longitude = loc.second,
                                groupId = "6ce9c8f8-2ff2-4f12-8f74-19671fcfb265",
                                state = "friends"
                            ) { success ->
                                if (success) {
                                    photoPath = null
                                    caption = ""
                                    onPosted()
                                } else {
                                    error = "Couldn't post. Try again."
                                }
                            }
                        }
                    ) { Text(if (posting) "Posting..." else "Post") }
                }
            }
        }
    }
}