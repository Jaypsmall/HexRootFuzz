package com.jaylizapp.hexrootfuzz

import android.app.Application
import android.os.Environment
import android.util.Base64
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import kotlin.random.Random

data class Finding(
    val url: String,
    val status: Int,
    val size: Long,
    val words: Int,
    val lines: Int,
    val timestamp: Long = System.currentTimeMillis()
)

class HexViewModel(application: Application) : AndroidViewModel(application) {
    private val shellExecutor = ShellExecutor()
    private val wordlistGenerator = WordlistGenerator()
    private val client = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    companion object {
        private val staticLogs = mutableStateListOf<String>()
        private var isExecutorInitialized = false
        private val staticFindings = mutableStateListOf<Finding>()
    }

    private val baseDir = File(Environment.getExternalStorageDirectory(), "HexRootFuzz").apply {
        if (!exists()) mkdirs()
    }
    
    private val wordlistsDir = File(baseDir, "wordlists").apply {
        if (!exists()) mkdirs()
    }

    val logs: MutableList<String> get() = staticLogs
    val findings: MutableList<Finding> get() = staticFindings

    var isDarkMode by mutableStateOf(true)
    var isRunning by mutableStateOf(false)
        private set

    var isPortalRunning by mutableStateOf(false)
        private set

    var portalType by mutableStateOf("ABYSSAL") // ABYSSAL, CHAOS, VOID

    // LED States: READY (Purple), RUNNING (Yellow Blink), FINISHED (Red)
    var ledState by mutableStateOf("READY")

    // Progress Stats
    var progressTested by mutableIntStateOf(0)
    var progressTotal by mutableIntStateOf(0)

    // Fuzzing States - Manual handling for LED update
    private var _fuzzTarget by mutableStateOf("http://example.com/FUZZ")
    var fuzzTarget: String
        get() = _fuzzTarget
        set(value) { _fuzzTarget = value; ledState = "READY" }

    private var _fuzzWordlist by mutableStateOf("${wordlistsDir.absolutePath}/common.txt")
    var fuzzWordlist: String
        get() = _fuzzWordlist
        set(value) { _fuzzWordlist = value; ledState = "READY" }

    private var _fuzzOptions by mutableStateOf("-mc 200")
    var fuzzOptions: String
        get() = _fuzzOptions
        set(value) { _fuzzOptions = value; ledState = "READY" }

    private var _fuzzTool by mutableStateOf("ffuf")
    var fuzzTool: String
        get() = _fuzzTool
        set(value) { _fuzzTool = value; ledState = "READY" }

    // Password States
    var passTarget by mutableStateOf("192.168.1.100")
    var passService by mutableStateOf("ssh")
    var passUserlist by mutableStateOf("${wordlistsDir.absolutePath}/common.txt")
    var passPasslist by mutableStateOf("${wordlistsDir.absolutePath}/passwords.txt")
    var passAuth by mutableStateOf(false)

    // Wordlist PRO States
    var wlBaseFile by mutableStateOf("${wordlistsDir.absolutePath}/common.txt")
    var wlCase by mutableStateOf(true)
    var wlLeet by mutableStateOf(false)
    var wlPrefixes by mutableStateOf("admin,root,sys")
    var wlSuffixes by mutableStateOf("2025,123")
    var wlNumbers by mutableStateOf(false)

    init {
        if (!isExecutorInitialized) {
            isExecutorInitialized = true
            logs.add("[INFO] Hex Suite Pro initialized.")
            
            viewModelScope.launch(Dispatchers.IO) {
                copyAssetsToStorage()
                shellExecutor.executeCommand("id", true)
                
                shellExecutor.output.collect { line ->
                    parseOutput(line)
                }
            }
        }
    }

    private fun parseOutput(line: String) {
        // Limpiar códigos ANSI de control (como el [2K)
        val cleanLine = line.replace(Regex("\u001B\\[[;\\d]*m"), "").replace(Regex("\u001B\\[[;\\d]*[A-Za-z]"), "").trim()
        if (cleanLine.isEmpty()) return

        // Regex para FFUF: captura el path y los metadatos
        val ffufRegex = Regex("""^([^\s]+)\s+\[Status:\s+(\d+),\s+Size:\s+(\d+),\s+Words:\s+(\d+),\s+Lines:\s+(\d+).*\]""")
        val match = ffufRegex.find(cleanLine)
        
        if (match != null) {
            try {
                val path = match.groupValues[1]
                val status = match.groupValues[2].toInt()
                val size = match.groupValues[3].toLong()
                val words = match.groupValues[4].toInt()
                val lines = match.groupValues[5].toInt()
                
                if (status in 200..399 || status == 401 || status == 403) {
                    val fullUrl = if (fuzzTarget.contains("FUZZ")) fuzzTarget.replace("FUZZ", path) else "$fuzzTarget/$path"
                    val finding = Finding(fullUrl, status, size, words, lines)
                    viewModelScope.launch(Dispatchers.Main) {
                        staticFindings.add(0, finding)
                        progressTested++
                    }
                    return
                }
            } catch (e: Exception) {}
        }

        if (cleanLine.contains("Status: 404") || cleanLine.contains("404 Not Found")) {
            viewModelScope.launch(Dispatchers.Main) { progressTested++ }
            return
        }

        logs.add(cleanLine)
        if (logs.size > 1000) logs.removeAt(0)
    }

