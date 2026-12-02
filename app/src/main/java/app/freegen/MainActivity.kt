package app.freegen

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.webkit.CookieManager
import android.webkit.URLUtil
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private val Bg = Color(0xFF080A16)
private val Panel = Color(0xFF151A2D)
private val Muted = Color(0xFFADB4CC)
private const val SPACE_URL = "https://huggingface.co/spaces/hugging-apps/wan2-2-animate-2-14b"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FreeGenApp() }
    }
}

@Composable
private fun FreeGenApp() {
    var page by remember { mutableStateOf("home") }
    BackHandler(page != "home") { page = "home" }
    MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFF8B35FF), background = Bg, surface = Panel)) {
        Surface(Modifier.fillMaxSize(), color = Bg) {
            when (page) {
                "generator" -> GeneratorScreen { page = "home" }
                "engines" -> InfoScreen("Движки и GPU", "FreeGen развивается по принципу free-first: базовые возможности должны оставаться бесплатными для всех. Сейчас подключён один публичный движок Wan-Animate-2. Его очередь и доступность бесплатного запуска контролирует Hugging Face. Другие бесплатные движки и параллельный запуск ещё не подключены. Платные дополнительные возможности могут появиться только как добровольный выбор.") { page = "home" }
                "history" -> InfoScreen("Мои генерации", "Скачанные видео сохраняются в папку Movies на устройстве. Встроенная история приложения пока не реализована.") { page = "home" }
                "settings" -> InfoScreen("Настройки", "FreeGen 0.3.0 • бесплатный режим — основа приложения. Сейчас приложение не принимает оплату и не запускает платные API. Любые будущие платные функции будут отдельными и добровольными.") { page = "home" }
                "help" -> InfoScreen("Помощь", "Откройте Фото → Видео, выберите фото персонажа и видео с движением в форме сервиса, запустите генерацию и скачайте MP4. Доступность зависит от очереди и квоты сервиса. Не загружайте личные или конфиденциальные материалы.") { page = "home" }
                else -> HomeScreen(
                    generate = { page = "generator" },
                    navigate = { page = it }
                )
            }
        }
    }
}

@Composable
private fun HomeScreen(generate: () -> Unit, navigate: (String) -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize().background(Bg).padding(16.dp),
        contentPadding = PaddingValues(vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.PlayCircleFilled, null, tint = Color(0xFFD52BFF), modifier = Modifier.size(40.dp))
                Spacer(Modifier.width(8.dp))
                Text("FreeGen", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Spacer(Modifier.width(8.dp))
                Text("FREE", color = Color(0xFF65E69A), fontWeight = FontWeight.Bold)
            }
            Text("Бесплатный перенос движения на персонажа", color = Muted, modifier = Modifier.padding(top = 4.dp))
        }
        item {
            Card(Modifier.fillMaxWidth().clickable { generate() }, shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF211536))) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AccessibilityNew, null, tint = Color(0xFFD52BFF), modifier = Modifier.size(34.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("MOTION CONTROL", color = Color(0xFFD9B5FF), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("Перенести движение", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text("Загрузи видео с движением и фотографию персонажа. Персонаж должен повторить движения из видео.",
                        color = Color(0xFFE0D9EA), fontSize = 13.sp, lineHeight = 19.sp)
                    Button(onClick = generate, modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B35FF))) {
                        Icon(Icons.Default.PlayArrow, null)
                        Spacer(Modifier.width(6.dp))
                        Text("Запустить бесплатную генерацию")
                    }
                    Text("Бесплатный публичный движок Wan-Animate-2. Другие бесплатные варианты добавим после проверки их реальной доступности.",
                        color = Muted, fontSize = 11.sp)
                }
            }
        }
        
        
        
        item { MenuItem("Мои генерации", Icons.Default.VideoLibrary) { navigate("history") } }
        item { MenuItem("Движки и GPU", Icons.Default.Memory) { navigate("engines") } }
        item { MenuItem("Настройки", Icons.Default.Settings) { navigate("settings") } }
        item { MenuItem("Помощь", Icons.Default.HelpOutline) { navigate("help") } }
        item { Text("FreeGen 0.3.0 • Бесплатная основа для всех", color = Muted, fontSize = 11.sp) }
    }
}

@Composable
private fun Feature(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, action: () -> Unit) {
    Card(Modifier.fillMaxWidth().height(104.dp).clickable { action() }, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
        Row(Modifier.fillMaxSize().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Color(0xFFD52BFF), modifier = Modifier.size(30.dp))
            Spacer(Modifier.width(14.dp))
            Column {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Muted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun MenuItem(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, action: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable { action() }, colors = CardDefaults.cardColors(containerColor = Panel)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Color(0xFFC17BFF))
            Spacer(Modifier.width(12.dp))
            Text(title, color = Color.White, modifier = Modifier.weight(1f))
            Icon(Icons.Default.ChevronRight, null, tint = Muted)
        }
    }
}

