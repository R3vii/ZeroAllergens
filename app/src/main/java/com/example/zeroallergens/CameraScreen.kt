package com.example.zeroallergens

import android.Manifest
import android.graphics.Bitmap
import android.content.pm.PackageManager
import android.util.Log
import android.graphics.Matrix
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraControl
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
<<<<<<< HEAD
import androidx.compose.material3.CircularProgressIndicator
=======
import androidx.compose.material3.ElevatedButton
>>>>>>> ebf129a (USUWANIE: Usunięcie funkcji znalezienia produktu po zdjęciu (przyczyna: Optymalizacja projektu))
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
<<<<<<< HEAD
import androidx.compose.material3.Surface
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.input.KeyboardType
=======
>>>>>>> ebf129a (USUWANIE: Usunięcie funkcji znalezienia produktu po zdjęciu (przyczyna: Optymalizacja projektu))
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

enum class ScanMode {
    BARCODE,
    PRODUCT
}

@Composable
fun CameraScreen(
    onClose: () -> Unit,
    onBarcodeScanned: (String) -> Unit = {},
    onPhotoCaptured: (Bitmap) -> Unit = {},
    onPhotoCaptureError: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var scanMode by rememberSaveable { mutableStateOf(ScanMode.BARCODE) }
    var scannedBarcode by remember { mutableStateOf<String?>(null) }
    var isFlashOn by rememberSaveable { mutableStateOf(false) }
    var cameraControl by remember { mutableStateOf<CameraControl?>(null) }
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }
    var showManualInputDialog by rememberSaveable { mutableStateOf(false) }
    var manualBarcodeText by rememberSaveable { mutableStateOf("") }
    var isFrontProcessing by remember { mutableStateOf(false) }
    var frontErrorMessage by remember { mutableStateOf<String?>(null) }

    fun takePhotoOfProductFront() {
        if (isFrontProcessing) return
        isFrontProcessing = true
        frontErrorMessage = null

        val executor = ContextCompat.getMainExecutor(context)
        imageCapture.takePicture(
            executor,
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    try {
                        val rotationDegrees = image.imageInfo.rotationDegrees
                        val originalBitmap = image.toBitmap()
                        val rotatedBitmap = if (rotationDegrees != 0) {
                            val matrix = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
                            android.graphics.Bitmap.createBitmap(
                                originalBitmap,
                                0,
                                0,
                                originalBitmap.width,
                                originalBitmap.height,
                                matrix,
                                true
                            )
                        } else {
                            originalBitmap
                        }
                        image.close()

                        Log.d("PhotoSearch", "Zrobiono zdjęcie przodu: ${rotatedBitmap.width}x${rotatedBitmap.height}")
                        isFrontProcessing = false
                        onPhotoCaptured(rotatedBitmap)
                    } catch (e: Exception) {
                        Log.e("PhotoSearch", "Błąd przetwarzania klatki zdjęcia", e)
                        image.close()
                        isFrontProcessing = false
                        val errorMsg = "Błąd przetwarzania zdjęcia: ${e.localizedMessage ?: "nieznany błąd"}"
                        frontErrorMessage = errorMsg
                        onPhotoCaptureError(errorMsg)
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    Log.e("PhotoSearch", "Błąd przechwytywania zdjęcia aparatem", exception)
                    isFrontProcessing = false
                    val errorMsg = "Błąd przechwytywania zdjęcia: ${exception.localizedMessage ?: "aparat nie odpowiada"}"
                    frontErrorMessage = errorMsg
                    onPhotoCaptureError(errorMsg)
                }
            }
        )
    }

    // Wyłączenie latarki po wyjściu ze skanera
    DisposableEffect(Unit) {
        onDispose {
            try {
                cameraControl?.enableTorch(false)
            } catch (e: Exception) {
                Log.e("CameraScreen", "Błąd wyłączania latarki przy wyjściu", e)
            }
            isFlashOn = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Obsługa powrotu
    BackHandler {
        onClose()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (hasCameraPermission) {
            val isScanningActive = scannedBarcode == null && scanMode == ScanMode.BARCODE

            CameraPreview(
                isScanningActive = isScanningActive,
                isFlashOn = isFlashOn,
                imageCapture = imageCapture,
                onBarcodeDetected = { barcode ->
                    scannedBarcode = barcode
                    onBarcodeScanned(barcode)
                },
                onCameraReady = { camera ->
                    cameraControl = camera.cameraControl
                },
                modifier = Modifier.fillMaxSize()
            )

<<<<<<< HEAD
            val isProductMode = scanMode == ScanMode.PRODUCT
            val frameWidth = if (isProductMode) 280.dp else 260.dp
            val frameHeight = if (isProductMode) 320.dp else 260.dp
=======
            val frameSize = 260.dp
>>>>>>> ebf129a (USUWANIE: Usunięcie funkcji znalezienia produktu po zdjęciu (przyczyna: Optymalizacja projektu))

            // Dynamiczny kolor ramki skanera: zielony po zeskanowaniu, biały podczas szukania
            val frameColor = if (scannedBarcode != null) {
                Color(0xFF4CAF50)
<<<<<<< HEAD
            } else if (isProductMode) {
                Color(0xFF1E6F5C)
=======
>>>>>>> ebf129a (USUWANIE: Usunięcie funkcji znalezienia produktu po zdjęciu (przyczyna: Optymalizacja projektu))
            } else {
                Color.White
            }

            // Kolor lasera skanera: czerwony podczas szukania, zielony po wykryciu
            val laserColor = if (scannedBarcode != null) {
                Color(0xFF4CAF50)
            } else {
                Color(0xFFE53935)
            }

            // Animowany Laser Skanera oraz pulsujące narożniki
            val infiniteTransition = rememberInfiniteTransition(label = "ScannerAnimations")

            val laserProgress by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 2000, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "LaserProgress"
            )

            val cornerAlpha by infiniteTransition.animateFloat(
                initialValue = 0.45f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "CornerAlpha"
            )

            Box(
                modifier = Modifier
<<<<<<< HEAD
                    .size(width = frameWidth, height = frameHeight)
=======
                    .size(frameSize)
>>>>>>> ebf129a (USUWANIE: Usunięcie funkcji znalezienia produktu po zdjęciu (przyczyna: Optymalizacja projektu))
                    .align(Alignment.Center)
            ) {
                // Subtelna baza obramowania
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(
<<<<<<< HEAD
                            width = if (isProductMode) 1.5.dp else 1.dp,
                            color = if (isProductMode) Color(0xFF1E6F5C).copy(alpha = 0.5f) else frameColor.copy(alpha = 0.25f),
=======
                            width = 1.dp,
                            color = frameColor.copy(alpha = 0.25f),
>>>>>>> ebf129a (USUWANIE: Usunięcie funkcji znalezienia produktu po zdjęciu (przyczyna: Optymalizacja projektu))
                            shape = RoundedCornerShape(20.dp)
                        )
                )

                // Narożniki ramki z delikatnym pulsowaniem przezroczystości (alpha)
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = if (scannedBarcode != null) 1f else cornerAlpha }
                ) {
                    val strokeWidth = 4.dp.toPx()
                    val cornerLength = 32.dp.toPx()
                    val radius = 20.dp.toPx()
                    val currentColor = frameColor

                    // Lewy górny róg
                    drawPath(
                        path = Path().apply {
                            moveTo(0f, cornerLength)
                            lineTo(0f, radius)
                            quadraticTo(0f, 0f, radius, 0f)
                            lineTo(cornerLength, 0f)
                        },
                        color = currentColor,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // Prawy górny róg
                    drawPath(
                        path = Path().apply {
                            moveTo(size.width - cornerLength, 0f)
                            lineTo(size.width - radius, 0f)
                            quadraticTo(size.width, 0f, size.width, radius)
                            lineTo(size.width, cornerLength)
                        },
                        color = currentColor,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // Prawy dolny róg
                    drawPath(
                        path = Path().apply {
                            moveTo(size.width, size.height - cornerLength)
                            lineTo(size.width, size.height - radius)
                            quadraticTo(size.width, size.height, size.width - radius, size.height)
                            lineTo(size.width - cornerLength, size.height)
                        },
                        color = currentColor,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // Lewy dolny róg
                    drawPath(
                        path = Path().apply {
                            moveTo(cornerLength, size.height)
                            lineTo(radius, size.height)
                            quadraticTo(0f, size.height, 0f, size.height - radius)
                            lineTo(0f, size.height - cornerLength)
                        },
                        color = currentColor,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                // Animowany laser przemieszczający się od góry do dołu (tylko w trybie kodu kreskowego)
                if (!isProductMode && scannedBarcode == null) {
                    val laserHeight = 2.dp
                    val currentLaserY = (260.dp - laserHeight) * laserProgress

                    // Poświata lasera
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                            .offset(y = currentLaserY - 13.dp)
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        laserColor.copy(alpha = 0.28f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    // Linia lasera skanera
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(laserHeight)
                            .offset(y = currentLaserY)
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        laserColor.copy(alpha = 0.85f),
                                        laserColor,
                                        laserColor.copy(alpha = 0.85f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }
            }

            if (scannedBarcode == null) {
                Text(
                    text = if (isProductMode) "Umieść przód produktu w kadrze" else "Skieruj aparat na kod kreskowy",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(top = if (isProductMode) 350.dp else 310.dp)
                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                )

<<<<<<< HEAD
            // Przełącznik trybu skanowania: [Kod kreskowy] [Zeskanuj produkt]
            if (scannedBarcode == null) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Black.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(top = 16.dp)
                        .align(Alignment.TopCenter)
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (scanMode == ScanMode.BARCODE) Color(0xFF1E6F5C) else Color.Transparent,
                            modifier = Modifier
                                .clickable { scanMode = ScanMode.BARCODE }
                                .bounceClick()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.QrCodeScanner,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Kod kreskowy",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (scanMode == ScanMode.BARCODE) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (scanMode == ScanMode.PRODUCT) Color(0xFF1E6F5C) else Color.Transparent,
                            modifier = Modifier
                                .clickable { scanMode = ScanMode.PRODUCT }
                                .bounceClick()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Zeskanuj produkt",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (scanMode == ScanMode.PRODUCT) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }

            // Przyciski akcji: w trybie produktu duży przycisk migawki, w trybie kodu kreskowego tylko ręczne wpisanie
            if (scannedBarcode == null) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 30.dp, start = 20.dp, end = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
=======
                // Przycisk ręcznego wpisania kodu EAN
                ElevatedButton(
                    onClick = { showManualInputDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.elevatedButtonColors(
                        containerColor = Color.Black.copy(alpha = 0.65f),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 36.dp)
                        .bounceClick()
>>>>>>> ebf129a (USUWANIE: Usunięcie funkcji znalezienia produktu po zdjęciu (przyczyna: Optymalizacja projektu))
                ) {
                    if (scanMode == ScanMode.PRODUCT) {
                        // Duży, wygodny przycisk migawki „Zrób zdjęcie produktu”
                        ElevatedButton(
                            onClick = { takePhotoOfProductFront() },
                            enabled = !isFrontProcessing,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.elevatedButtonColors(
                                containerColor = Color(0xFF1E6F5C),
                                contentColor = Color.White,
                                disabledContainerColor = Color(0xFF1E6F5C).copy(alpha = 0.6f),
                                disabledContentColor = Color.White.copy(alpha = 0.8f)
                            ),
                            contentPadding = PaddingValues(horizontal = 26.dp, vertical = 15.dp),
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .bounceClick()
                        ) {
                            if (isFrontProcessing) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Rozpoznawanie produktu...",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Zrób zdjęcie produktu",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }

                    // Pomocniczy przycisk: ręczne wpisanie kodu EAN (dostępny w obu trybach)
                    ElevatedButton(
                        onClick = { showManualInputDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.elevatedButtonColors(
                            containerColor = Color.Black.copy(alpha = 0.65f),
                            contentColor = Color.White
                        ),
                        modifier = Modifier.bounceClick()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Keyboard,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Wpisz kod ręcznie", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Przycisk zamknięcia aparatu w lewym górnym rogu
            FilledIconButton(
                onClick = onClose,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = Color.Black.copy(alpha = 0.5f),
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(16.dp)
                    .align(Alignment.TopStart)
            ) {
                Text(
                    text = "✕",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge
                )
            }

            // Przycisk kontroli latarki (Flashlight/Torch) w prawym górnym rogu
            FilledIconButton(
                onClick = {
                    isFlashOn = !isFlashOn
                    try {
                        cameraControl?.enableTorch(isFlashOn)
                    } catch (e: Exception) {
                        Log.e("CameraScreen", "Błąd przełączania latarki", e)
                    }
                },
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = if (isFlashOn) Color(0xFFFFD54F) else Color.Black.copy(alpha = 0.5f),
                    contentColor = if (isFlashOn) Color(0xFF212121) else Color.White
                ),
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(16.dp)
                    .align(Alignment.TopEnd)
                    .bounceClick()
            ) {
                Icon(
                    imageVector = if (isFlashOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                    contentDescription = if (isFlashOn) "Wyłącz latarkę" else "Włącz latarkę",
                    modifier = Modifier.size(24.dp)
                )
            }

            // Karta z wynikiem skanowania u dołu ekranu
            AnimatedVisibility(
                visible = scannedBarcode != null,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(Color(0xFF4CAF50), CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Zeskanowano kod produktu",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF2E7D32),
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Numer kodu kreskowego:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = scannedBarcode ?: "",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = { scannedBarcode = null },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(text = "Skanuj kolejny")
                            }

                            Button(
                                onClick = onClose,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(text = "Gotowe")
                            }
                        }
                    }
                }
            }

            // Dialog ręcznego wpisywania kodu EAN
            if (showManualInputDialog) {
                val isInputValid = manualBarcodeText.isNotBlank() && manualBarcodeText.all { it.isDigit() }
                AlertDialog(
                    onDismissRequest = {
                        showManualInputDialog = false
                        manualBarcodeText = ""
                    },
                    title = {
                        Text(
                            text = "Wpisz kod kreskowy",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        OutlinedTextField(
                            value = manualBarcodeText,
                            onValueChange = { manualBarcodeText = it },
                            label = { Text("Kod EAN (np. 5901234567890)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp)
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                onBarcodeScanned(manualBarcodeText.trim())
                                manualBarcodeText = ""
                                showManualInputDialog = false
                            },
                            enabled = isInputValid
                        ) {
                            Text("Zatwierdź")
                        }
                    },
                    dismissButton = {
                        OutlinedButton(
                            onClick = {
                                showManualInputDialog = false
                                manualBarcodeText = ""
                            }
                        ) {
                            Text("Anuluj")
                        }
                    }
<<<<<<< HEAD
                }
            )
        }


        // Komunikat o braku wykrycia nazwy produktu na zdjęciu przodu
        if (frontErrorMessage != null) {
            AlertDialog(
                onDismissRequest = { frontErrorMessage = null },
                title = { Text("Nie rozpoznano produktu", fontWeight = FontWeight.Bold) },
                text = { Text(frontErrorMessage ?: "") },
                confirmButton = {
                    Button(onClick = { frontErrorMessage = null }) {
                        Text("Rozumiem")
                    }
                }
            )
        }
        } else {            // Ekran braku uprawnień
=======
                )
            }
        } else {
            // Ekran braku uprawnień
>>>>>>> ebf129a (USUWANIE: Usunięcie funkcji znalezienia produktu po zdjęciu (przyczyna: Optymalizacja projektu))
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Aplikacja potrzebuje dostępu do aparatu, aby skanować kody kreskowe produktów.",
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }
                ) {
                    Text(text = "Zezwól na aparat")
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onClose
                ) {
                    Text(text = "Powrót", color = Color.White)
                }
            }
        }
    }
}

@OptIn(ExperimentalGetImage::class)
@Composable
fun CameraPreview(
    isScanningActive: Boolean,
    isFlashOn: Boolean = false,
    imageCapture: ImageCapture,
    onBarcodeDetected: (String) -> Unit,
    onCameraReady: (Camera) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }

    val currentScanningActive by rememberUpdatedState(isScanningActive)
    val currentOnBarcodeDetected by rememberUpdatedState(onBarcodeDetected)
    val currentOnCameraReady by rememberUpdatedState(onCameraReady)

    var cameraInstance by remember { mutableStateOf<Camera?>(null) }

    val barcodeScanner = remember {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
            .build()
        BarcodeScanning.getClient(options)
    }

    // Reaktywna synchronizacja stanu latarki z CameraX
    LaunchedEffect(isFlashOn, cameraInstance) {
        cameraInstance?.let { cam ->
            try {
                if (cam.cameraInfo.hasFlashUnit()) {
                    cam.cameraControl.enableTorch(isFlashOn)
                }
            } catch (e: Exception) {
                Log.e("CameraPreview", "Błąd przełączania latarki", e)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                cameraInstance?.let { cam ->
                    if (cam.cameraInfo.hasFlashUnit()) {
                        cam.cameraControl.enableTorch(false)
                    }
                }
                cameraProviderFuture.get().unbindAll()
                barcodeScanner.close()
            } catch (e: Exception) {
                Log.e("CameraPreview", "Błąd zwalniania zasobów", e)
            }
        }
    }

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
            val executor = ContextCompat.getMainExecutor(ctx)

            cameraProviderFuture.addListener({
                try {
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                    val imageAnalysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()

                    imageAnalysis.setAnalyzer(executor) { imageProxy ->
                        val mediaImage = imageProxy.image
                        if (mediaImage != null && currentScanningActive) {
                            val inputImage = InputImage.fromMediaImage(
                                mediaImage,
                                imageProxy.imageInfo.rotationDegrees
                            )
                            barcodeScanner.process(inputImage)
                                .addOnSuccessListener { barcodes ->
                                    if (currentScanningActive) {
                                        for (barcode in barcodes) {
                                            val rawValue = barcode.rawValue
                                            if (!rawValue.isNullOrBlank()) {
                                                currentOnBarcodeDetected(rawValue)
                                                break
                                            }
                                        }
                                    }
                                }
                                .addOnFailureListener { e ->
                                    Log.e("CameraPreview", "Błąd analizy kodu kreskowego", e)
                                }
                                .addOnCompleteListener {
                                    imageProxy.close()
                                }
                        } else {
                            imageProxy.close()
                        }
                    }

                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                    cameraProvider.unbindAll()
                    val camera = cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        imageAnalysis,
                        imageCapture
                    )
                    cameraInstance = camera
                    currentOnCameraReady(camera)

                    if (camera.cameraInfo.hasFlashUnit()) {
                        camera.cameraControl.enableTorch(isFlashOn)
                    }
                } catch (e: Exception) {
                    Log.e("CameraPreview", "Błąd powiązania kamery", e)
                }
            }, executor)

            previewView
        },
        modifier = modifier
    )
}
