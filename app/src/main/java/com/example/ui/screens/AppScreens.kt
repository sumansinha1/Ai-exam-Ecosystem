package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import com.example.data.BookmarkEntity
import com.example.data.MistakeEntity
import com.example.data.Question
import com.example.data.StudyPlanEntity
import com.example.data.SyllabusData
import com.example.ui.theme.ColorError
import com.example.ui.theme.ColorSuccess
import com.example.ui.theme.ColorWarning
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.Screen
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

// ==========================================
// SPLASH SCREEN
// ==========================================
@Composable
fun SplashScreenView(viewModel: MainViewModel) {
    var animStart by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        animStart = true
        delay(2000)
        if (viewModel.isLoggedIn) {
            viewModel.currentScreen = Screen.Dashboard
        } else {
            viewModel.currentScreen = Screen.Onboarding
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                        MaterialTheme.colorScheme.background
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AppLogo(
                modifier = Modifier.size(90.dp),
                iconSize = 50.dp
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "AI Exam Ecosystem",
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Next-Gen Competitive Prep Platform",
                fontSize = 12.sp,
                fontWeight = FontWeight.Light,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(48.dp))
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp),
                strokeWidth = 3.dp
            )
        }
    }
}

// ==========================================
// ONBOARDING SCREEN
// ==========================================
@Composable
fun OnboardingScreenView(viewModel: MainViewModel) {
    var pageIndex by remember { mutableStateOf(0) }
    val maxPage = 4

    val titles = listOf(
        "Welcome to AI Competitive Exam Platform",
        "AI Question Solver",
        "PDF Question Extraction",
        "Smart Mock Tests",
        "Performance Analytics"
    )

    val descriptions = listOf(
        "Combine the powers of Testbook, Adda247, Oliveboard, and Physics Wallah with custom AI recommendations in English & Bengali.",
        "Stuck on a tricky math or history problem? Type it or input options, and let our custom AI Solver explain details in seconds.",
        "Upload study PDFs or exam question sheets. Our built-in OCR/AI detects structures and converts them to digital mock tests.",
        "Attempt highly adaptive quizzes matched to your exact speed and weak subjects. Dynamic timers prepare you for the real deal.",
        "Deep metrics, completion visualizers, streak trackers, and custom Mistake Books highlight precise topics for improvement."
    )

    val icons = listOf(
        Icons.Default.School,
        Icons.Default.AutoAwesome,
        Icons.Default.UploadFile,
        Icons.Default.Assignment,
        Icons.Default.QueryStats
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top skips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = { viewModel.currentScreen = Screen.Login },
                    modifier = Modifier.testTag("onboarding_skip_button")
                ) {
                    Text("Skip", color = MaterialTheme.colorScheme.primary)
                }
            }

            // Body Card
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .background(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icons[pageIndex],
                        contentDescription = "Onboarding Icon",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(56.dp)
                    )
                }
                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    text = titles[pageIndex],
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = descriptions[pageIndex],
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Footer Dot Indicator & Buttons
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(bottom = 24.dp)
                ) {
                    repeat(titles.size) { index ->
                        Box(
                            modifier = Modifier
                                .padding(4.dp)
                                .size(height = 8.dp, width = if (index == pageIndex) 20.dp else 8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    if (index == pageIndex) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f)
                                )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (pageIndex > 0) {
                        OutlinedButton(
                            onClick = { pageIndex-- },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Back")
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    Button(
                        onClick = {
                            if (pageIndex < maxPage) {
                                pageIndex++
                            } else {
                                viewModel.currentScreen = Screen.Login
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("onboarding_next_button")
                    ) {
                        Text(if (pageIndex == maxPage) "Get Started" else "Next")
                    }
                }
            }
        }
    }
}

// ==========================================
// LOGIN & REGISTER
// ==========================================
@Composable
fun LoginScreenView(viewModel: MainViewModel) {
    var isRegisterState by remember { mutableStateOf(viewModel.currentScreen == Screen.Register) }
    
    LaunchedEffect(viewModel.currentScreen) {
        isRegisterState = (viewModel.currentScreen == Screen.Register)
    }

    var emailInput by remember { mutableStateOf("") }
    var phoneInput by remember { mutableStateOf("") }
    var userNameInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var loginTab by remember { mutableStateOf(0) } // 0: Email/Password, 1: Mobile OTP

    // Proper login states
    var isOtpRequested by remember { mutableStateOf(false) }
    var otpInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showGoogleAccountChooser by remember { mutableStateOf(false) }
    
    // Auto fill timer for convenience
    var countdownSeconds by remember { mutableStateOf(59) }

    LaunchedEffect(isOtpRequested) {
        if (isOtpRequested) {
            countdownSeconds = 59
            while (countdownSeconds > 0) {
                delay(1000)
                countdownSeconds--
            }
        }
    }

    // Google Sign-In Chooser Dialog
    if (showGoogleAccountChooser) {
        AlertDialog(
            onDismissRequest = { showGoogleAccountChooser = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Star, // Representing Google/G-Star
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign in with Google", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            },
            text = {
                Column {
                    Text(
                        text = "Choose an account to continue to " + (if (viewModel.isEnglish) "Bengal Prep AI" else "বেঙ্গল প্রেপ এআই"),
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    
                    val accounts = listOf(
                        Triple("Suman Sinha", "sumansinha7583@gmail.com", "SS"),
                        Triple("Google Scholar", "google.scholar@gmail.com", "GS"),
                        Triple("Guest Alchemist", "bengali.champ42@gmail.com", "BC")
                    )
                    
                    accounts.forEach { (name, email, initials) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    viewModel.userName = name
                                    viewModel.userEmail = email
                                    viewModel.userPhotoUri = "https://api.dicebear.com/7.x/bottts/svg?seed=" + name.lowercase().replace(" ", "")
                                    viewModel.updateProfile(name, email, viewModel.userMobile, viewModel.userPhotoUri, viewModel.userTargetExam)
                                    showGoogleAccountChooser = false
                                    viewModel.currentScreen = Screen.Dashboard
                                }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(initials, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(name, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(email, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showGoogleAccountChooser = false }) {
                    Text("Cancel")
                }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppLogo(
                modifier = Modifier.size(72.dp),
                iconSize = 40.dp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (isRegisterState) "Create Account" else "Welcome Back",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Premium AI Competitive Exam Platform",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                modifier = Modifier.padding(bottom = 20.dp)
            )

            // Tabs for Login method (Only show if not in registered state)
            if (!isRegisterState) {
                TabRow(
                    selectedTabIndex = loginTab,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .padding(bottom = 16.dp)
                ) {
                    Tab(selected = loginTab == 0, onClick = { loginTab = 0; errorMessage = null; isOtpRequested = false }) {
                        Text("Email Pass", modifier = Modifier.padding(12.dp), fontSize = 13.sp)
                    }
                    Tab(selected = loginTab == 1, onClick = { loginTab = 1; errorMessage = null; isOtpRequested = false }) {
                        Text("OTP Login", modifier = Modifier.padding(12.dp), fontSize = 13.sp)
                    }
                }
            }

            // Error Message Display
            if (errorMessage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Person, // Fallback standard representation
                            contentDescription = "Error Indicator",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = errorMessage!!,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (isRegisterState) {
                OutlinedTextField(
                    value = userNameInput,
                    onValueChange = { userNameInput = it; errorMessage = null },
                    label = { Text("Full Name") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            if (isRegisterState || loginTab == 0) {
                OutlinedTextField(
                    value = emailInput,
                    onValueChange = { emailInput = it; errorMessage = null },
                    label = { Text("Email Address") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )
                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = { passwordInput = it; errorMessage = null },
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )
            } else {
                // OTP Mobile Login Block
                if (!isOtpRequested) {
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it; errorMessage = null },
                        label = { Text("Mobile Number") },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )
                    Text(
                        text = "A 6-digit verification code will be sent via SMS.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        modifier = Modifier
                            .align(Alignment.Start)
                            .padding(bottom = 16.dp, start = 4.dp)
                    )
                } else {
                    // Enter OTP mode
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Code sent to $phoneInput", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            TextButton(
                                onClick = { isOtpRequested = false; errorMessage = null },
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text("Change", fontSize = 12.sp)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = otpInput,
                        onValueChange = { otpInput = it; errorMessage = null },
                        label = { Text("6-Digit Verify Code") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp, start = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "OTP Code: 123456 (For Demo)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (countdownSeconds > 0) "Resend in ${countdownSeconds}s" else "Resend Available",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )
                    }
                }
            }

            Button(
                onClick = {
                    errorMessage = null
                    // 1. Validation Logic
                    if (isRegisterState) {
                        if (userNameInput.isBlank() || userNameInput.length < 3) {
                            errorMessage = "Please enter a valid Name (min 3 chars)."
                        } else if (emailInput.isBlank() || !emailInput.contains("@")) {
                            errorMessage = "Please enter a valid email address."
                        } else if (passwordInput.isBlank() || passwordInput.length < 4) {
                            errorMessage = "Password must be at least 4 characters."
                        } else {
                            viewModel.userName = userNameInput
                            viewModel.userEmail = emailInput
                            viewModel.updateProfile(userNameInput, emailInput, viewModel.userMobile, viewModel.userPhotoUri, viewModel.userTargetExam)
                            viewModel.setLoggedInState(true)
                            viewModel.currentScreen = Screen.Dashboard
                        }
                    } else if (loginTab == 0) {
                        // Email/Pass login
                        if (emailInput.isBlank() || !emailInput.contains("@")) {
                            errorMessage = "Please enter a valid email address."
                        } else if (passwordInput.isBlank() || passwordInput.length < 4) {
                            errorMessage = "Password must be at least 4 characters."
                        } else {
                            viewModel.userEmail = emailInput
                            val namePref = emailInput.substringBefore("@").replaceFirstChar { it.uppercase() }
                            viewModel.userName = namePref
                            viewModel.updateProfile(namePref, emailInput, viewModel.userMobile, viewModel.userPhotoUri, viewModel.userTargetExam)
                            viewModel.setLoggedInState(true)
                            viewModel.currentScreen = Screen.Dashboard
                        }
                    } else {
                        // OTP login
                        if (!isOtpRequested) {
                            if (phoneInput.isBlank() || phoneInput.length < 10) {
                                errorMessage = "Please enter a valid 10-digit mobile number."
                            } else {
                                isOtpRequested = true
                                otpInput = ""
                            }
                        } else {
                            if (otpInput.isBlank() || otpInput != "123456") {
                                errorMessage = "Invalid OTP verification code. Please enter '123456'."
                            } else {
                                val simulatedName = "Aspirant " + phoneInput.takeLast(4)
                                val simulatedEmail = "aspirant." + phoneInput.takeLast(4) + "@aistudio.com"
                                viewModel.userName = simulatedName
                                viewModel.userEmail = simulatedEmail
                                viewModel.userMobile = phoneInput
                                viewModel.updateProfile(simulatedName, simulatedEmail, phoneInput, viewModel.userPhotoUri, viewModel.userTargetExam)
                                viewModel.setLoggedInState(true)
                                viewModel.currentScreen = Screen.Dashboard
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("login_submit_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (isRegisterState) {
                        "Sign Up"
                    } else if (loginTab == 0) {
                        "Login to Dashboard"
                    } else {
                        if (!isOtpRequested) "Request 6-Digit OTP" else "Verify Codes & Login"
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Google Login Simulation with highlighted Glowing Golden AI Star
            OutlinedButton(
                onClick = {
                    errorMessage = null
                    val gName = "Suman Sinha"
                    val gEmail = "sumansinha3031@gmail.com"
                    viewModel.userName = gName
                    viewModel.userEmail = gEmail
                    viewModel.userPhotoUri = "https://api.dicebear.com/7.x/bottts/svg?seed=sumansinha"
                    viewModel.updateProfile(gName, gEmail, viewModel.userMobile, viewModel.userPhotoUri, viewModel.userTargetExam)
                    viewModel.setLoggedInState(true) // Persist the Google Session directly
                    viewModel.currentScreen = Screen.Dashboard
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .border(
                        BorderStroke(
                            1.5.dp,
                            Brush.sweepGradient(
                                colors = listOf(
                                    Color(0xFFFDE047), // Gold Color
                                    MaterialTheme.colorScheme.primary,
                                    Color(0xFFFDE047)
                                )
                            )
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Glowing Google Star",
                        tint = Color(0xFFFDE047), // Shiny Gold Star
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Continue with Google",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            TextButton(onClick = {
                errorMessage = null
                isRegisterState = !isRegisterState
                isOtpRequested = false
                viewModel.currentScreen = if (isRegisterState) Screen.Register else Screen.Login
            }) {
                Text(
                    if (isRegisterState) "Already have an account? Login"
                    else "Don't have an account? Sign Up"
                )
            }
        }
    }
}

// ==========================================
// CUSTOM CANVAS PERFORMANCE PIE CHART
// ==========================================
@Composable
fun DashboardPieChart(
    isEnglish: Boolean,
    correct: Float = 74f,
    wrong: Float = 16f,
    skipped: Float = 10f
) {
    val total = correct + wrong + skipped
    val correctAngle = (correct / total) * 360f
    val wrongAngle = (wrong / total) * 360f
    val skippedAngle = (skipped / total) * 360f

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = if (isEnglish) "Mock Exam Performance Breakdown" else "মক টেস্টের ফলাফল অনুপাত বিশ্লেষণ",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                // Interactive pie arc rendering using Canvas
                Canvas(
                    modifier = Modifier
                        .size(80.dp)
                        .padding(4.dp)
                ) {
                    var startAngle = -90f

                    // Correct slice (Green)
                    drawArc(
                        color = Color(0xFF10B981),
                        startAngle = startAngle,
                        sweepAngle = correctAngle,
                        useCenter = true
                    )
                    startAngle += correctAngle

                    // Wrong slice (Red)
                    drawArc(
                        color = Color(0xFFEF4444),
                        startAngle = startAngle,
                        sweepAngle = wrongAngle,
                        useCenter = true
                    )
                    startAngle += wrongAngle

                    // Skipped slice (Orange)
                    drawArc(
                        color = Color(0xFFF59E0B),
                        startAngle = startAngle,
                        sweepAngle = skippedAngle,
                        useCenter = true
                    )
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(Color(0xFF10B981), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isEnglish) "Correct (74%)" else "সদর্থক উত্তরসমূহ (৭৪%)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(Color(0xFFEF4444), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isEnglish) "Wrong (16%)" else "ভুল উত্তরসমূহ (১৬%)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(Color(0xFFF59E0B), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isEnglish) "Skipped (10%)" else "এড়িয়ে যাওয়া (১০%)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// HOME DASHBOARD VIEW
// ==========================================
@Composable
fun DashboardScreenView(viewModel: MainViewModel) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Welcoming Greeting (Enhanced layout with target exam badge and clickable avatar)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 18.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.03f)
                        )
                    ),
                    RoundedCornerShape(20.dp)
                )
                .border(
                    BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)),
                    RoundedCornerShape(20.dp)
                )
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (viewModel.isEnglish) "Welcome, ${viewModel.userName}! 👋" else "স্বাগতম, ${viewModel.userName}! 👋",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (viewModel.isEnglish) "Let's crack your dream exam today." else "আজকে আপনার স্বপ্নের পরীক্ষার প্রস্তুতি শুরু করুন।",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.School, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = viewModel.userTargetExam,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                    .border(
                        BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                        CircleShape
                    )
                    .clickable {
                        viewModel.currentScreen = Screen.ProfilePage
                    },
                contentAlignment = Alignment.Center
            ) {
                if (!viewModel.userPhotoUri.isNullOrBlank()) {
                    AsyncImage(
                        model = viewModel.userPhotoUri,
                        contentDescription = "Profile Photo",
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.secondary
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (viewModel.userName.isNotBlank()) viewModel.userName.take(1).uppercase() else "S",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // KPI Grid (2x2) with rich details
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Card 1: Total Tests
                GlassCard(
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Total Tests", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("📝", fontSize = 16.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("${viewModel.testsCount}", fontSize = 24.sp, fontWeight = FontWeight.Black)
                        Text(if (viewModel.isEnglish) "Completed of 20 Goal" else "লক্ষ্যের মধ্যে সম্পন্ন", fontSize = 10.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                    }
                }
                // Card 2: Accuracy
                GlassCard(
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Accuracy %", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            Text("🎯", fontSize = 16.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("${viewModel.accuracyPercent}%", fontSize = 24.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.secondary)
                        Text(if (viewModel.isEnglish) "Top 15% on Platform" else "শীর্ষ ১৫% মেধা তালিকায়", fontSize = 10.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Card 3: Best Score
                GlassCard(
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Best Score", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ColorSuccess)
                            Text("🏆", fontSize = 16.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("492", fontSize = 24.sp, fontWeight = FontWeight.Black, color = ColorSuccess)
                        Text(if (viewModel.isEnglish) "+45% Avg increase" else "গড়ের চেয়ে +৪৫% বৃদ্ধি", fontSize = 10.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                    }
                }
                // Card 4: Streak
                GlassCard(
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Streak", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ColorWarning)
                            Text("🔥", fontSize = 16.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("${viewModel.dailyStreak} d", fontSize = 24.sp, fontWeight = FontWeight.Black, color = ColorWarning)
                        Text(if (viewModel.isEnglish) "7 Days Active Row" else "টানা ৭ দিন সক্রিয় আছেন", fontSize = 10.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                    }
                }
            }
        }

        // Active Mock Test gradient banner with premium glass feel
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 18.dp),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF0F172A), // Premium Dark Slate
                                Color(0xFF1E3A8A)  // Dark Royal Blue
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFE11D48)) // Radiant Rose tag
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "LIVE MOCK TEST",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = viewModel.userTargetExam,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Timer, contentDescription = null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "24m left",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.8f),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(14.dp))
                    
                    Text(
                        text = "${viewModel.userTargetExam} - Active Practice",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = if (viewModel.isEnglish) "Full Syllabus AI Mock Prep #07" else "পূর্ণ সিলেবাস এআই লাইভ মক টেস্ট #০৭",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.82f)
                    )
                    
                    Spacer(modifier = Modifier.height(14.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Progress Stats", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color.White.copy(alpha = 0.7f))
                        Text("72% Complete", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    
                    Spacer(modifier = Modifier.height(6.dp))
                    
                    // Progress Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.15f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.72f)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xFF3B82F6), // Blue
                                            Color(0xFF10B981)  // Green
                                        )
                                    )
                                )
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(18.dp))
                    
                    Button(
                        onClick = {
                            viewModel.selectedExamName = viewModel.userTargetExam
                            viewModel.currentScreen = Screen.MockTestSetup
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color(0xFF0F172A)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color(0xFF0F172A))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (viewModel.isEnglish) "Resume Live Mock Quiz" else "মক টেস্ট পুনরায় শুরু করুন",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }

        // Interactive Analytics Section (Weekly canvas graph)
        Text(
            text = if (viewModel.isEnglish) "Performance Metrics & Analytics" else "পারফরম্যান্স মেট্রিক্স ও বিশ্লেষণ",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (viewModel.isEnglish) "Weekly Preparation Hours" else "সাপ্তাহিক প্রস্তুতির সময় (ঘন্টা)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (viewModel.isEnglish) "Avg: 4.8 hrs" else "গড়: ৪.৮ ঘন্টা",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                // Draw a beautiful custom Bar Chart representing days of the week
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.Bottom
                ) {
                    val daysEn = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                    val daysBn = listOf("সোম", "মঙ্গল", "বুধ", "বৃহ", "শুক্র", "শনি", "রবি")
                    val days = if (viewModel.isEnglish) daysEn else daysBn
                    val levels = listOf(0.4f, 0.7f, 0.3f, 0.9f, 0.6f, 0.8f, 0.5f)

                    days.forEachIndexed { i, day ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .width(16.dp)
                                    .fillMaxHeight(levels[i])
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                MaterialTheme.colorScheme.primary,
                                                MaterialTheme.colorScheme.secondary
                                            )
                                        ), RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                                    )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(day, fontSize = 9.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                        }
                    }
                }
            }
        }

        // Beautiful custom-drawn canvas Pie Chart showing Correct, Wrong, Skipped Breakdown
        DashboardPieChart(isEnglish = viewModel.isEnglish)

        // Section: Continue Learning
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (viewModel.isEnglish) "Recommended Topics" else "পরামর্শমূলক চ্যাপ্টার",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            TextButton(onClick = { viewModel.currentScreen = Screen.Exams }) {
                Text(if (viewModel.isEnglish) "See All" else "সব দেখুন")
            }
        }

        // Horizontal Grid of Top prep tracks
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val recommends = listOf(
                Pair("Mathematics", "Percentage"),
                Pair("History", "Indus Valley"),
                Pair("Mathematics", "Ratio & Proportion"),
                Pair("Geography", "Atmosphere"),
                Pair("Mathematics", "Profit & Loss")
            )

            recommends.forEach { (sub, top) ->
                GlassCard(
                    modifier = Modifier
                        .width(180.dp)
                        .clickable {
                            viewModel.selectedSubject = sub
                            viewModel.selectedTopic = top
                            viewModel.currentScreen = Screen.TopicPath
                        }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Book, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(12.dp))
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(getSubjectDisplayName(sub, viewModel.isEnglish), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(getTopicDisplayName(top, viewModel.isEnglish), fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Mock Stats: High", fontSize = 9.sp, color = ColorSuccess)
                            Icon(Icons.Default.ArrowForward, null, modifier = Modifier.size(12.dp))
                        }
                    }
                }
            }
        }

        // AI Recommendations banner Card
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.AutoAwesome, null, tint = Color.White)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (viewModel.isEnglish) "AI Suggestion" else "এআই সাজেসশন",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (viewModel.isEnglish) 
                            "Your parameters indicate slight weakness in Mathematics Ratio & Proportion. Solve AI Similar Questions now!" 
                            else "দুধ ও জলের মিশ্রণ সংক্রান্ত অনুপাত চ্যাপ্টারে দুর্বলতা দেখা যাচ্ছে। এআই অনুরূপ প্রশ্ন সমাধান করুন!",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Section: Popular Exams
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (viewModel.isEnglish) "Popular Exams" else "জনপ্রিয় পরীক্ষা সমূহ",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            TextButton(onClick = { viewModel.currentScreen = Screen.Exams }) {
                Text(if (viewModel.isEnglish) "See All" else "সব দেখুন", color = MaterialTheme.colorScheme.primary)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val examCats = listOf(
                Triple(if (viewModel.isEnglish) "Railway" else "রেলওয়ে", "🚂", "Railway"),
                Triple(if (viewModel.isEnglish) "Banking" else "ব্যাংকিং", "🏦", "Banking"),
                Triple(if (viewModel.isEnglish) "SSC & Police" else "এসএসসি ও পুলিশ", "👮", "SSC"),
                Triple(if (viewModel.isEnglish) "Defence" else "ডিফেন্স", "🛡️", "Defence")
            )

            examCats.forEach { (label, emoji, categoryKey) ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            viewModel.selectedExamCategory = categoryKey
                            viewModel.currentScreen = Screen.Exams
                        },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f),
                        borderStroke = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(emoji, fontSize = 24.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Grids: Weak vs Strong Subjects with Interactive Exams
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Weak Subjects Card
            Box(modifier = Modifier.weight(1f)) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            Box(modifier = Modifier.size(8.dp).background(ColorError, CircleShape))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (viewModel.isEnglish) "Weak Subjects" else "দুর্বল বিষয়সমূহ",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                        
                        // History Row Button
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.02f))
                                .clickable {
                                    viewModel.selectedSubject = "History"
                                    viewModel.selectedTopic = "Indus Valley"
                                    viewModel.startNewMockTest(viewModel.selectedExamCategory, "Indus Valley")
                                }
                                .padding(vertical = 8.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Book,
                                contentDescription = null,
                                tint = ColorError,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (viewModel.isEnglish) "History" else "ইতিহাস",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Default.PlayCircle,
                                contentDescription = "Start Quiz",
                                tint = ColorError.copy(alpha = 0.8f),
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Geography Row Button
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.02f))
                                .clickable {
                                    viewModel.selectedSubject = "Geography"
                                    viewModel.selectedTopic = "Atmosphere"
                                    viewModel.startNewMockTest(viewModel.selectedExamCategory, "Atmosphere")
                                }
                                .padding(vertical = 8.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Public,
                                contentDescription = null,
                                tint = ColorError,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (viewModel.isEnglish) "Geography" else "ভূগোল",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Default.PlayCircle,
                                contentDescription = "Start Quiz",
                                tint = ColorError.copy(alpha = 0.8f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            // Strong Subjects Card
            Box(modifier = Modifier.weight(1f)) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            Box(modifier = Modifier.size(8.dp).background(ColorSuccess, CircleShape))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (viewModel.isEnglish) "Strong Subjects" else "দক্ষ বিষয়সমূহ",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        // Mathematics Row Button
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.02f))
                                .clickable {
                                    viewModel.selectedSubject = "Mathematics"
                                    viewModel.selectedTopic = "Percentage"
                                    viewModel.startNewMockTest(viewModel.selectedExamCategory, "Percentage")
                                }
                                .padding(vertical = 8.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Calculate,
                                contentDescription = null,
                                tint = ColorSuccess,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (viewModel.isEnglish) "Mathematics" else "গণিত",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Default.PlayCircle,
                                contentDescription = "Start Quiz",
                                tint = ColorSuccess.copy(alpha = 0.8f),
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Reasoning Row Button
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.02f))
                                .clickable {
                                    viewModel.selectedSubject = "Reasoning"
                                    viewModel.selectedTopic = "Syllogisms"
                                    viewModel.startNewMockTest(viewModel.selectedExamCategory, "Syllogisms")
                                }
                                .padding(vertical = 8.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = ColorSuccess,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (viewModel.isEnglish) "Reasoning" else "রিজনিং",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Default.PlayCircle,
                                contentDescription = "Start Quiz",
                                tint = ColorSuccess.copy(alpha = 0.8f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// EXAMS LIST PAGE & TOPIC PATHWAY
// ==========================================
@Composable
fun ExamsScreenView(viewModel: MainViewModel) {
    val examCategories = listOf("Railway", "SSC", "Banking", "Defence", "State Exams")
    val subItems = mapOf(
        "Railway" to listOf("RRB NTPC", "Group D", "ALP", "Technician"),
        "SSC" to listOf("SSC CGL", "SSC CHSL", "SSC GD", "MTS"),
        "Banking" to listOf("IBPS PO", "SBI Clerk", "IBPS Clerk", "SBI PO"),
        "Defence" to listOf("NDA", "CDS", "Agniveer"),
        "State Exams" to listOf("WBCS (West Bengal)", "WB Police SI", "WB Police Constable", "Kolkata Police", "State Food SI")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = if (viewModel.isEnglish) "Select Competitive Exam" else "পরীক্ষার ক্যাটাগরি নির্বাচন করুন",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            examCategories.forEach { category ->
                val isSelected = viewModel.selectedExamCategory == category
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.selectedExamCategory = category },
                    label = { Text(category) },
                    modifier = Modifier.testTag("exam_chip_${category.lowercase()}")
                )
            }
        }

        Text(
            text = "Active Prep Streams for ${viewModel.selectedExamCategory}",
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.61f),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (viewModel.selectedExamCategory == "State Exams") {
            val stateExamsGrouped = mapOf(
                (if (viewModel.isEnglish) "Civil Services & Police Services" else "সিভিল সার্ভিস ও পুলিশ বাহিনী নিয়োগ") to listOf(
                    "WBCS (West Bengal)", "WB Police SI", "WB Police Constable", "Kolkata Police", "State Food SI"
                ),
                (if (viewModel.isEnglish) "School & Education Services (TET / SLST / Group C & D)" else "স্কুল ও শিক্ষা বিভাগ (TET, SLST, গ্রুপ সি ও ডি)") to listOf(
                    "West Bengal TET", "West Bengal SSC SLST", "WBSSC Group C", "WBSSC Group D"
                ),
                (if (viewModel.isEnglish) "Panchayat & Rural Development (Gram Panchayat Recruitment)" else "পঞ্চায়েত ও গ্রামীণ উন্নয়ন দপ্তর (পঞ্চায়েত নিয়োগ)") to listOf(
                    "Gram Panchayat Karmee", "Executive Assistant", "Nirman Sahayak", "Sahayak"
                )
            )

            stateExamsGrouped.forEach { (subCat, exams) ->
                Text(
                    text = subCat,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 10.dp, bottom = 8.dp)
                )
                exams.forEach { examName ->
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .clickable {
                                viewModel.selectedExamName = examName
                                viewModel.currentScreen = Screen.ExamDetail
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Book, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(examName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(
                                        if (viewModel.isEnglish) "Full Curriculum • 100% Previous Papers & Practice" 
                                        else "সম্পূর্ণ সিলেবাস • ১০০% বিগত বছরের প্রশ্ন ও প্র্যাকটিস", 
                                        fontSize = 11.sp, 
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                                    )
                                }
                            }
                            Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        } else {
            subItems[viewModel.selectedExamCategory]?.forEach { examName ->
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clickable {
                            viewModel.selectedExamName = examName
                            viewModel.currentScreen = Screen.ExamDetail
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Book, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(examName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("Full Syllabus & Custom AI Mock Tests", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                            }
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

// Localized display name helpers for dynamic syllabus rendering
fun getSubjectDisplayName(subject: String, isEnglish: Boolean): String {
    if (isEnglish) return subject
    return when (subject) {
        "Mathematics", "Numerical Ability", "Elementary Mathematics", "Quantitative Aptitude", "Arithmetic", "Numerical & Mathematical Ability" -> "গণিত ও যোগ্যতা (Mathematics)"
        "General Awareness", "General Knowledge", "General Studies", "General GK", "General Knowledge (GK)", "General awareness", "General knowledge", "General/Financial Awareness" -> "সাধারণ জ্ঞান ও সচেতনতা (GK/Awareness)"
        "General Science", "Basic Science & Engineering", "General Science & Physics", "Science", "General science" -> "সাধারণ বিজ্ঞান (Science)"
        "General Intelligence & Reasoning", "Reasoning Ability", "Reasoning", "General Intelligence" -> "রিজনিং ও বুদ্ধিমত্তা (Reasoning)"
        "History", "History of India", "Ancient History" -> "ইতিহাস (History)"
        "Geography", "Geography of India" -> "ভূগোল (Geography)"
        "Polity", "Indian Polity" -> "রাষ্ট্রবিজ্ঞান ও সংবিধান (Polity)"
        "Banking Awareness" -> "ব্যাংকিং সচেতনতা (Banking Awareness)"
        "English", "English Language", "General English", "English Language & Comprehension" -> "ইংরেজি ভাষা ও ব্যাকরণ (English)"
        "Child Development" -> "শিশু শিক্ষা ও মনস্তত্ত্ব (Child Development)"
        "Language I (Bengali)" -> "প্রথম ভাষা বাংলা (Bengali Language)"
        else -> subject
    }
}

fun getTopicDisplayName(topic: String, isEnglish: Boolean): String {
    if (isEnglish) return topic
    return when (topic) {
        "Percentage" -> "শতকরা (Percentage)"
        "Ratio & Proportion" -> "অনুপাত ও সমানুপাত (Ratio & Proportion)"
        "Profit & Loss" -> "লাভ ও ক্ষতি (Profit & Loss)"
        "Simple Interest" -> "সরল সুদ (Simple Interest)"
        "Time & Work" -> "সময় ও কার্য (Time & Work)"
        "Indus Valley" -> "সিন্ধু সভ্যতা (Indus Valley)"
        "Atmosphere" -> "বায়ুমণ্ডলের স্তরসমূহ (Atmosphere Layers)"
        "Current Affairs" -> "সাম্প্রতিক ঘটনাবলী (Current Affairs)"
        "Blood Relations" -> "রক্তের সম্পর্ক (Blood Relations)"
        "Syllogism" -> "লজিক্যাল সিললিজম (Syllogism)"
        "Banking Terms" -> "ব্যাংকিং পরিভাষা (Banking Terms)"
        "Ancient History" -> "প্রাচীন ভারতের ইতিহাস (Ancient History)"
        "Cells & Life" -> "কোষ ও জীবন বিজ্ঞান (Cells & Life)"
        "Vocabulary" -> "ইংরেজি শব্দভাণ্ডার (Vocabulary)"
        "Indian Rivers" -> "ভারতের নদনদী (Indian Rivers)"
        "Physics" -> "পদার্থবিজ্ঞান (Physics)"
        "Indian Constitution" -> "ভারতীয় সংবিধান (Indian Constitution)"
        else -> topic
    }
}

@Composable
fun ExamDetailScreenView(viewModel: MainViewModel) {
    val structure = SyllabusData.structureMap[viewModel.selectedExamName] ?: listOf(
        "Mathematics" to listOf("Percentage", "Ratio & Proportion", "Profit & Loss"),
        "General Science" to listOf("Physics", "Cells & Life"),
        "General Awareness" to listOf("Indus Valley", "Atmosphere", "Current Affairs")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            IconButton(onClick = { viewModel.currentScreen = Screen.Exams }) {
                Icon(Icons.Default.ArrowBack, "Back")
            }
            Text(
                text = "${viewModel.selectedExamName} " + (if (viewModel.isEnglish) "Prep Hub" else "প্রস্তুতি হাব"),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Standardized Exam Mock Test Panel (Covering 3 Syllabus subjects consecutively)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .clickable {
                    viewModel.testMode = "Exam"
                    viewModel.startNewMockTest(viewModel.selectedExamCategory, "Full Syllabus")
                },
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (viewModel.isEnglish) "🏆 Complete Course Mock Test" else "🏆 পূর্ণাঙ্গ কোর্স মক টেস্ট",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(4.dp))
                val isNtpc = viewModel.selectedExamName?.contains("NTPC", ignoreCase = true) == true
                val questionsCountStr = if (isNtpc) "100" else "15"
                Text(
                    text = if (viewModel.isEnglish) 
                        "Syllabus: Mathematics, General Science, General Awareness ($questionsCountStr Questions)" 
                        else "সিলেবাস: গণিত, সাধারণ বিজ্ঞান, সাধারণ জ্ঞান ($questionsCountStr টি প্রশ্ন)",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        viewModel.testMode = "Exam"
                        viewModel.startNewMockTest(viewModel.selectedExamCategory, "Full Syllabus")
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = if (viewModel.isEnglish) "Start Mock Test" else "মক টেস্ট শুরু করুন")
                }
            }
        }

        structure.forEach { (subject, topics) ->
            Text(
                text = getSubjectDisplayName(subject, viewModel.isEnglish),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            topics.forEach { topic ->
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clickable {
                            viewModel.selectedSubject = subject
                            viewModel.selectedTopic = topic
                            viewModel.currentScreen = Screen.TopicPath
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = getTopicDisplayName(topic, viewModel.isEnglish),
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (viewModel.isEnglish) "Study Pathway" else "অধ্যয়ন পথ",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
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

// Pathway Screen representing: Concept Learn -> Important -> Prev Year -> Adaptive Mock
@Composable
fun TopicPathwayScreenView(viewModel: MainViewModel) {
    val coroutineScope = rememberCoroutineScope()
    var conceptExpanded by remember { mutableStateOf(false) }

    val conceptTextEn = when (viewModel.selectedTopic) {
        "Percentage" -> "A percentage is a number represented as a fraction of 100. It is calculated by dividing the value by the total and multiplying by 100. Formula: % = (Part / Whole) * 100. To increase/decrease a cost with r%, consumption variation calculations use r / (100 ± r) * 100 % to keep total expenditure constant."
        "Ratio & Proportion" -> "A ratio compares values by division. Product of extremes matches product of means for proportions: a/b = c/d implies ad = bc. For mixture problems, find parts representation relative to overall quantities before adding ingredients."
        "Atmosphere" -> "The human biosphere is shielded by layers: Troposphere (where we live), Stratosphere (holds Ozone layer absorbing UV rays), Mesosphere (burns meteors), and Ionosphere (medium for high-freq radio communication)."
        "Indus Valley" -> "Harappan ruins dating back to 2500 BCE demonstrate phenomenal urban city planning, burnt brick houses, drainage lattices, and marine shipping docks in Lothal, connectable directly to old marine pathways."
        else -> "Concepts for ${viewModel.selectedTopic}: Standard formulas, high-yield summaries, and previous questions help you master the material systematically. Tap into AI Solver to generate custom queries!"
    }

    val conceptTextBn = when (viewModel.selectedTopic) {
        "Percentage" -> "শতকরা বা শতকরা হার হলো ১০০ এর ভগ্নাংশ হিসেবে প্রকাশিত একটি সংখ্যা। বৃদ্ধি বা হ্রাসের সূত্র: (r / (১০০ ± r)) * ১০০ %। এই নিয়ম ব্যবহার করে অতি সহজেই চিনির ব্যয় পরিবর্তন না করে ব্যবহারে কত হ্রাস বা বৃদ্ধি করতে হবে তা নির্ণয় করা যায়।"
        "Ratio & Proportion" -> "অনুপাত হলো সমজাতীয় দুটি রাশির তুলনা। মিশ্রণ প্রস্তুত করার প্রধান সূত্র হলো পাত্রের দুধ ও জলের পৃথক অংশ পরিমাপ করে যোগ করা। অনুপাত সমানুপাত সম্পর্কিত গুরুত্বপূর্ণ অংক প্রায় প্রতিটি সরকারি চাকুরীর পরীক্ষায় আসে।"
        "Atmosphere" -> "ভূপৃষ্ঠের বায়ুমণ্ডলের পাঁচটি স্তর রয়েছে: ট্রপোস্ফিয়ার (ঝড়-বৃষ্টির স্তর), স্ট্র্যাটোস্ফিয়ার (শান্ত মণ্ডল যেখানে ওজোন স্তর রয়েছে), মেসোস্ফিয়ার (উল্কাপাত ধ্বংসকারী স্তর), এবং থার্মোস্ফিয়ার।"
        "Indus Valley" -> "সিন্ধু সভ্যতা বা হরপ্পা সভ্যতা ছিল একটি ব্রোঞ্জ যুগের সভ্যতা। এর প্রধান বন্দর লোথাল গুজরাটে অবস্থিত, যেখানে একটি বিশাল পোতাশ্রয় বা ডকইয়ার্ড আবিষ্কৃত হয়েছে।"
        else -> "ধারণা আলোচনা: পরীক্ষার জন্য অতি গুরুত্বপূর্ণ বিষয়সমূহ। ফর্মুলা রিভিশন এবং শর্টকাট মেমরি টিপসের সংকলন।"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            IconButton(onClick = { viewModel.currentScreen = Screen.ExamDetail }) {
                Icon(Icons.Default.ArrowBack, "Back")
            }
            Column {
                Text(
                    text = "${viewModel.selectedTopic} Pathway",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = viewModel.selectedSubject,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                )
            }
        }

        // AI Question Injector Banner
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (viewModel.isEnglish) "AI Auto Question Injector" else "এআই স্বয়ংক্রিয় প্রশ্ন সংযোজন",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (viewModel.isEnglish) 
                        "Automatically generate 3 high-yield MCQs for ${viewModel.selectedTopic} using AI and inject them into your exam pool instantly."
                        else "${viewModel.selectedTopic} বিষয়ের উপর ৩টি গুরুত্বপূর্ণ প্রশ্ন এআই দিয়ে তৈরি করে সরাসরি মক টেস্টে যোগ করুন।",
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                )

                if (viewModel.aiGeneratingQuestionsInProgress) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (viewModel.isEnglish) "Gemini is composing test sheets..." else "এআই প্রশ্ন তৈরি করছে...",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                viewModel.aiGeneratedCountMessage?.let { msg ->
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ColorSuccess.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                            .border(1.dp, ColorSuccess.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = msg,
                            fontSize = 11.sp,
                            color = ColorSuccess,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = { viewModel.autoAddQuestionsFromAI(viewModel.selectedTopic) },
                    enabled = !viewModel.aiGeneratingQuestionsInProgress,
                    modifier = Modifier.fillMaxWidth().testTag("auto_add_ai_questions_button"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.CloudSync, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (viewModel.isEnglish) "Auto-inject AI Questions" else "স্বয়ংক্রিয় এআই প্রশ্ন যোগ করুন"
                    )
                }
            }
        }

        // Stepped Timeline list:
        // Step 1: Concept Learning
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("1", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (viewModel.isEnglish) "Concept Learning & Formulas" else "মূল ধারণা ও সূত্রসমূহ",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                    IconButton(onClick = { conceptExpanded = !conceptExpanded }) {
                        Icon(if (conceptExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null)
                    }
                }

                if (conceptExpanded) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (viewModel.isEnglish) conceptTextEn else conceptTextBn,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                        lineHeight = 20.sp
                    )
                }
            }
        }

        // Step 2: Important Questions
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .clickable { viewModel.currentScreen = Screen.ImportantQuestions }
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(ColorWarning, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("2", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (viewModel.isEnglish) "AI Important Questions" else "এআই গুরুত্বপূর্ণ প্রশ্নাবলী",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                Icon(Icons.Default.ChevronRight, null)
            }
        }

        // Step 3: Previous Year Questions
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .clickable { viewModel.currentScreen = Screen.PreviousYearQuestions }
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(MaterialTheme.colorScheme.secondary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("3", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (viewModel.isEnglish) "Previous Year Solved PDFs" else "পূর্ববর্তী বছরের গুরুত্বপূর্ণ প্রশ্ন",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                Icon(Icons.Default.ChevronRight, null)
            }
        }

        // Step 4: AI Mock Quiz
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
                .clickable {
                    viewModel.startNewMockTest(viewModel.selectedExamCategory, viewModel.selectedTopic)
                }
                .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(ColorSuccess, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("4", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (viewModel.isEnglish) "Launch Custom AI Mock Quiz" else "মক টেস্ট শুরু করুন",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text("Adaptive levels based on weak subjects", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                    }
                }
                Icon(Icons.Default.PlayArrow, null, tint = ColorSuccess)
            }
        }
    }
}

// ==========================================
// AI QUESTION SOLVER VIEW
// ==========================================
@Composable
fun QuizSolverScreenView(viewModel: MainViewModel) {
    var solverDifficulty by remember { mutableStateOf("Medium") }
    var solverSubject by remember { mutableStateOf("Mathematics") }
    var solverCorrectIndex by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = if (viewModel.isEnglish) "AI Instant Question Solver" else "এআই প্রশ্ন সমাধানকারী",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = if (viewModel.isEnglish) 
                "Paste word problems, GK riddles or arithmetic equations to get step-by-step reasoning & shortcut tricks." 
                else "যেকোনো কঠিন অংক বা প্রশ্ন পেস্ট করে দ্রুত শর্টকাট সমাধান ও সম্পূর্ণ ব্যাখ্যা পান।",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // --- PDF UPLOAD CARD FOR AI SOLVER ---
        val context = LocalContext.current
        val pdfLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent()
        ) { uri: Uri? ->
            uri?.let { viewModel.parsePdfForSolver(context, it) }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
            ),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudUpload,
                        contentDescription = "Upload icon",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (viewModel.isEnglish) "Upload Exam PDF to Solve" else "পরীক্ষার পিডিএফ আপলোড করুন",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (viewModel.isEnglish)
                        "Select any competitive exam PDF. AI will scan questions, let you choose, and pre-fill fields."
                        else "যেকোনো পরীক্ষার পিডিএফ সিলেক্ট করুন। এআই স্বয়ংক্রিয়ভাবে প্রশ্ন বের করবে এবং এখানে লিখে দেবে।",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
                Spacer(modifier = Modifier.height(10.dp))

                if (viewModel.solverParsingPdfInProgress) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (viewModel.isEnglish) "Scanning and converting PDF..." else "পিডিএফ রূপান্তর ও এনালাইসিস করা হচ্ছে...",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { pdfLauncher.launch("application/pdf") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("upload_pdf_solver_btn")
                        ) {
                            Text(
                                text = if (viewModel.isEnglish) "Select PDF File" else "পিডিএফ ফাইল বাছুন",
                                fontSize = 11.sp
                            )
                        }

                        if (viewModel.solverUploadedPdfName.isNotEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Success",
                                    tint = Color(0xFF2E7D32),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = viewModel.solverUploadedPdfName,
                                    fontSize = 11.sp,
                                    color = Color(0xFF2E7D32),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 140.dp)
                                )
                            }
                        }
                    }
                }

                if (viewModel.solverUploadedPdfError.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = viewModel.solverUploadedPdfError,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                // If questions are parsed, display them as interactive chips/rows!
                if (viewModel.solverParsedQuestions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (viewModel.isEnglish) "Tap any question found in your PDF:" else "আপনার পিডিএফ-এ পাওয়া প্রশ্নে ট্যাপ করুন:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        viewModel.solverParsedQuestions.forEachIndexed { i, parsedQ ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.aiSolverInputQuestion = parsedQ.q
                                        viewModel.aiSolverInputOptionA = parsedQ.a
                                        viewModel.aiSolverInputOptionB = parsedQ.b
                                        viewModel.aiSolverInputOptionC = parsedQ.c
                                        viewModel.aiSolverInputOptionD = parsedQ.d
                                    },
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                shape = RoundedCornerShape(8.dp),
                                border = androidx.compose.foundation.BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("${i + 1}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = parsedQ.q,
                                        fontSize = 11.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        OutlinedTextField(
            value = viewModel.aiSolverInputQuestion,
            onValueChange = { viewModel.aiSolverInputQuestion = it },
            label = { Text(if (viewModel.isEnglish) "Enter Question Text" else "এখানে প্রশ্নটি লিখুন") },
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .padding(bottom = 12.dp)
                .testTag("solver_input_question"),
            shape = RoundedCornerShape(12.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = viewModel.aiSolverInputOptionA,
                onValueChange = { viewModel.aiSolverInputOptionA = it },
                label = { Text("Option A") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = viewModel.aiSolverInputOptionB,
                onValueChange = { viewModel.aiSolverInputOptionB = it },
                label = { Text("Option B") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = viewModel.aiSolverInputOptionC,
                onValueChange = { viewModel.aiSolverInputOptionC = it },
                label = { Text("Option C") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = viewModel.aiSolverInputOptionD,
                onValueChange = { viewModel.aiSolverInputOptionD = it },
                label = { Text("Option D") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            )
        }

        // Subject Selector
        Text(
            text = if (viewModel.isEnglish) "Assign Subject Category:" else "বিষয় শ্রেণী নির্বাচন করুন:",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Mathematics", "General Science", "General Awareness").forEach { sub ->
                val isSel = solverSubject == sub
                FilterChip(
                    selected = isSel,
                    onClick = { solverSubject = sub },
                    label = { Text(sub) }
                )
            }
        }

        // Difficulty Selector
        Text(
            text = if (viewModel.isEnglish) "Select Question Difficulty Category:" else "কঠিনতার স্তর নির্বাচন করুন:",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Easy", "Medium", "Hard").forEach { diff ->
                val isSel = solverDifficulty == diff
                FilterChip(
                    selected = isSel,
                    onClick = { solverDifficulty = diff },
                    label = { Text(diff) }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { viewModel.solveWithAI() },
                enabled = !viewModel.aiSolverSolvingInProgress,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("find_answer_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (viewModel.aiSolverSolvingInProgress) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                } else {
                    Icon(Icons.Default.AutoAwesome, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (viewModel.isEnglish) "Find Answer" else "উত্তর খুঁজুন")
                }
            }

            // Quick Preload Sample button
            OutlinedButton(
                onClick = {
                    viewModel.aiSolverInputQuestion = "A vendor bought bananas at 6 for $10 and sold them at 4 for $6. Find his loss or gain percent."
                    viewModel.aiSolverInputOptionA = "10% Gain"
                    viewModel.aiSolverInputOptionB = "10% Loss"
                    viewModel.aiSolverInputOptionC = "20% Loss"
                    viewModel.aiSolverInputOptionD = "25% Loss"
                    solverSubject = "Mathematics"
                    solverDifficulty = "Medium"
                },
                modifier = Modifier.height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Sample")
            }
        }

        // Output Result Section
        if (viewModel.aiSolverResponseText.isNotBlank()) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.FactCheck, null, tint = ColorSuccess)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (viewModel.isEnglish) "AI Coach Explanation Result" else "এআই শিক্ষক সমাধান ব্যাখ্যা",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                    
                    Text(
                        text = viewModel.aiSolverResponseText,
                        fontSize = 13.sp,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                    // Correct Option Index selector so questions added operate perfectly in the mock engine
                    Text(
                        text = if (viewModel.isEnglish) "Confirm Correct Option for Database:" else "ডেটাবেসের জন্য সঠিক বিকল্পটি নিশ্চিত করুন:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("A", "B", "C", "D").forEachIndexed { index, opt ->
                            val isSel = solverCorrectIndex == index
                            FilterChip(
                                selected = isSel,
                                onClick = { solverCorrectIndex = index },
                                label = { Text("Correct: Option $opt") }
                            )
                        }
                    }

                    var isAdded by remember { mutableStateOf(false) }
                    Button(
                        onClick = {
                            val optsEn = listOf(viewModel.aiSolverInputOptionA, viewModel.aiSolverInputOptionB, viewModel.aiSolverInputOptionC, viewModel.aiSolverInputOptionD)
                                .filter { it.isNotBlank() }
                                .let { if (it.size >= 2) it else listOf("Option A", "Option B", "Option C", "Option D") }
                            val q = Question(
                                id = "solver_" + System.currentTimeMillis(),
                                textEn = viewModel.aiSolverInputQuestion,
                                textBn = viewModel.aiSolverInputQuestion,
                                optionsEn = optsEn,
                                optionsBn = optsEn,
                                correctIndex = solverCorrectIndex,
                                explanationEn = viewModel.aiSolverResponseText,
                                explanationBn = viewModel.aiSolverResponseText,
                                shortcutEn = "Shortcut Tip: Mentally calculate parameters. Saves 20 seconds.",
                                shortcutBn = "শর্টকাট টিপ: মুখে মুখে হিসাব করে সমাধান খুঁজুন!",
                                subject = solverSubject,
                                topic = "AI Solved Problem",
                                importance = 5,
                                year = "2026 AI",
                                difficulty = solverDifficulty
                            )
                            viewModel.addQuestionToPool(q)
                            isAdded = true
                        },
                        enabled = !isAdded,
                        colors = ButtonDefaults.buttonColors(containerColor = ColorSuccess),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("add_solver_question_button")
                    ) {
                        Icon(Icons.Default.Add, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isAdded) "Saved to Mock Database!" else "Add to Mock Test Bank")
                    }
                }
            }
        }
    }
}

