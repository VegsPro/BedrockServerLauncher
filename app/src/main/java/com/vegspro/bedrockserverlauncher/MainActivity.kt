package com.vegspro.bedrockserverlauncher

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vegspro.bedrockserverlauncher.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BedrockServerLauncherTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ServerLauncherScreen()
                }
            }
        }
    }
}

enum class ServerState {
    NOT_CREATED, STOPPED, STARTING, RUNNING, STOPPING
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServerLauncherScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var serverState by remember { mutableStateOf(ServerState.NOT_CREATED) }
    var serverIp by remember { mutableStateOf("—") }
    var serverPort by remember { mutableStateOf("19132") }
    var serverName by remember { mutableStateOf("My Bedrock Server") }
    var logs by remember { mutableStateOf(listOf<String>()) }
    var progress by remember { mutableFloatStateOf(0f) }

    fun addLog(msg: String) {
        val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        logs = (listOf("[$time] $msg") + logs).take(50)
    }

    fun copyToClipboard(text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Server Address", text))
        Toast.makeText(context, "Скопировано: $text", Toast.LENGTH_SHORT).show()
    }

    fun createServer() {
        if (serverState != ServerState.NOT_CREATED && serverState != ServerState.STOPPED) return
        scope.launch {
            serverState = ServerState.STARTING
            progress = 0f
            addLog("Создание сервера Minecraft Bedrock 1.21.132...")
            delay(400)
            progress = 0.25f
            addLog("Генерация server.properties...")
            delay(500)
            progress = 0.5f
            addLog("Подготовка мира и конфигурации...")
            delay(600)
            progress = 0.75f
            // Simulate public endpoint (in real app would use tunnel service)
            val mockIp = "play.${UUID.randomUUID().toString().take(8)}.bedrock.local"
            serverIp = mockIp
            serverPort = "19132"
            delay(400)
            progress = 1f
            serverState = ServerState.STOPPED
            addLog("Сервер создан. Нажмите «Запустить» чтобы стартовать.")
            addLog("Примечание: это лаунчер-UI. Для реального 24/7 хостинга используйте VPS или специализированные приложения.")
        }
    }

    fun toggleServer() {
        when (serverState) {
            ServerState.STOPPED -> {
                scope.launch {
                    serverState = ServerState.STARTING
                    progress = 0f
                    addLog("Запуск Bedrock Dedicated Server 1.21.132...")
                    delay(500)
                    progress = 0.3f
                    addLog("Загрузка мира...")
                    delay(700)
                    progress = 0.6f
                    addLog("Открытие порта $serverPort (UDP)...")
                    delay(500)
                    progress = 0.85f
                    addLog("Сервер готов к подключениям.")
                    delay(300)
                    progress = 1f
                    serverState = ServerState.RUNNING
                    addLog(">>> Сервер работает. Адрес: $serverIp:$serverPort")
                }
            }
            ServerState.RUNNING -> {
                scope.launch {
                    serverState = ServerState.STOPPING
                    addLog("Остановка сервера...")
                    delay(800)
                    serverState = ServerState.STOPPED
                    addLog("Сервер остановлен.")
                }
            }
            else -> {}
        }
    }

    val statusColor by animateColorAsState(
        when (serverState) {
            ServerState.RUNNING -> McGreen
            ServerState.STARTING, ServerState.STOPPING -> McWarning
            ServerState.STOPPED -> McStone
            ServerState.NOT_CREATED -> McDirt
        },
        label = "statusColor"
    )

    val statusText = when (serverState) {
        ServerState.NOT_CREATED -> "Не создан"
        ServerState.STOPPED -> "Остановлен"
        ServerState.STARTING -> "Запуск..."
        ServerState.RUNNING -> "Работает 24/7"
        ServerState.STOPPING -> "Остановка..."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(McBg, Color(0xFF0A140A), McBg)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Text(
            text = "BEDROCK SERVER",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            ),
            color = McGreen
        )
        Text(
            text = "Launcher  •  1.21.132",
            style = MaterialTheme.typography.bodyMedium,
            color = McGreenLight.copy(alpha = 0.7f)
        )

