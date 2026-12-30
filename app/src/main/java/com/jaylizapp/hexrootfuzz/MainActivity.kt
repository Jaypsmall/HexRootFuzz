package com.jaylizapp.hexrootfuzz

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsInputComponent
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jaylizapp.hexrootfuzz.ui.theme.HexAccent
import com.jaylizapp.hexrootfuzz.ui.theme.HexAccentLow
import com.jaylizapp.hexrootfuzz.ui.theme.HexBg
import com.jaylizapp.hexrootfuzz.ui.theme.HexOk
import com.jaylizapp.hexrootfuzz.ui.theme.HexPanel
import com.jaylizapp.hexrootfuzz.ui.theme.HexRootFuzzTheme
import com.jaylizapp.hexrootfuzz.ui.theme.HexText
import com.jaylizapp.hexrootfuzz.ui.theme.HexWhite
import com.jaylizapp.hexrootfuzz.ui.theme.LightAccent
import com.jaylizapp.hexrootfuzz.ui.theme.LightAccentLow
import com.jaylizapp.hexrootfuzz.ui.theme.LightBg
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        checkPermissions()
        enableEdgeToEdge()
        setContent {
            val viewModel: HexViewModel = viewModel()
            HexRootFuzzTheme(darkTheme = viewModel.isDarkMode) {
                HexApp(viewModel)
            }
        }
    }

    private fun checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                try {
                    val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                    intent.addCategory("android.intent.category.DEFAULT")
                    intent.data =
                        String.format("package:%s", applicationContext.packageName).toUri()
                    startActivity(intent)
                } catch (e: Exception) {
                    val intent = Intent()
                    intent.action = Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION
                    startActivity(intent)
                }
            }
        } else {
            val permissions = arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
            if (permissions.any { ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }) {
                ActivityCompat.requestPermissions(this, permissions, 100)
            }
        }
    }
}