// ==========================================
// PDF UPLOAD ENGINE & OCR SCREEN
// ==========================================
@Composable
fun PdfUploadScreenView(viewModel: MainViewModel) {
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "PDF Question Extractor (OCR)",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Convert physical textbook photos or PDF mock sheets into dynamic, digital mock quizzes with smart answers.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 20.dp)
        )

        // Simulated Drag and Drop Doc container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                .border(2.dp, Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)), RoundedCornerShape(16.dp))
                .clickable {
                    viewModel.mockExtractPdfQuestions(
                        "RRB_Math_Prep_October.pdf",
                        "MATHEMATICS MOCK - Q1. Length of rectangular lawn is 12m, width is 5m. Find lengths of its diagonals, A: 13, B: 15, C: 17, D: 19. Q2. Find remainder when 4^13 is divided by 3, A: 1, B: 2, C: 0, D: 4."
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Default.CloudUpload,
                    contentDescription = "Cloud Upload",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(54.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text("Tap to Select & Upload PDF Sheet", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("Supports image scans and OCR text detection", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
            }
        }

        if (viewModel.pdfExtractionLoading) {
            Spacer(modifier = Modifier.height(24.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(8.dp))
                Text("OCR reading documents, scanning questions...", fontSize = 12.sp)
            }
        }

        if (viewModel.pdfExtractionResultText.isNotBlank()) {
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        // Quick preview mock load
                        viewModel.startNewMockTest("Railway", "Percentage")
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.PlayCircle, null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Attempt Digital Quiz")
                }

                OutlinedButton(onClick = { viewModel.pdfExtractionResultText = "" }) {
                    Text("Clear")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Extracted Questions Output", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Text(
                        text = viewModel.pdfExtractionResultText,
                        fontSize = 12.sp,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.9f)
                    )
                }
            }
        }
    }
}