    fun runFuzz(useRoot: Boolean) {
        if (isRunning) return
        // No borramos findings aquí para que persistan
        progressTested = 0
        ledState = "RUNNING"
        
        val termuxGoBin = $$"/data/data/com.termux/files/home/go/bin"
        val fullCmd = when (fuzzTool) {
            "ffuf" -> "$termuxGoBin/ffuf -w $fuzzWordlist -u $fuzzTarget $fuzzOptions"
            "gobuster" -> "gobuster dir -w $fuzzWordlist -u $fuzzTarget $fuzzOptions"
            else -> ""
        }

        if (fullCmd.isNotEmpty()) {
            execute(fullCmd, useRoot)
        }
    }

    fun runPassAudit(useRoot: Boolean) {
        if (isRunning || !passAuth) return
        // No borramos findings aquí para que persistan
        ledState = "RUNNING"
        val cmd = "hydra -L $passUserlist -P $passPasslist $passTarget $passService"
        execute(cmd, useRoot)
    }

    private fun execute(cmd: String, useRoot: Boolean) {
        viewModelScope.launch {
            isRunning = true
            logs.add("[INFO] Starting: $cmd")
            shellExecutor.executeCommand(cmd, useRoot)
            isRunning = false
            ledState = "FINISHED"
            logs.add("[SUCCESS] Finished execution")
        }
    }

    fun runPortalFinal() {
        if (isPortalRunning || isRunning) return
        val target = fuzzTarget.replace("/FUZZ", "").replace("http://", "").replace("https://", "").trim()
        if (target.isEmpty()) {
            logs.add("❗ Necesito objetivo para abrir el Portal Final.")
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            isPortalRunning = true
            ledState = "RUNNING"
            staticFindings.clear()
            progressTested = 0
            logs.add("🔱 PORTAL [$portalType] ABIERTO SOBRE: $target")

            // === Fingerprinting demoníaco ===
            val techSignatures = mapOf(
                "WordPress" to listOf("wp-content", "wp-json", "xmlrpc.php"),
                "Joomla" to listOf("joomla", "com_content"),
                "Drupal" to listOf("drupal", "sites/default"),
                "Laravel" to listOf("XSRF-TOKEN", "laravel_session"),
                "Spring" to listOf("JSESSIONID", "spring")
            )

            val detected = mutableSetOf<String>()
            try {
                val request = Request.Builder().url("https://$target").build()
                client.newCall(request).execute().use { response ->
                    val body = response.body?.string() ?: ""
                    val headers = response.headers.toString()
                    techSignatures.forEach { (tech, sigs) ->
                        if (sigs.any { it in body || it in headers }) detected.add(tech)
                    }
                }
            } catch (e: Exception) {}

            if (detected.isNotEmpty()) {
                logs.add("🔥 Tecnologías detectadas: ${detected.joinToString(", ")}")
            }

            // === Mutador Genético Evolutivo Basado en Tipo ===
            val basePayloads = when(portalType) {
                "ABYSSAL" -> listOf("admin", "login", "config", "backup", "shell", "root", "server", "debug")
                "CHAOS" -> listOf(".env", "composer.json", "package.json", ".git/config", "Dockerfile", "config.php", "settings.py")
                "VOID" -> listOf("api/v1", "v2", "swagger", "graphql", "rest", "internal", "metrics", "health")
                else -> listOf("index", "home")
            }

            val evolved = mutableListOf<String>()
            val iterations = if (portalType == "CHAOS") 250 else 150
            repeat(iterations) {
                evolved.add(mutate(basePayloads.random()))
            }

            val wafBypass = when(portalType) {
                "ABYSSAL" -> listOf("%2e/", "..%2F", "%2e%2e%2f", ";%0aid", "|id", "$(id)", "`id`")
                "CHAOS" -> listOf(".%2e/", "....//", "/./", "//", "/%2f", "/%5c")
                "VOID" -> listOf("?debug=1", "?alt=json", ".json", ".xml", "/.well-known/", "/robots.txt")
                else -> emptyList()
            }

            val finalPayloads = evolved.flatMap { e -> listOf(e) + wafBypass.map { b -> e + b } }.distinct()

            logs.add("⚡ Payloads generados en Portal [$portalType]: ${finalPayloads.size}")

            // === Ataque Adaptativo ===
            finalPayloads.forEach { payload ->
                if (!isPortalRunning) return@forEach
                adaptiveStrike(target, payload)
            }

            isPortalRunning = false
            ledState = "FINISHED"
            logs.add("[SUCCESS] Portal [$portalType] completado — Satanás está complacido.")
        }
    }

