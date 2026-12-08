package com.example.metgpa

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private val Navy = Color(0xFF0E1B35)
private val Cream = Color(0xFFFBF8F1)
private val Grey = Color(0xFF4A5366)
private val ErrorRed = Color(0xFFB3261E)

// لو المطوّر حط الخريطة في assets بتتستخدم، وإلا الطالب بيختارها من موبايله
private const val MAP_ASSET = "college_map.pdf"
// الاسم اللي بيتحفظ بيه الملف جوه التطبيق بعد ما الطالب يختاره
private const val MAP_FILE = "college_map.pdf"
private const val RENDER_WIDTH = 2000

// حساسية الحركة: 1 يعني الخريطة بتمشي بنفس سرعة الإصبع بالظبط في أي تكبير. زوّد الرقم لو عايزها أسرع
private const val PAN_SENSITIVITY = 1.5f
// حساسية التكبير: 1 يعني عادي. زوّد الرقم لو عايز التكبير أسرع
private const val ZOOM_SENSITIVITY = 1.8f
private const val MAX_SCALE = 5f

private sealed interface MapState {
    data object Loading : MapState
    data object Missing : MapState
    data class Failed(val message: String) : MapState
    data class Ready(val bitmap: Bitmap) : MapState
}

// الملف اللي الطالب اختاره، متحفظ جوه التطبيق
private fun savedMapFile(context: Context) = File(context.filesDir, MAP_FILE)

// ملف الخريطة: اللي الطالب اختاره، وإلا اللي في assets (لو موجود)، وإلا null
private fun findMapFile(context: Context): File? {
    val saved = savedMapFile(context)
    if (saved.exists() && saved.length() > 0) return saved
    return try {
        val cached = File(context.cacheDir, MAP_ASSET)
        context.assets.open(MAP_ASSET).use { input ->
            cached.outputStream().use { output -> input.copyTo(output) }
        }
        cached
    } catch (e: java.io.IOException) {
        null
    }
}

private fun renderMapPage(file: File): Bitmap {
    val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
    try {
        val renderer = PdfRenderer(pfd)
        try {
            val page = renderer.openPage(0)
            try {
                val scale = RENDER_WIDTH.toFloat() / page.width
                val height = (page.height * scale).toInt()
                val bitmap = Bitmap.createBitmap(RENDER_WIDTH, height, Bitmap.Config.ARGB_8888)
                bitmap.eraseColor(android.graphics.Color.WHITE)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                return bitmap
            } finally {
                page.close()
            }
        } finally {
            renderer.close()
        }
    } finally {
        pfd.close()
    }
}

// بيتأكد إن الملف PDF سليم وفيه صفحة على الأقل
private fun isValidPdf(file: File): Boolean = try {
    val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
    try {
        val renderer = PdfRenderer(pfd)
        try {
            renderer.pageCount > 0
        } finally {
            renderer.close()
        }
    } finally {
        pfd.close()
    }
} catch (e: Exception) {
    false
}

// بينسخ الملف اللي الطالب اختاره جوه التطبيق، بعد ما يتأكد إنه PDF سليم
private fun importMapPdf(context: Context, uri: Uri): Boolean {
    val temp = File(context.filesDir, "$MAP_FILE.tmp")
    return try {
        val input = context.contentResolver.openInputStream(uri) ?: return false
        input.use { source -> temp.outputStream().use { output -> source.copyTo(output) } }
        if (!isValidPdf(temp)) {
            temp.delete()
            return false
        }
        temp.copyTo(savedMapFile(context), overwrite = true)
        temp.delete()
        true
    } catch (e: Exception) {
        temp.delete()
        false
    }
}

private fun loadMap(context: Context): MapState {
    val file = findMapFile(context) ?: return MapState.Missing
    return try {
        MapState.Ready(renderMapPage(file))
    } catch (e: Exception) {
        MapState.Failed("ملف الخريطة مش بيتفتح. اختار الملف تاني")
    }
}

