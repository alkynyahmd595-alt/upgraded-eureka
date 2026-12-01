package com.jadwal.tableeditor

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Ink = Color(0xFF172554)
private val Blue = Color(0xFF2563EB)
private val Pale = Color(0xFFEFF6FF)
private val Line = Color(0xFFD7DFEA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { JadwalApp() }
    }
}

@Composable
private fun JadwalApp() {
    val context = LocalContext.current
    var title by remember { mutableStateOf("جدولي الجديد") }
    var rows by remember {
        mutableStateOf(List(4) { r -> List(3) { c ->
            when {
                r == 0 && c == 0 -> "العنصر"
                r == 0 && c == 1 -> "التفاصيل"
                r == 0 && c == 2 -> "ملاحظات"
                r == 1 && c == 0 -> "مثال ١"
                else -> ""
            }
        } })
    }
    var headerColor by remember { mutableIntStateOf(0xFF1D4ED8.toInt()) }
    var textSize by remember { mutableIntStateOf(15) }
    var showStyle by remember { mutableStateOf(false) }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Blue,
            background = Color(0xFFF5F7FB),
            surface = Color.White
        )
    ) {
        Scaffold(
            topBar = {
                Surface(color = Color.White, shadowElevation = 2.dp) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("جداول", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Ink)
                            Text("محرّر الجداول", fontSize = 12.sp, color = Color.Gray)
                        }
                        Text("▦", fontSize = 28.sp, color = Blue)
                    }
                }
            },
            bottomBar = {
                Surface(color = Color.White, shadowElevation = 8.dp) {
                    Row(
                        Modifier.fillMaxWidth().navigationBarsPadding().padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showStyle = !showStyle },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("تنسيق") }
                        Button(
                            onClick = {
                                val ok = exportTable(context, title, rows, headerColor, textSize)
                                Toast.makeText(context, if (ok) "تم حفظ الصورة في مجلد Pictures/Jadwal" else "تعذّر حفظ الصورة", Toast.LENGTH_LONG).show()
                            },
                            modifier = Modifier.weight(1.4f),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("تصدير كصورة  ↓") }
                    }
                }
            },
            containerColor = Color(0xFFF5F7FB)
        ) { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("عنوان الجدول", color = Color.Gray, fontSize = 12.sp)
                        BasicTextField(
                            value = title,
                            onValueChange = { title = it },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = androidx.compose.ui.text.TextStyle(color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Right),
                            singleLine = true,
                            decorationBox = { inner ->
                                if (title.isEmpty()) Text("اكتب عنواناً...", color = Color.LightGray)
                                inner()
                            }
                        )
                        Text("${rows.size} صفوف  •  ${rows.firstOrNull()?.size ?: 0} أعمدة", color = Color.Gray, fontSize = 12.sp)
                    }
                }

                if (showStyle) {
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("لون صف العناوين", fontWeight = FontWeight.Bold, color = Ink)
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                listOf(0xFF1D4ED8, 0xFF0F766E, 0xFF7C3AED, 0xFF334155, 0xFFB45309).forEach { color ->
                                    Surface(
                                        onClick = { headerColor = color.toInt() },
                                        shape = RoundedCornerShape(50),
                                        color = Color(color),
                                        modifier = Modifier.size(34.dp),
                                        border = if (headerColor == color.toInt()) BorderStroke(3.dp, Color.Black) else null
                                    ) {}
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("حجم النص: $textSize")
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { if (textSize > 11) textSize-- }) { Text("−") }
                                    OutlinedButton(onClick = { if (textSize < 22) textSize++ }) { Text("+") }
                                }
                            }
                        }
                    }
                }

                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("محتوى الجدول", fontWeight = FontWeight.Bold, color = Ink)
                            Text("اضغط على الخلية لتحريرها", fontSize = 11.sp, color = Color.Gray)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { rows = rows + listOf(List(rows.first().size) { "" }) }, modifier = Modifier.weight(1f)) { Text("+ صف") }
                            OutlinedButton(onClick = { rows = rows.map { it + "" } }, modifier = Modifier.weight(1f)) { Text("+ عمود") }
                            OutlinedButton(
                                onClick = { if (rows.size > 1) rows = rows.dropLast(1) },
                                modifier = Modifier.weight(1f)
                            ) { Text("− صف") }
                            OutlinedButton(
                                onClick = { if (rows.first().size > 1) rows = rows.map { it.dropLast(1) } },
                                modifier = Modifier.weight(1f)
                            ) { Text("− عمود") }
                        }
                        Column(Modifier.horizontalScroll(rememberScrollState())) {
                            rows.forEachIndexed { r, row ->
                                Row {
                                    row.forEachIndexed { c, value ->
                                        val isHeader = r == 0
                                        Surface(
                                            color = if (isHeader) Color(headerColor) else if (r % 2 == 0) Color(0xFFF1F5F9) else Color.White,
                                            border = BorderStroke(0.6.dp, Line),
                                            modifier = Modifier.width(132.dp).heightIn(min = 58.dp)
                                        ) {
                                            Box(Modifier.padding(horizontal = 8.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
                                                BasicTextField(
                                                    value = value,
                                                    onValueChange = { updated ->
                                                        rows = rows.mapIndexed { ri, cells ->
                                                            if (ri == r) cells.mapIndexed { ci, cell -> if (ci == c) updated else cell } else cells
                                                        }
                                                    },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    textStyle = androidx.compose.ui.text.TextStyle(
                                                        color = if (isHeader) Color.White else Ink,
                                                        fontSize = textSize.sp,
                                                        fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
                                                        textAlign = TextAlign.Center
                                                    ),
                                                    decorationBox = { inner ->
                                                        if (value.isEmpty()) Text(if (isHeader) "عنوان" else "…", color = if (isHeader) Color.White.copy(alpha = .55f) else Color.LightGray, fontSize = 12.sp)
                                                        inner()
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Text("يمكنك تمرير الجدول أفقياً إذا زاد عدد الأعمدة.", color = Color.Gray, fontSize = 11.sp)
                    }
                }
                Text("يُحفظ التصدير بصيغة PNG عالية الدقة داخل صور الجهاز.", color = Color.Gray, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

private fun exportTable(
    context: android.content.Context,
    title: String,
    rows: List<List<String>>,
    headerColor: Int,
    textSize: Int
): Boolean {
    return try {
        val columns = rows.maxOfOrNull { it.size } ?: 1
        val cellW = 360
        val cellH = 116
        val padding = 52
        val titleH = 150
        val width = columns * cellW + padding * 2
        val height = titleH + rows.size * cellH + padding * 2
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(android.graphics.Color.WHITE)
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(23, 37, 84)
            this.textSize = 52f
            typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(title.ifBlank { "جدولي" }, (width - padding).toFloat(), 92f, titlePaint)
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.textSize = textSize * 2.2f
            textAlign = Paint.Align.CENTER
            typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL)
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(215, 223, 234)
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        rows.forEachIndexed { r, row ->
            row.forEachIndexed { c, value ->
                val left = padding + c * cellW
                val top = titleH + r * cellH
                val rect = RectF(left.toFloat(), top.toFloat(), (left + cellW).toFloat(), (top + cellH).toFloat())
                val fill = if (r == 0) headerColor else if (r % 2 == 0) android.graphics.Color.rgb(241, 245, 249) else android.graphics.Color.WHITE
                val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fill }
                canvas.drawRect(rect, fillPaint)
                canvas.drawRect(rect, borderPaint)
                bodyPaint.color = if (r == 0) android.graphics.Color.WHITE else android.graphics.Color.rgb(23, 37, 84)
                bodyPaint.typeface = if (r == 0) android.graphics.Typeface.DEFAULT_BOLD else android.graphics.Typeface.DEFAULT
                val safeText = value.take(34)
                canvas.drawText(safeText, rect.centerX(), rect.centerY() + bodyPaint.textSize / 3, bodyPaint)
            }
        }
        val filename = "Jadwal_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.png"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= 29) put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Jadwal")
        }
        val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
        context.contentResolver.openOutputStream(uri)?.use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) } ?: return false
        bitmap.recycle()
        true
    } catch (_: Exception) { false }
}