    private fun mutate(payload: String): String {
        return when (Random.nextInt(5)) {
            0 -> payload.reversed()
            1 -> payload + Random.nextInt(1000).toString()
            2 -> payload.replace("a", "@").replace("e", "3")
            3 -> Base64.encodeToString(payload.toByteArray(), Base64.NO_WRAP)
            4 -> MessageDigest.getInstance("MD5").digest(payload.toByteArray()).joinToString("") { "%02x".format(it) }
            else -> payload
        }
    }

    private suspend fun adaptiveStrike(target: String, p: String) {
        val url = "https://$target/$p"
        try {
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                val code = response.code
                val body = response.body?.string() ?: ""
                
                withContext(Dispatchers.Main) { progressTested++ }

                if (code in listOf(200, 302, 403)) {
                    val finding = Finding(url, code, response.body?.contentLength() ?: 0, 0, 0)
                    viewModelScope.launch(Dispatchers.Main) {
                        staticFindings.add(0, finding)
                        logs.add("🔥 HIT Adaptativo: $url → $code")
                    }
                    // Mutaciones automáticas (recursividad limitada)
                    repeat(2) {
                        val variant = mutate(p)
                        // Petición simple sin procesar para aprendizaje del servidor
                        val reqVar = Request.Builder().url("https://$target/$variant").build()
                        client.newCall(reqVar).execute().close()
                    }
                }

                if ("uid=" in body) {
                    logs.add("💣 RCE DETECTADA: $url")
                }
                if ("root:x:" in body) {
                    logs.add("💀 LFI CRÍTICO: $url")
                }
            }
        } catch (e: Exception) {}
    }

    fun stopPortal() {
        isPortalRunning = false
        isRunning = false
        shellExecutor.stop()
        ledState = "FINISHED"
        logs.add("[INFO] Operación abortada por el usuario.")
    }

    fun clearLogs() {
        logs.clear()
    }

    fun clearFindings() {
        staticFindings.clear()
        progressTested = 0
    }

    fun generateWordlist() {
        viewModelScope.launch {
            isRunning = true
            logs.add("[INFO] Starting Wordlist Generation...")
            try {
                val inputFile = File(wlBaseFile)
                if (!inputFile.exists()) {
                    logs.add("[ERROR] Input file does not exist: $wlBaseFile")
                    return@launch
                }
                val outputFile = File(baseDir, "generated_${System.currentTimeMillis()}.txt")
                val prefixes = wlPrefixes.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                val suffixes = wlSuffixes.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                var total = 0
                outputFile.bufferedWriter().use { writer ->
                    inputFile.bufferedReader().forEachLine { line ->
                        val word = line.trim()
                        if (word.isNotEmpty()) {
                            val variants = wordlistGenerator.transformWord(word, wlCase, wlLeet, prefixes, suffixes, wlNumbers)
                            variants.forEach {
                                writer.write(it); writer.newLine()
                                total++
                            }
                        }
                    }
                }
                logs.add("[SUCCESS] Wordlist generated: ${outputFile.name} ($total lines)")
            } catch (e: Exception) {
                logs.add("[ERROR] ${e.message}")
            } finally {
                isRunning = false
            }
        }
    }

    private fun copyAssetsToStorage() {
        try {
            val assets = getApplication<Application>().assets
            val files = assets.list("wordlists") ?: return
            files.forEach { fileName ->
                val outFile = File(wordlistsDir, fileName)
                if (!outFile.exists()) {
                    assets.open("wordlists/$fileName").use { input ->
                        outFile.outputStream().use { output -> input.copyTo(output) }
                    }
                    logs.add("[INFO] Wordlist copied: $fileName")
                }
            }
        } catch (e: Exception) {
            logs.add("[ERROR] Failed to copy assets: ${e.message}")
        }
    }

    fun installTools() {
        val termuxPkg = "/data/data/com.termux/files/usr/bin/pkg"
        val cmd = "$termuxPkg update && $termuxPkg upgrade -y && $termuxPkg install golang git -y && " +
                 "export HOME=/data/data/com.termux/files/home && " +
                 "/data/data/com.termux/files/usr/bin/go install github.com/ffuf/ffuf/v2@latest && " +
                 "$termuxPkg install gobuster hydra -y"
        execute(cmd, true)
    }

    fun abortExecution() {
        isRunning = false
        isPortalRunning = false
        shellExecutor.stop()
        ledState = "FINISHED"
        logs.add("[INFO] Operación abortada.")
    }
}