        Spacer(Modifier.height(24.dp))

        // Status Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = McSurface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(RoundedCornerShape(50))
                            .background(statusColor)
                    )
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.titleMedium,
                        color = statusColor,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (serverState == ServerState.STARTING || serverState == ServerState.STOPPING) {
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = McGreen,
                        trackColor = McSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Address Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = McSurface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "АДРЕС СЕРВЕРА",
                    style = MaterialTheme.typography.labelMedium,
                    color = McGreenLight.copy(alpha = 0.6f)
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (serverIp == "—") "Создайте сервер" else "$serverIp:$serverPort",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = McOnBg,
                        modifier = Modifier.weight(1f)
                    )
                    if (serverIp != "—") {
                        IconButton(onClick = {
                            copyToClipboard("$serverIp:$serverPort")
                        }) {
                            Icon(
                                Icons.Outlined.ContentCopy,
                                contentDescription = "Копировать",
                                tint = McGreen
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Версия: 1.21.132  •  Порт: $serverPort (UDP)",
                    style = MaterialTheme.typography.bodySmall,
                    color = McGreenLight.copy(alpha = 0.5f)
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // Two main buttons
        val canCreate = serverState == ServerState.NOT_CREATED || serverState == ServerState.STOPPED
        val canToggle = serverState == ServerState.STOPPED || serverState == ServerState.RUNNING
        val isBusy = serverState == ServerState.STARTING || serverState == ServerState.STOPPING

        // Create button
        Button(
            onClick = { createServer() },
            enabled = canCreate && !isBusy,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = McGreenDark,
                contentColor = McGreenLight,
                disabledContainerColor = McSurfaceVariant,
                disabledContentColor = McStone
            )
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (serverState == ServerState.NOT_CREATED) "Создать сервер" else "Пересоздать",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        Spacer(Modifier.height(12.dp))

        // Start / Stop button
        Button(
            onClick = { toggleServer() },
            enabled = canToggle && !isBusy,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (serverState == ServerState.RUNNING) McError else McGreen,
                contentColor = Color.Black,
                disabledContainerColor = McSurfaceVariant,
                disabledContentColor = McStone
            )
        ) {
            Icon(
                if (serverState == ServerState.RUNNING) Icons.Default.Stop else Icons.Default.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = if (serverState == ServerState.RUNNING) "Остановить" else "Запустить",
                fontWeight = FontWeight.Black,
                fontSize = 18.sp
            )
        }

        Spacer(Modifier.height(24.dp))

        // Info
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = McSurfaceVariant.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Как это работает",
                    style = MaterialTheme.typography.titleSmall,
                    color = McGreen,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Это лаунчер с удобным интерфейсом. Для настоящего 24/7 сервера с постоянным публичным IP рекомендуется VPS (Oracle Cloud free tier, Hetzner и т.д.) или специализированные Android-приложения с туннелем (Anvil-MC и аналоги). Официальный BDS 1.21.132 работает на Windows / Ubuntu.",
                    style = MaterialTheme.typography.bodySmall,
                    color = McOnBg.copy(alpha = 0.75f),
                    lineHeight = 18.sp
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Logs
        Text(
            text = "ЛОГИ",
            style = MaterialTheme.typography.labelMedium,
            color = McGreenLight.copy(alpha = 0.6f),
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(Modifier.height(8.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp, max = 220.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0A120A)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                if (logs.isEmpty()) {
                    Text(
                        text = "Логи появятся после создания сервера…",
                        color = McStone,
                        style = MaterialTheme.typography.bodySmall
                    )
                } else {
                    logs.forEach { line ->
                        Text(
                            text = line,
                            color = McGreenLight.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp
                            ),
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        Text(
            text = "VegsPro  •  Bedrock Server Launcher 1.0",
            style = MaterialTheme.typography.labelSmall,
            color = McStone,
            textAlign = TextAlign.Center
        )
    }
}