@Composable
private fun GeneratorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var videoUri by remember { mutableStateOf<Uri?>(null) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Бесплатный Wan-Animate-2 • клип 1–5 секунд") }
    var resultUrl by remember { mutableStateOf<String?>(null) }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { imageUri = it }
    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { videoUri = it }

    Column(Modifier.fillMaxSize().background(Bg).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, enabled = !busy) { Icon(Icons.Default.ArrowBack, "Назад", tint = Color.White) }
            Column(Modifier.weight(1f)) {
                Text("Новая генерация", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text("Фото персонажа + видео движения", color = Muted, fontSize = 12.sp)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("БЕСПЛАТНЫЙ ДВИЖОК", color = Color(0xFF65E69A), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Text("Wan-Animate-2", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Используется публичная GPU-квота Hugging Face. Бесплатно, но очередь и дневной лимит контролирует провайдер.", color = Muted, fontSize = 12.sp)
            }
        }
        Card(Modifier.fillMaxWidth().clickable(enabled = !busy) { imagePicker.launch("image/*") }, colors = CardDefaults.cardColors(containerColor = Panel)) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Image, null, tint = Color(0xFFC17BFF), modifier = Modifier.size(30.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("1. Фото персонажа", color = Color.White, fontWeight = FontWeight.Bold)
                    Text(if (imageUri == null) "Нажми, чтобы выбрать изображение" else "Фото выбрано", color = Muted, fontSize = 12.sp)
                }
                Icon(if (imageUri == null) Icons.Default.Add else Icons.Default.CheckCircle, null, tint = if (imageUri == null) Muted else Color(0xFF65E69A))
            }
        }
        Card(Modifier.fillMaxWidth().clickable(enabled = !busy) { videoPicker.launch("video/*") }, colors = CardDefaults.cardColors(containerColor = Panel)) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.VideoLibrary, null, tint = Color(0xFFC17BFF), modifier = Modifier.size(30.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("2. Видео с движением", color = Color.White, fontWeight = FontWeight.Bold)
                    Text(if (videoUri == null) "Выбери короткий ролик (1–5 секунд)" else "Видео выбрано", color = Muted, fontSize = 12.sp)
                }
                Icon(if (videoUri == null) Icons.Default.Add else Icons.Default.CheckCircle, null, tint = if (videoUri == null) Muted else Color(0xFF65E69A))
            }
        }
        Button(
            onClick = {
                val image = imageUri
                val video = videoUri
                if (image == null || video == null) {
                    status = "Сначала выбери фото и видео."
                } else {
                    busy = true
                    resultUrl = null
                    status = "Загружаю файлы в бесплатный движок…"
                    scope.launch {
                        try {
                            val url = withContext(kotlinx.coroutines.Dispatchers.IO) {
                                runWanAnimate(context, image, video)
                            }
                            resultUrl = url
                            status = "Генерация завершена. Видео готово."
                        } catch (e: Exception) {
                            status = "Не удалось выполнить генерацию: ${e.message ?: "ошибка сервиса"}"
                        } finally {
                            busy = false
                        }
                    }
                }
            },
            enabled = !busy && imageUri != null && videoUri != null,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B35FF))
        ) {
            Icon(Icons.Default.PlayArrow, null)
            Spacer(Modifier.width(8.dp))
            Text(if (busy) "Генерация выполняется…" else "Генерировать бесплатно")
        }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        Text(status, color = Muted, fontSize = 12.sp)
        if (resultUrl != null) {
            Button(onClick = {
                val url = resultUrl ?: return@Button
                val request = DownloadManager.Request(Uri.parse(url))
                    .setTitle("FreeGen-result.mp4")
                    .setMimeType("video/mp4")
                    .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                    .setDestinationInExternalPublicDir(Environment.DIRECTORY_MOVIES, "FreeGen-result.mp4")
                (context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
                Toast.makeText(context, "Скачивание началось", Toast.LENGTH_SHORT).show()
            }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Download, null)
                Spacer(Modifier.width(8.dp))
                Text("Скачать MP4")
            }
        }
        Text("Не загружай чужие личные фото или видео без разрешения. Публичный сервис получает выбранные файлы напрямую.", color = Muted, fontSize = 11.sp)
    }
}

private const val WAN_SPACE = "https://hugging-apps-wan2-2-animate-2-14b.hf.space"