// ==========================================
// AI ASSISTANT PAGE (CHAT BOT)
// ==========================================
@Composable
fun AiAssistantScreenView(viewModel: MainViewModel) {
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberLazyListState()

    LaunchedEffect(viewModel.aiAssistantChatLog.size) {
        if (viewModel.aiAssistantChatLog.isNotEmpty()) {
            scrollState.animateScrollToItem(viewModel.aiAssistantChatLog.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "AI Study Assistant & Tutor",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Ask quick GK facts, history milestones or write 'Generate custom RRB science quiz' under coaching patterns.",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Prompt Chips Recommendation row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val chips = listOf(
                "Give SSC CGL History Questions",
                "Show Geography Atmosphere info",
                "Generate custom Railway Mock Test"
            )
            chips.forEach { question ->
                SuggestionChip(
                    onClick = {
                        viewModel.aiAssistantPrompt = question
                        viewModel.submitAssistantPrompt()
                    },
                    label = { Text(question, fontSize = 11.sp) }
                )
            }
        }

        // Chat Bubble Logs
        LazyColumn(
            state = scrollState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(viewModel.aiAssistantChatLog) { (sender, text) ->
                val isUser = sender == "User"
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Surface(
                        color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (isUser) 16.dp else 0.dp,
                            bottomEnd = if (isUser) 0.dp else 16.dp
                        ),
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = sender,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isUser) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = text,
                                fontSize = 13.sp,
                                color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 19.sp
                            )
                        }
                    }
                }
            }

            if (viewModel.aiAssistantLoading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("AI is compiling answer sheets...", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        // Input bottom tray
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = viewModel.aiAssistantPrompt,
                onValueChange = { viewModel.aiAssistantPrompt = it },
                label = { Text("Ask study tutor...") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_assistant_input"),
                shape = RoundedCornerShape(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            FloatingActionButton(
                onClick = { viewModel.submitAssistantPrompt() },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.testTag("ai_assistant_send_button")
            ) {
                Icon(Icons.Default.Send, "Send")
            }
        }
    }
}

// ==========================================
// STUDY PLANNER VIEW
// ==========================================
@Composable
fun StudyPlannerScreenView(viewModel: MainViewModel) {
    val plans by viewModel.studyPlans.collectAsState()
    val completedCount = plans.count { it.isCompleted }
    val pendingCount = plans.count { !it.isCompleted }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "AI Study Planner",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Customize preparation targets, verify checklists, and generate daily schedules via neural networks.",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Streak Progress Card
        GlassCard(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Task Completion Ratio", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("$completedCount tasks done • $pendingCount pending", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                    }
                    Text(
                        text = if (plans.isNotEmpty()) "${(completedCount.toDouble() / plans.size * 100).toInt()}%" else "0%",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = if (plans.isNotEmpty()) completedCount.toFloat() / plans.size else 0f,
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Checklist tasks
        Text("Preparation Goals", fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(bottom = 8.dp))
        plans.forEach { plan ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable { viewModel.togglePlannerTask(plan) }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(checked = plan.isCompleted, onCheckedChange = { viewModel.togglePlannerTask(plan) })
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = plan.title,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = if (plan.isCompleted) MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onBackground
                    )
                    Text(text = "Category: ${plan.type}", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // AI Generation Plan Button
        Button(
            onClick = { viewModel.generateStudyPlanWithAI() },
            enabled = !viewModel.aiStudyPlanLoading,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            if (viewModel.aiStudyPlanLoading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
            } else {
                Icon(Icons.Default.AutoAwesome, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Generate AI study Schedule (14-Days)")
            }
        }

        if (viewModel.aiStudyPlanResponse.isNotBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AI Customized 14-Day Study Plan", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                    Text(
                        text = viewModel.aiStudyPlanResponse,
                        fontSize = 12.sp,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}

// ==========================================
// MISTAKE BOOK SCREEN
// ==========================================
@Composable
fun MistakeBookScreenView(viewModel: MainViewModel) {
    val mistakes by viewModel.mistakes.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Mistake Book 📖",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Track your incorrect mock test answers to target precise concepts and improve score accuracy.",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (mistakes.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.FactCheck, null, tint = ColorSuccess, modifier = Modifier.size(56.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text("Prstine preparation record!", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("Every incorrect response appears here dynamically.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
            }
        } else {
            Text(
                text = "${mistakes.size} Logged Mistakes",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = ColorError,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            mistakes.forEachIndexed { index, mistake ->
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Subject: ${mistake.subject} • ${mistake.topic}",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text("Mistake #${index + 1}", fontSize = 10.sp, color = ColorError, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Parse JSON safely
                        val qObj = try {
                            JSONObject(mistake.questionJson)
                        } catch (e: Exception) {
                            null
                        }

                        val qText = qObj?.optString(if (viewModel.isEnglish) "textEn" else "textBn") ?: "Error loading text"
                        val correctnessText = "Your Answer: " + mistake.userAnswer

                        Text(qText, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(correctnessText, fontSize = 12.sp, color = ColorError)
                        Spacer(modifier = Modifier.height(4.dp))

                        val explanation = qObj?.optString(if (viewModel.isEnglish) "explanationEn" else "explanationBn") ?: ""
                        Text("Correct Solution: $explanation", fontSize = 12.sp, color = ColorSuccess)
                    }
                }
            }
        }
    }
}

// ==========================================
// BOOKMARK PAGE
// ==========================================
@Composable
fun BookmarksScreenView(viewModel: MainViewModel) {
    val bookmarks by viewModel.bookmarks.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Bookmarked Questions",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Quick access repository of tricky formulas, high-yield historical milestones and complex study paths.",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (bookmarks.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.BookmarkBorder, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(56.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text("No Bookmarked Items", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("Tap the bookmark icon in questions to persist them offline.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
            }
        } else {
            bookmarks.forEach { bookmark ->
                val qObj = try {
                    JSONObject(bookmark.questionJson)
                } catch (e: Exception) {
                    null
                }

                val qText = qObj?.optString(if (viewModel.isEnglish) "textEn" else "textBn") ?: "Error loading text"

                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Topic: " + (qObj?.optString("topic") ?: ""),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(onClick = {
                                // Simulate question toggle
                                viewModel.toggleBookmark(
                                    Question(
                                        id = bookmark.id,
                                        textEn = qObj?.optString("textEn") ?: "",
                                        textBn = qObj?.optString("textBn") ?: "",
                                        optionsEn = emptyList(),
                                        optionsBn = emptyList(),
                                        correctIndex = 0,
                                        explanationEn = "",
                                        explanationBn = "",
                                        shortcutEn = "",
                                        shortcutBn = "",
                                        subject = "",
                                        topic = "",
                                        importance = 3,
                                        year = ""
                                    )
                                )
                            }) {
                                Icon(Icons.Default.Bookmark, "Remove", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(qText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))

                        val expl = qObj?.optString(if (viewModel.isEnglish) "explanationEn" else "explanationBn") ?: ""
                        Text("Solution: $expl", fontSize = 12.sp, color = ColorSuccess)
                    }
                }
            }
        }
    }
}

// ==========================================
// SMART MOCK TEST PAGES (SETUP, TEST AND RESULTS)
// ==========================================
@Composable
fun MockTestSetupScreenView(viewModel: MainViewModel) {
    val subjects = remember(viewModel.selectedExamName) {
        SyllabusData.getSubjectsForExam(viewModel.selectedExamName)
    }

    LaunchedEffect(subjects) {
        if (!subjects.contains(viewModel.selectedSubject)) {
            viewModel.selectedSubject = subjects.firstOrNull() ?: "Mathematics"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            IconButton(onClick = { viewModel.currentScreen = Screen.Exams }) {
                Icon(Icons.Default.ArrowBack, "Back")
            }
            Text(
                text = if (viewModel.isEnglish) "Configure Mock Exam" else "পরীক্ষা কনফিগার করুন",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = if (viewModel.isEnglish) 
                "Prepare for ${viewModel.selectedExamName} utilizing simulated test configurations tailored to exact syllabus ratios."
                else "${viewModel.selectedExamName} পরীক্ষার জন্য সিলেবাসের সঠিক অনুপাত অনুযায়ী তৈরি মক টেস্ট অনুশীলন করুন।",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Select Exam Layout
        Text(
            text = if (viewModel.isEnglish) "Select Target Exam" else "লক্ষ্য পরীক্ষা নির্বাচন করুন",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        
        val allExams = listOf(
            "RRB NTPC", "Group D", "ALP", "Technician",
            "SSC CGL", "SSC CHSL", "SSC GD", "MTS",
            "IBPS PO", "SBI PO", "SBI Clerk", "IBPS Clerk",
            "NDA", "CDS", "Agniveer",
            "WBCS (West Bengal)", "WB Police SI", "WB Police Constable", "Kolkata Police", "State Food SI",
            "West Bengal TET", "West Bengal SSC SLST", "WBSSC Group C", "WBSSC Group D",
            "Gram Panchayat Karmee", "Executive Assistant", "Nirman Sahayak", "Sahayak"
        )
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            allExams.forEach { exam ->
                val isSelected = viewModel.selectedExamName == exam
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            viewModel.selectedExamName = exam
                            viewModel.selectedExamCategory = when {
                                exam in listOf("RRB NTPC", "Group D", "ALP", "Technician") -> "Railway"
                                exam in listOf("SSC CGL", "SSC CHSL", "SSC GD", "MTS") -> "SSC"
                                exam in listOf("IBPS PO", "SBI PO", "SBI Clerk", "IBPS Clerk") -> "Banking"
                                exam in listOf("NDA", "CDS", "Agniveer") -> "Defence"
                                else -> "State Exams"
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = exam,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = when {
                                exam in listOf("RRB NTPC", "Group D", "ALP", "Technician") -> "Railway"
                                exam in listOf("SSC CGL", "SSC CHSL", "SSC GD", "MTS") -> "SSC"
                                exam in listOf("IBPS PO", "SBI PO", "SBI Clerk", "IBPS Clerk") -> "Banking"
                                exam in listOf("NDA", "CDS", "Agniveer") -> "Defence"
                                exam in listOf("WBCS (West Bengal)", "WB Police SI", "WB Police Constable", "Kolkata Police", "State Food SI") -> "State PCS & Police"
                                exam in listOf("West Bengal TET", "West Bengal SSC SLST", "WBSSC Group C", "WBSSC Group D") -> "School & Edu"
                                exam in listOf("Gram Panchayat Karmee", "Executive Assistant", "Nirman Sahayak", "Sahayak") -> "Panchayat"
                                else -> "State Exams"
                            },
                            fontSize = 9.sp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }

        // Select Mode Setup
        Text(
            text = if (viewModel.isEnglish) "Select Mode" else "টেস্ট মোড নির্বাচন করুন",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf("Practice", "Exam").forEach { mode ->
                val isSel = viewModel.testMode == mode
                val label = if (viewModel.isEnglish) {
                    if (mode == "Practice") "Practice Mode\n(Single Subject)" else "Exam Mode\n(Full Syllabus)"
                } else {
                    if (mode == "Practice") "অনুশীলন মোড\n(একটি বিষয়)" else "পরীক্ষা মোড\n(পূর্ণাঙ্গ সিলেবাস)"
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                        .clickable { viewModel.testMode = mode }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        // Mode Explanation Card
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
            ),
            modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (viewModel.testMode == "Practice") Icons.Default.DirectionsRun else Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = if (viewModel.testMode == "Practice") {
                        if (viewModel.isEnglish) {
                            "Practice mode allows you to focus and practice a single subject of your syllabus. Perfect for targeted study!"
                        } else {
                            "প্র্যাকটিস মোড আপনাকে সিলেবাসের যেকোনো একটি বিষয় নিয়ে বিস্তারিত অনুশীলনের সুবিধা দেয়।"
                        }
                    } else {
                        if (viewModel.isEnglish) {
                            "Exam mode simulates a full syllabus test combining all subjects for this exam. Prepare for the actual test day!"
                        } else {
                            "এক্সাম মোড আপনাকে সব বিষয়ের সমন্বয়ে পুরো সিলেবাসের উপর পূর্ণাঙ্গ পরীক্ষা দেওয়ার সুবিধা দেয়।"
                        }
                    },
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            }
        }

        // Select Difficulty Setup
        Text(
            text = if (viewModel.isEnglish) "Difficulty Level" else "কঠিনতার স্তর",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Easy", "Medium", "Hard", "Mixed").forEach { diff ->
                val isSel = viewModel.testDifficulty == diff
                val label = if (viewModel.isEnglish) diff else when (diff) {
                    "Easy" -> "সহজ"
                    "Medium" -> "মাঝারি"
                    "Hard" -> "কঠিন"
                    else -> "মিশ্রিত"
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        .clickable { viewModel.testDifficulty = diff }
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Select Subject Set (Dynamic depending on Practice Mode)
        if (viewModel.testMode == "Practice") {
            Text(
                text = if (viewModel.isEnglish) "Select Single Subject to Practice" else "অনুশীলনের জন্য একটি বিষয় বেছে নিন",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            subjects.forEach { sub ->
                val isSel = viewModel.selectedSubject == sub
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(
                            width = if (isSel) 2.dp else 1.dp,
                            color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .background(
                            if (isSel) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                            else MaterialTheme.colorScheme.surface
                        )
                        .clickable { viewModel.selectedSubject = sub }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(
                                    color = if (isSel) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (sub) {
                                    "Mathematics", "Arithmetic", "Quantitative Aptitude" -> Icons.Default.Calculate
                                    "General Science", "General science" -> Icons.Default.Science
                                    "English", "English Language" -> Icons.Default.Translate
                                    "Reasoning", "Reasoning Ability" -> Icons.Default.Lightbulb
                                    else -> Icons.Default.Public
                                },
                                contentDescription = null,
                                tint = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = getSubjectDisplayName(sub, viewModel.isEnglish),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    RadioButton(
                        selected = isSel,
                        onClick = { viewModel.selectedSubject = sub }
                    )
                }
            }
        } else {
            // Full Syllabus display info
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (viewModel.isEnglish) "📋 Combined Syllabus Exam Subjects" else "📋 একীভূত সিলেবাসের পরীক্ষাধীন বিষয়সমূহ",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    subjects.forEach { sub ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = getSubjectDisplayName(sub, viewModel.isEnglish),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (viewModel.isEnglish) 
                            "This Mock Exam will combine questions from all subjects shown above in standardized ratios."
                            else "এই মক এক্সামে ওপরের সব বিষয়ের প্রশ্নসমূহ নির্ধারিত সিলেবাস অনুপাত অনুযায়ী থাকবে।",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Trigger quiz
        Button(
            onClick = {
                val testTarget = if (viewModel.testMode == "Exam") "Full Syllabus" else viewModel.selectedSubject
                viewModel.startNewMockTest(viewModel.selectedExamCategory, testTarget)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("start_mock_test"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ColorSuccess)
        ) {
            Icon(Icons.Default.PlayArrow, null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (viewModel.isEnglish) "Begin Mock Exam Quiz" else "মক পরীক্ষা শুরু করুন 🚀",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}

@Composable
fun TestInterfaceScreenView(viewModel: MainViewModel) {
    val coroutineScope = rememberCoroutineScope()
    val totalQ = viewModel.activeTestQuestions.size
    if (totalQ == 0) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Loading questions...")
        }
        return
    }

    // Active Timer tick thread
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            viewModel.activeTestTimeElapsedSeconds += 1
        }
    }

    val currentQ = viewModel.activeTestQuestions[viewModel.currentQuestionIndex]
    val textToShow = if (viewModel.isEnglish) currentQ.textEn else currentQ.textBn
    val optionsToShow = if (viewModel.isEnglish) currentQ.optionsEn else currentQ.optionsBn

    val minStr = String.format("%02d", viewModel.activeTestTimeElapsedSeconds / 60)
    val secStr = String.format("%02d", viewModel.activeTestTimeElapsedSeconds % 60)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Timers & Stats row
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.HourglassEmpty, null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Timer: $minStr:$secStr",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            // Bookmark trigger
            IconButton(onClick = { viewModel.toggleBookmark(currentQ) }) {
                Icon(Icons.Default.BookmarkBorder, "Bookmark")
            }
        }

        // Stepped progress bar Indicator
        Column(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Question ${viewModel.currentQuestionIndex + 1} of $totalQ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                val modeLabel = if (viewModel.isEnglish) {
                    if (viewModel.testMode == "Practice") "Practice: ${viewModel.selectedSubject}" else "Full Syllabus Exam"
                } else {
                    if (viewModel.testMode == "Practice") "অনুশীলন: ${getSubjectDisplayName(viewModel.selectedSubject, false)}" else "পূর্ণাঙ্গ সিলেবাস পরীক্ষা"
                }
                Text("Mode: $modeLabel", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = (viewModel.currentQuestionIndex + 1).toFloat() / totalQ,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Question Details and Difficulty Badges
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Subject badge
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = currentQ.subject,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            // Difficulty badge
            val badgeColor = when (currentQ.difficulty.lowercase()) {
                "easy" -> ColorSuccess
                "hard" -> ColorError
                else -> ColorWarning
            }
            Surface(
                color = badgeColor.copy(alpha = 0.15f),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.5f))
            ) {
                Text(
                    text = currentQ.difficulty.uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            // Year badge
            if (currentQ.year.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = currentQ.year,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Scrollable Question detail Column
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Actual Question Text
            Text(
                text = textToShow,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 22.sp
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

            // Options Choice Radio Layouts - Immediate Feedback (Answers Visible)
            optionsToShow.forEachIndexed { optIndex, option ->
                val isSelected = viewModel.selectedAnswersMap[currentQ.id] == optIndex
                val isAnswerRevealed = viewModel.selectedAnswersMap[currentQ.id] != null

                val strokeColor = if (isAnswerRevealed) {
                    when {
                        optIndex == currentQ.correctIndex -> ColorSuccess
                        isSelected -> ColorError
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    }
                } else {
                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                }

                val optionBg = if (isAnswerRevealed) {
                    when {
                        optIndex == currentQ.correctIndex -> ColorSuccess.copy(alpha = 0.08f)
                        isSelected -> ColorError.copy(alpha = 0.08f)
                        else -> Color.Transparent
                    }
                } else {
                    if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.05f) else Color.Transparent
                }

                Surface(
                    onClick = {
                        if (viewModel.selectedAnswersMap[currentQ.id] == null) {
                            viewModel.selectedAnswersMap = viewModel.selectedAnswersMap + (currentQ.id to optIndex)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, strokeColor),
                    color = optionBg
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(
                                    if (isAnswerRevealed && optIndex == currentQ.correctIndex) ColorSuccess
                                    else if (isAnswerRevealed && isSelected) ColorError
                                    else if (isSelected) MaterialTheme.colorScheme.primary 
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.12f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = listOf("A", "B", "C", "D")[optIndex],
                                color = if (isSelected || (isAnswerRevealed && optIndex == currentQ.correctIndex)) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(text = option, fontSize = 14.sp, fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal)
                    }
                }
            }

            // PRACTICE INSTANT ANSWER DETAILS BLOCK
            if (viewModel.selectedAnswersMap[currentQ.id] != null) {
                Spacer(modifier = Modifier.height(12.dp))
                val isCorrect = viewModel.selectedAnswersMap[currentQ.id] == currentQ.correctIndex
                
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCorrect) ColorSuccess.copy(alpha = 0.08f) else ColorError.copy(alpha = 0.08f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                contentDescription = null,
                                tint = if (isCorrect) ColorSuccess else ColorError,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isCorrect) {
                                    if (viewModel.isEnglish) "✓ Correct Answer!" else "✓ সঠিক উত্তর!"
                                } else {
                                    if (viewModel.isEnglish) "✗ Incorrect Answer! Correct option is ${listOf("A", "B", "C", "D")[currentQ.correctIndex]}" else "✗ ভুল উত্তর! সঠিক বিকল্পটি হল ${listOf("A", "B", "C", "D")[currentQ.correctIndex]}"
                                },
                                fontWeight = FontWeight.Bold,
                                color = if (isCorrect) ColorSuccess else ColorError,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (viewModel.isEnglish) currentQ.explanationEn else currentQ.explanationBn,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (currentQ.shortcutEn.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Lightbulb, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (viewModel.isEnglish) "Shortcut: " + currentQ.shortcutEn else "শর্টকাট: " + currentQ.shortcutBn,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }

        // Stepped bottom footer buttons
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { if (viewModel.currentQuestionIndex > 0) viewModel.currentQuestionIndex-- },
                enabled = viewModel.currentQuestionIndex > 0,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Previous")
            }

            if (viewModel.currentQuestionIndex == totalQ - 1) {
                Button(
                    onClick = { viewModel.submitMockTest() },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ColorSuccess),
                    modifier = Modifier.testTag("test_submit_button")
                ) {
                    Text("Submit Exam", color = Color.White)
                }
            } else {
                Button(
                    onClick = { viewModel.currentQuestionIndex++ },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Next")
                }
            }
        }
    }
}

@Composable
fun ResultScreenView(viewModel: MainViewModel) {
    val res = viewModel.activeResultEntity ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Exam Results Summary 📊", fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Text(res.testTitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f), modifier = Modifier.padding(bottom = 16.dp))

        // Performance Wheel Gauge
        Box(
            modifier = Modifier
                .size(120.dp)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f), CircleShape)
                .border(6.dp, Brush.sweepGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = String.format("%.2f", res.scoreObtained),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text("Out of ${res.maxScore}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text("Feedback: ${res.feedback}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = ColorSuccess)

        Spacer(modifier = Modifier.height(16.dp))

        // Official Competitive Marking Scorecard
        val activeCategory = res.examCategory ?: viewModel.selectedExamCategory
        val scheme = viewModel.getMarkingScheme(activeCategory)

        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)
            ),
            borderStroke = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (viewModel.isEnglish) "OFFICIAL SCORE CARD & NEGATIVE PENALTY (${scheme.categoryName})" else "অফিসিয়াল স্কোরকার্ড ও নেগেটিভ মার্কিং হিসাব (${if (scheme.categoryName == "Railway") "রেলওয়ে" else scheme.categoryName})",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Correct row
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(6.dp).background(ColorSuccess, CircleShape))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (viewModel.isEnglish) "Correct Answers Gain (+${String.format("%.2f", scheme.correctMark)})" else "সহীহ উত্তরের পয়েন্ট (+${String.format("%.2f", scheme.correctMark)})",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                        )
                    }
                    Text(
                        text = "+${String.format("%.2f", res.correctAnswers * scheme.correctMark)} Marks",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = ColorSuccess
                    )
                }

                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)).padding(vertical = 4.dp))

                // Wrong row (Negative Marking Penalty)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(6.dp).background(ColorError, CircleShape))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (viewModel.isEnglish) "Wrong Answers (-${String.format("%.2f", scheme.wrongPenalty)}) [${scheme.wrongCountToDeductOneMark} Wrong = -1 Mark]" else "ভুল উত্তর পেনাল্টি (-${String.format("%.2f", scheme.wrongPenalty)}) [${scheme.wrongCountToDeductOneMark}টি ভুল = -১ নম্বর]",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                        )
                    }
                    Text(
                        text = "-${String.format("%.2f", res.wrongAnswers * scheme.wrongPenalty)} Marks",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = ColorError
                    )
                }

                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)).padding(vertical = 4.dp))

                // Unattempted row
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(6.dp).background(MaterialTheme.colorScheme.primary, CircleShape))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (viewModel.isEnglish) "Unattempted Questions (0.00)" else "অনুত্তরিত প্রশ্নাবলী (০.০০)",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                        )
                    }
                    Text(
                        text = "0.00 Marks",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }

                Box(modifier = Modifier.fillMaxWidth().height(1.5.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)).padding(vertical = 8.dp))

                // Net score obtained row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (viewModel.isEnglish) "Net Score Obtained" else "প্রাপ্ত মোট নেট মার্কস",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${String.format("%.2f", res.scoreObtained)} / ${String.format("%.2f", res.maxScore)} Marks",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Details Matrix Cards
        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Correct", fontSize = 11.sp)
                    Text("${res.correctAnswers}", fontSize = 16.sp, color = ColorSuccess, fontWeight = FontWeight.Bold)
                }
            }
            GlassCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Wrong", fontSize = 11.sp)
                    Text("${res.wrongAnswers}", fontSize = 16.sp, color = ColorError, fontWeight = FontWeight.Bold)
                }
            }
            GlassCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Unassigned", fontSize = 11.sp)
                    Text("${res.unattemptedQuestions}", fontSize = 16.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Toggles review answers
        Button(
            onClick = { viewModel.currentScreen = Screen.AnswerReviewScreen },
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Review Solved Answer Sheets")
        }

        OutlinedButton(
            onClick = { viewModel.currentScreen = Screen.Dashboard },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Go to Home Dashboard")
        }
    }
}

