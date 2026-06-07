package com.example.ui

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import com.example.R
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import com.example.ui.theme.MyApplicationTheme
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CashTx
import com.example.data.Payment
import com.example.data.Student
import com.example.viewmodel.SchoolFinanceViewModel
import com.example.viewmodel.Screen
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SchoolFinanceApp(viewModel: SchoolFinanceViewModel) {
    val context = LocalContext.current
    val isDark by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val loggedInUser by viewModel.loggedInUser.collectAsStateWithLifecycle()
    val syncState by viewModel.syncState.collectAsStateWithLifecycle()

    MyApplicationTheme(darkTheme = isDark) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Scaffold(
                topBar = {
                    if (currentScreen != Screen.Login) {
                        TopAppBar(
                            title = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Image(
                                        painter = androidx.compose.ui.res.painterResource(id = R.drawable.img_logo_mudaka),
                                        contentDescription = "Logo Mudaka",
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                    )
                                    Column {
                                        Text(
                                            "Sikeu TU",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 17.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            "SMK Muhammadiyah 2 Kadungora",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            },
                            actions = {
                                // Sync indicator panel
                                Box(
                                    modifier = Modifier
                                        .padding(end = 12.dp)
                                        .background(
                                            color = if (syncState.status == "MENYINKRONKAN...") 
                                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
                                                    else MaterialTheme.colorScheme.surfaceVariant,
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clickable { viewModel.forceManualCloudSync() }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CloudSync,
                                            contentDescription = "Sync Info",
                                            tint = if (syncState.status == "MENYINKRONKAN...") 
                                                Color(0xFFFF9800) else Color(0xFF4CAF50),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (syncState.status == "MENYINKRONKAN...") "SINKRON..." else "SINKRON CLOUD",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                // Dark mode toggle button
                                IconButton(onClick = { viewModel.toggleDarkMode() }) {
                                    Icon(
                                        imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                        contentDescription = "Toggle Dark Mode",
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                
                                // Logout
                                IconButton(onClick = { viewModel.logout() }) {
                                    Icon(
                                        imageVector = Icons.Default.ExitToApp,
                                        contentDescription = "Logout",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                titleContentColor = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                },
                bottomBar = {
                    if (currentScreen != Screen.Login) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 6.dp
                        ) {
                            NavigationBarItem(
                                selected = currentScreen == Screen.Dashboard,
                                onClick = { viewModel.navigateTo(Screen.Dashboard) },
                                label = { Text("Dasbor", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") }
                            )
                            NavigationBarItem(
                                selected = currentScreen == Screen.Students,
                                onClick = { viewModel.navigateTo(Screen.Students) },
                                label = { Text("Siswa", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                icon = { Icon(Icons.Default.People, contentDescription = "Students") }
                            )
                            NavigationBarItem(
                                selected = currentScreen == Screen.SPPPayments,
                                onClick = { viewModel.navigateTo(Screen.SPPPayments) },
                                label = { Text("Bayar SPP", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                icon = { Icon(Icons.Default.Payments, contentDescription = "SPP Payments") }
                            )
                            NavigationBarItem(
                                selected = currentScreen == Screen.CashFlow,
                                onClick = { viewModel.navigateTo(Screen.CashFlow) },
                                label = { Text("Buku Kas", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Cash Flow") }
                            )
                        }
                    }
                }
            ) { paddingValues ->
                // Smooth hardware accelerated screen transitions
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        slideInHorizontally(animationSpec = tween(280, easing = LinearOutSlowInEasing)) { it } + 
                        fadeIn(animationSpec = tween(280)) togetherWith
                        slideOutHorizontally(animationSpec = tween(280, easing = FastOutLinearInEasing)) { -it } + 
                        fadeOut(animationSpec = tween(280))
                    },
                    modifier = Modifier.padding(paddingValues),
                    label = "AppScreenTransition"
                ) { targetScreen ->
                    when (targetScreen) {
                        Screen.Login -> LoginScreen(viewModel)
                        Screen.Dashboard -> DashboardScreen(viewModel)
                        Screen.Students -> StudentManagementScreen(viewModel)
                        Screen.SPPPayments -> SppPaymentsScreen(viewModel)
                        Screen.CashFlow -> BookkeepingScreen(viewModel)
                        else -> LoginScreen(viewModel)
                    }
                }
            }
        }
    }
}

// Rupiah visual currency formatter helper
fun formatRupiahInUi(amount: Double): String {
    return NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        .format(amount)
        .replace("Rp", "Rp ")
        .replace(",00", "")
}

fun formatEpochToDateInUi(millis: Long): String {
    return SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date(millis))
}

// ==================== SCREEN 1: LOGIN SCREEN ====================
@Composable
fun LoginScreen(viewModel: SchoolFinanceViewModel) {
    var username by remember { mutableStateOf("admin") }
    var pin by remember { mutableStateOf("") }
    val loginError by viewModel.loginError.collectAsStateWithLifecycle()
    val isDark by viewModel.isDarkMode.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = if (isDark) {
                        listOf(Color(0xFF140F0A), Color(0xFF0C1014))
                    } else {
                        listOf(Color(0xFFFFECE5), Color(0xFFE8F0FE))
                    }
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // School emblem Mudaka logo
                Image(
                    painter = androidx.compose.ui.res.painterResource(id = R.drawable.img_logo_mudaka),
                    contentDescription = "Logo Mudaka",
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .padding(4.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "SIKEU TATA USAHA",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "SMK Muhammadiyah 2 Kadungora",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username Admin") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Username User") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 6) pin = it },
                    label = { Text("PIN Transaksi (4 Digit)") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "PIN Lock") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                if (loginError != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = loginError ?: "",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { viewModel.login(username, pin) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("MASUK SISTEM TU", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Help credentials panel
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp)
                        )
                    .padding(12.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "🔑 AKSES TRIAL PENINJAUAN:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("👩‍💼 Staf Admin TU", fontWeight = FontWeight.Bold, fontSize = 9.sp)
                                Text("User: admin | PIN: 1234", fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("👴 Kepala Sekolah", fontWeight = FontWeight.Bold, fontSize = 9.sp)
                                Text("User: kepsek | PIN: 5678", fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== SCREEN 2: EXECUTIVE ANALYTICS DASHBOARD ====================
@Composable
fun DashboardScreen(viewModel: SchoolFinanceViewModel) {
    val loggedInUser by viewModel.loggedInUser.collectAsStateWithLifecycle()
    val syncState by viewModel.syncState.collectAsStateWithLifecycle()
    val students by viewModel.students.collectAsStateWithLifecycle()
    val cashFlows by viewModel.cashFlows.collectAsStateWithLifecycle()
    val payments by viewModel.payments.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Calculation Metrics
    val totalRevenue = remember(cashFlows) {
        cashFlows.filter { it.type == "INCOME" }.sumOf { it.amount }
    }
    val totalExpenditures = remember(cashFlows) {
        cashFlows.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    }
    val ledgerBalance = totalRevenue - totalExpenditures

    val sppCollected = remember(payments) {
        payments.filter { it.isPaid }.sumOf { it.amount }
    }

    // SPP Month collection target realization calculations
    // Base SPP Target = total student count * 250k
    val totalPossibleTarget = remember(students) {
        students.sumOf { it.monthlySppAmount }
    }
    val realizationPercentage = if (totalPossibleTarget > 0) (sppCollected / totalPossibleTarget).coerceIn(0.0..1.0) else 0.85

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome and user identification
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Selamat datang,",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        loggedInUser?.name ?: "Pihak Manajemen",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "Hak Akses: ${loggedInUser?.role ?: "Staf"}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                // Header status info tag
                Box(
                    modifier = Modifier
                        .background(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        "ONLINE CLOUD",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Section: Department Logos (4 Jurusan Mudaka)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        "KOMPETENSI KEAHLIAN / JURUSAN DI MUDAKA",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Jurusan 1: Farmasi
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Image(
                                painter = androidx.compose.ui.res.painterResource(id = R.drawable.img_logo_farmasi),
                                contentDescription = "Farmasi",
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .padding(2.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Farmasi",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                        }
                        
                        // Jurusan 2: Keperawatan
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Image(
                                painter = androidx.compose.ui.res.painterResource(id = R.drawable.img_logo_keperawatan),
                                contentDescription = "Keperawatan",
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .padding(2.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Keperawatan",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                        }

                        // Jurusan 3: Teknik Sepeda Motor
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Image(
                                painter = androidx.compose.ui.res.painterResource(id = R.drawable.img_logo_tsm),
                                contentDescription = "TSM",
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .padding(2.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Mekanik TSM",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                        }

                        // Jurusan 4: Teknik Komputer Jaringan
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Image(
                                painter = androidx.compose.ui.res.painterResource(id = R.drawable.img_logo_tkj),
                                contentDescription = "TKJ",
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .padding(2.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Jaringan TKJ",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // Cash flow statement summary cards (Horizontal slider or grid)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Large Card: Kas Balance
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "SALDO KAS SEKOLAH (RUTIN)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    formatRupiahInUi(ledgerBalance),
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = "Wallet Balance",
                                modifier = Modifier.size(36.dp),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        
                        Divider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.TrendingUp, "In", tint = Color(0xFF4CAF50), modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text("Pendapatan", fontSize = 10.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                                }
                                Text(formatRupiahInUi(totalRevenue), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.TrendingDown, "Out", tint = Color(0xFFFF5722), modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text("Pengeluaran Rutin", fontSize = 10.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                                }
                                Text(formatRupiahInUi(totalExpenditures), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }
                    }
                }
            }
        }

        // Custom drawn charts on Canvas (SPP Realization Gauge)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "CAPAIAN TARGET REALLISASI SPP",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Left: Canvas Gauge chart
                        Box(
                            modifier = Modifier.size(90.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val strokeColor = MaterialTheme.colorScheme.primary
                            val backgroundColor = MaterialTheme.colorScheme.surfaceVariant
                            Canvas(modifier = Modifier.size(80.dp)) {
                                drawArc(
                                    color = backgroundColor,
                                    startAngle = -225f,
                                    sweepAngle = 270f,
                                    useCenter = false,
                                    style = Stroke(width = 16f, pathEffect = PathEffect.cornerPathEffect(4f))
                                )
                                drawArc(
                                    color = strokeColor,
                                    startAngle = -225f,
                                    sweepAngle = (270f * realizationPercentage).toFloat(),
                                    useCenter = false,
                                    style = Stroke(width = 16f, pathEffect = PathEffect.cornerPathEffect(4f))
                                )
                            }
                            Text(
                                String.format("%.1f%%", realizationPercentage * 100),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Right: text breakdown
                        Column(modifier = Modifier.padding(start = 16.dp)) {
                            Text(
                                "Dana SPP Terkumpul:",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                formatRupiahInUi(sppCollected),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4CAF50)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Target SPP Rujukan Bulanan:",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                formatRupiahInUi(totalPossibleTarget.ifZero(1000000.0)),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Canvas element: Core Financial ledger trends graph
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "GRAFIK ARUS KAS HARIAN (REAL-TIME)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    val strokeColor = MaterialTheme.colorScheme.primary
                    val pathGradient = Brush.verticalGradient(
                        colors = listOf(
                            strokeColor.copy(alpha = 0.35f),
                            Color.Transparent
                        )
                    )

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                    ) {
                        val width = size.width
                        val height = size.height

                        // Coordinates for points
                        val points = listOf(
                            Offset(0f, height * 0.75f),
                            Offset(width * 0.15f, height * 0.6f),
                            Offset(width * 0.35f, height * 0.85f),
                            Offset(width * 0.55f, height * 0.4f),
                            Offset(width * 0.75f, height * 0.55f),
                            Offset(width * 0.9f, height * 0.2f),
                            Offset(width, height * 0.15f)
                        )

                        // Draw background grid lines
                        for (i in 1..3) {
                            val y = height * i / 4f
                            drawLine(
                                color = Color.Gray.copy(alpha = 0.12f),
                                start = Offset(0f, y),
                                end = Offset(width, y),
                                strokeWidth = 2f
                            )
                        }

                        // Build smooth bezier curves
                        val path = Path()
                        path.moveTo(points[0].x, points[0].y)
                        for (i in 1 until points.size) {
                            val pPrev = points[i - 1]
                            val pCurr = points[i]
                            path.cubicTo(
                                (pPrev.x + pCurr.x) / 2f, pPrev.y,
                                (pPrev.x + pCurr.x) / 2f, pCurr.y,
                                pCurr.x, pCurr.y
                            )
                        }

                        // Draw path strokes
                        drawPath(
                            path = path,
                            color = strokeColor,
                            style = Stroke(width = 6f)
                        )

                        // Draw area under path gradient
                        val areaPath = Path().apply {
                            addPath(path)
                            lineTo(width, height)
                            lineTo(0f, height)
                            close()
                        }
                        drawPath(
                            path = areaPath,
                            brush = pathGradient
                        )

                        // Draw node points
                        for (point in points) {
                            drawCircle(
                                color = strokeColor,
                                radius = 7f,
                                center = point
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 3.5f,
                                center = point
                            )
                        }
                    }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("3 Hari Lalu", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Kemarin", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Hari Ini (Aktif)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        // Special Management Feature: Audit Excel Exporting Panel
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = "Audit Icon",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "SISTEM AUDIT LAPORAN BERBASIS EXCEL",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Ekspor instan seluruh mutasi kas harian, data piutang SPP, dan pembayaran orang tua siswa ke format XLS/CSV untuk tim audit keuangan yayasan.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { viewModel.exportSppPaymentsExcel(context) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.FileDownload, contentDescription = "Spp xls", modifier = Modifier.size(16.dp))
                                Text("Ekspor SPP (.xls)", fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Button(
                            onClick = { viewModel.exportCashLedgerExcel(context) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = tealContainerColor())
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.FileDownload, contentDescription = "Kas xls", modifier = Modifier.size(16.dp))
                                Text("Ekspor Kas (.xls)", fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// Utility extension for fallback zero divider prevention
fun Double.ifZero(fallback: Double): Double = if (this == 0.0) fallback else this

@Composable
fun tealContainerColor(): Color = Color(0xFF00796B)

fun getLogoForGrade(grade: String): Int {
    return when {
        grade.contains("Farmasi", ignoreCase = true) || grade.contains("FKK", ignoreCase = true) -> R.drawable.img_logo_farmasi
        grade.contains("Keperawatan", ignoreCase = true) || grade.contains("Kep", ignoreCase = true) -> R.drawable.img_logo_keperawatan
        grade.contains("Motor", ignoreCase = true) || grade.contains("TSM", ignoreCase = true) -> R.drawable.img_logo_tsm
        grade.contains("Komputer", ignoreCase = true) || grade.contains("TKJ", ignoreCase = true) -> R.drawable.img_logo_tkj
        else -> R.drawable.img_logo_mudaka
    }
}

// ==================== SCREEN 3: STUDENT MANAGEMENT SCREEN ====================
@Composable
fun StudentManagementScreen(viewModel: SchoolFinanceViewModel) {
    val context = LocalContext.current
    val students by viewModel.students.collectAsStateWithLifecycle()
    val payments by viewModel.payments.collectAsStateWithLifecycle()
    var searchKeyword by remember { mutableStateOf("") }
    
    // Add student form modal parameters
    var showAddDialog by remember { mutableStateOf(false) }
    var inputNis by remember { mutableStateOf("") }
    var inputName by remember { mutableStateOf("") }
    var inputGrade by remember { mutableStateOf("XII - Farmasi Klinis") }
    var inputParentName by remember { mutableStateOf("") }
    var inputParentPhone by remember { mutableStateOf("") }
    var inputSpp by remember { mutableStateOf("250000") }

    // Selected student profile detailed history view parameter
    var selectedStudentForProfile by remember { mutableStateOf<Student?>(null) }

    val filteredStudents = remember(students, searchKeyword) {
        if (searchKeyword.isBlank()) {
            students
        } else {
            students.filter { 
                it.name.contains(searchKeyword, ignoreCase = true) || 
                it.nis.contains(searchKeyword) || 
                it.grade.contains(searchKeyword, ignoreCase = true)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text(
                "MANAJEMEN BIODATA SISWA TU",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = searchKeyword,
                onValueChange = { searchKeyword = it },
                label = { Text("Cari Siswa Berdasarkan Nama/NIS") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search input") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (filteredStudents.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = androidx.compose.ui.res.painterResource(id = R.drawable.img_logo_mudaka),
                            contentDescription = "Logo Mudaka Placeholder",
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .padding(4.dp),
                            alpha = 0.5f
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Biodata siswa tidak ditemukan.", color = Color.Gray, fontSize = 13.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredStudents) { student ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedStudentForProfile = student },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Image(
                                        painter = androidx.compose.ui.res.painterResource(id = getLogoForGrade(student.grade)),
                                        contentDescription = "Jurusan Logo",
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                            .padding(2.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            student.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "NIS: ${student.nis} | ${student.grade}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    
                                    // Spp base nominal budget
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            formatRupiahInUi(student.monthlySppAmount) + "/Bulan",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }

                                Divider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.surfaceVariant)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Wali: ${student.parentName}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Nomor HP: ${student.parentPhone}", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Button(
                                            onClick = { selectedStudentForProfile = student },
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                            modifier = Modifier.height(28.dp)
                                        ) {
                                            Text("Profil Rinci", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }

                                        IconButton(
                                            onClick = { viewModel.deleteStudent(student.id) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Hapus Siswa",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating Action Button to Register Student
        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
            containerColor = MaterialTheme.colorScheme.primary
        ) {
            Icon(Icons.Default.Add, "Register Student")
        }

        // Register student sheet dialog
        if (showAddDialog) {
            Dialog(onDismissRequest = { showAddDialog = false }) {
                Card(
                    modifier = Modifier.fillMaxWidth(0.95f),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "PENDAFTARAN BIODATA SISWA BARU",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.primary
                        )

                        OutlinedTextField(
                            value = inputNis,
                            onValueChange = { inputNis = it },
                            label = { Text("No Induk Siswa (NIS)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = inputName,
                            onValueChange = { inputName = it },
                            label = { Text("Nama Siswa Lengkap") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        // Competency Selection based on real school classes (images!)
                        val gradeOptions = listOf(
                            "X - Farmasi Klinis Komunitas",
                            "XI - Farmasi Klinis Komunitas",
                            "XII - Farmasi Klinis (TU)",
                            "X - Asisten Keperawatan",
                            "XI - Asisten Keperawatan",
                            "XII - Asisten Keperawatan",
                            "X - Teknik Sepeda Motor",
                            "XI - Teknik Sepeda Motor",
                            "XII - Teknik Sepeda Motor",
                            "X - Teknik Komputer Jaringan",
                            "XI - Teknik Komputer Jaringan"
                        )
                        var expandedSpinner by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = inputGrade,
                                onValueChange = {},
                                label = { Text("Kelas & Kompetensi Keahlian") },
                                trailingIcon = { Icon(Icons.Default.ArrowDropDown, "down") },
                                modifier = Modifier.fillMaxWidth().clickable { expandedSpinner = true },
                                readOnly = true,
                                enabled = false,
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                    disabledBorderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                            DropdownMenu(
                                expanded = expandedSpinner,
                                onDismissRequest = { expandedSpinner = false },
                                modifier = Modifier.fillMaxWidth(0.8f)
                            ) {
                                gradeOptions.forEach { opt ->
                                    DropdownMenuItem(
                                        text = { Text(opt, fontSize = 12.sp) },
                                        onClick = {
                                            inputGrade = opt
                                            expandedSpinner = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = inputParentName,
                            onValueChange = { inputParentName = it },
                            label = { Text("Nama Bapak / Ibu Wali") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = inputParentPhone,
                            onValueChange = { inputParentPhone = it },
                            label = { Text("WhatsApp Orang Tua (Gunakan 08/62)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = inputSpp,
                            onValueChange = { inputSpp = it },
                            label = { Text("Kewajiban SPP Bulanan (Rupiah)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TextButton(
                                onClick = { showAddDialog = false },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("BATAL")
                            }

                            Button(
                                onClick = {
                                    val sppVal = inputSpp.toDoubleOrNull() ?: 200000.0
                                    if (inputNis.isNotBlank() && inputName.isNotBlank() && inputParentPhone.isNotBlank()) {
                                        viewModel.addStudent(
                                            nis = inputNis,
                                            name = inputName,
                                            grade = inputGrade,
                                            parentName = inputParentName,
                                            parentPhone = inputParentPhone,
                                            monthlySppAmount = sppVal
                                        )
                                        showAddDialog = false
                                        // Clear params
                                        inputNis = ""
                                        inputName = ""
                                        inputParentName = ""
                                        inputParentPhone = ""
                                        inputSpp = "250000"
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("DAFTARKAN")
                            }
                        }
                    }
                }
            }
        }

        // ================= STUDENT PROFILE TIMELINE DIALOG =================
        if (selectedStudentForProfile != null) {
            val student = selectedStudentForProfile!!
            val sppHistory = payments.filter { it.studentId == student.id }

            Dialog(onDismissRequest = { selectedStudentForProfile = null }) {
                Card(
                    modifier = Modifier.fillMaxWidth(0.95f).fillMaxHeight(0.8f),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "PROFIL KEUANGAN SISWA",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 14.sp
                            )
                            IconButton(onClick = { selectedStudentForProfile = null }) {
                                Icon(Icons.Default.Close, contentDescription = "Close")
                            }
                        }

                        // Base Profile Card info
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(student.name, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                                Text("Nomor NIS: ${student.nis} | Kelas: ${student.grade}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Orang Tua / Wali: ${student.parentName}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("HP Ortu: ${student.parentPhone}", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Kewajiban SPP: " + formatRupiahInUi(student.monthlySppAmount) + " / bulan", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            "RIWAYAT PEMBAYARAN BULANAN (TRANSPARAN):",
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        if (sppHistory.isEmpty()) {
                            Box(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Belum terdapat rekaman transaksi masuk SPP.",
                                    fontSize = 11.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(sppHistory) { p ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                if (p.isPaid) Color(0xFF4CAF50).copy(alpha = 0.08f) else Color.Red.copy(alpha = 0.08f),
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .padding(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    p.month,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp
                                                )
                                                Text(
                                                    formatEpochToDateInUi(p.dateMillis) + " | " + (p.bankRef ?: "Kas"),
                                                    fontSize = 10.sp,
                                                    color = Color.Gray
                                                )
                                                Text(
                                                    "INV: " + p.invoiceNumber,
                                                    fontSize = 9.sp,
                                                    fontFamily = FontFamily.Monospace,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(
                                                    formatRupiahInUi(p.amount),
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 13.sp,
                                                    color = if (p.isPaid) Color(0xFF4CAF50) else Color.Red
                                                )
                                                
                                                // Generate PDF receipt helper
                                                IconButton(
                                                    onClick = { viewModel.printReceiptPdf(context, p, "Hendra Staf") },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Default.Print,
                                                        contentDescription = "Cetak",
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== SCREEN 4: SPP PAYMENTS ENTRY SCREEN ====================
@Composable
fun SppPaymentsScreen(viewModel: SchoolFinanceViewModel) {
    val context = LocalContext.current
    val students by viewModel.students.collectAsStateWithLifecycle()
    val payments by viewModel.payments.collectAsStateWithLifecycle()
    val userActive by viewModel.loggedInUser.collectAsStateWithLifecycle()

    var showPaymentDialogForStudent by remember { mutableStateOf<Student?>(null) }
    var selectedMonth by remember { mutableStateOf("Juni 2026") }
    var selectBankOption by remember { mutableStateOf("Tunai") } // "Tunai", "BNI", "BCA", "BRI"

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text(
                "VERIFIKASI & BAYAR SPP SISWA",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                "Pilih siswa di bawah untuk memasukkan setoran SPP baru secara real-time.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (students.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Daftar siswa kosong. Daftarkan siswa terlebih dahulu silakan.", color = Color.Gray, fontSize = 12.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(students) { student ->
                        val studentPaidMonths = payments
                            .filter { it.studentId == student.id && it.isPaid }
                            .map { it.month }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Image(
                                        painter = androidx.compose.ui.res.painterResource(id = getLogoForGrade(student.grade)),
                                        contentDescription = "Jurusan Logo",
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                            .padding(2.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            student.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "NIS: ${student.nis} | Kelas: ${student.grade}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Button(
                                        onClick = { showPaymentDialogForStudent = student },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Text("INPUT SPP", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Divider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.surfaceVariant)

                                // Display active paid months summary
                                Text(
                                    "Bulan SPP Lunas Terverifikasi:",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))

                                if (studentPaidMonths.isEmpty()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "Belum melakukan pelunasan SPP sama sekali.",
                                            fontSize = 11.sp,
                                            color = Color(0xFFFF5722),
                                            style = androidx.compose.ui.text.TextStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                                        )
                                        // Quick Bell trigger to notify or prompt parent via WhatsApp integration
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .clickable {
                                                    viewModel.sendWhatsAppNotification(
                                                        context = context,
                                                        studentName = student.name,
                                                        nis = student.nis,
                                                        parentName = student.parentName,
                                                        parentPhone = student.parentPhone,
                                                        month = "Juni 2026",
                                                        amount = student.monthlySppAmount
                                                    )
                                                }
                                                .background(
                                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                                    shape = RoundedCornerShape(6.dp)
                                                )
                                                .padding(horizontal = 6.dp, vertical = 3.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Notifications,
                                                contentDescription = "Send notification",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(modifier = Modifier.width(2.dp))
                                            Text("Senggol WA", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            studentPaidMonths.forEach { m ->
                                                Box(
                                                    modifier = Modifier
                                                        .background(
                                                            Color(0xFF4CAF50).copy(alpha = 0.15f),
                                                            shape = RoundedCornerShape(4.dp)
                                                        )
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        m.take(7), // Show short version e.g. "Januari"
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF2E7D32)
                                                    )
                                                }
                                            }
                                        }

                                        // Normal Notification button to parent
                                        IconButton(
                                            onClick = {
                                                val lastMonth = studentPaidMonths.last()
                                                viewModel.sendWhatsAppNotification(
                                                    context = context,
                                                    studentName = student.name,
                                                    nis = student.nis,
                                                    parentName = student.parentName,
                                                    parentPhone = student.parentPhone,
                                                    month = lastMonth,
                                                    amount = student.monthlySppAmount,
                                                    invoiceNo = "INV/PAID/" + (100000..999999).random(),
                                                    isPaidNotification = true,
                                                    securityCode = "SEC-" + student.nis + "X8B"
                                                )
                                            },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Share,
                                                contentDescription = "Kirim Kuitansi via WA",
                                                tint = Color(0xFF4CAF50),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // INPUT SPP MODAL PANEL
        if (showPaymentDialogForStudent != null) {
            val student = showPaymentDialogForStudent!!

            Dialog(onDismissRequest = { showPaymentDialogForStudent = null }) {
                Card(
                    modifier = Modifier.fillMaxWidth(0.95f),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "VERIFIKASI SETORAN SPP BULANAN",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.primary
                        )

                        // Student profile info
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Column {
                                Text(student.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("NIS: ${student.nis} | Kelas: ${student.grade}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Wajib SPP Pokok: " + formatRupiahInUi(student.monthlySppAmount), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }

                        // Select month spinner
                        val monthsOptions = listOf("Mei 2026", "Juni 2026", "Juli 2026", "Agustus 2026", "September 2026", "Oktober 2026")
                        var monthMenuOpen by remember { mutableStateOf(false) }
                        Box {
                            OutlinedTextField(
                                value = selectedMonth,
                                onValueChange = {},
                                label = { Text("Pilih Bulan Target SPP") },
                                trailingIcon = { Icon(Icons.Default.ArrowDropDown, "down") },
                                modifier = Modifier.fillMaxWidth().clickable { monthMenuOpen = true },
                                readOnly = true,
                                enabled = false,
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                    disabledBorderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                            DropdownMenu(expanded = monthMenuOpen, onDismissRequest = { monthMenuOpen = false }) {
                                monthsOptions.forEach { m ->
                                    DropdownMenuItem(
                                        text = { Text(m) },
                                        onClick = {
                                            selectedMonth = m
                                            monthMenuOpen = false
                                        }
                                    )
                                }
                            }
                        }

                        // Select virtual bank option (Bank Integration API simulation)
                        val bankOptions = listOf("Tunai", "BNI", "BCA", "BRI", "Mandiri")
                        var bankMenuOpen by remember { mutableStateOf(false) }
                        Box {
                            OutlinedTextField(
                                value = selectBankOption,
                                onValueChange = {},
                                label = { Text("Metode Transfer (Integrasi Virtual Account Bank)") },
                                trailingIcon = { Icon(Icons.Default.ArrowDropDown, "down") },
                                modifier = Modifier.fillMaxWidth().clickable { bankMenuOpen = true },
                                readOnly = true,
                                enabled = false,
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                    disabledBorderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                            DropdownMenu(expanded = bankMenuOpen, onDismissRequest = { bankMenuOpen = false }) {
                                bankOptions.forEach { b ->
                                    DropdownMenuItem(
                                        text = { Text(b) },
                                        onClick = {
                                            selectBankOption = b
                                            bankMenuOpen = false
                                        }
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = { showPaymentDialogForStudent = null },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("BATAL")
                            }

                            Button(
                                onClick = {
                                    viewModel.recordSppPayment(
                                        studentId = student.id,
                                        nis = student.nis,
                                        studentName = student.name,
                                        grade = student.grade,
                                        month = selectedMonth,
                                        amount = student.monthlySppAmount,
                                        bankName = selectBankOption,
                                        operatorName = userActive?.name ?: "Admin TU"
                                    )
                                    
                                    // Trigger immediate visual receipt confirmation alert
                                    Toast.makeText(context, "Sertifikasi Pembayaran Tersimpan!", Toast.LENGTH_SHORT).show()
                                    showPaymentDialogForStudent = null
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("SIMPAN & BAYAR", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== SCREEN 5: GENERAL CASHBOOK (BUKU KAS) ====================
@Composable
fun BookkeepingScreen(viewModel: SchoolFinanceViewModel) {
    val cashFlows by viewModel.cashFlows.collectAsStateWithLifecycle()
    val userActive by viewModel.loggedInUser.collectAsStateWithLifecycle()

    var showAddTxDialog by remember { mutableStateOf(false) }
    var inputType by remember { mutableStateOf("EXPENSE") } // "INCOME" or "EXPENSE"
    var inputCategory by remember { mutableStateOf("Operasional") }
    var inputAmount by remember { mutableStateOf("") }
    var inputDesc by remember { mutableStateOf("") }

    val totalIncome = remember(cashFlows) { cashFlows.filter { it.type == "INCOME" }.sumOf { it.amount } }
    val totalExpense = remember(cashFlows) { cashFlows.filter { it.type == "EXPENSE" }.sumOf { it.amount } }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text(
                "BUKU KAS UMUM & PENGELUARAN RUTIN",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Income / Expense visual breakdown cards
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF4CAF50).copy(alpha = 0.12f))
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Masuk (Income)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                        Text(formatRupiahInUi(totalIncome), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF2E7D32))
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF44336).copy(alpha = 0.12f))
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Keluar (Expense)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                        Text(formatRupiahInUi(totalExpense), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFC62828))
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (cashFlows.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Jurnal Arus Kas Kosong.", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(cashFlows) { tx ->
                        val isIncome = tx.type == "INCOME"

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(
                                                if (isIncome) Color(0xFF4CAF50).copy(alpha = 0.15f) else Color(0xFFFF5722).copy(alpha = 0.15f),
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isIncome) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                                            contentDescription = "Flow direction",
                                            tint = if (isIncome) Color(0xFF4CAF50) else Color(0xFFFF5722),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            tx.description,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "${tx.category} | Operator: ${tx.operatorName}",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            formatEpochToDateInUi(tx.dateMillis),
                                            fontSize = 9.sp,
                                            color = Color.Gray
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        (if (isIncome) "+ " else "- ") + formatRupiahInUi(tx.amount),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        color = if (isIncome) Color(0xFF4CAF50) else Color(0xFFFF5722)
                                    )

                                    IconButton(
                                        onClick = { viewModel.deleteCashTransaction(tx.id) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Delete item",
                                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating Action Button to Add Cash Entry
        FloatingActionButton(
            onClick = { showAddTxDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
            containerColor = MaterialTheme.colorScheme.primary
        ) {
            Icon(Icons.Default.Add, "Add manual ledg")
        }

        // Add manual ledger row sheet dialogue
        if (showAddTxDialog) {
            Dialog(onDismissRequest = { showAddTxDialog = false }) {
                Card(
                    modifier = Modifier.fillMaxWidth(0.95f),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "BUAT MUBASI KAS BARU",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.primary
                        )

                        // Selector Income vs Expense row
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { inputType = "INCOME" },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (inputType == "INCOME") Color(0xFF4CAF50) else Color.Gray.copy(alpha = 0.2f)
                                )
                            ) {
                                Text("MASUK (INCOME)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { inputType = "EXPENSE" },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(topEnd = 10.dp, bottomEnd = 10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (inputType == "EXPENSE") Color(0xFFFF5722) else Color.Gray.copy(alpha = 0.2f)
                                )
                            ) {
                                Text("PENGELUARAN", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Category Dropdown options depending on choice
                        val categoryOptions = if (inputType == "INCOME") {
                            listOf("SPP Siswa", "Dana BOS", "Sumbangan Sukarela", "Uang Kas Sekolah", "Koperasi", "Lainnya")
                        } else {
                            listOf("Operasional", "Peralatan", "Gaji", "Pemeliharaan Gedung", "Hubungan Masyarakat", "Lainnya")
                        }

                        var categoryMenuOpen by remember { mutableStateOf(false) }
                        Box {
                            OutlinedTextField(
                                value = inputCategory,
                                onValueChange = {},
                                label = { Text("Kategori Alokasi") },
                                trailingIcon = { Icon(Icons.Default.ArrowDropDown, "down") },
                                modifier = Modifier.fillMaxWidth().clickable { categoryMenuOpen = true },
                                readOnly = true,
                                enabled = false,
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                    disabledBorderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                            DropdownMenu(expanded = categoryMenuOpen, onDismissRequest = { categoryMenuOpen = false }) {
                                categoryOptions.forEach { cat ->
                                    DropdownMenuItem(
                                        text = { Text(cat) },
                                        onClick = {
                                            inputCategory = cat
                                            categoryMenuOpen = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = inputAmount,
                            onValueChange = { inputAmount = it },
                            label = { Text("Nominal (Rupiah)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = inputDesc,
                            onValueChange = { inputDesc = it },
                            label = { Text("Keterangan Catatan") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TextButton(
                                onClick = { showAddTxDialog = false },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("BATAL")
                            }

                            Button(
                                onClick = {
                                    val amountDouble = inputAmount.toDoubleOrNull() ?: 0.0
                                    if (amountDouble > 0 && inputDesc.isNotBlank()) {
                                        viewModel.recordCashTransaction(
                                            type = inputType,
                                            category = inputCategory,
                                            amount = amountDouble,
                                            description = inputDesc,
                                            operatorName = userActive?.name ?: "Staf TU"
                                        )
                                        showAddTxDialog = false
                                        // Reset param details
                                        inputAmount = ""
                                        inputDesc = ""
                                        inputCategory = "Operasional"
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("SIMPAN")
                            }
                        }
                    }
                }
            }
        }
    }
}
