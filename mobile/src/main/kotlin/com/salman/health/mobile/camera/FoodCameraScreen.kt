package com.salman.health.mobile.camera

import android.Manifest
import android.content.pm.PackageManager
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.salman.health.shared.repository.FoodVisionEntry
import java.util.concurrent.Executor
import java.util.concurrent.Executors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodCameraScreen(
    viewModel: FoodVisionViewModel,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsState()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission(),
    ) { granted -> hasCameraPermission = granted }

    val imageCapture = remember { ImageCapture.Builder().build() }
    val cameraExecutor: Executor = remember { Executors.newSingleThreadExecutor() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Yemek Fotoğrafı") },
                navigationIcon = { TextButton(onClick = onClose) { Text("Kapat") } },
            )
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val state = uiState) {
                is FoodVisionUiState.Idle -> {
                    if (!hasCameraPermission) {
                        PermissionRequestContent { permissionLauncher.launch(Manifest.permission.CAMERA) }
                    } else {
                        Box(modifier = Modifier.weight(1f)) {
                            AndroidView(
                                modifier = Modifier.fillMaxSize(),
                                factory = { ctx ->
                                    val previewView = PreviewView(ctx)
                                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                                    cameraProviderFuture.addListener({
                                        val cameraProvider = cameraProviderFuture.get()
                                        val preview = Preview.Builder().build().also {
                                            it.surfaceProvider = previewView.surfaceProvider
                                        }
                                        cameraProvider.unbindAll()
                                        cameraProvider.bindToLifecycle(
                                            lifecycleOwner,
                                            CameraSelector.DEFAULT_BACK_CAMERA,
                                            preview,
                                            imageCapture,
                                        )
                                    }, ContextCompat.getMainExecutor(ctx))
                                    previewView
                                },
                            )
                        }
                        Button(
                            onClick = {
                                captureAndAnalyze(imageCapture, cameraExecutor, viewModel)
                            },
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                        ) {
                            Icon(Icons.Filled.Camera, contentDescription = null)
                            Text(" Fotoğraf Çek ve Analiz Et")
                        }
                    }
                }

                is FoodVisionUiState.Analyzing -> LoadingContent("Fotoğraf analiz ediliyor…")

                is FoodVisionUiState.Detected -> DetectedItemsContent(
                    entries = state.entries,
                    onSave = { entries -> viewModel.saveDetectedEntries(entries, mealSlot = "SNACK") },
                    onRetry = viewModel::reset,
                )

                is FoodVisionUiState.NotConfigured -> MessageContent(state.message, viewModel::reset)
                is FoodVisionUiState.Failed -> MessageContent("Analiz başarısız: ${state.message}", viewModel::reset)
                is FoodVisionUiState.Saved -> {
                    MessageContent("Öğün kaydedildi.", onClose)
                }
            }
        }
    }
}

private fun captureAndAnalyze(
    imageCapture: ImageCapture,
    executor: Executor,
    viewModel: FoodVisionViewModel,
) {
    imageCapture.takePicture(
        executor,
        object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
                val jpegBytes = image.toJpegByteArray()
                image.close()
                viewModel.analyzePhoto(jpegBytes)
            }

            override fun onError(exception: ImageCaptureException) {
                viewModel.analyzePhoto(ByteArray(0))
            }
        },
    )
}

private fun ImageProxy.toJpegByteArray(): ByteArray {
    val buffer = planes[0].buffer
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)
    return bytes
}

@Composable
private fun PermissionRequestContent(onRequestPermission: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Yemek fotoğrafı analizi için kamera izni gerekiyor.")
        Button(onClick = onRequestPermission, modifier = Modifier.padding(top = 16.dp)) {
            Text("İzin Ver")
        }
    }
}

@Composable
private fun LoadingContent(message: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator()
        Text(message, modifier = Modifier.padding(top = 16.dp))
    }
}

@Composable
private fun MessageContent(message: String, onAction: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(message, style = MaterialTheme.typography.bodyLarge)
        Button(onClick = onAction, modifier = Modifier.padding(top = 16.dp)) { Text("Tamam") }
    }
}

@Composable
private fun DetectedItemsContent(
    entries: List<FoodVisionEntry>,
    onSave: (List<FoodVisionEntry>) -> Unit,
    onRetry: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Tespit edilen besinler", style = MaterialTheme.typography.titleMedium)
        LazyColumn(modifier = Modifier.weight(1f).padding(top = 8.dp)) {
            items(entries) { entry ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(entry.name, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${entry.estimatedGrams.toInt()} g · ${(entry.caloriesPer100g * entry.estimatedGrams / 100).toInt()} kcal",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
        Button(onClick = { onSave(entries) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            Text("Öğüne Ekle")
        }
        TextButton(onClick = onRetry, modifier = Modifier.fillMaxWidth()) {
            Text("Tekrar Çek")
        }
    }
}
