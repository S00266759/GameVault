package com.example.gamevault.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.gamevault.data.Game
import java.io.File

@Composable
fun CameraScreen(
    games: List<Game>,
    initialGameId: Int? = null,
    onSavePhoto: (Game, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var capturedPath by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var selectedGameId by rememberSaveable {
        mutableStateOf(initialGameId)
    }

    var errorMessage by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var cameraReady by remember {
        mutableStateOf(false)
    }

    var capturing by remember {
        mutableStateOf(false)
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            hasPermission = granted
        }

    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(
                ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY
            )
            .build()
    }

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) {
            permissionLauncher.launch(
                Manifest.permission.CAMERA
            )
        }
    }

    if (hasPermission && capturedPath == null) {
        DisposableEffect(lifecycleOwner) {

            val cameraProviderFuture =
                ProcessCameraProvider.getInstance(context)

            var disposed = false
            cameraReady = false

            val executor =
                ContextCompat.getMainExecutor(context)

            cameraProviderFuture.addListener({
                if (!disposed) {
                    try {
                        val cameraProvider =
                            cameraProviderFuture.get()

                        val preview = Preview.Builder()
                            .build()
                            .also {
                                it.setSurfaceProvider(
                                    previewView.surfaceProvider
                                )
                            }

                        cameraProvider.unbindAll()

                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview,
                            imageCapture
                        )

                        cameraReady = true

                    } catch (e: Exception) {
                        errorMessage =
                            "Unable to start camera: ${e.message}"
                    }
                }
            }, executor)

            onDispose {
                disposed = true
                cameraReady = false

                if (cameraProviderFuture.isDone) {
                    runCatching {
                        cameraProviderFuture.get().unbindAll()
                    }
                }
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        val landscape = maxWidth > maxHeight

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Go back"
                    )
                }

                Text(
                    if (capturedPath == null) {
                        "Camera"
                    } else {
                        "Review photo"
                    },
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            errorMessage?.let { message ->
                Text(
                    message,
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (!hasPermission) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        Icons.Default.NoPhotography,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp)
                    )

                    Text(
                        "Camera permission required",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        "Allow camera access to photograph " +
                                "games in your collection."
                    )

                    Button(
                        onClick = {
                            permissionLauncher.launch(
                                Manifest.permission.CAMERA
                            )
                        }
                    ) {
                        Text("Grant permission")
                    }

                    TextButton(onClick = onBack) {
                        Text("Go back")
                    }
                }

            } else if (capturedPath == null) {

                Text("Capture a photo of your game.")

                AndroidView(
                    factory = { previewView },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(
                            if (landscape) 160.dp else 360.dp
                        )
                )

                Button(
                    enabled = cameraReady && !capturing,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        capturing = true
                        errorMessage = null

                        val photoDirectory = File(
                            context.filesDir,
                            "game_photos"
                        )

                        photoDirectory.mkdirs()

                        val photoFile = File(
                            photoDirectory,
                            "game_${System.currentTimeMillis()}.jpg"
                        )

                        previewView.display?.let {
                            imageCapture.targetRotation =
                                it.rotation
                        }

                        val outputOptions =
                            ImageCapture.OutputFileOptions
                                .Builder(photoFile)
                                .build()

                        imageCapture.takePicture(
                            outputOptions,
                            ContextCompat.getMainExecutor(context),
                            object :
                                ImageCapture.OnImageSavedCallback {

                                override fun onImageSaved(
                                    output:
                                    ImageCapture.OutputFileResults
                                ) {
                                    capturing = false
                                    capturedPath =
                                        photoFile.absolutePath
                                }

                                override fun onError(
                                    exception: ImageCaptureException
                                ) {
                                    capturing = false
                                    photoFile.delete()

                                    errorMessage =
                                        "Capture failed: " +
                                                exception.message
                                }
                            }
                        )
                    }
                ) {
                    Icon(
                        Icons.Default.CameraAlt,
                        contentDescription = null
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        if (capturing) {
                            "Capturing..."
                        } else {
                            "Capture photo"
                        }
                    )
                }

            } else {

                val bitmap = remember(capturedPath) {
                    loadCorrectedPhoto(capturedPath)
                }

                bitmap?.let {
                    Image(
                        bitmap = it,
                        contentDescription = "Captured game photo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(
                                if (landscape) 160.dp else 300.dp
                            )
                    )
                }

                Text(
                    "Attach photo to a game",
                    style = MaterialTheme.typography.titleMedium
                )

                if (games.isEmpty()) {
                    Text(
                        "Add a game to your library before " +
                                "saving a photo."
                    )
                } else {

                    var gameMenuExpanded by remember {
                        mutableStateOf(false)
                    }

                    val selectedGame = games.find {
                        it.id == selectedGameId
                    }

                    Box {
                        OutlinedButton(
                            onClick = {
                                gameMenuExpanded = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                selectedGame?.title
                                    ?: "Select a game",
                                modifier = Modifier.weight(1f)
                            )

                            Icon(
                                Icons.Default.ArrowDropDown,
                                contentDescription = null
                            )
                        }

                        DropdownMenu(
                            expanded = gameMenuExpanded,
                            onDismissRequest = {
                                gameMenuExpanded = false
                            }
                        ) {
                            games.forEach { game ->
                                DropdownMenuItem(
                                    text = {
                                        Text(game.title)
                                    },
                                    onClick = {
                                        selectedGameId = game.id
                                        gameMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Button(
                        enabled = selectedGame != null,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val path = capturedPath

                            if (
                                selectedGame != null &&
                                path != null
                            ) {
                                onSavePhoto(selectedGame, path)
                            }
                        }
                    ) {
                        Text("Save photo")
                    }
                }

                OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        capturedPath?.let {
                            File(it).delete()
                        }

                        capturedPath = null
                        errorMessage = null
                    }
                ) {
                    Text("Retake photo")
                }
            }
        }
    }
}