// بيمنع الخريطة إنها تطلع بره الشاشة
private fun clampOffset(offset: Offset, scale: Float, width: Float, height: Float): Offset {
    val maxX = (width * (scale - 1f)) / 2f
    val maxY = (height * (scale - 1f)) / 2f
    return Offset(offset.x.coerceIn(-maxX, maxX), offset.y.coerceIn(-maxY, maxY))
}

@Composable
fun MapScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var reloadKey by remember { mutableIntStateOf(0) }
    var importError by remember { mutableStateOf<String?>(null) }

    val state by produceState<MapState>(MapState.Loading, reloadKey) {
        value = withContext(Dispatchers.IO) { loadMap(context) }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) { importMapPdf(context, uri) }
                if (ok) {
                    importError = null
                    reloadKey++
                } else {
                    importError = "الملف ده مش PDF سليم. اختار ملف الخريطة تاني"
                }
            }
        }
    }
    val pickMap: () -> Unit = { picker.launch(arrayOf("application/pdf")) }

    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var viewSize by remember { mutableStateOf(IntSize.Zero) }
    // لما الملف يتغير، التكبير والتحريك يرجعوا للوضع الأول
    LaunchedEffect(reloadKey) {
        scale = 1f
        offset = Offset.Zero
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("خريطة المواد", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Navy)
        if (state is MapState.Ready) {
            Text(
                "اضغط بصباعين عشان تكبّر الخريطة، واسحب عشان تشوف الأجزاء التانية",
                fontSize = 13.sp,
                color = Grey
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White)
                .onSizeChanged { viewSize = it },
            contentAlignment = Alignment.Center
        ) {
            when (val current = state) {
                MapState.Loading -> CircularProgressIndicator(color = Navy)
                MapState.Missing -> Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        "ملف خريطة المواد مش موجود في التطبيق",
                        fontWeight = FontWeight.Bold,
                        color = Navy,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "اختار ملف الخريطة (PDF) من موبايلك مرة واحدة، وهيتحفظ في التطبيق وتفتحه في أي وقت من غير ما تختاره تاني",
                        fontSize = 13.sp,
                        color = Grey,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = pickMap,
                        colors = ButtonDefaults.buttonColors(containerColor = Navy),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("اختيار ملف الخريطة", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
                is MapState.Failed -> Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(current.message, color = ErrorRed, textAlign = TextAlign.Center)
                    Button(
                        onClick = pickMap,
                        colors = ButtonDefaults.buttonColors(containerColor = Navy),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("اختيار ملف الخريطة", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
                is MapState.Ready -> {
                    val imageBitmap = remember(current.bitmap) { current.bitmap.asImageBitmap() }
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = "خريطة المواد",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                translationX = offset.x
                                translationY = offset.y
                            }
                            .pointerInput(Unit) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    val newZoom = 1f + (zoom - 1f) * ZOOM_SENSITIVITY
                                    val newScale = (scale * newZoom).coerceIn(1f, MAX_SCALE)
                                    val newOffset = if (newScale <= 1f) {
                                        Offset.Zero
                                    } else {
                                        // pan جاي بإحداثيات الخريطة قبل التكبير، فبنضربه في التكبير عشان يمشي مع الإصبع
                                        offset + pan * newScale * PAN_SENSITIVITY
                                    }
                                    scale = newScale
                                    offset = clampOffset(
                                        newOffset,
                                        newScale,
                                        viewSize.width.toFloat(),
                                        viewSize.height.toFloat()
                                    )
                                }
                            }
                    )
                }
            }
        }

        importError?.let { message ->
            Text(message, color = ErrorRed, fontSize = 13.sp)
        }
        if (state is MapState.Ready) {
            TextButton(onClick = pickMap) {
                Text("تغيير ملف الخريطة", color = Grey, fontSize = 13.sp)
            }
        }
    }
}