@Composable
fun StatusLed(state: String) {
    val infiniteTransition = rememberInfiniteTransition(label = "led")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blink"
    )

    val color = when (state) {
        "READY" -> Color(0xFF9C27B0) // Morado
        "RUNNING" -> Color(0xFFFFEB3B) // Amarillo
        "FINISHED" -> Color.Red
        else -> Color.Gray
    }

    val finalAlpha = if (state == "RUNNING") alpha else 1f

    Box(
        modifier = Modifier
            .size(16.dp)
            .background(color.copy(alpha = finalAlpha), androidx.compose.foundation.shape.CircleShape)
            .border(1.dp, color, androidx.compose.foundation.shape.CircleShape)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HexApp(viewModel: HexViewModel = viewModel()) {
    val tabs = listOf("Fuzzing", "Password", "Wordlist", "Portal", "Logs", "Setup")
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val coroutineScope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    
    var showMenu by remember { mutableStateOf(false) }
    val isDarkMode = viewModel.isDarkMode

    // Sincronizar colores de las barras del sistema (Iconos claros en modo dark, oscuros en light)
    val context = androidx.compose.ui.platform.LocalContext.current
    SideEffect {
        val activity = context as ComponentActivity
        activity.enableEdgeToEdge(
            statusBarStyle = if (isDarkMode) {
                SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
            }
        )
    }

    val currentAccent = if (isDarkMode) HexAccent else LightAccent
    val currentBg = if (isDarkMode) HexBg else LightBg
    val currentPanel = if (isDarkMode) HexPanel else Color.White
    val currentText = if (isDarkMode) Color.White else Color.Black

    val titleShadow = Shadow(
        color = Color.Black.copy(alpha = 0.5f),
        offset = Offset(4f, 4f),
        blurRadius = 8f
    )

    val hexTitle = buildAnnotatedString {
        val capsStyle = SpanStyle(
            color = currentAccent,
            fontWeight = FontWeight.Black,
            shadow = titleShadow,
            fontFamily = FontFamily.Monospace
        )
        val themeStyle = SpanStyle(
            color = currentText,
            fontWeight = FontWeight.Black,
            shadow = titleShadow,
            fontFamily = FontFamily.Monospace
        )

        withStyle(style = capsStyle) { append("HEXROOT") }
        withStyle(style = themeStyle) { append("FUZZ") }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = currentBg,
                drawerContentColor = currentText,
                modifier = Modifier.width(300.dp),
                windowInsets = WindowInsets(0, 0, 0, 0) // Desactivamos insets automáticos para mayor control
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(currentAccent.copy(alpha = 0.15f), Color.Transparent)
                            )
                        )
                        .statusBarsPadding(), // Empuja el contenido debajo de la barra de notificaciones
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            modifier = Modifier.size(64.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = currentAccent.copy(alpha = 0.1f),
                            border = BorderStroke(1.dp, currentAccent)
                        ) {
                            Image(
                                painter = painterResource(R.drawable.fuzz_icon22),
                                contentDescription = "HexRootFuzz",
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "HEX ROOT",
                            color = currentAccent,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 2.sp
                        )
                        Text(
                            "FUZZ PRO",
                            color = currentText,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )
                    }
                }
                HorizontalDivider(color = currentAccent.copy(alpha = 0.3f))
                
                NavigationDrawerItem(
                    label = { Text("Fuzzing", fontFamily = FontFamily.Monospace) },
                    selected = pagerState.currentPage == 0,
                    onClick = {
                        coroutineScope.launch { 
                            pagerState.animateScrollToPage(0)
                            drawerState.close()
                        }
                    },
                    icon = { Icon(Icons.Default.Language, contentDescription = null) },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = currentAccent.copy(alpha = 0.1f),
                        selectedTextColor = currentAccent,
                        selectedIconColor = currentAccent,
                        unselectedTextColor = currentText,
                        unselectedIconColor = currentText.copy(alpha = 0.6f)
                    )
                )
                NavigationDrawerItem(
                    label = { Text("Password Audit", fontFamily = FontFamily.Monospace) },
                    selected = pagerState.currentPage == 1,
                    onClick = {
                        coroutineScope.launch { 
                            pagerState.animateScrollToPage(1)
                            drawerState.close()
                        }
                    },
                    icon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = currentAccent.copy(alpha = 0.1f),
                        selectedTextColor = currentAccent,
                        selectedIconColor = currentAccent,
                        unselectedTextColor = currentText,
                        unselectedIconColor = currentText.copy(alpha = 0.6f)
                    )
                )
                NavigationDrawerItem(
                    label = { Text("Wordlist Pro", fontFamily = FontFamily.Monospace) },
                    selected = pagerState.currentPage == 2,
                    onClick = {
                        coroutineScope.launch { 
                            pagerState.animateScrollToPage(2)
                            drawerState.close()
                        }
                    },
                    icon = { Icon(Icons.Default.AutoFixHigh, contentDescription = null) },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = currentAccent.copy(alpha = 0.1f),
                        selectedTextColor = currentAccent,
                        selectedIconColor = currentAccent,
                        unselectedTextColor = currentText,
                        unselectedIconColor = currentText.copy(alpha = 0.6f)
                    )
                )
                NavigationDrawerItem(
                    label = { Text("Portal Final", fontFamily = FontFamily.Monospace) },
                    selected = pagerState.currentPage == 3,
                    onClick = {
                        coroutineScope.launch { 
                            pagerState.animateScrollToPage(3)
                            drawerState.close()
                        }
                    },
                    icon = { Icon(Icons.Default.AllInclusive, contentDescription = null) },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = currentAccent.copy(alpha = 0.1f),
                        selectedTextColor = currentAccent,
                        selectedIconColor = currentAccent,
                        unselectedTextColor = currentText,
                        unselectedIconColor = currentText.copy(alpha = 0.6f)
                    )
                )
                NavigationDrawerItem(
                    label = { Text("Logs & Console", fontFamily = FontFamily.Monospace) },
                    selected = pagerState.currentPage == 4,
                    onClick = {
                        coroutineScope.launch { 
                            pagerState.animateScrollToPage(4)
                            drawerState.close()
                        }
                    },
                    icon = { Icon(Icons.Default.Terminal, contentDescription = null) },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = currentAccent.copy(alpha = 0.1f),
                        selectedTextColor = currentAccent,
                        selectedIconColor = currentAccent,
                        unselectedTextColor = currentText,
                        unselectedIconColor = currentText.copy(alpha = 0.6f)
                    )
                )
                NavigationDrawerItem(
                    label = { Text("Tool Setup", fontFamily = FontFamily.Monospace) },
                    selected = pagerState.currentPage == 5,
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(5)
                            drawerState.close()
                        }
                    },
                    icon = { Icon(Icons.Default.Build, contentDescription = null) },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = currentAccent.copy(alpha = 0.1f),
                        selectedTextColor = currentAccent,
                        selectedIconColor = currentAccent,
                        unselectedTextColor = currentText,
                        unselectedIconColor = currentText.copy(alpha = 0.6f)
                    )
                )
                
                NavigationDrawerItem(
                    label = { Text(if(isDarkMode) "Light Mode" else "Dark Mode", fontFamily = FontFamily.Monospace) },
                    selected = false,
                    onClick = { viewModel.isDarkMode = !viewModel.isDarkMode },
                    icon = { Icon(Icons.Default.DarkMode, contentDescription = null) },
                    colors = NavigationDrawerItemDefaults.colors(
                        unselectedTextColor = currentText,
                        unselectedIconColor = currentAccent
                    )
                )
                
                Spacer(modifier = Modifier.weight(1f))
                
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .navigationBarsPadding(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "HexRootFuzz v1.0.3",
                        color = currentText.copy(alpha = 0.5f),
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Created by JAYLIZ with ❤️",
                        color = currentText.copy(alpha = 0.4f),
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                Surface(
                    color = if (isDarkMode) Color(0xFF121212) else Color(0xFFF8F9FA),
                    modifier = Modifier.statusBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { coroutineScope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu", tint = currentAccent)
                        }
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(R.drawable.fuzz_icon22),
                                    contentDescription = "HexRootFuzz",
                                    modifier = Modifier.size(30.dp)
                                )
                                Spacer(Modifier.width(7.dp))
                                Text(text = hexTitle, fontSize = 24.sp)
                            }
                        }
                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = currentAccent)
                            }
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false },
                                modifier = Modifier.background(currentPanel)
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Limpiar Consola", color = currentText, fontFamily = FontFamily.Monospace) },
                                    onClick = {
                                        viewModel.clearLogs()
                                        showMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Instalar Herramientas", color = currentText, fontFamily = FontFamily.Monospace) },
                                    onClick = {
                                        coroutineScope.launch { pagerState.animateScrollToPage(5) }
                                        showMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
            },
            bottomBar = {
                PrimaryTabRow(
                    selectedTabIndex = pagerState.currentPage,
                    containerColor = currentBg,
                    contentColor = currentAccent,
                    modifier = Modifier.navigationBarsPadding(),
                    divider = {}
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = pagerState.currentPage == index,
                            onClick = { 
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(index)
                                }
                            },
                            text = { 
                                Text(
                                    title, 
                                    fontFamily = FontFamily.Monospace, 
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Visible
                                ) 
                            }
                        )
                    }
                }
            },
            containerColor = currentBg
        ) { innerPadding ->
            Column(modifier = Modifier.padding(innerPadding).fillMaxSize().background(currentBg)) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.Top
                ) { page ->
                    when (page) {
                        0 -> FuzzingScreen(viewModel)
                        1 -> PasswordScreen(viewModel)
                        2 -> WordlistScreen(viewModel)
                        3 -> PortalScreen(viewModel)
                        4 -> LogsScreen(viewModel)
                        5 -> InstallerScreen(viewModel)
                    }
                }
                
                if (viewModel.findings.isNotEmpty()) {
                    FindingsSection(viewModel)
                }
            }
        }
    }
}

