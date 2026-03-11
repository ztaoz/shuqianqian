package com.qianqian.counter.ui.screen.camera

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import coil.compose.rememberAsyncImagePainter
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executor

@Composable
fun CameraScreen(
    onBack: () -> Unit,
    onPhotoConfirmed: (String) -> Unit,
) {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasPermission = granted
    }
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri ->
        uri?.let { selectedUri ->
            val imagePath = context.copyUriToImageFile(selectedUri)
            if (imagePath != null) {
                onPhotoConfirmed(imagePath)
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        when {
            !hasPermission -> PermissionState(onBack = onBack)
            else -> CameraCaptureContent(
                context = context,
                onBack = onBack,
                onPhotoConfirmed = onPhotoConfirmed,
                onPickFromGallery = { galleryLauncher.launch("image/*") },
            )
        }
    }
}

@Composable
private fun PermissionState(onBack: () -> Unit) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {
        Text("需要相机权限才能拍照识别签签。")
        Button(onClick = onBack, modifier = Modifier.padding(top = 16.dp)) {
            Text("返回")
        }
    }
}

@Composable
private fun CameraCaptureContent(
    context: Context,
    onBack: () -> Unit,
    onPhotoConfirmed: (String) -> Unit,
    onPickFromGallery: () -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraExecutor: Executor = remember(context) { ContextCompat.getMainExecutor(context) }
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }
    var previewUri by remember { mutableStateOf<Uri?>(null) }
    var capturedPath by remember { mutableStateOf<String?>(null) }
    var isCapturing by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            previewUri = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("把签签尽量堆放在框内，避免手和餐具进入画面。", style = MaterialTheme.typography.titleMedium)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF1F1F1F)),
            contentAlignment = Alignment.Center,
        ) {
            if (previewUri == null) {
                AndroidView(
                    factory = { viewContext ->
                        PreviewView(viewContext).apply {
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                            bindCameraUseCases(
                                lifecycleOwner = lifecycleOwner,
                                previewView = this,
                                imageCapture = imageCapture,
                                executor = cameraExecutor,
                            )
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.78f)
                        .height(300.dp)
                        .border(2.dp, Color(0xFFFFC36B), RoundedCornerShape(24.dp)),
                )
            } else {
                Image(
                    painter = rememberAsyncImagePainter(previewUri),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            if (isCapturing) {
                CircularProgressIndicator(color = Color.White)
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) {
                Text("返回")
            }
            if (previewUri == null) {
                Button(
                    onClick = {
                        isCapturing = true
                        val photoFile = context.createImageFile()
                        val output = ImageCapture.OutputFileOptions.Builder(photoFile).build()
                        imageCapture.takePicture(
                            output,
                            cameraExecutor,
                            object : ImageCapture.OnImageSavedCallback {
                                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                                    previewUri = Uri.fromFile(photoFile)
                                    capturedPath = photoFile.absolutePath
                                    isCapturing = false
                                }

                                override fun onError(exception: ImageCaptureException) {
                                    isCapturing = false
                                }
                            },
                        )
                    },
                    modifier = Modifier.weight(1f),
                    enabled = !isCapturing,
                ) {
                    Text("拍照")
                }
                OutlinedButton(
                    onClick = onPickFromGallery,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("相册上传")
                }
            } else {
                OutlinedButton(
                    onClick = {
                        previewUri = null
                        capturedPath = null
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("重拍")
                }
                Button(
                    onClick = { capturedPath?.let(onPhotoConfirmed) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("确认上传")
                }
            }
        }
    }
}

private fun bindCameraUseCases(
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    previewView: PreviewView,
    imageCapture: ImageCapture,
    executor: Executor,
) {
    val cameraProviderFuture = ProcessCameraProvider.getInstance(previewView.context)
    cameraProviderFuture.addListener(
        {
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                lifecycleOwner,
                CameraSelector.DEFAULT_BACK_CAMERA,
                preview,
                imageCapture,
            )
        },
        executor,
    )
}

private fun Context.createImageFile(): File {
    val formatter = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
    val captureDir = File(filesDir, "captures").apply { mkdirs() }
    return File(captureDir, "skewer_${formatter.format(Date())}.jpg")
}

private fun Context.copyUriToImageFile(uri: Uri): String? {
    return runCatching {
        val inputStream: InputStream = contentResolver.openInputStream(uri) ?: return null
        val photoFile = createImageFile()
        inputStream.use { input ->
            FileOutputStream(photoFile).use { output ->
                input.copyTo(output)
            }
        }
        BitmapFactory.decodeFile(photoFile.absolutePath) ?: return null
        photoFile.absolutePath
    }.getOrNull()
}