private suspend fun runWanAnimate(context: Context, imageUri: Uri, videoUri: Uri): String {
    val errors = mutableListOf<String>()
    try {
        return runWanAnimatePrimary(context, imageUri, videoUri)
    } catch (e: Exception) {
        errors += "Wan-Animate-2: ${e.message ?: "ошибка"}"
    }
    val mirrors = listOf(
        "https://ia7cast-wan2-2-animate.hf.space",
        "https://tddandroid-wan2-2-animate.hf.space"
    )
    for (space in mirrors) {
        try {
            return runWan22Mirror(context, imageUri, videoUri, space)
        } catch (e: Exception) {
            errors += "${space.substringAfter("https://").substringBefore(".")}: ${e.message ?: "ошибка"}"
        }
    }
    throw IllegalStateException("Все бесплатные точки запуска сейчас недоступны. " + errors.joinToString(" | ").take(900))
}

private suspend fun runWan22Mirror(context: Context, imageUri: Uri, videoUri: Uri, space: String): String {
    val imageFile = copyUriToCache(context, imageUri, "freegen-mirror-image", ".jpg")
    val videoFile = copyUriToCache(context, videoUri, "freegen-mirror-video", ".mp4")
    try {
        val imagePath = uploadGradioFile(imageFile, space)
        val videoPath = uploadGradioFile(videoFile, space)
        val imageData = org.json.JSONObject()
            .put("path", imagePath)
            .put("meta", org.json.JSONObject().put("_type", "gradio.FileData"))
        val videoData = org.json.JSONObject()
            .put("path", videoPath)
            .put("meta", org.json.JSONObject().put("_type", "gradio.FileData"))
        val payload = org.json.JSONObject().put("data", org.json.JSONArray().apply {
            put(imageData)
            put(videoData)
            put("wan2.2-animate-move")
            put("wan-std")
        })
        val call = (java.net.URL("$space/gradio_api/call/predict").openConnection() as java.net.HttpURLConnection)
        call.requestMethod = "POST"
        call.connectTimeout = 30000
        call.readTimeout = 30000
        call.doOutput = true
        call.setRequestProperty("Content-Type", "application/json")
        call.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
        val callBody = (if (call.responseCode in 200..299) call.inputStream else call.errorStream)
            .bufferedReader().use { it.readText() }
        if (call.responseCode !in 200..299) {
            throw IllegalStateException("Space вернул HTTP ${call.responseCode}: ${callBody.take(220)}")
        }
        val eventId = org.json.JSONObject(callBody).optString("event_id")
        if (eventId.isBlank()) throw IllegalStateException("Space не вернул ID задачи")
        val event = (java.net.URL("$space/gradio_api/call/predict/$eventId").openConnection() as java.net.HttpURLConnection)
        event.connectTimeout = 30000
        event.readTimeout = 1800000
        val stream = event.inputStream.bufferedReader()
        var outputUrl: String? = null
        var eventError: String? = null
        while (true) {
            val line = stream.readLine() ?: break
            if (line.startsWith("event:") && line.substringAfter(":").trim() == "error") {
                eventError = "Space сообщил об ошибке генерации"
            }
            if (line.startsWith("data:")) {
                val json = line.removePrefix("data:").trim()
                if (json.isBlank() || json == "null") continue
                val arr = try { org.json.JSONArray(json) } catch (_: Exception) {
                    eventError = json.take(300)
                    continue
                }
                val first = arr.opt(0)
                if (first is String && first.startsWith("http")) {
                    outputUrl = first
                    break
                }
                if (first is org.json.JSONObject) {
                    outputUrl = first.optString("url").takeIf { it.startsWith("http") }
                    if (outputUrl == null) {
                        val path = first.optString("path")
                        if (path.isNotBlank() && path != "null") {
                            outputUrl = if (path.startsWith("http")) path else "$space/gradio_api/file=${java.net.URLEncoder.encode(path, "UTF-8")}"
                        }
                    }
                    if (outputUrl != null) break
                }
                val status = arr.optString(1)
                if (status.isNotBlank() && status != "SUCCEEDED" && status != "null") eventError = status
            }
        }
        stream.close()
        if (outputUrl.isNullOrBlank()) throw IllegalStateException(eventError ?: "Space не вернул ссылку на MP4")
        return outputUrl
    } finally {
        imageFile.delete()
        videoFile.delete()
    }
}

