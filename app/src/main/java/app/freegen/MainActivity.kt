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
    var webView by remember { mutableStateOf<WebView?>(null) }
    var chooserCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }
    var loading by remember { mutableStateOf(true) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        chooserCallback?.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data))
        chooserCallback = null
    }
    Column(Modifier.fillMaxSize().background(Bg)) {
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Назад", tint = Color.White) }
            Column(Modifier.weight(1f)) {
                Text("Захват движения", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Перенос движений на персонажа • Wan-Animate-2", color = Muted, fontSize = 11.sp)
            }
            IconButton(onClick = { webView?.reload() }) { Icon(Icons.Default.Refresh, "Обновить", tint = Color.White) }
        }
        Card(Modifier.fillMaxWidth().padding(horizontal = 12.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
            Text("Бесплатный публичный запуск. В форме движка выбери видео с движением и фото персонажа. Очередь и доступность контролирует Hugging Face; FreeGen не списывает оплату.", color = Muted, modifier = Modifier.padding(12.dp), fontSize = 12.sp)
        }
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        AndroidView(factory = { _ ->
            WebView(context).apply {
                webView = this
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.allowFileAccess = false
                settings.allowContentAccess = true
                CookieManager.getInstance().setAcceptCookie(true)
                CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                webViewClient = object : WebViewClient() {
                    override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) { loading = true }
                    override fun onPageFinished(view: WebView?, url: String?) { loading = false }
                }
                webChromeClient = object : WebChromeClient() {
                    override fun onShowFileChooser(view: WebView?, callback: ValueCallback<Array<Uri>>?, params: FileChooserParams?): Boolean {
                        chooserCallback?.onReceiveValue(null)
                        chooserCallback = callback
                        return try {
                            picker.launch(params?.createIntent() ?: Intent(Intent.ACTION_GET_CONTENT).apply { type = "*/*"; addCategory(Intent.CATEGORY_OPENABLE) })
                            true
                        } catch (_: Exception) {
                            chooserCallback?.onReceiveValue(null)
                            chooserCallback = null
                            false
                        }
                    }
                }
                setDownloadListener { url, agent, disposition, mime, _ ->
                    try {
                        val request = DownloadManager.Request(Uri.parse(url)).setMimeType(mime)
                            .addRequestHeader("User-Agent", agent)
                            .setTitle(URLUtil.guessFileName(url, disposition, mime))
                            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                            .setDestinationInExternalPublicDir(Environment.DIRECTORY_MOVIES, URLUtil.guessFileName(url, disposition, mime))
                        (context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
                        Toast.makeText(context, "Скачивание началось", Toast.LENGTH_SHORT).show()
                    } catch (_: Exception) { Toast.makeText(context, "Не удалось скачать файл", Toast.LENGTH_SHORT).show() }
                }
                loadUrl(SPACE_URL)
            }
        }, modifier = Modifier.fillMaxSize(), update = { view -> webView = view })
    }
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