// Answer review and breakdown filtering
@Composable
fun AnswerReviewScreenView(viewModel: MainViewModel) {
    val res = viewModel.activeResultEntity ?: return
    var filterMode by remember { mutableStateOf("All") } // "All", "Correct", "Wrong", "Unattempted"

    // Parse answers json
    val arr = try { JSONArray(res.answersJson) } catch (e: Exception) { JSONArray() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 12.dp)) {
            IconButton(onClick = { viewModel.currentScreen = Screen.ResultScreen }) {
                Icon(Icons.Default.ArrowBack, null)
            }
            Text("Solved Answers Review", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }

        // Filters row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("All", "Correct", "Wrong", "Unattempted").forEach { mode ->
                FilterChip(
                    selected = filterMode == mode,
                    onClick = { filterMode = mode },
                    label = { Text(mode) }
                )
            }
        }

        viewModel.activeTestQuestions.forEachIndexed { i, q ->
            var userIndex = -1
            for (index in 0 until arr.length()) {
                val obj = arr.optJSONObject(index)
                if (obj.optString("id") == q.id) {
                    userIndex = obj.optInt("selected", -1)
                }
            }

            val matchingFilter = when (filterMode) {
                "Correct" -> userIndex == q.correctIndex
                "Wrong" -> userIndex != -1 && userIndex != q.correctIndex
                "Unattempted" -> userIndex == -1
                else -> true
            }

            if (matchingFilter) {
                GlassCard(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Question #${i + 1}", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                            Text(
                                text = when {
                                    userIndex == -1 -> "Unassigned"
                                    userIndex == q.correctIndex -> "Correct"
                                    else -> "Wrong"
                                },
                                color = when {
                                    userIndex == -1 -> MaterialTheme.colorScheme.primary
                                    userIndex == q.correctIndex -> ColorSuccess
                                    else -> ColorError
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(if (viewModel.isEnglish) q.textEn else q.textBn, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        
                        Spacer(modifier = Modifier.height(10.dp))
                        val optText = if (userIndex != -1) {
                            "Your Choice: " + (if (viewModel.isEnglish) q.optionsEn.getOrNull(userIndex) else q.optionsBn.getOrNull(userIndex))
                        } else "Unassigned"
                        Text(optText, color = if (userIndex == q.correctIndex) ColorSuccess else ColorError, fontSize = 12.sp)

                        Text(
                            "Correct Option: " + (if (viewModel.isEnglish) q.optionsEn[q.correctIndex] else q.optionsBn[q.correctIndex]),
                            color = ColorSuccess,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Explanation: " + (if (viewModel.isEnglish) q.explanationEn else q.explanationBn), fontSize = 11.sp, lineHeight = 16.sp)
                    }
                }
            }
        }
    }
}