private suspend fun runWanAnimatePrimary(context: Context, imageUri: Uri, videoUri: Uri): String {
    val imageFile = copyUriToCache(context, imageUri, "freegen-character", ".jpg")
    val videoFile = copyUriToCache(context, videoUri, "freegen-motion", ".mp4")
    try {
        val imagePath = uploadGradioFile(imageFile)
        val videoPath = uploadGradioFile(videoFile)
        val imageData = org.json.JSONObject().put("path", imagePath).put("meta", org.json.JSONObject().put("_type", "gradio.FileData"))
        val videoData = org.json.JSONObject().put("path", videoPath).put("meta", org.json.JSONObject().put("_type", "gradio.FileData"))
        val payload = org.json.JSONObject().put("data", org.json.JSONArray().apply {
            put(imageData)
            put(videoData)
            put("Preserve the reference character's identity, facial features, hairstyle, clothing and proportions. Transfer the body movement, gestures, head motion and timing from the driving video. Keep the character consistent across frames.")
            put(2.0)
            put(480)
            put(384)
            put(6)
            put(1.0)
            put(5.0)
            put("")
            put(0)
        })
        val call = java.net.URL("$WAN_SPACE/gradio_api/call/animate").openConnection() as java.net.HttpURLConnection
        call.requestMethod = "POST"
        call.connectTimeout = 30000
        call.readTimeout = 30000
        call.doOutput = true
        call.setRequestProperty("Content-Type", "application/json")
        call.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
        val callBody = (if (call.responseCode in 200..299) call.inputStream else call.errorStream).bufferedReader().use { it.readText() }
        if (call.responseCode !in 200..299) throw IllegalStateException("API отклонил запрос (${call.responseCode}): ${callBody.take(300)}")
        val eventId = org.json.JSONObject(callBody).optString("event_id")
        if (eventId.isBlank()) throw IllegalStateException("Сервис не вернул ID задачи")
        val event = java.net.URL("$WAN_SPACE/gradio_api/call/animate/$eventId").openConnection() as java.net.HttpURLConnection
        event.connectTimeout = 30000
        event.readTimeout = 1800000
        val stream = event.inputStream.bufferedReader()
        var outputPath: String? = null
        while (true) {
            val line = stream.readLine() ?: break
            if (line.startsWith("data:")) {
                val json = line.removePrefix("data:").trim()
                if (json == "null" || json.isBlank()) continue
                val arr = org.json.JSONArray(json)
                val first = arr.optJSONObject(0)
                val path = first?.optString("path")
                if (!path.isNullOrBlank() && path != "null") {
                    outputPath = path
                    break
                }
                val error = arr.optString(0)
                if (error.isNotBlank() && error != "null") throw IllegalStateException(error.take(400))
            }
        }
        stream.close()
        if (outputPath.isNullOrBlank()) throw IllegalStateException("Сервис завершил задачу без MP4")
        return if (outputPath.startsWith("http")) outputPath else "$WAN_SPACE/gradio_api/file=${java.net.URLEncoder.encode(outputPath, "UTF-8")}"
    } finally {
        imageFile.delete()
        videoFile.delete()
    }
}

private fun uploadGradioFile(file: java.io.File, baseUrl: String = WAN_SPACE): String {
    val boundary = "FreeGenBoundary${System.currentTimeMillis()}"
    val connection = java.net.URL("$baseUrl/gradio_api/upload").openConnection() as java.net.HttpURLConnection
    connection.requestMethod = "POST"
    connection.connectTimeout = 30000
    connection.readTimeout = 120000
    connection.doOutput = true
    connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
    connection.outputStream.use { out ->
        out.write("--$boundary\r\n".toByteArray())
        out.write("Content-Disposition: form-data; name=\"files\"; filename=\"${file.name}\"\r\n".toByteArray())
        out.write("Content-Type: ${if (file.extension == "mp4") "video/mp4" else "image/jpeg"}\r\n\r\n".toByteArray())
        file.inputStream().use { it.copyTo(out) }
        out.write("\r\n--$boundary--\r\n".toByteArray())
    }
    val body = (if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream).bufferedReader().use { it.readText() }
    if (connection.responseCode !in 200..299) throw IllegalStateException("Загрузка файла не удалась (${connection.responseCode})")
    return org.json.JSONArray(body).optString(0).takeIf { it.isNotBlank() }
        ?: throw IllegalStateException("Сервис не принял файл")
}

private fun copyUriToCache(context: Context, uri: Uri, prefix: String, suffix: String): java.io.File {
    val file = java.io.File.createTempFile(prefix, suffix, context.cacheDir)
    context.contentResolver.openInputStream(uri)?.use { input ->
        file.outputStream().use { output -> input.copyTo(output) }
    } ?: throw IllegalStateException("Не удалось прочитать выбранный файл")
    return file
}

@Composable
private fun InfoScreen(title: String, body: String, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Bg).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
            Text(title, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
            Text(body, color = Color.White, modifier = Modifier.padding(18.dp), lineHeight = 22.sp)
        }
    }
}
