package com.example.ui

import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.security.BiometricHelper
import com.example.ui.theme.*
import com.example.viewmodel.FinanceViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MainAppContainer(viewModel: FinanceViewModel) {
    val lang by viewModel.activeLanguage.collectAsStateWithLifecycle()
    val themeStr by viewModel.activeTheme.collectAsStateWithLifecycle()
    val showPrompt by viewModel.showBiometricPrompt.collectAsStateWithLifecycle()
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    
    var showSplashScreen by remember { mutableStateOf(true) }
    
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(2000)
        showSplashScreen = false
    }
    
    val layoutDirection = if (lang == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (showSplashScreen) {
                MASSARIVSplashScreen(lang = lang)
            } else {
                SecureAppMainLayout(viewModel)
            }
        }
    }
}

@Composable
fun MASSARIVSplashScreen(lang: String) {
    val loadingText = when (lang) {
        "ar" -> "جاري التحميل......"
        "fr" -> "Chargement......"
        else -> "Loading......"
    }
    
    val securityText = when (lang) {
        "ar" -> "مساحة عمل مشفرة بالكامل - حماية AES-256"
        "fr" -> "ESPACE DE TRAVAIL CHIFFRÉ - PROTECTION AES-256"
        else -> "SECURE ENCRYPTED WORKSPACE - AES-256 PROTECTED"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF040B1A),
                        Color(0xFF0A192F),
                        Color(0xFF070F1E)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            // App Dynamic Center Logo with shadow and border glow
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.img_app_icon),
                contentDescription = "MASSARIV Logo",
                modifier = Modifier
                    .size(160.dp)
                    .clip(RoundedCornerShape(36.dp))
                    .border(
                        BorderStroke(1.5.dp, Brush.linearGradient(listOf(Color(0xFF0D9488), Color(0xFF10B981)))),
                        RoundedCornerShape(36.dp)
                    )
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Premium Arabic & English Brand Title
            Text(
                text = if (lang == "ar") "مصاريف" else "MASSARIV",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 4.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Glowing Loader status
            Text(
                text = loadingText,
                color = Color(0xFF0D9488),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Beautiful Circular Loader with glowing thickness
            CircularProgressIndicator(
                color = Color(0xFF10B981),
                strokeWidth = 3.dp,
                modifier = Modifier.size(28.dp)
            )
        }

        // Bottom Secure Watermark
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Encrypted",
                tint = Color(0xFF10B981).copy(alpha = 0.6f),
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = securityText,
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.5.sp
            )
        }
    }
}