// ==========================================
// ADAPTIVE GENERAL SCREENS
//Settings, Leaderboard, profile, admin, current affairs
// ==========================================
@Composable
fun SettingsScreenView(viewModel: MainViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Platform Settings ⚙️", fontSize = 21.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))

        GlassCard(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Appearance & Theme", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Dark Mode Theme Strategy", fontSize = 13.sp)
                    Switch(checked = viewModel.isDarkTheme, onCheckedChange = { viewModel.isDarkTheme = it })
                }
            }
        }

        GlassCard(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Localization Language", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Toggle English / বাংলা", fontSize = 13.sp)
                    Switch(checked = viewModel.isEnglish, onCheckedChange = { viewModel.isEnglish = it })
                }
            }
        }

        // About & Version info
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Developer Credentials Notice", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "This app compiles with the maps platform secrets-gradle-plugin. Secure Gemini REST API keys are resolved at runtime via standard BuildConfigs.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                )
            }
        }
    }
}

@Composable
fun LeaderboardScreenView(viewModel: MainViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Global Leaderboard 🏆", fontSize = 21.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))

        // User stats
        GlassCard(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))) {
            Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Your Global Rank", fontSize = 11.sp)
                    Text("#342 out of 84,210", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Box(modifier = Modifier.size(36.dp).background(ColorWarning, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Star, null, tint = Color.White)
                }
            }
        }

        // Preloaded ranks
        listOf(
            Triple("Aniket Dey (WB Police)", "#1", "98.5% Accuracy"),
            Triple("Karan Sharma (SSC CGL)", "#2", "97.1% Accuracy"),
            Triple("Suman Sinha (Railway ALP)", "#3", "96.4% Accuracy"),
            Triple("Aritra Sen (WBCS)", "#4", "94.2% Accuracy"),
            Triple("Google Scholar (Prep)", "#342 (You)", "${viewModel.accuracyPercent}% Accuracy")
        ).forEach { (name, rank, desc) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(24.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(rank, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Text(desc, fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
            }
        }
    }
}