@Composable
fun rememberTermuxCommandRunner(vm: HexViewModel): (String) -> Unit {
    val context = androidx.compose.ui.platform.LocalContext.current
    var pendingCommand by remember { mutableStateOf<String?>(null) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val command = pendingCommand
        pendingCommand = null
        if (granted && command != null) vm.runTermuxCommand(command)
        else if (!granted) vm.reportTermuxSetupRequired("Android denied the Termux command permission.")
    }
    return { command ->
        val installed = try {
            context.packageManager.getPackageInfo(TermuxRunCommandContract.PACKAGE, 0)
            true
        } catch (_: Exception) { false }
        when {
            !installed -> vm.reportTermuxSetupRequired("Termux is not installed. Install and open it first.")
            ContextCompat.checkSelfPermission(context, TermuxRunCommandContract.PERMISSION) == PackageManager.PERMISSION_GRANTED -> vm.runTermuxCommand(command)
            else -> {
                pendingCommand = command
                permissionLauncher.launch(TermuxRunCommandContract.PERMISSION)
            }
        }
    }
}

@Composable
fun InstallerScreen(vm: HexViewModel) {
    val isDarkMode = vm.isDarkMode
    val accent = if (isDarkMode) HexAccent else LightAccent
    val panel = if (isDarkMode) HexPanel else Color.White
    val textColor = if (isDarkMode) HexWhite else Color.Black
    val context = androidx.compose.ui.platform.LocalContext.current
    val runTermuxCommand = rememberTermuxCommandRunner(vm)
    val setupCommand = "mkdir -p ~/.termux && (grep -q '^allow-external-apps=' ~/.termux/termux.properties 2>/dev/null && sed -i 's/^allow-external-apps=.*/allow-external-apps=true/' ~/.termux/termux.properties || echo 'allow-external-apps=true' >> ~/.termux/termux.properties) && termux-reload-settings && termux-setup-storage"
    val tasks = listOf(
        "TERMUX BASE" to "pkg update -y && pkg upgrade -y && pkg install -y git golang",
        "FFUF" to "go install github.com/ffuf/ffuf/v2@latest && ln -sf \$HOME/go/bin/ffuf \$PREFIX/bin/ffuf && ffuf -V",
        "GOBUSTER + HYDRA" to "pkg install -y gobuster hydra && gobuster version && hydra -h >/dev/null && echo 'Tools ready'",
        "REPAIR ALL" to "pkg update -y && pkg install -y git golang gobuster hydra && go install github.com/ffuf/ffuf/v2@latest && ln -sf \$HOME/go/bin/ffuf \$PREFIX/bin/ffuf && ffuf -V"
    )
    Column(
        modifier = Modifier.fillMaxSize().padding(12.dp).verticalScroll(rememberScrollState())
    ) {
        Text("TOOL INSTALLATION & REPAIR CENTER", color = accent, fontSize = 13.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
        Spacer(Modifier.height(10.dp))
        Surface(color = panel, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))) {
            Column(Modifier.padding(14.dp)) {
                Text("ONE-TIME TERMUX SETUP", color = accent, fontSize = 12.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                Spacer(Modifier.height(6.dp))
                Text("Open Termux, paste this command once, and then grant HexRootFuzz permission when Android asks.", color = textColor, fontSize = 11.sp)
                Spacer(Modifier.height(8.dp))
                SelectionContainer { Text(setupCommand, color = if (isDarkMode) Color(0xFFD6E1FF) else Color(0xFF244BB5), fontSize = 9.sp, fontFamily = FontFamily.Monospace) }
                Spacer(Modifier.height(10.dp))
                Button(onClick = {
                    val intent = context.packageManager.getLaunchIntentForPackage(TermuxRunCommandContract.PACKAGE)
                    if (intent != null) context.startActivity(intent) else vm.reportTermuxSetupRequired("Termux is not installed.")
                }, colors = ButtonDefaults.buttonColors(containerColor = accent)) { Text("OPEN TERMUX", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            }
        }
        Spacer(Modifier.height(10.dp))
        tasks.forEach { (title, command) ->
            Surface(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                color = panel,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.24f))
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(title, color = textColor, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        Spacer(Modifier.height(3.dp))
                        Text(command, color = textColor.copy(alpha = 0.7f), fontSize = 9.sp, fontFamily = FontFamily.Monospace, maxLines = 2)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = { runTermuxCommand(command) }, colors = ButtonDefaults.buttonColors(containerColor = accent), contentPadding = PaddingValues(horizontal = 11.dp, vertical = 5.dp)) {
                        Text("RUN", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}

@Composable
fun HexButton(
    text: String, 
    icon: ImageVector, 
    isError: Boolean = false, 
    accent: Color, 
    accentLow: Color, 
    panel: Color, 
    onClick: () -> Unit
) {
    val isDark = panel != Color.White
    val errorColor = if (isDark) Color.Red else Color(0xFFD32F2F)
    val errorBg = if (isDark) Color(0xFF330000) else Color(0xFFFFEBEE)

    Button(
        onClick = onClick,
        modifier = Modifier.height(42.dp),
        colors = ButtonDefaults.buttonColors(containerColor = if (isError) errorBg else panel),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, if (isError) errorColor else accentLow),
        contentPadding = PaddingValues(horizontal = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                icon, 
                contentDescription = null, 
                modifier = Modifier.size(16.dp), 
                tint = if (isError) errorColor else if (isDark) Color.White else accent
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text, 
                color = if (isError) errorColor else if (isDark) Color.White else Color.Black, 
                fontSize = 11.sp, 
                fontWeight = FontWeight.Bold, 
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
fun HexInput(
    value: String, 
    onValueChange: (String) -> Unit, 
    label: String, 
    icon: ImageVector, 
    accent: Color,
    isDarkMode: Boolean = true,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    val panelColor = if (isDarkMode) HexPanel else Color(0xFFF0F2F5)
    val textColor = if (isDarkMode) Color.White else Color.Black
    
    OutlinedTextField(
        value = value, onValueChange = onValueChange,
        label = { Text(label, fontSize = 10.sp, fontFamily = FontFamily.Monospace) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = accent.copy(0.6f), modifier = Modifier.size(18.dp)) },
        trailingIcon = trailingIcon,
        modifier = Modifier.fillMaxWidth(),
        textStyle = TextStyle(color = textColor, fontFamily = FontFamily.Monospace, fontSize = 14.sp),
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = accent,
            unfocusedBorderColor = Color.DarkGray,
            cursorColor = accent,
            focusedLabelColor = accent,
            unfocusedLabelColor = Color.Gray,
            focusedContainerColor = panelColor,
            unfocusedContainerColor = panelColor
        )
    )
}

@Composable
fun WordlistSelector(currentPath: String, isDarkMode: Boolean, onSelect: (String) -> Unit) {
    val wordlists = listOf("common.txt", "directories.txt", "endpoints.txt", "passwords.txt")
    val baseDir = $$"/sdcard/HexRootFuzz/wordlists"
    val accent = if (isDarkMode) HexAccent else LightAccent
    val panel = if (isDarkMode) HexPanel else Color(0xFFE8EAF6)
    
    LazyRow(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(wordlists) { name ->
            val path = "$baseDir/$name"
            val isSelected = currentPath == path
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(path) },
                label = { Text(name, fontSize = 10.sp, fontFamily = FontFamily.Monospace) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = accent,
                    selectedLabelColor = if (isDarkMode) Color.Black else Color.White,
                    containerColor = panel,
                    labelColor = if (isDarkMode) HexWhite else Color.DarkGray
                ),
                border = BorderStroke(1.dp, if (isSelected) accent else Color.DarkGray)
            )
        }
    }
}

@Composable
fun ToolSelector(selectedTool: String, isDarkMode: Boolean, onToolSelected: (String) -> Unit) {
    val tools = listOf("ffuf", "gobuster")
    val accent = if (isDarkMode) HexAccent else LightAccent
    val panel = if (isDarkMode) HexPanel else Color(0xFFE8EAF6)

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        tools.forEach { tool ->
            val isSelected = selectedTool == tool
            FilterChip(
                selected = isSelected,
                onClick = { onToolSelected(tool) },
                label = { Text(tool, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = accent,
                    selectedLabelColor = if (isDarkMode) Color.Black else Color.White,
                    containerColor = panel,
                    labelColor = if (isDarkMode) Color.White else Color.Black
                ),
                border = BorderStroke(1.dp, if (isSelected) accent else Color.DarkGray)
            )
        }
    }
}

@Composable
fun ThemeToggle(vm: HexViewModel) {
    val accent = if (vm.isDarkMode) HexAccent else LightAccent
    IconButton(onClick = { vm.isDarkMode = !vm.isDarkMode }) {
        Icon(
            Icons.Default.DarkMode,
            contentDescription = "Toggle Theme",
            tint = accent
        )
    }
}

@Composable
fun FuzzingScreen(vm: HexViewModel) {
    val runTermuxCommand = rememberTermuxCommandRunner(vm)
    val isDarkMode = vm.isDarkMode
    val accent = if (isDarkMode) HexAccent else LightAccent
    val textColor = if (isDarkMode) HexWhite else Color.Black

    Column(modifier = Modifier.padding(16.dp).fillMaxSize().verticalScroll(rememberScrollState())) {
        HexInput(
            value = vm.fuzzTarget,
            onValueChange = { vm.fuzzTarget = it },
            label = "Target URL (FUZZ)",
            icon = Icons.Default.Language,
            accent = accent,
            isDarkMode = isDarkMode
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text("Quick Select Wordlist:", color = if (isDarkMode) HexText else Color.Gray, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
        WordlistSelector(vm.fuzzWordlist, isDarkMode) { vm.fuzzWordlist = it }
        HexInput(
            value = vm.fuzzWordlist,
            onValueChange = { vm.fuzzWordlist = it },
            label = "Wordlist Path",
            icon = Icons.Default.Description,
            accent = accent,
            isDarkMode = isDarkMode
        )
        Spacer(modifier = Modifier.height(12.dp))
        HexInput(
            value = vm.fuzzOptions,
            onValueChange = { vm.fuzzOptions = it },
            label = "Options (e.g. -mc 200)",
            icon = Icons.Default.Build,
            accent = accent,
            isDarkMode = isDarkMode
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Tool: ", color = textColor, fontFamily = FontFamily.Monospace)
                ToolSelector(vm.fuzzTool, isDarkMode) { vm.fuzzTool = it }
            }
            ThemeToggle(vm)
        }
        Spacer(modifier = Modifier.height(20.dp))
        ControlButtons(vm, onRun = { vm.runFuzz(runTermuxCommand) })
    }
}

@Composable
fun PasswordScreen(vm: HexViewModel) {
    val runTermuxCommand = rememberTermuxCommandRunner(vm)
    val isDarkMode = vm.isDarkMode
    val accent = if (isDarkMode) HexAccent else LightAccent
    val textColor = if (isDarkMode) HexWhite else Color.Black

    Column(modifier = Modifier.padding(16.dp).fillMaxSize().verticalScroll(rememberScrollState())) {
        HexInput(
            value = vm.passTarget,
            onValueChange = { vm.passTarget = it },
            label = "Target Host",
            icon = Icons.Default.Dns,
            accent = accent,
            isDarkMode = isDarkMode
        )
        Spacer(modifier = Modifier.height(12.dp))
        HexInput(
            value = vm.passService,
            onValueChange = { vm.passService = it },
            label = "Service (e.g. ssh, ftp)",
            icon = Icons.Default.SettingsInputComponent,
            accent = accent,
            isDarkMode = isDarkMode
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text("Quick Select Userlist:", color = if (isDarkMode) HexText else Color.Gray, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
        WordlistSelector(vm.passUserlist, isDarkMode) { vm.passUserlist = it }
        HexInput(
            value = vm.passUserlist,
            onValueChange = { vm.passUserlist = it },
            label = "Userlist Path",
            icon = Icons.Default.Person,
            accent = accent,
            isDarkMode = isDarkMode
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text("Quick Select Passlist:", color = if (isDarkMode) HexText else Color.Gray, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
        WordlistSelector(vm.passPasslist, isDarkMode) { vm.passPasslist = it }
        HexInput(
            value = vm.passPasslist,
            onValueChange = { vm.passPasslist = it },
            label = "Passlist Path",
            icon = Icons.Default.Lock,
            accent = accent,
            isDarkMode = isDarkMode
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = vm.passAuth, onCheckedChange = { vm.passAuth = it }, colors = CheckboxDefaults.colors(checkedColor = accent))
            Text("I have authorization", color = textColor, fontFamily = FontFamily.Monospace)
        }
        Spacer(modifier = Modifier.height(20.dp))
        ControlButtons(vm, onRun = { vm.runPassAudit(runTermuxCommand) })
    }
}

@Composable
fun WordlistScreen(vm: HexViewModel) {
    val isDarkMode = vm.isDarkMode
    val accent = if (isDarkMode) HexAccent else LightAccent
    val accentLow = if (isDarkMode) HexAccentLow else LightAccentLow
    val panel = if (isDarkMode) HexPanel else Color.White
    val textColor = if (isDarkMode) HexWhite else Color.Black

    Column(modifier = Modifier.padding(16.dp).fillMaxSize().verticalScroll(rememberScrollState())) {
        Text("Quick Select Base Wordlist:", color = if (isDarkMode) HexText else Color.Gray, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
        WordlistSelector(vm.wlBaseFile, isDarkMode) { vm.wlBaseFile = it }
        HexInput(
            value = vm.wlBaseFile,
            onValueChange = { vm.wlBaseFile = it },
            label = "Base Wordlist Path",
            icon = Icons.Default.Description,
            accent = accent,
            isDarkMode = isDarkMode
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = vm.wlCase, onCheckedChange = { vm.wlCase = it }, colors = CheckboxDefaults.colors(checkedColor = accent))
            Text("Case variants", color = textColor, fontFamily = FontFamily.Monospace)
            Spacer(modifier = Modifier.width(16.dp))
            Checkbox(checked = vm.wlLeet, onCheckedChange = { vm.wlLeet = it }, colors = CheckboxDefaults.colors(checkedColor = accent))
            Text("Leet subs", color = textColor, fontFamily = FontFamily.Monospace)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = vm.wlNumbers, onCheckedChange = { vm.wlNumbers = it }, colors = CheckboxDefaults.colors(checkedColor = accent))
            Text("Append numbers (00-99)", color = textColor, fontFamily = FontFamily.Monospace)
        }
        Spacer(modifier = Modifier.height(8.dp))
        HexInput(
            value = vm.wlPrefixes,
            onValueChange = { vm.wlPrefixes = it },
            label = "Prefixes (comma separated)",
            icon = Icons.AutoMirrored.Filled.ArrowForward,
            accent = accent,
            isDarkMode = isDarkMode
        )
        Spacer(modifier = Modifier.height(12.dp))
        HexInput(
            value = vm.wlSuffixes,
            onValueChange = { vm.wlSuffixes = it },
            label = "Suffixes (comma separated)",
            icon = Icons.AutoMirrored.Filled.ArrowBack,
            accent = accent,
            isDarkMode = isDarkMode
        )
        Spacer(modifier = Modifier.height(20.dp))
        HexButton(
            text = "GENERATE WORDLIST",
            icon = Icons.Default.AutoFixHigh,
            accent = accent,
            accentLow = accentLow,
            panel = panel,
            onClick = { vm.generateWordlist() }
        )
    }
}

@Composable
fun PortalScreen(vm: HexViewModel) {
    val isDarkMode = vm.isDarkMode
    val accent = if (isDarkMode) HexAccent else LightAccent
    val textColor = if (isDarkMode) HexWhite else Color.Black
    val panel = if (isDarkMode) HexPanel else Color.White

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val portalIcon = when(vm.portalType) {
            "ABYSSAL" -> "🔱"
            "CHAOS" -> "🌀"
            "VOID" -> "🌑"
            else -> "🔱"
        }

        Surface(
            modifier = Modifier.size(120.dp),
            shape = RoundedCornerShape(60.dp),
            color = accent.copy(alpha = 0.1f),
            border = BorderStroke(2.dp, accent)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(portalIcon, fontSize = 64.sp)
            }
        }
        
        Spacer(Modifier.height(24.dp))
        
        Text(
            "PORTAL ${vm.portalType}",
            color = accent,
            fontSize = 28.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 4.sp
        )
        
        Text(
            "Evolutionary Mutation & Adaptive Strike",
            color = textColor.copy(alpha = 0.6f),
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Spacer(Modifier.height(24.dp))

        // Selector de Portal
        val portals = listOf("ABYSSAL", "CHAOS", "VOID")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            portals.forEach { type ->
                val isSelected = vm.portalType == type
                FilterChip(
                    selected = isSelected,
                    onClick = { vm.portalType = type },
                    label = { Text(type, fontFamily = FontFamily.Monospace, fontSize = 10.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent,
                        selectedLabelColor = if (isDarkMode) Color.Black else Color.White
                    )
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        HexInput(
            value = vm.fuzzTarget,
            onValueChange = { vm.fuzzTarget = it },
            label = "TARGET (Host/IP)",
            icon = Icons.Default.GpsFixed,
            accent = accent,
            isDarkMode = isDarkMode
        )

        Spacer(Modifier.height(32.dp))

        HexButton(
            text = if (vm.isPortalRunning) "CLOSING PORTAL..." else "OPEN PORTAL ${vm.portalType}",
            icon = Icons.Default.AllInclusive,
            accent = accent,
            accentLow = if (isDarkMode) HexAccentLow else LightAccentLow,
            panel = panel,
            onClick = { if (!vm.isPortalRunning) vm.runPortalFinal() else vm.stopPortal() }
        )

        if (vm.isPortalRunning) {
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusLed("RUNNING")
                Spacer(Modifier.width(12.dp))
                Text(
                    "Satan is pleased with your progress...",
                    color = textColor.copy(alpha = 0.5f),
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
fun LogsScreen(vm: HexViewModel) {
    val runTermuxCommand = rememberTermuxCommandRunner(vm)
    val isDarkMode = vm.isDarkMode
    val bg = if (isDarkMode) HexBg else LightBg
    val panel = if (isDarkMode) HexPanel else Color.White
    val accent = if (isDarkMode) HexAccent else LightAccent
    val accentLow = if (isDarkMode) HexAccentLow else LightAccentLow
    val okColor = if (isDarkMode) HexOk else Color(0xFF2E7D32)

    Column(modifier = Modifier.fillMaxSize().background(bg)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp), 
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HexButton(
                    text = "RUN TERMUX",
                    icon = Icons.Default.PlayArrow,
                    accent = accent,
                    accentLow = accentLow,
                    panel = panel,
                    onClick = { 
                        if (vm.isPortalRunning) vm.runPortalFinal() // Re-lanzar si es necesario o manejar por separado
                        else vm.runFuzz(runTermuxCommand)
                    }
                )
                HexButton(
                    text = "STOP",
                    icon = Icons.Default.Stop,
                    isError = true,
                    accent = accent,
                    accentLow = accentLow,
                    panel = panel,
                    onClick = { 
                        vm.abortExecution()
                    }
                )
            }
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusLed(vm.ledState)
                Spacer(Modifier.width(12.dp))
                HexButton(
                    text = "Clear",
                    icon = Icons.Default.Delete,
                    accent = Color.Gray,
                    accentLow = Color.DarkGray,
                    panel = panel,
                    onClick = { vm.clearLogs() }
                )
            }
        }
        
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
                .background(if (isDarkMode) Color.Black else Color(0xFFE8EAF6), RoundedCornerShape(8.dp))
                .border(1.dp, accentLow.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
        ) {
            SelectionContainer {
                LazyColumn(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                    items(vm.logs) { log ->
                        Text(
                            text = log,
                            color = when {
                                log.startsWith("[ERROR]") -> accent
                                log.startsWith("[INFO]") -> if (isDarkMode) Color.Cyan else Color(0xFF0056D2)
                                log.startsWith("[SUCCESS]") -> okColor
                                else -> if (isDarkMode) okColor.copy(alpha = 0.8f) else Color.Black.copy(alpha = 0.8f)
                            },
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FindingsSection(vm: HexViewModel) {
    val isDarkMode = vm.isDarkMode
    val accent = if (isDarkMode) HexAccent else LightAccent
    val panel = if (isDarkMode) HexPanel else Color(0xFFF5F5F5)
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .background(panel, RoundedCornerShape(8.dp))
            .border(1.dp, accent.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Radar, contentDescription = null, modifier = Modifier.size(14.dp), tint = accent)
                Spacer(Modifier.width(6.dp))
                Text(
                    "FINDINGS (${vm.findings.size})", 
                    color = accent, 
                    fontWeight = FontWeight.Bold, 
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Tested: ${vm.progressTested}", 
                    color = if (isDarkMode) Color.White.copy(0.7f) else Color.Gray,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = { vm.clearFindings() },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        Icons.Default.DeleteSweep,
                        contentDescription = "Clear Findings",
                        tint = accent.copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 200.dp) // Limitamos la altura para que no pise botones de arriba
        ) {
            items(vm.findings) { finding ->
                FindingItem(finding, isDarkMode)
            }
        }
    }
}

@Composable
fun FindingItem(finding: Finding, isDarkMode: Boolean) {
    val statusColor = when (finding.status) {
        200 -> HexOk
        in 300..399 -> Color(0xFFFFC107)
        403 -> Color.Red
        401 -> Color(0xFF2196F3)
        else -> Color.Gray
    }
    
    val context = androidx.compose.ui.platform.LocalContext.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("HexURL", finding.url)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(context, "URL copied", Toast.LENGTH_SHORT).show()
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(statusColor, RoundedCornerShape(2.dp))
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "[${finding.status}]",
            color = statusColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = finding.url,
            color = if (isDarkMode) Color.White else Color.Black,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
            fontFamily = FontFamily.Monospace
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "sz:${finding.size}",
            color = Color.Gray,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
fun ControlButtons(vm: HexViewModel, onRun: () -> Unit) {
    val isDarkMode = vm.isDarkMode
    val accent = if (isDarkMode) HexAccent else LightAccent
    val accentLow = if (isDarkMode) HexAccentLow else LightAccentLow
    val panel = if (isDarkMode) HexPanel else Color.White

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.weight(1f)) {
            HexButton(
                text = "RUN TERMUX",
                icon = Icons.Default.PlayArrow,
                isError = false,
                accent = accent,
                accentLow = accentLow,
                panel = panel,
                onClick = onRun
            )
        }
        Box(modifier = Modifier.weight(0.7f)) {
            HexButton(
                text = "STOP",
                icon = Icons.Default.Stop,
                isError = true,
                accent = accent,
                accentLow = accentLow,
                panel = panel,
                onClick = { vm.abortExecution() }
            )
        }
    }
}