@Composable
fun SecurityGatekeeperScreen(viewModel: FinanceViewModel) {
    val lang by viewModel.activeLanguage.collectAsStateWithLifecycle()
    val securityReport by viewModel.securityReport.collectAsStateWithLifecycle()
    val sandboxBypassed by viewModel.sandboxModeBypassed.collectAsStateWithLifecycle()
    val hasProfile by viewModel.hasCreatedProfile.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    val meetsLength = password.length >= 12
    val meetsUpper = password.any { it.isUpperCase() }
    val meetsLower = password.any { it.isLowerCase() }
    val meetsDigit = password.any { it.isDigit() }
    val meetsSpecial = password.any { !it.isLetterOrDigit() }
    val isPasswordValid = meetsLength && meetsUpper && meetsLower && meetsDigit && meetsSpecial

    val isCompromised = !securityReport.overallResult

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // App Header Icon
        Icon(
            imageVector = Icons.Default.Security,
            contentDescription = "Shield Icon",
            tint = if (isCompromised && !sandboxBypassed) AmberAlert else SafeGreen,
            modifier = Modifier
                .size(72.dp)
                .padding(bottom = 12.dp)
        )

        Text(
            text = LocalizedStrings.get("app_title", lang),
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = LocalizedStrings.get("enterprise_hardware_protection", lang),
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            color = SoftGray,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Device Integrity Report Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, if (isCompromised && !sandboxBypassed) WarningRed else MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = LocalizedStrings.get("sec_scan_text", lang),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))

                ChecklistRow(
                    label = LocalizedStrings.get("root_detected", lang),
                    isChecked = !securityReport.isRooted,
                    activeMessage = LocalizedStrings.get("no_custom_root_binaries", lang),
                    lang = lang
                )
                ChecklistRow(
                    label = LocalizedStrings.get("emu_detected", lang),
                    isChecked = !securityReport.isEmulator,
                    activeMessage = LocalizedStrings.get("authentic_hardware_verified", lang),
                    lang = lang
                )
                ChecklistRow(
                    label = LocalizedStrings.get("debug_detected", lang),
                    isChecked = !securityReport.isDebuggerConnected && !securityReport.isDebuggable,
                    activeMessage = LocalizedStrings.get("no_prod_debug_hooks", lang),
                    lang = lang
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (isCompromised && !sandboxBypassed) {
                    Text(
                        text = LocalizedStrings.get("active_compromised", lang),
                        color = WarningRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = LocalizedStrings.get("restricted_compromised", lang),
                        color = SoftGray,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { viewModel.setSandboxBypassed(true) },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(LocalizedStrings.get("secure_sandbox_mode", lang), color = Color.White, fontSize = 11.sp)
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.VerifiedUser, tint = SafeGreen, contentDescription = "Verified Status", modifier = Modifier.size(16.dp))
                        Text(
                            text = LocalizedStrings.get("status_safe", lang) + if (sandboxBypassed) " (SANDBOX BYPASS)" else "",
                            color = SafeGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Registration OR Login Vault form
        if (!isCompromised || sandboxBypassed) {
            if (!hasProfile) {
                // Secure Register Mode
                Text(
                    text = LocalizedStrings.get("register", lang),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(bottom = 12.dp).testTag("register_header")
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text(LocalizedStrings.get("username_hint", lang)) },
                    modifier = Modifier.fillMaxWidth().testTag("username_input"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(LocalizedStrings.get("password_hint", lang)) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth().testTag("password_input"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Password Strength Indicator checklist
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(LocalizedStrings.get("encrypt_metrics", lang), fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        StrengthRow(label = LocalizedStrings.get("pass_strength_length", lang), isValid = meetsLength)
                        StrengthRow(label = LocalizedStrings.get("pass_strength_upper", lang), isValid = meetsUpper)
                        StrengthRow(label = LocalizedStrings.get("pass_strength_lower", lang), isValid = meetsLower)
                        StrengthRow(label = LocalizedStrings.get("pass_strength_digit", lang), isValid = meetsDigit)
                        StrengthRow(label = LocalizedStrings.get("pass_strength_special", lang), isValid = meetsSpecial)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (username.isNotEmpty() && isPasswordValid) {
                            viewModel.registerNewProfile(username, password)
                        } else {
                            errorMessage = LocalizedStrings.get("provide_credentials_error", lang)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("register_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    enabled = username.isNotEmpty() && isPasswordValid
                ) {
                    Text(LocalizedStrings.get("register", lang), fontWeight = FontWeight.Bold)
                }

            } else {
                // Secure Login Mode
                Text(
                    text = LocalizedStrings.get("login", lang),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(bottom = 12.dp).testTag("login_header")
                )

                OutlinedTextField(
                    value = loginPassword,
                    onValueChange = { loginPassword = it },
                    label = { Text(LocalizedStrings.get("password_hint", lang)) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth().testTag("login_password_input"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                if (errorMessage.isNotEmpty()) {
                    Text(
                        text = errorMessage,
                        color = WarningRed,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Biometric quicktap if activated
                    IconButton(
                        onClick = {
                            val activity = context as? FragmentActivity
                            if (activity != null) {
                                BiometricHelper.showBiometricPrompt(
                                    activity = activity,
                                    title = LocalizedStrings.get("biometrics_required", lang),
                                    onSuccess = {
                                        viewModel.isLoggedIn.value = true
                                    },
                                    onError = { err ->
                                        errorMessage = err
                                    }
                                )
                            } else {
                                // Simulate Biometric prompt easily
                                viewModel.isLoggedIn.value = true
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .background(MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                    ) {
                        Icon(Icons.Default.Fingerprint, contentDescription = "Biometric Verification", tint = MaterialTheme.colorScheme.primary)
                    }

                    Button(
                        onClick = {
                            if (viewModel.verifyPasscode(loginPassword)) {
                                errorMessage = ""
                            } else {
                                errorMessage = LocalizedStrings.get("invalid_passwd", lang)
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("login_submit_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text(LocalizedStrings.get("login", lang), fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun ChecklistRow(label: String, isChecked: Boolean, activeMessage: String, lang: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (isChecked) Icons.Default.CheckCircle else Icons.Default.Cancel,
            contentDescription = null,
            tint = if (isChecked) SafeGreen else WarningRed,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground)
            Text(if (isChecked) activeMessage else LocalizedStrings.get("threat_active", lang), fontSize = 10.sp, color = SoftGray)
        }
    }
}

@Composable
fun StrengthRow(label: String, isValid: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(modifier = Modifier.size(8.dp)) {
            drawCircle(color = if (isValid) SafeGreen else WarningRed)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, fontSize = 10.sp, color = if (isValid) Color.White else SoftGray)
    }
}

@Composable
fun SecureAppMainLayout(viewModel: FinanceViewModel) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val lang by viewModel.activeLanguage.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                modifier = Modifier.border(0.5.dp, MaterialTheme.colorScheme.outline)
            ) {
                NavigationBarItem(
                    selected = currentTab == "dashboard",
                    onClick = { viewModel.currentTab.value = "dashboard" },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                    label = { Text(LocalizedStrings.get("dashboard", lang), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
                NavigationBarItem(
                    selected = currentTab == "salary_expense",
                    onClick = { viewModel.currentTab.value = "salary_expense" },
                    icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Incomes/Expenses") },
                    label = { Text(LocalizedStrings.get("incomes", lang), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
                NavigationBarItem(
                    selected = currentTab == "budgets_savings",
                    onClick = { viewModel.currentTab.value = "budgets_savings" },
                    icon = { Icon(Icons.Default.BarChart, contentDescription = "Budgets") },
                    label = { Text(LocalizedStrings.get("budgets", lang), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
                NavigationBarItem(
                    selected = currentTab == "ai_assistant",
                    onClick = { viewModel.currentTab.value = "ai_assistant" },
                    icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "AI Assistant") },
                    label = { Text(LocalizedStrings.get("ai_advisor", lang), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
                NavigationBarItem(
                    selected = currentTab == "settings",
                    onClick = { viewModel.currentTab.value = "settings" },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text(LocalizedStrings.get("settings", lang), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = currentTab,
                transitionSpec = {
                    fadeIn() + slideInHorizontally() togetherWith fadeOut() + slideOutHorizontally()
                },
                label = "TabTransition"
            ) { targetTab ->
                when (targetTab) {
                    "dashboard" -> DashboardScreen(viewModel)
                    "salary_expense" -> SalaryExpenseLedgerScreen(viewModel)
                    "budgets_savings" -> BudgetsSavingsScreen(viewModel)
                    "ai_assistant" -> AiAssistantScreen(viewModel)
                    "settings" -> SettingsScreen(viewModel)
                }
            }
        }
    }
}

// ==================== DASHBOARD SCREEN ====================
@Composable
fun DashboardScreen(viewModel: FinanceViewModel) {
    val lang by viewModel.activeLanguage.collectAsStateWithLifecycle()
    val curr by viewModel.activeCurrency.collectAsStateWithLifecycle()
    val incomes by viewModel.incomes.collectAsStateWithLifecycle()
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()
    val score by viewModel.financialScore.collectAsStateWithLifecycle()

    val totalIncome = incomes.sumOf { it.amount }
    val totalExpense = expenses.sumOf { it.amount }
    val remainingBalance = totalIncome - totalExpense

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Enclave Header Indicator
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = LocalizedStrings.get("encrypted_workspace", lang),
                    color = SleekPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = LocalizedStrings.get("dashboard", lang),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 28.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Box(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.tertiary, RoundedCornerShape(12.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Canvas(modifier = Modifier.size(8.dp)) { drawCircle(color = SafeGreen) }
                    Text(LocalizedStrings.get("local_aes_256", lang), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SleekPrimary)
                }
            }
        }

        // Financial Score and Quick Stats Box (Material 3 Surface styled beautifully)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(LocalizedStrings.get("financial_score", lang), color = SoftGray, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$score / 100",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = if (score > 75) EmeraldSoft else if (score > 50) GoldenBright else NeonRose
                    )
                    Text(
                        text = if (score > 75) "EXCELLENT STATUS" else if (score > 50) "MODERATE RISK" else "CRITICAL DANGER",
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = if (score > 75) EmeraldSoft else if (score > 50) GoldenBright else NeonRose
                    )
                }

                // Decorative Circular progress
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(72.dp)) {
                    Canvas(modifier = Modifier.size(72.dp)) {
                        drawArc(
                            color = SleekBorder,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = if (score > 75) EmeraldSoft else if (score > 50) GoldenBright else NeonRose,
                            startAngle = -90f,
                            sweepAngle = (score / 100f) * 360f,
                            useCenter = false,
                            style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Icon(
                        Icons.Default.Verified,
                        contentDescription = null,
                        tint = if (score > 75) EmeraldSoft else if (score > 50) GoldenBright else NeonRose,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Balance Stats Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, tint = SafeGreen, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(LocalizedStrings.get("total_income", lang), fontSize = 12.sp, color = SoftGray)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("$totalIncome $curr", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.TrendingDown, contentDescription = null, tint = WarningRed, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(LocalizedStrings.get("total_expense", lang), fontSize = 12.sp, color = SoftGray)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("$totalExpense $curr", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Large Remaining Cash Panel (Sleek Navy Blue Block matching HTML Mockup)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(SleekNavy, IndigoDepth)))
            ) {
                // Background subtle ring design
                Canvas(modifier = Modifier.size(120.dp).align(Alignment.TopEnd)) {
                    drawCircle(
                        color = SleekPrimary,
                        radius = 80.dp.toPx(),
                        center = Offset(size.width, 0f),
                        alpha = 0.15f
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = LocalizedStrings.get("balance", lang).uppercase(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = SleekMediumBlue,
                            letterSpacing = 1.sp
                        )
                        Box(
                            modifier = Modifier
                                .background(Color(0x1F76BAFF), RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(LocalizedStrings.get("aes_256_active", lang), color = SleekMediumBlue, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "$remainingBalance $curr",
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Light,
                        color = Color.White,
                        letterSpacing = (-1).sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // High contrast canvas visual chart
        Text(
            text = "DASHBOARD ANALYTICS",
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = SoftGray,
            letterSpacing = 1.2.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Expense Categories Distribution",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(16.dp))

                val expenseGroup = expenses.groupBy { it.category }
                if (expenseGroup.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(LocalizedStrings.get("no_transactions", lang), color = SoftGray, fontSize = 12.sp)
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Drawing custom high-polish category pie share
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(110.dp)) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                var accumulatedAngle = 0f
                                val total = expenses.sumOf { it.amount }.toFloat()
                                val colors = listOf(TealMint, VibrantViolet, CyberCyan, NeonRose, GoldenBright, IndigoDepth, EmeraldSoft)
                                
                                expenseGroup.toList().sortedByDescending { it.second.sumOf { exp -> exp.amount } }
                                    .forEachIndexed { idx, (cat, list) ->
                                        val amt = list.sumOf { exp -> exp.amount }.toFloat()
                                        val sweep = (amt / total) * 360f
                                        val col = colors[idx % colors.size]
                                        drawArc(
                                            color = col,
                                            startAngle = accumulatedAngle,
                                            sweepAngle = sweep - 2f, // gap
                                            useCenter = false,
                                            style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                        accumulatedAngle += sweep
                                    }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(LocalizedStrings.get("secure", lang), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SoftGray)
                                Text("${expenseGroup.size}", fontSize = 16.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }

                        // Categories Legend List
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            val colors = listOf(TealMint, VibrantViolet, CyberCyan, NeonRose, GoldenBright, IndigoDepth, EmeraldSoft)
                            expenseGroup.toList().take(4).sortedByDescending { it.second.sumOf { exp -> exp.amount } }
                                .forEachIndexed { idx, (cat, list) ->
                                    val totalSec = list.sumOf { it.amount }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Canvas(modifier = Modifier.size(8.dp)) {
                                            drawRect(color = colors[idx % colors.size])
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "$cat: $totalSec $curr",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Interactive Trigger Reports Share Action
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Download PDF Audit Ledger",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(text = "Export local AES-256 decrypted reports safely.", fontSize = 11.sp, color = SoftGray)
                }
                val context = LocalContext.current
                IconButton(
                    onClick = {
                        viewModel.exportPdfReportShareIntent { intent ->
                            context.startActivity(intent)
                        }
                    },
                    modifier = Modifier.background(MaterialTheme.colorScheme.primary, CircleShape)
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = "Export Report", tint = Color.White)
                }
            }
        }
    }
}

// ==================== SALARY & EXPENSE ledger ====================
@Composable
fun SalaryExpenseLedgerScreen(viewModel: FinanceViewModel) {
    val lang by viewModel.activeLanguage.collectAsStateWithLifecycle()
    val curr by viewModel.activeCurrency.collectAsStateWithLifecycle()
    val incomes by viewModel.incomes.collectAsStateWithLifecycle()
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()

    var activeSubTab by remember { mutableStateOf("expenses") } // "expenses" or "incomes"
    var showDialog by remember { mutableStateOf(false) }

    // Dialog Input states
    var isSavingIncome by remember { mutableStateOf(false) }
    var itemTitle by remember { mutableStateOf("") }
    var itemAmount by remember { mutableStateOf("") }
    var itemCategory by remember { mutableStateOf("Food") }
    var itemNotes by remember { mutableStateOf("") }

    val categories = listOf(
        "Food", "Transportation", "Housing", "Utilities", "Internet", 
        "Education", "Healthcare", "Shopping", "Entertainment", "Investments", "Other"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = LocalizedStrings.get("recent_tx", lang),
                fontWeight = FontWeight.Black,
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            
            Button(
                onClick = { 
                    itemTitle = ""
                    itemAmount = ""
                    itemNotes = ""
                    isSavingIncome = activeSubTab == "incomes"
                    showDialog = true 
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(4.dp))
                Text(LocalizedStrings.get("add", lang), fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Sub Tab bar (Incomes vs Expenses) - Sleek high-fidelity custom design
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                .padding(4.dp)
        ) {
            val isExpensesActive = activeSubTab == "expenses"
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isExpensesActive) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .clickable { activeSubTab = "expenses" }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = LocalizedStrings.get("expenses", lang),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (isExpensesActive) Color.White else SoftGray
                )
            }

            val isIncomesActive = activeSubTab == "incomes"
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isIncomesActive) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .clickable { activeSubTab = "incomes" }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = LocalizedStrings.get("incomes", lang),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (isIncomesActive) Color.White else SoftGray
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Transaction Lists
        if (activeSubTab == "expenses") {
            if (expenses.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(LocalizedStrings.get("no_expenses", lang), color = SoftGray)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(expenses.size) { idx ->
                        val exp = expenses[idx]
                        TransactionCard(
                            title = exp.title,
                            amount = "-${exp.amount} $curr",
                            category = exp.category,
                            date = formatDate(exp.dateInMillis),
                            isExpense = true,
                            notes = exp.notes,
                            onDelete = { viewModel.deleteExpense(exp) }
                        )
                    }
                }
            }
        } else {
            if (incomes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(LocalizedStrings.get("no_incomes", lang), color = SoftGray)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(incomes.size) { idx ->
                        val inc = incomes[idx]
                        TransactionCard(
                            title = inc.sourceName,
                            amount = "+${inc.amount} $curr",
                            category = inc.category,
                            date = formatDate(inc.dateInMillis),
                            isExpense = false,
                            notes = "",
                            onDelete = { viewModel.deleteIncome(inc) }
                        )
                    }
                }
            }
        }

        // Add Sec Transaction dialog
        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                containerColor = MaterialTheme.colorScheme.surface,
                title = {
                    Text(
                        text = if (isSavingIncome) LocalizedStrings.get("add_income", lang) 
                        else LocalizedStrings.get("add_expense", lang),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = itemTitle,
                            onValueChange = { itemTitle = it },
                            label = { Text(LocalizedStrings.get("source_header", lang)) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )

                        OutlinedTextField(
                            value = itemAmount,
                            onValueChange = { itemAmount = it },
                            label = { Text(LocalizedStrings.get("amount", lang)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )

                        if (!isSavingIncome) {
                            var dropdownExpanded by remember { mutableStateOf(false) }
                            Box {
                                OutlinedButton(
                                    onClick = { dropdownExpanded = true },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("${LocalizedStrings.get("category", lang)}: $itemCategory", color = MaterialTheme.colorScheme.primary)
                                }
                                DropdownMenu(
                                    expanded = dropdownExpanded,
                                    onDismissRequest = { dropdownExpanded = false },
                                    modifier = Modifier.background(MaterialTheme.colorScheme.surface).border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                                ) {
                                    categories.forEach { cat ->
                                        DropdownMenuItem(
                                            text = { Text(cat, color = MaterialTheme.colorScheme.onSurface) },
                                            onClick = {
                                                itemCategory = cat
                                                dropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = itemNotes,
                                onValueChange = { itemNotes = it },
                                label = { Text(LocalizedStrings.get("notes", lang)) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                )
                            )
                            
                            // Attach receipt mock
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(LocalizedStrings.get("attached_receipt", lang), fontSize = 11.sp, color = SoftGray)
                                Box(
                                    modifier = Modifier
                                        .background(SafeGreen, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(LocalizedStrings.get("auto_captured", lang), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                }
                            }
                        } else {
                            // Income Category selection
                            var dbExpanded by remember { mutableStateOf(false) }
                            val incCats = listOf("Salary", "Side Hustle", "Bonus", "Dividend", "Other")
                            Box {
                                OutlinedButton(
                                    onClick = { dbExpanded = true },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("${LocalizedStrings.get("income_category", lang)}: $itemCategory", color = MaterialTheme.colorScheme.primary)
                                }
                                DropdownMenu(
                                    expanded = dbExpanded,
                                    onDismissRequest = { dbExpanded = false },
                                    modifier = Modifier.background(MaterialTheme.colorScheme.surface).border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                                ) {
                                    incCats.forEach { cat ->
                                        DropdownMenuItem(
                                            text = { Text(cat, color = MaterialTheme.colorScheme.onSurface) },
                                            onClick = {
                                                itemCategory = cat
                                                dbExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val amt = itemAmount.toDoubleOrNull() ?: 0.0
                            if (itemTitle.isNotEmpty() && amt > 0.0) {
                                if (isSavingIncome) {
                                    viewModel.addIncome(itemTitle, amt, itemCategory)
                                } else {
                                    viewModel.addExpense(itemTitle, amt, itemCategory, itemNotes)
                                }
                                showDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text(LocalizedStrings.get("save", lang), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) {
                        Text(LocalizedStrings.get("cancel", lang), color = SoftGray)
                    }
                }
            )
        }
    }
}

@Composable
fun TransactionCard(
    title: String,
    amount: String,
    category: String,
    date: String,
    isExpense: Boolean,
    notes: String,
    onDelete: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface != Color.White
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) MaterialTheme.colorScheme.surface else Color(0xFFF7F9FF)
        ),
        border = BorderStroke(
            1.dp,
            if (isDark) MaterialTheme.colorScheme.outline else Color(0xFFEDF1F9)
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                // Circular ledger graphic
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(if (isExpense) Color(0x1AEF4444) else Color(0x1A10B981), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isExpense) Icons.AutoMirrored.Filled.TrendingDown else Icons.AutoMirrored.Filled.TrendingUp,
                        contentDescription = null,
                        tint = if (isExpense) WarningRed else SafeGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(text = category, color = SoftGray, fontSize = 11.sp)
                        Canvas(modifier = Modifier.size(4.dp)) { drawCircle(color = SoftGray) }
                        Text(text = date, color = SoftGray, fontSize = 11.sp)
                    }
                    if (notes.isNotEmpty()) {
                        Text(text = notes, fontSize = 10.sp, color = EmeraldGreen, style = androidx.compose.ui.text.TextStyle(fontFamily = FontFamily.Monospace))
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = amount,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    color = if (isExpense) WarningRed else SafeGreen
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete record", tint = SoftGray, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

// ==================== BUDGETS & SAVINGS PLANNERS ====================
@Composable
fun BudgetsSavingsScreen(viewModel: FinanceViewModel) {
    val lang by viewModel.activeLanguage.collectAsStateWithLifecycle()
    val curr by viewModel.activeCurrency.collectAsStateWithLifecycle()
    val budgets by viewModel.budgets.collectAsStateWithLifecycle()
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()
    val savingsGoals by viewModel.savingsGoals.collectAsStateWithLifecycle()
    val debts by viewModel.debts.collectAsStateWithLifecycle()

    var activeSect by remember { mutableStateOf("budgets") } // "budgets", "savings", "debts"
    var showBudgetDialog by remember { mutableStateOf(false) }
    var showSavingDialog by remember { mutableStateOf(false) }
    var showDebtDialog by remember { mutableStateOf(false) }

    // Dialog form states
    var budgetCategory by remember { mutableStateOf("Food") }
    var budgetLimit by remember { mutableStateOf("") }

    var goalName by remember { mutableStateOf("") }
    var goalTarget by remember { mutableStateOf("") }
    var goalCurrent by remember { mutableStateOf("") }

    var debtName by remember { mutableStateOf("") }
    var debtLender by remember { mutableStateOf("") }
    var debtTotal by remember { mutableStateOf("") }
    var debtRemaining by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (activeSect == "budgets") LocalizedStrings.get("monthly_budget", lang) 
                       else if (activeSect == "savings") LocalizedStrings.get("savings", lang)
                       else LocalizedStrings.get("debts", lang),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.onBackground
            )

            Button(
                onClick = {
                    if (activeSect == "budgets") showBudgetDialog = true
                    if (activeSect == "savings") {
                        goalName = ""
                        goalTarget = ""
                        goalCurrent = ""
                        showSavingDialog = true
                    }
                    if (activeSect == "debts") {
                        debtName = ""
                        debtLender = ""
                        debtTotal = ""
                        debtRemaining = ""
                        showDebtDialog = true
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                Text(LocalizedStrings.get("setup", lang), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Subsection Switches
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                .padding(4.dp)
        ) {
            listOf("budgets", "savings", "debts").forEach { sect ->
                val isActive = activeSect == sect
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isActive) MaterialTheme.colorScheme.primary else Color.Transparent)
                        .clickable { activeSect = sect }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = LocalizedStrings.get(sect, lang), 
                        fontWeight = FontWeight.Bold, 
                        fontSize = 11.sp,
                        color = if (isActive) Color.White else SoftGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Content
        when (activeSect) {
            "budgets" -> {
                if (budgets.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(LocalizedStrings.get("no_limits", lang), color = SoftGray)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(budgets.size) { idx ->
                            val b = budgets[idx]
                            val spent = expenses.filter { it.category == b.category }.sumOf { it.amount }
                            val limit = b.limitAmount
                            val ratio = if (limit > 0.0) (spent / limit).toFloat() else 0f
                            val overspent = spent > limit

                            val isDark = MaterialTheme.colorScheme.surface != Color.White
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isDark) MaterialTheme.colorScheme.surface else Color(0xFFF7F9FF)
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (overspent) WarningRed else if (isDark) MaterialTheme.colorScheme.outline else Color(0xFFEDF1F9)
                                )
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(b.category, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                        IconButton(onClick = { viewModel.deleteBudget(b) }, modifier = Modifier.size(24.dp)) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = SoftGray, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("$spent ${LocalizedStrings.get("spent", lang)} ${LocalizedStrings.get("of", lang)} $limit $curr", fontSize = 12.sp, color = SoftGray)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    LinearProgressIndicator(
                                        progress = { ratio.coerceIn(0f, 1f) },
                                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                                        color = if (overspent) WarningRed else if (ratio > 0.8) AmberAlert else SafeGreen,
                                        trackColor = if (isDark) MaterialTheme.colorScheme.outline else Color(0xFFE5E9F2)
                                    )
                                    if (overspent) {
                                        Text(LocalizedStrings.get("alerts_breached", lang), color = WarningRed, fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "savings" -> {
                if (savingsGoals.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(LocalizedStrings.get("no_savings", lang), color = SoftGray)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(savingsGoals.size) { idx ->
                            val g = savingsGoals[idx]
                            val target = g.targetAmount
                            val current = g.currentSavings
                            val ratio = if (target > 0.0) (current / target).toFloat() else 0f

                            val isDark = MaterialTheme.colorScheme.surface != Color.White
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isDark) MaterialTheme.colorScheme.surface else Color(0xFFF7F9FF)
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (isDark) MaterialTheme.colorScheme.outline else Color(0xFFEDF1F9)
                                )
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(g.name, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            IconButton(onClick = { viewModel.contributionToSavings(g, 100.0) }, modifier = Modifier.size(24.dp)) {
                                                Icon(Icons.Default.AddCircle, contentDescription = "Quick Add 100", tint = MaterialTheme.colorScheme.primary)
                                            }
                                            IconButton(onClick = { viewModel.deleteSavingsGoal(g) }, modifier = Modifier.size(24.dp)) {
                                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = SoftGray, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("$current / $target $curr ${LocalizedStrings.get("goal_saved", lang)}", fontSize = 12.sp, color = SoftGray)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    LinearProgressIndicator(
                                        progress = { ratio.coerceIn(0f, 1f) },
                                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                                        color = MaterialTheme.colorScheme.primary,
                                        trackColor = if (isDark) MaterialTheme.colorScheme.outline else Color(0xFFE5E9F2)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            "debts" -> {
                if (debts.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(LocalizedStrings.get("no_debts", lang), color = SoftGray)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(debts.size) { idx ->
                            val d = debts[idx]

                            val isDark = MaterialTheme.colorScheme.surface != Color.White
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isDark) MaterialTheme.colorScheme.surface else Color(0xFFF7F9FF)
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (isDark) MaterialTheme.colorScheme.outline else Color(0xFFEDF1F9)
                                )
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(d.name, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                            Text("${LocalizedStrings.get("lender", lang)}: ${d.lender}", fontSize = 11.sp, color = SoftGray)
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            IconButton(onClick = { viewModel.registerDebtPayment(d, 50.0) }, modifier = Modifier.size(24.dp)) {
                                                Icon(Icons.Default.Payment, contentDescription = "Pay 50", tint = AmberAlert)
                                            }
                                            IconButton(onClick = { viewModel.deleteDebt(d) }, modifier = Modifier.size(24.dp)) {
                                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = SoftGray, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${LocalizedStrings.get("balance", lang)}: ${d.remainingBalance} / ${d.totalAmount} $curr", fontSize = 12.sp, color = SoftGray)
                                        Text(LocalizedStrings.get("due_in_30d", lang), fontSize = 11.sp, color = AmberAlert, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Dialogs below ---
        if (showBudgetDialog) {
            val categories = listOf("Food", "Transportation", "Housing", "Utilities", "Internet", "Education", "Healthcare", "Shopping", "Entertainment", "Investments", "Other")
            AlertDialog(
                onDismissRequest = { showBudgetDialog = false },
                containerColor = MaterialTheme.colorScheme.surface,
                title = { Text(LocalizedStrings.get("configure_category_ceiling", lang), color = MaterialTheme.colorScheme.onSurface) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        var expanded by remember { mutableStateOf(false) }
                        Box {
                            OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                                Text("${LocalizedStrings.get("category", lang)}: $budgetCategory", color = MaterialTheme.colorScheme.primary)
                            }
                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },
                                modifier = Modifier.background(MaterialTheme.colorScheme.surface).border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                            ) {
                                categories.forEach { cat ->
                                    DropdownMenuItem(text = { Text(cat, color = MaterialTheme.colorScheme.onSurface) }, onClick = { budgetCategory = cat; expanded = false })
                                }
                            }
                        }
                        OutlinedTextField(
                            value = budgetLimit,
                            onValueChange = { budgetLimit = it },
                            label = { Text(LocalizedStrings.get("cap_amount", lang)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val limit = budgetLimit.toDoubleOrNull() ?: 0.0
                            if (limit > 0.0) {
                                viewModel.addOrUpdateBudget(budgetCategory, limit)
                                showBudgetDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text(LocalizedStrings.get("save", lang), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = { TextButton(onClick = { showBudgetDialog = false }) { Text(LocalizedStrings.get("cancel", lang), color = SoftGray) } }
            )
        }

        if (showSavingDialog) {
            AlertDialog(
                onDismissRequest = { showSavingDialog = false },
                containerColor = MaterialTheme.colorScheme.surface,
                title = { Text(LocalizedStrings.get("add_saving", lang), color = MaterialTheme.colorScheme.onSurface) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = goalName,
                            onValueChange = { goalName = it },
                            label = { Text(LocalizedStrings.get("goal_title_hint", lang)) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                        OutlinedTextField(
                            value = goalTarget,
                            onValueChange = { goalTarget = it },
                            label = { Text(LocalizedStrings.get("target_amount", lang)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                        OutlinedTextField(
                            value = goalCurrent,
                            onValueChange = { goalCurrent = it },
                            label = { Text(LocalizedStrings.get("starting_balance", lang)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val tar = goalTarget.toDoubleOrNull() ?: 0.0
                            val cur = goalCurrent.toDoubleOrNull() ?: 0.0
                            if (goalName.isNotEmpty() && tar > 0.0) {
                                viewModel.addSavingsGoal(goalName, tar, cur)
                                showSavingDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text(LocalizedStrings.get("save", lang), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = { TextButton(onClick = { showSavingDialog = false }) { Text(LocalizedStrings.get("cancel", lang), color = SoftGray) } }
            )
        }

        if (showDebtDialog) {
            AlertDialog(
                onDismissRequest = { showDebtDialog = false },
                containerColor = MaterialTheme.colorScheme.surface,
                title = { Text(LocalizedStrings.get("add_debt", lang), color = MaterialTheme.colorScheme.onSurface) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = debtName,
                            onValueChange = { debtName = it },
                            label = { Text(LocalizedStrings.get("liability_name_hint", lang)) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                        OutlinedTextField(
                            value = debtLender,
                            onValueChange = { debtLender = it },
                            label = { Text(LocalizedStrings.get("lender", lang)) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                        OutlinedTextField(
                            value = debtTotal,
                            onValueChange = { debtTotal = it },
                            label = { Text(LocalizedStrings.get("total_liability_amount", lang)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                        OutlinedTextField(
                            value = debtRemaining,
                            onValueChange = { debtRemaining = it },
                            label = { Text(LocalizedStrings.get("remaining_balance", lang)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val tot = debtTotal.toDoubleOrNull() ?: 0.0
                            val rem = debtRemaining.toDoubleOrNull() ?: 0.0
                            if (debtName.isNotEmpty() && tot > 0.0) {
                                viewModel.addDebt(debtName, debtLender, tot, rem)
                                showDebtDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text(LocalizedStrings.get("save", lang), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = { TextButton(onClick = { showDebtDialog = false }) { Text(LocalizedStrings.get("cancel", lang), color = SoftGray) } }
            )
        }
    }
}

// ==================== AI ASSISTANT CHAT SCREEN ====================
@Composable
fun AiAssistantScreen(viewModel: FinanceViewModel) {
    val lang by viewModel.activeLanguage.collectAsStateWithLifecycle()
    val chatHistory by viewModel.aiChatHistory.collectAsStateWithLifecycle()
    val isLoading by viewModel.isAiLoading.collectAsStateWithLifecycle()

    var activeInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(chatHistory.size) {
        if (chatHistory.isNotEmpty()) {
            listState.animateScrollToItem(chatHistory.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Enclave Advisor Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(LocalizedStrings.get("ai_advisor", lang), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.onBackground)
                Text(LocalizedStrings.get("double_encrypted_isolated_reasoning", lang), fontSize = 11.sp, color = SoftGray)
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(bottom = 12.dp))

        // Preset Prompt Quick Chips
        val presetChips = listOf(
            LocalizedStrings.get("preset_chip_1", lang),
            LocalizedStrings.get("preset_chip_2", lang),
            LocalizedStrings.get("preset_chip_3", lang)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            presetChips.forEach { chip ->
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(20.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                        .clickable { viewModel.askAiAdvisor(chip) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(chip, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Messages Box
        Box(modifier = Modifier.weight(1f)) {
            if (chatHistory.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, tint = SoftGray, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(LocalizedStrings.get("ai_desc_line1", lang), fontSize = 12.sp, color = SoftGray)
                    Text(LocalizedStrings.get("ai_desc_line2", lang), fontSize = 11.sp, color = SoftGray)
                }
            } else {
                LazyColumn(
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(chatHistory.size) { idx ->
                        val (sender, text) = chatHistory[idx]
                        val isUser = sender == "User"

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(
                                        topStart = 12.dp,
                                        topEnd = 12.dp,
                                        bottomStart = if (isUser) 12.dp else 0.dp,
                                        bottomEnd = if (isUser) 0.dp else 12.dp
                                    ))
                                    .background(if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                                    .border(1.dp, if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                                    .widthIn(max = 280.dp)
                            ) {
                                Text(
                                    text = text,
                                    color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                    if (isLoading) {
                        item {
                            Box(modifier = Modifier.padding(8.dp)) {
                                Text(LocalizedStrings.get("system_calculating", lang), color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, style = androidx.compose.ui.text.TextStyle(fontFamily = FontFamily.Monospace))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Input Field Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = activeInput,
                onValueChange = { activeInput = it },
                placeholder = { Text(LocalizedStrings.get("ai_placeholder", lang), fontSize = 12.sp) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                )
            )

            IconButton(
                onClick = {
                    if (activeInput.trim().isNotEmpty()) {
                        viewModel.askAiAdvisor(activeInput)
                        activeInput = ""
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White)
            }
        }
    }
}

// ==================== SETTINGS SCREEN ====================
@Composable
fun SettingsScreen(viewModel: FinanceViewModel) {
    val lang by viewModel.activeLanguage.collectAsStateWithLifecycle()
    val curr by viewModel.activeCurrency.collectAsStateWithLifecycle()
    val themeStr by viewModel.activeTheme.collectAsStateWithLifecycle()
    val biometricActive by viewModel.biometricEnabled.collectAsStateWithLifecycle()
    val securityReport by viewModel.securityReport.collectAsStateWithLifecycle()

    val isDark = themeStr != "Light"
    val cardBg = if (isDark) MaterialTheme.colorScheme.surface else Color(0xFFF7F9FF)
    val cardBorder = if (isDark) MaterialTheme.colorScheme.outline else Color(0xFFEDF1F9)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = LocalizedStrings.get("settings", lang),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 28.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(LocalizedStrings.get("vault_pref_subtitle", lang), fontSize = 12.sp, color = SoftGray)

        Spacer(modifier = Modifier.height(20.dp))

        // Dynamic Multi-Language switcher
        Text(
            text = LocalizedStrings.get("languages", lang).uppercase(),
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            border = BorderStroke(1.dp, cardBorder)
        ) {
            Column(modifier = Modifier.padding(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { viewModel.updateLanguage("en") }.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(LocalizedStrings.get("english", lang), color = if (lang == "en") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                    if (lang == "en") Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
                HorizontalDivider(color = cardBorder)
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { viewModel.updateLanguage("fr") }.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(LocalizedStrings.get("french", lang), color = if (lang == "fr") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                    if (lang == "fr") Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
                HorizontalDivider(color = cardBorder)
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { viewModel.updateLanguage("ar") }.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(LocalizedStrings.get("arabic", lang), color = if (lang == "ar") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                    if (lang == "ar") Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Select Supported Currencies
        Text(
            text = LocalizedStrings.get("currencies", lang).uppercase(),
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            border = BorderStroke(1.dp, cardBorder)
        ) {
            var expanded by remember { mutableStateOf(false) }
            Box {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expanded = true }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(LocalizedStrings.get("selected_currency", lang), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(curr, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                    }
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.background(MaterialTheme.colorScheme.surface).border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                ) {
                    listOf("USD", "EUR", "MAD", "SAR", "AED", "MRU").forEach { code ->
                        DropdownMenuItem(
                            text = { Text(code, color = MaterialTheme.colorScheme.onSurface) },
                            onClick = {
                                viewModel.updateCurrency(code)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Interface Theme switcher
        Text(
            text = LocalizedStrings.get("theme", lang).uppercase(),
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            border = BorderStroke(1.dp, cardBorder)
        ) {
            Column(modifier = Modifier.padding(4.dp)) {
                // Light Mode Option
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.updateTheme("Light") }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.WbSunny,
                            contentDescription = null,
                            tint = if (themeStr == "Light") MaterialTheme.colorScheme.primary else SoftGray
                        )
                        Text(
                            text = LocalizedStrings.get("light_mode", lang),
                            color = if (themeStr == "Light") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (themeStr == "Light") FontWeight.Bold else FontWeight.Normal
                        )
                    }
                    if (themeStr == "Light") {
                        Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
                HorizontalDivider(color = cardBorder)

                // Dark Mode Option
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.updateTheme("Dark") }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.NightsStay,
                            contentDescription = null,
                            tint = if (themeStr == "Dark") MaterialTheme.colorScheme.primary else SoftGray
                        )
                        Text(
                            text = LocalizedStrings.get("dark_mode", lang),
                            color = if (themeStr == "Dark") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (themeStr == "Dark") FontWeight.Bold else FontWeight.Normal
                        )
                    }
                    if (themeStr == "Dark" || (themeStr != "Light" && themeStr != "Contrast")) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
                HorizontalDivider(color = cardBorder)

                // High Contrast Mode Option
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.updateTheme("Contrast") }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.InvertColors,
                            contentDescription = null,
                            tint = if (themeStr == "Contrast") MaterialTheme.colorScheme.primary else SoftGray
                        )
                        Text(
                            text = LocalizedStrings.get("high_contrast", lang),
                            color = if (themeStr == "Contrast") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (themeStr == "Contrast") FontWeight.Bold else FontWeight.Normal
                        )
                    }
                    if (themeStr == "Contrast") {
                        Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Security Preferences Settings
        Text(LocalizedStrings.get("vault_seals_accessibility", lang), fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            border = BorderStroke(1.dp, cardBorder)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(LocalizedStrings.get("biometric_setting", lang), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                        Text(LocalizedStrings.get("biometric_prompt_desc", lang), fontSize = 11.sp, color = SoftGray)
                    }
                    Switch(
                        checked = biometricActive,
                        onCheckedChange = { viewModel.toggleBiometrics(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.primary)
                    )
                }
                HorizontalDivider(color = cardBorder)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.triggerRescan() }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(LocalizedStrings.get("trigger_rescan", lang), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                        Text(LocalizedStrings.get("rescan_desc", lang), fontSize = 11.sp, color = SoftGray)
                    }
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // GDPR Purge & Synchronise Slices
        Text(LocalizedStrings.get("privacy_database_gdpr", lang), fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            border = BorderStroke(1.dp, cardBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Erase Vault Action
                Column {
                    Text(LocalizedStrings.get("gdpr_erase", lang), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = WarningRed)
                    Text(LocalizedStrings.get("gdpr_desc", lang), fontSize = 11.sp, color = SoftGray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { viewModel.clearAllDataGDPR() },
                        colors = ButtonDefaults.buttonColors(containerColor = WarningRed),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(LocalizedStrings.get("erase_local_db", lang), fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                HorizontalDivider(color = cardBorder)

                // Sync Slices Action
                Column {
                    Text(LocalizedStrings.get("sync_backup", lang), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = SafeGreen)
                    Text(LocalizedStrings.get("sync_desc", lang), fontSize = 11.sp, color = SoftGray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { viewModel.triggerBackupSync() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(LocalizedStrings.get("perform_enc_backup", lang), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Format Unix Timestamp
fun formatDate(ms: Long): String {
    val date = Date(ms)
    val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    return sdf.format(date)
}