@Composable
fun ProfileScreenView(viewModel: MainViewModel) {
    var isEditing by remember { mutableStateOf(false) }

    // Backup local fields for editing
    var editName by remember { mutableStateOf(viewModel.userName) }
    var editEmail by remember { mutableStateOf(viewModel.userEmail) }
    var editMobile by remember { mutableStateOf(viewModel.userMobile) }
    var editPhoto by remember { mutableStateOf(viewModel.userPhotoUri ?: "") }
    var editExam by remember { mutableStateOf(viewModel.userTargetExam) }

    val context = LocalContext.current
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val flag = android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                context.contentResolver.takePersistableUriPermission(uri, flag)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            editPhoto = uri.toString()
        }
    }

    val presetAvatars = listOf(
        "https://api.dicebear.com/7.x/bottts/svg?seed=scholar" to "Scholar Bot",
        "https://api.dicebear.com/7.x/bottts/svg?seed=math" to "Math Wizard",
        "https://api.dicebear.com/7.x/bottts/svg?seed=assistant" to "AI Coach",
        "https://api.dicebear.com/7.x/bottts/svg?seed=railway" to "Railway Expert",
        "https://api.dicebear.com/7.x/bottts/svg?seed=student" to "Rank 1 Hero",
        "https://api.dicebear.com/7.x/bottts/svg?seed=science" to "Cosmic Mind"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!isEditing) {
            // VIEW PROFILE MODE
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                if (!viewModel.userPhotoUri.isNullOrBlank()) {
                    AsyncImage(
                        model = viewModel.userPhotoUri,
                        contentDescription = "Profile Photo",
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.secondary
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (viewModel.userName.isNotBlank()) viewModel.userName.take(1).uppercase() else "S",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = viewModel.userName,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = viewModel.userEmail,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "Target Goal: ${viewModel.userTargetExam}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Edit Profile CTA
            Button(
                onClick = {
                    editName = viewModel.userName
                    editEmail = viewModel.userEmail
                    editMobile = viewModel.userMobile
                    editPhoto = viewModel.userPhotoUri ?: ""
                    editExam = viewModel.userTargetExam
                    isEditing = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("edit_profile_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Edit, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (viewModel.isEnglish) "Edit Profile Information" else "প্রোফাইল তথ্য পরিবর্তন করুন")
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Premium Profile Stats cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(
                    Triple("Streaks", "${viewModel.dailyStreak} Days", Icons.Default.OfflineBolt),
                    Triple("Accuracy", "${viewModel.accuracyPercent}%", Icons.Default.Speed),
                    Triple("Completed", "${viewModel.testsCount} Exams", Icons.Default.CheckCircle)
                ).forEach { (lbl, valStr, icon) ->
                    GlassCard(
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(valStr, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(lbl, fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (viewModel.isEnglish) "Credentials Detail" else "ব্যক্তিগত বিবরণ",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(if (viewModel.isEnglish) "Contact Phone" else "যোগাযোগ মোবাইল", fontSize = 12.sp)
                        Text(viewModel.userMobile, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(if (viewModel.isEnglish) "Global Ranking" else "গ্লোবাল র্যাঙ্ক", fontSize = 12.sp)
                        Text("#342 in India", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            // EDIT PROFILE MODE
            Text(
                text = if (viewModel.isEnglish) "Modify Profile Credentials" else "তথ্য পরিবর্তন ফর্ম",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Current avatar visualizer or select preset
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                if (editPhoto.isNotBlank()) {
                    AsyncImage(
                        model = editPhoto,
                        contentDescription = "Selected Photo Preview",
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(Icons.Default.Person, null, modifier = Modifier.size(36.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    try {
                        imagePickerLauncher.launch(
                            androidx.activity.result.PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(38.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (viewModel.isEnglish) "Upload Gallery Photo" else "গ্যালারি থেকে সিলেক্ট করুন",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = if (viewModel.isEnglish) "Tap to Select AI Avatar Preset:" else "সংযুক্ত এআই অবতার বেছে নিন:",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Presets Horizontal list
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presetAvatars.forEach { (url, label) ->
                    val isPresetSelected = editPhoto == url
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .border(
                                width = 3.dp,
                                color = if (isPresetSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = CircleShape
                            )
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { editPhoto = url },
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(model = url, contentDescription = label, modifier = Modifier.fillMaxSize())
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Form Fields
            OutlinedTextField(
                value = editName,
                onValueChange = { editName = it },
                label = { Text(if (viewModel.isEnglish) "Full Name" else "সম্পূর্ণ নাম") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("edit_full_name")
            )

            OutlinedTextField(
                value = editEmail,
                onValueChange = { editEmail = it },
                label = { Text(if (viewModel.isEnglish) "Email Address" else "ইমেইল ঠিকানা") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("edit_email")
            )

            OutlinedTextField(
                value = editMobile,
                onValueChange = { editMobile = it },
                label = { Text(if (viewModel.isEnglish) "Contact Phone" else "যোগাযোগ মোবাইল") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("edit_mobile")
            )

            OutlinedTextField(
                value = editPhoto,
                onValueChange = { editPhoto = it },
                label = { Text(if (viewModel.isEnglish) "Or Paste Custom Photo/Avatar URL" else "অথবা যেকোনো ছবির লিঙ্ক পেস্ট করুন") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp).testTag("edit_photo_url")
            )

            // Select Target Exam Option
            Text(
                text = if (viewModel.isEnglish) "Select Target Examination Goal" else "নির্দিষ্ট টার্গেট পরীক্ষা নির্বাচন করুন",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("RRB NTPC", "SSC CGL", "Railway Group D", "WBCS State Exam", "Banking Specialist").forEach { exam ->
                    val isExamSelected = editExam == exam
                    FilterChip(
                        selected = isExamSelected,
                        onClick = { editExam = exam },
                        label = { Text(exam) }
                    )
                }
            }

            // Save & Cancel CTA row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { isEditing = false },
                    modifier = Modifier.weight(1.2f).height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (viewModel.isEnglish) "Cancel" else "বাতিল")
                }

                Button(
                    onClick = {
                        viewModel.updateProfile(
                            name = editName,
                            email = editEmail,
                            mobile = editMobile,
                            photoUri = editPhoto.ifBlank { null },
                            targetExam = editExam
                        )
                        isEditing = false
                    },
                    modifier = Modifier.weight(1.8f).height(48.dp).testTag("save_profile_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ColorSuccess)
                ) {
                    Text(if (viewModel.isEnglish) "Save Changes ✅" else "সংরক্ষণ করুন")
                }
            }
        }
    }
}

@Composable
fun AdminPanelScreenView(viewModel: MainViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Admin Console 🛡️", fontSize = 21.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
        Text(
            "Manage users database, upload question keys, configure adaptive systems, and review system diagnostics.",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        val keys = listOf("Manage Users", "Manage Questions Database", "Manage PDF Extractions", "System Telemetry Config")
        keys.forEach { key ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(key, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
fun CurrentAffairsScreenView(viewModel: MainViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Current Affairs Feed 📰", fontSize = 21.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))

        listOf(
            "June 2026: Prime minister launches new AI research hub in Bengaluru with dedicated scholarship blocks.",
            "June 2026: Indian Railways announces revised ALP and NTPC calendar with massive computer-based syllabus updates.",
            "May 2026: Reserve Bank holds key repo rate steady at 6.50% to maintain baseline growth indices."
        ).forEachIndexed { i, news ->
            GlassCard(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("National Affairs", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text("Logged May/June", fontSize = 10.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f))
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(news, fontSize = 13.sp, lineHeight = 20.sp)
                }
            }
        }
    }
}

@Composable
fun ImportantQuestionsScreenView(viewModel: MainViewModel) {
    var minStars by remember { mutableStateOf(3) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("AI Important Questions", fontSize = 21.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))

        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(5 to "★★★★★ V. Important", 4 to "★★★★ Important", 3 to "★★★ Medium").forEach { (stars, label) ->
                FilterChip(
                    selected = minStars == stars,
                    onClick = { minStars = stars },
                    label = { Text(label, fontSize = 11.sp) }
                )
            }
        }

        // Filter and display matching static questions or similar representation
        val sampleList = listOf(
            Triple("Percentage expenditure modification", "SSC CGl/NTPC Essential", 5),
            Triple("Lothal maritime ports of Harappa", "SSC/WBCS Core", 4),
            Triple("D दूध ও জলের মিশ্রণ অনুপাত", "WB State Exams Key", 4)
        )

        sampleList.forEach { (title, subtitle, starLevel) ->
            if (starLevel >= minStars) {
                GlassCard(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(subtitle, fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                            Text("★".repeat(starLevel), color = ColorWarning, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun PreviousYearQuestionsScreenView(viewModel: MainViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Previous Year Solved Sheets", fontSize = 21.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))

        listOf(
            Triple("RRB NTPC CBT-2 Quant Solved", "Year: 2022 • Difficulty: Medium", "Railway"),
            Triple("SSC CGL Tier-1 Algebra Solutions", "Year: 2023 • Difficulty: Hard", "SSC"),
            Triple("WBCS Ancient History Solved Key", "Year: 2021 • Difficulty: Easy", "State Exams")
        ).forEach { (title, desc, cat) ->
            GlassCard(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(cat, fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(desc, fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                    }
                    IconButton(onClick = { viewModel.startNewMockTest("Railway", "Percentage") }) {
                        Icon(Icons.Default.PlayCircle, "Attempt", tint = ColorSuccess)
                    }
                }
            }
        }
    }
}
