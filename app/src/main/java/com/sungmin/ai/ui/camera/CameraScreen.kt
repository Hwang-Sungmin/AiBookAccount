package com.sungmin.ai.ui.camera

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import com.sungmin.ai.camera.CameraManager
import com.sungmin.ai.ocr.TextRecognizer
import com.sungmin.ai.ui.viewmodel.ExpenseViewModel
import com.sungmin.ai.util.ImageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun CameraScreen(
    onNavigateToList: () -> Unit,
    viewModel: ExpenseViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    
    val cameraManager = remember { CameraManager(context) }
    val textRecognizer = remember { TextRecognizer(context) }
    
    var capturedImageUri by remember { mutableStateOf<Uri?>(null) }
    var extractedText by remember { mutableStateOf("") }
    var hasCameraPermission by remember { mutableStateOf(false) }
    
    var showSaveDialog by remember { mutableStateOf(false) }
    var showDuplicateWarning by remember { mutableStateOf(false) }
    
    var inputMerchant by remember { mutableStateOf("") }
    var inputAmount by remember { mutableStateOf("") }
    var inputCategory by remember { mutableStateOf("기타") }

    val isAnalyzing by viewModel.isAnalyzing.collectAsState()
    val aiResult by viewModel.aiResult.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            hasCameraPermission = isGranted
        }
    )

    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    LaunchedEffect(aiResult) {
        aiResult?.let {
            inputMerchant = it.merchantName
            inputAmount = it.amount.toString()
            inputCategory = it.category
            showSaveDialog = true
            viewModel.clearAIResult()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToList,
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Icon(Icons.AutoMirrored.Filled.List, contentDescription = "History")
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (hasCameraPermission) {
                AndroidView(
                    factory = { ctx ->
                        PreviewView(ctx).apply {
                            cameraManager.startCamera(lifecycleOwner, surfaceProvider)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
                ScanOverlay()
            } else {
                Text(
                    text = "Camera permission required",
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (extractedText.isNotEmpty()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .padding(bottom = 16.dp)
                            .fillMaxWidth()
                            .heightIn(max = 150.dp)
                    ) {
                        Text(
                            text = extractedText,
                            modifier = Modifier
                                .padding(8.dp)
                                .verticalScroll(rememberScrollState())
                        )
                    }

                    if (isAnalyzing) {
                        CircularProgressIndicator(modifier = Modifier.padding(bottom = 16.dp))
                    } else {
                        Button(
                            onClick = { viewModel.analyzeWithAI(extractedText) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiary
                            ),
                            modifier = Modifier.padding(bottom = 16.dp).fillMaxWidth(0.8f)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("AI로 분석하기")
                        }
                    }
                }

                Button(
                    onClick = {
                        cameraManager.takePhoto(
                            onImageCaptured = { uri ->
                                capturedImageUri = uri
                                coroutineScope.launch {
                                    extractedText = "인식 중..."
                                    val fullText = withContext(Dispatchers.IO) {
                                        val inputStream = context.contentResolver.openInputStream(uri)
                                        val bitmap = inputStream?.use { ImageUtils.decodeAndFixRotation(it) }
                                        if (bitmap != null) {
                                            val croppedBitmap = ImageUtils.cropBitmap(
                                                bitmap, 0.15f, 0.3f, 0.7f, 0.4f
                                            )
                                            textRecognizer.extractTextFromBitmap(croppedBitmap)
                                        } else "이미지 로드 실패"
                                    }
                                    extractedText = fullText
                                }
                            },
                            onError = { /* Handle error */ }
                        )
                    },
                    modifier = Modifier.size(width = 200.dp, height = 56.dp)
                ) {
                    Text("영수증 촬영", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("영수증 정보 확인") },
            text = {
                Column {
                    OutlinedTextField(
                        value = inputMerchant,
                        onValueChange = { inputMerchant = it },
                        label = { Text("가맹점") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = inputAmount,
                        onValueChange = { inputAmount = it },
                        label = { Text("금액") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = inputCategory,
                        onValueChange = { inputCategory = it },
                        label = { Text("카테고리") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            val isDup = viewModel.isDuplicate(inputMerchant, inputAmount.toIntOrNull() ?: 0)
                            if (isDup) {
                                showDuplicateWarning = true
                            } else {
                                viewModel.saveExpense(
                                    merchantName = inputMerchant,
                                    amount = inputAmount.toIntOrNull() ?: 0,
                                    category = inputCategory,
                                    uri = capturedImageUri?.toString()
                                )
                                showSaveDialog = false
                                extractedText = ""
                                onNavigateToList()
                            }
                        }
                    }
                ) {
                    Text("저장")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("취소")
                }
            }
        )
    }

    if (showDuplicateWarning) {
        AlertDialog(
            onDismissRequest = { showDuplicateWarning = false },
            icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("중복 등록 의심") },
            text = { Text("이미 같은 날짜, 같은 상호명, 같은 금액의 내역이 있습니다. 그래도 저장하시겠습니까?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveExpense(
                            merchantName = inputMerchant,
                            amount = inputAmount.toIntOrNull() ?: 0,
                            category = inputCategory,
                            uri = capturedImageUri?.toString()
                        )
                        showDuplicateWarning = false
                        showSaveDialog = false
                        extractedText = ""
                        onNavigateToList()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("강제 저장")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDuplicateWarning = false }) {
                    Text("취소")
                }
            }
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            cameraManager.shutdown()
        }
    }
}

@Composable
fun ScanOverlay() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val rectWidth = width * 0.7f
        val rectHeight = height * 0.4f
        val left = (width - rectWidth) / 2
        val top = (height - rectHeight) / 2

        drawRect(color = Color.Black.copy(alpha = 0.5f), size = size)
        drawRoundRect(
            color = Color.Transparent,
            topLeft = Offset(left, top),
            size = Size(rectWidth, rectHeight),
            blendMode = BlendMode.Clear
        )
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(left, top),
            size = Size(rectWidth, rectHeight),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx()),
            cornerRadius = CornerRadius(8.dp.toPx())
        )
    }
}
