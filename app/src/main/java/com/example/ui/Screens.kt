package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.alpha
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*
import java.util.Locale
import kotlinx.coroutines.delay


// Custom modern RTL support helper
@Composable
fun RtlText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign = TextAlign.Right
) {
    Text(
        text = text,
        modifier = modifier,
        style = style.copy(textDirection = TextDirection.Rtl),
        color = color,
        fontWeight = fontWeight,
        textAlign = textAlign
    )
}

@Composable
fun AppContent(viewModel: SchoolViewModel) {
    val screenState by viewModel.currentScreen.collectAsState()
    val isDark by viewModel.isDarkMode.collectAsState()
    var isSplashPlaying by remember { mutableStateOf(true) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (isSplashPlaying) {
            SchoolOpeningSplash(isDarkMode = isDark) {
                isSplashPlaying = false
            }
        } else {
            Crossfade(targetState = screenState, label = "ScreenTransition") { screen ->
                when (screen) {
                    is ScreenState.Login -> LoginScreen(viewModel)
                    is ScreenState.StudentDashboard -> StudentDashboard(viewModel)
                    is ScreenState.TeacherDashboard -> TeacherDashboard(viewModel)
                    is ScreenState.AdminDashboard -> AdminDashboard(viewModel)
                }
            }
        }
    }
}

// ---------------- PREMIUM MULTI-PHASE SCHOLASTIC SPLASH ANIMATION ----------------
@Composable
fun SchoolOpeningSplash(isDarkMode: Boolean, onAnimationComplete: () -> Unit) {
    val progress = remember { Animatable(0f) }
    
    LaunchedEffect(Unit) {
        // High fidelity progressive timeline animation
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 3500, easing = LinearEasing)
        )
        onAnimationComplete()
    }

    val value = progress.value
    
    // Smooth custom rotation easing for the pencil and ruler
    val spinRotation = value * 1440f

    val scalePencilRuler = when {
        value < 0.12f -> (value / 0.12f)
        value < 0.45f -> 1.0f
        value < 0.60f -> (1.0f - (value - 0.45f) / 0.15f).coerceAtLeast(0f)
        else -> 0f
    }

    val glowExpand = when {
        value < 0.42f -> 0f
        value < 0.65f -> ((value - 0.42f) / 0.23f)
        else -> 0f
    }

    val computerScale = when {
        value < 0.55f -> 0f
        value < 0.72f -> {
            // High fidelity elastic recoil spring animation calculation
            val t = (value - 0.55f) / 0.17f
            (-4.2f * t * t + 5.2f * t) // Peaks gracefully above 1.25f and settles
        }
        value < 0.90f -> 1.0f
        else -> (1.0f - (value - 0.90f) / 0.10f).coerceAtLeast(0f)
    }

    val splashBgColor = if (isDarkMode) DarkBg else Color(0xFFFAF6FC)
    val cosmicAccent = if (isDarkMode) NeonPink else PeachOrange
    val secondAccent = if (isDarkMode) PeachOrange else NeonPink
    val currentStarColor = if (isDarkMode) BrightWhite else NeonPink

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(splashBgColor),
        contentAlignment = Alignment.Center
    ) {
        // Decorative background stars for the constellation effect
        Box(modifier = Modifier.fillMaxSize()) {
            val starPositions = listOf(
                Pair(0.18f, 0.22f), Pair(0.82f, 0.15f), Pair(0.35f, 0.78f),
                Pair(0.74f, 0.65f), Pair(0.50f, 0.30f), Pair(0.90f, 0.85f),
                Pair(0.10f, 0.60f), Pair(0.28f, 0.45f), Pair(0.66f, 0.20f)
            )
            starPositions.forEachIndexed { idx, pair ->
                val scaleFactor = rememberInfiniteTransition().animateFloat(
                    initialValue = 0.4f,
                    targetValue = 1.0f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1200 + idx * 250, easing = EaseInOutSine),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "twinkle"
                )
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = currentStarColor.copy(alpha = 0.4f * scaleFactor.value),
                        radius = (3.dp + (idx % 3).dp).toPx(),
                        center = androidx.compose.ui.geometry.Offset(size.width * pair.first, size.height * pair.second)
                    )
                }
            }
        }

        // Draw Pencil and Ruler Spinning
        if (scalePencilRuler > 0f) {
            Box(
                modifier = Modifier
                    .scale(scalePencilRuler)
                    .rotate(spinRotation)
                    .size(240.dp),
                contentAlignment = Alignment.Center
            ) {
                // Ruler Component
                Box(
                    modifier = Modifier
                        .rotate(-30f)
                        .width(32.dp)
                        .height(180.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFFFD54F))
                        .border(1.5.dp, Color(0xFFFFA000), RoundedCornerShape(6.dp))
                ) {
                    // Ruler markings
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val rw = size.width
                        val rh = size.height
                        val tickCount = 14
                        val spacing = rh / (tickCount + 1)
                        for (i in 1..tickCount) {
                            val y = i * spacing
                            val tickLen = if (i % 5 == 0) rw * 0.45f else rw * 0.25f
                            drawLine(
                                color = Color(0xFF5D4037),
                                start = androidx.compose.ui.geometry.Offset(rw - tickLen, y),
                                end = androidx.compose.ui.geometry.Offset(rw, y),
                                strokeWidth = 1.8f
                            )
                        }
                    }
                }

                // Pencil Component
                Box(
                    modifier = Modifier
                        .rotate(30f)
                        .width(24.dp)
                        .height(180.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Soft eraser
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(20.dp)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .background(Color(0xFFFF8A80))
                        )
                        // Metal ferrule
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .background(Color(0xFFB0BEC5))
                        )
                        // Painted pencil shaft
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFFE57373), Color(0xFFEF5350), Color(0xFFC62828))
                                    )
                                )
                        )
                        // Carved wooden cone tip & graphite lead
                        Canvas(modifier = Modifier.fillMaxWidth().height(26.dp)) {
                            val pw = size.width
                            val ph = size.height
                            // Triangle for wood tip
                            val woodPath = androidx.compose.ui.graphics.Path().apply {
                                moveTo(0f, 0f)
                                lineTo(pw, 0f)
                                lineTo(pw / 2f, ph)
                                close()
                            }
                            drawPath(woodPath, color = Color(0xFFF5CDA2))
                            // Small dark graphite tip
                            val graphitePath = androidx.compose.ui.graphics.Path().apply {
                                moveTo(pw / 2f - 4f, ph - 8f)
                                lineTo(pw / 2f + 4f, ph - 8f)
                                lineTo(pw / 2f, ph)
                                close()
                            }
                            drawPath(graphitePath, color = Color(0xFF263238))
                        }
                    }
                }
            }
        }

        // Shimmering expansion shockwave
        if (glowExpand > 0f && glowExpand < 1f) {
            Box(
                modifier = Modifier
                    .size(320.dp * glowExpand)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                BrightWhite.copy(alpha = 0.85f * (1f - glowExpand)),
                                cosmicAccent.copy(alpha = 0.45f * (1f - glowExpand)),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        // Elastic Monitor Morphing Transition ("یهو بره روی کامپیوتر")
        if (computerScale > 0f) {
            Box(
                modifier = Modifier
                    .scale(computerScale)
                    .size(260.dp),
                contentAlignment = Alignment.Center
            ) {
                // Background radial flare
                Box(
                    modifier = Modifier
                        .size(240.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    secondAccent.copy(alpha = 0.28f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Computer Monitor
                    Card(
                        modifier = Modifier
                            .size(190.dp, 130.dp)
                            .shadow(12.dp, RoundedCornerShape(14.dp)),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDarkMode) Color(0xFF211530) else Color(0xFFF3EBFA)
                        ),
                        border = BorderStroke(2.5.dp, Brush.linearGradient(listOf(cosmicAccent, secondAccent)))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    tint = cosmicAccent,
                                    modifier = Modifier.size(34.dp),
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                RtlText(
                                    text = "سیستم هنرستان هوشمند",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                    color = if (isDarkMode) BrightWhite else Color(0xFF1E0A28),
                                    textAlign = TextAlign.Center
                                )
                                RtlText(
                                    text = "پاپلی خلعت بری",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, color = secondAccent),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    // Stand post
                    Box(
                        modifier = Modifier
                            .width(18.dp)
                            .height(24.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF8E8E93), Color(0xFF48484A))
                                )
                            )
                    )

                    // Robust flat monitor stand base
                    Box(
                        modifier = Modifier
                            .width(80.dp)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF636366), Color(0xFF8E8E93), Color(0xFF3A3A3C))
                                )
                            )
                    )
                }
            }
        }
    }
}

// ---------------- USER COSMIC BACKGROUND ANIMATION ----------------
@Composable
fun PulsingCosmicBackground(isDarkMode: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "CosmicBackground")
    
    // Slow breathing animation for ambient nebulas
    val scalePulse1 by infiniteTransition.animateFloat(
        initialValue = 0.75f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "NebulaScale1"
    )
    val scalePulse2 by infiniteTransition.animateFloat(
        initialValue = 1.2f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(9500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "NebulaScale2"
    )
    
    // Subtle float coordinate offset
    val floatingOffset by infiniteTransition.animateFloat(
        initialValue = -60f,
        targetValue = 60f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = EaseInOutQuad),
            repeatMode = RepeatMode.Reverse
        ),
        label = "NebulaOffset"
    )

    // Twinkling multiplier
    val twinkleFactor by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "TwinkleFactor"
    )

    // Drifting star offset
    val starDriftY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1200f,
        animationSpec = infiniteRepeatable(
            animation = tween(50000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "StarDrifting"
    )

    val bgColor = if (isDarkMode) DarkBg else Color(0xFFFAF6FC)
    val nebula1Color = if (isDarkMode) NeonPink.copy(alpha = 0.18f) else NeonPink.copy(alpha = 0.08f)
    val nebula2Color = if (isDarkMode) PeachOrange.copy(alpha = 0.15f) else PeachOrange.copy(alpha = 0.07f)
    val gridColor = if (isDarkMode) Color(0xFF1E142F).copy(alpha = 0.15f) else Color(0xFFECE5F5).copy(alpha = 0.4f)
    val starColor = if (isDarkMode) BrightWhite else NeonPink

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        
        // Base cosmic space background
        drawRect(color = bgColor)

        // Draw elegant decorative matrix digital grid lines
        val numCols = 16
        val colWidth = w / numCols
        for (i in 0..numCols) {
            drawLine(
                color = gridColor,
                start = androidx.compose.ui.geometry.Offset(i * colWidth, 0f),
                end = androidx.compose.ui.geometry.Offset(i * colWidth, h),
                strokeWidth = 1f
            )
        }
        val rowHeight = h / 28
        for (j in 0..28) {
            drawLine(
                color = gridColor,
                start = androidx.compose.ui.geometry.Offset(0f, j * rowHeight),
                end = androidx.compose.ui.geometry.Offset(w, j * rowHeight),
                strokeWidth = 1f
            )
        }
        
        // Hot Pink Nebula Circle - Top-Right Sector
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    nebula1Color,
                    PastelPink.copy(alpha = 0.03f),
                    Color.Transparent
                ),
                center = androidx.compose.ui.geometry.Offset(
                    x = w * 0.82f + floatingOffset,
                    y = h * 0.18f - floatingOffset
                ),
                radius = w * 0.65f * scalePulse1
            ),
            radius = w * 0.65f * scalePulse1,
            center = androidx.compose.ui.geometry.Offset(
                x = w * 0.82f + floatingOffset,
                y = h * 0.18f - floatingOffset
            )
        )
        
        // Peach / Golbehi Warm Nebula Circle - Bottom-Left Sector
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    nebula2Color,
                    VividPeach.copy(alpha = 0.02f),
                    Color.Transparent
                ),
                center = androidx.compose.ui.geometry.Offset(
                    x = w * 0.15f - floatingOffset,
                    y = h * 0.82f + floatingOffset
                ),
                radius = w * 0.72f * scalePulse2
            ),
            radius = w * 0.72f * scalePulse2,
            center = androidx.compose.ui.geometry.Offset(
                x = w * 0.15f - floatingOffset,
                y = h * 0.82f + floatingOffset
            )
        )

        // Draw drifting, twinkling premium stars inside background
        val starSeedPositions = listOf(
            Pair(0.12f, 0.15f), Pair(0.85f, 0.42f), Pair(0.44f, 0.08f),
            Pair(0.68f, 0.75f), Pair(0.24f, 0.62f), Pair(0.92f, 0.22f),
            Pair(0.55f, 0.90f), Pair(0.31f, 0.38f), Pair(0.78f, 0.88f),
            Pair(0.05f, 0.80f), Pair(0.48f, 0.52f), Pair(0.19f, 0.94f)
        )

        starSeedPositions.forEachIndexed { i, pos ->
            val initialX = w * pos.first
            val initialY = h * pos.second
            // Drift stars upwards repeatedly
            val currentY = (initialY - starDriftY) % h
            val finalY = if (currentY < 0f) currentY + h else currentY
            
            val scale = if (i % 3 == 0) twinkleFactor else (1.2f - twinkleFactor)
            val currentAlpha = (0.25f + 0.6f * scale).coerceIn(0.1f, 1.0f)
            val starSize = (2.dp.toPx() + (3.dp.toPx() * (i % 2))) * scale

            // Twinkling circle
            drawCircle(
                color = starColor.copy(alpha = currentAlpha),
                radius = starSize,
                center = androidx.compose.ui.geometry.Offset(initialX, finalY)
            )

            // Twinkling diamond lens-flare spikes for some stars
            if (i % 4 == 0) {
                // Horizontal line
                drawLine(
                    color = starColor.copy(alpha = currentAlpha * 0.6f),
                    start = androidx.compose.ui.geometry.Offset(initialX - starSize * 3f, finalY),
                    end = androidx.compose.ui.geometry.Offset(initialX + starSize * 3f, finalY),
                    strokeWidth = 1.dp.toPx()
                )
                // Vertical line
                drawLine(
                    color = starColor.copy(alpha = currentAlpha * 0.6f),
                    start = androidx.compose.ui.geometry.Offset(initialX, finalY - starSize * 3f),
                    end = androidx.compose.ui.geometry.Offset(initialX, finalY + starSize * 3f),
                    strokeWidth = 1.dp.toPx()
                )
            }
        }
    }
}

// ---------------- MODERN TAB CHIP SELECTOR ----------------
@Composable
fun ChipSelector(
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    activeColor: Color = NeonPink,
    unselectedColor: Color = Color(0xFF231E33)
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEach { option ->
            val isSelected = option == selectedOption
            val scale by animateFloatAsState(targetValue = if (isSelected) 1.05f else 1f, label = "chipScale")
            val bgColor by animateColorAsState(targetValue = if (isSelected) activeColor else unselectedColor, label = "chipBg")
            val textColor by animateColorAsState(targetValue = if (isSelected) BrightWhite else TextSecondary, label = "chipText")
            val strokeColor by animateColorAsState(targetValue = if (isSelected) BrightWhite.copy(alpha = 0.7f) else Color.Gray.copy(alpha = 0.15f), label = "chipBoxBorder")
            
            Box(
                modifier = Modifier
                    .weight(1f)
                    .scale(scale)
                    .clip(RoundedCornerShape(14.dp))
                    .background(bgColor)
                    .clickable { onOptionSelected(option) }
                    .border(1.dp, strokeColor, RoundedCornerShape(14.dp))
                    .padding(vertical = 12.dp, horizontal = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                RtlText(
                    text = option,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = textColor,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// ---------------- USER LOGIN SCREEN ----------------
@Composable
fun LoginScreen(viewModel: SchoolViewModel) {
    var userId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val loginError by viewModel.loginError.collectAsState()
    val loginStatus by viewModel.loginStatus.collectAsState()
    var showQuickLogin by remember { mutableStateOf(false) }
    
    // Switch between Login ("LOGIN") and Register ("REGISTER")
    var isRegisterMode by remember { mutableStateOf(false) }
    
    // Choose what registration type: null (choose cards), "STUDENT", "TEACHER"
    var registerRole by remember { mutableStateOf<String?>(null) }
    
    // Registration States
    var regId by remember { mutableStateOf("") }
    var regName by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var regMajor by remember { mutableStateOf("کامپیوتر") }
    var regGradeLevel by remember { mutableStateOf("دهم") }
    
    val registerStatus by viewModel.registerStatus.collectAsState()
    
    // Reset login feedback loop if credentials input changes
    LaunchedEffect(userId, password) {
        if (userId.isNotEmpty() || password.isNotEmpty()) {
            viewModel.setLoginStatusIdle()
        }
    }

    // Role state selection: null means main role doors; "STUDENT", "TEACHER", "ADMIN" means login form
    var selectedRole by remember { mutableStateOf<String?>(null) }

    // Navigation and auto-fill loop upon successful registration
    LaunchedEffect(registerStatus) {
        if (registerStatus is RegisterStatus.Success) {
            delay(2200) // Let the gorgeous onboarding success cards shine
            
            // Prefill registered user data to make log in effortless!
            userId = regId
            password = regPassword
            selectedRole = registerRole
            
            // Redirect back to login forms
            isRegisterMode = false
            registerRole = null
            
            // Clear registration inputs safely
            regId = ""
            regName = ""
            regPassword = ""
            viewModel.setRegisterStatusIdle()
            viewModel.setLoginStatusIdle()
        }
    }

    // Auto-advance screen after welcome presentation is shown for successful entry
    LaunchedEffect(loginStatus) {
        if (loginStatus is LoginStatus.Success) {
            val user = (loginStatus as LoginStatus.Success).user
            delay(2000) // Beautiful delay for welcoming animation
            val targetScreen = when (user.role) {
                "STUDENT" -> ScreenState.StudentDashboard
                "TEACHER" -> ScreenState.TeacherDashboard
                else -> ScreenState.AdminDashboard
            }
            viewModel.setScreen(targetScreen)
            viewModel.setLoginStatusIdle()
        }
    }

    // Color animation for the school emblem circle background & boundary tint line
    val badgeColor by animateColorAsState(
        targetValue = when (loginStatus) {
            is LoginStatus.Success -> Color(0xFF10B981) // Emerald Green
            is LoginStatus.Failure -> DeepRose
            is LoginStatus.Checking -> PeachOrange
            else -> NeonPink
        },
        animationSpec = tween(durationMillis = 600),
        label = "EmblemColor"
    )

    // Bounce/Spring scale animation for school emblem circle
    val badgeScale by animateFloatAsState(
        targetValue = when (loginStatus) {
            is LoginStatus.Success -> 1.3f
            is LoginStatus.Failure -> 0.85f
            is LoginStatus.Checking -> 1.15f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "EmblemScale"
    )

    // Slow layout scale effects for cards
    val cardTransitionScale by animateFloatAsState(
        targetValue = if (isRegisterMode) 1.01f else 1f,
        animationSpec = tween(500, easing = EaseInOutBack),
        label = "CardScale"
    )

    // Infinite rotation for indicator during logging checking state
    val infiniteTransition = rememberInfiniteTransition(label = "EmblemRotation")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "AngleProgress"
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Pulse background Canvas with gorgeous nebulas
        val isDarkTheme by viewModel.isDarkMode.collectAsState()
        PulsingCosmicBackground(isDarkMode = isDarkTheme)

        // Floating glassmorphic Theme Toggle Button
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(16.dp),
            contentAlignment = Alignment.TopEnd
        ) {
            IconButton(
                onClick = { viewModel.toggleTheme() },
                modifier = Modifier
                    .size(46.dp)
                    .background(
                        color = if (isDarkTheme) Color(0xFF1E142F).copy(alpha = 0.6f) else Color(0xFFF1E6F7).copy(alpha = 0.7f),
                        shape = CircleShape
                    )
                    .border(
                        BorderStroke(
                            1.dp,
                            Brush.linearGradient(
                                listOf(
                                    if (isDarkTheme) BrightWhite.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.15f),
                                    Color.Transparent
                                )
                            )
                        ),
                        CircleShape
                    )
            ) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Default.Settings else Icons.Default.Star,
                    contentDescription = "Theme Toggle",
                    tint = if (isDarkTheme) AccentGold else NeonPink,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Emblem Header with Dynamic Scale, Colors, and Transitions
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .scale(badgeScale)
                    .clip(CircleShape)
                    .background(badgeColor.copy(alpha = 0.2f))
                    .border(2.dp, badgeColor, CircleShape)
                    .clickable { 
                        viewModel.setLoginStatusIdle()
                        viewModel.setRegisterStatusIdle()
                    },
                contentAlignment = Alignment.Center
            ) {
                val icon = when {
                    loginStatus is LoginStatus.Success -> Icons.Default.Check
                    loginStatus is LoginStatus.Failure -> Icons.Default.Close
                    loginStatus is LoginStatus.Checking -> Icons.Default.Refresh
                    isRegisterMode -> Icons.Default.Add
                    else -> Icons.Default.Home
                }

                val rotationModifier = if (loginStatus is LoginStatus.Checking) {
                    Modifier.rotate(rotationAngle)
                } else {
                    Modifier
                }

                Icon(
                    imageVector = icon,
                    contentDescription = "School Logo",
                    tint = badgeColor,
                    modifier = Modifier
                        .size(54.dp)
                        .then(rotationModifier)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            RtlText(
                text = "هنرستان هوشمند پاپلی خلعت بری",
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp),
                fontWeight = FontWeight.Bold,
                color = if (isDarkTheme) BrightWhite else Color(0xFF1E0A28),
                textAlign = TextAlign.Center
            )

            RtlText(
                text = "سامانه جامع آموزشی و اداری هوشمند یکپارچه",
                style = MaterialTheme.typography.bodySmall,
                color = if (isDarkTheme) TextSecondary else Color(0xFF5A526E),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // -- SEGMENTED TAB SELECTOR: LOGIN VS REGISTER --
            if (loginStatus !is LoginStatus.Success && registerStatus !is RegisterStatus.Success) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDarkTheme) CardBg.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.5f)
                    ),
                    border = BorderStroke(
                        1.dp,
                        Brush.linearGradient(
                            listOf(
                                if (isDarkTheme) BrightWhite.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.12f),
                                Color.Transparent
                            )
                        )
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Sign In Tab
                        val isLoginSelected = !isRegisterMode
                        val loginTabScale by animateFloatAsState(if (isLoginSelected) 1.02f else 0.98f, label = "tab")
                        val loginTabColor by animateColorAsState(if (isLoginSelected) NeonPink else Color.Transparent, label = "tab")
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .scale(loginTabScale)
                                .clip(RoundedCornerShape(12.dp))
                                .background(loginTabColor)
                                .clickable { 
                                     isRegisterMode = false 
                                     viewModel.setLoginStatusIdle()
                                     viewModel.setRegisterStatusIdle()
                                }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            RtlText(
                                "ورود کاربران",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isLoginSelected) BrightWhite else (if (isDarkTheme) TextSecondary else Color(0xFF5A526E))
                            )
                        }

                        // Register Tab
                        val isRegSelected = isRegisterMode
                        val regTabScale by animateFloatAsState(if (isRegSelected) 1.02f else 0.98f, label = "tab")
                        val regTabColor by animateColorAsState(if (isRegSelected) PeachOrange else Color.Transparent, label = "tab")
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .scale(regTabScale)
                                .clip(RoundedCornerShape(12.dp))
                                .background(regTabColor)
                                .clickable { 
                                     isRegisterMode = true 
                                     viewModel.setLoginStatusIdle()
                                     viewModel.setRegisterStatusIdle()
                                }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            RtlText(
                                "عضویت و ثبت‌نام جدید",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isRegSelected) (if (isDarkTheme) DarkBg else BrightWhite) else (if (isDarkTheme) TextSecondary else Color(0xFF5A526E))
                            )
                        }
                    }
                }
            }

            // MAIN INTERACTION LAYOUT CONTAINER
            AnimatedContent(
                targetState = isRegisterMode,
                transitionSpec = {
                    fadeIn(animationSpec = tween(400, easing = EaseOutCubic)) togetherWith
                    fadeOut(animationSpec = tween(400, easing = EaseInCubic))
                },
                label = "MainPanelContent"
            ) { targetRegisterMode ->
                if (targetRegisterMode) {
                    // ---------------- REGISTRATION WORKSPACE ----------------
                    if (registerStatus is RegisterStatus.Success) {
                        // Registration success splash screen
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(24.dp, RoundedCornerShape(24.dp)),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = CardBg.copy(alpha = 0.95f)),
                            border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF10B981),
                                    modifier = Modifier.size(72.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                RtlText(
                                    text = "ثبت‌نام با موفقیت انجام شد!",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = BrightWhite,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                RtlText(
                                    text = "شما با موفقیت عضو هنرستان پاپلی شدید. در حال هدایت به درگاه ورود...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                LinearProgressIndicator(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp)),
                                    color = Color(0xFF10B981),
                                    trackColor = Color.Gray.copy(alpha = 0.15f)
                                )
                            }
                        }
                    } else {
                        // Normal Registration view
                        if (registerRole == null) {
                            // First, choose Student vs Teacher vs Admin registration card
                            Column(modifier = Modifier.fillMaxWidth()) {
                                RtlText(
                                    text = "لطفاً گروه کاربری خود را برای ثبت‌نام انتخاب کنید:",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isDarkTheme) BrightWhite else Color(0xFF1E0A28),
                                    modifier = Modifier.padding(bottom = 16.dp, end = 4.dp)
                                )

                                // Student Registration entry portal card
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                        .clickable { 
                                            registerRole = "STUDENT"
                                            regId = ""
                                            regName = ""
                                            regPassword = ""
                                            regMajor = "کامپیوتر"
                                            regGradeLevel = "دهم"
                                            viewModel.setRegisterStatusIdle()
                                        }
                                        .shadow(8.dp, RoundedCornerShape(18.dp)),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isDarkTheme) Color(0xFF0F2C59).copy(alpha = 0.45f) else Color(0xFFE3F2FD).copy(alpha = 0.75f)
                                    ),
                                    border = BorderStroke(
                                        1.5.dp,
                                        Brush.linearGradient(
                                            listOf(
                                                NeonPink.copy(alpha = 0.5f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(20.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            tint = NeonPink,
                                            contentDescription = null,
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Column(
                                            horizontalAlignment = Alignment.End,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            RtlText(
                                                text = "عضویت هنرجوی جدید (دانش‌آموز)",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isDarkTheme) BrightWhite else Color(0xFF130933)
                                            )
                                            RtlText(
                                                text = "پرونده تحصیلی، نمرات، کارنامه و برنامه کلاسی",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (isDarkTheme) TextSecondary else Color(0xFF5A526E)
                                            )
                                        }
                                    }
                                }

                                // Teacher Registration entry portal card
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                        .clickable { 
                                            registerRole = "TEACHER"
                                            regId = ""
                                            regName = ""
                                            regPassword = ""
                                            regMajor = "کامپیوتر"
                                            viewModel.setRegisterStatusIdle()
                                        }
                                        .shadow(8.dp, RoundedCornerShape(18.dp)),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isDarkTheme) Color(0xFF3C2A21).copy(alpha = 0.45f) else Color(0xFFEFEBE9).copy(alpha = 0.75f)
                                    ),
                                    border = BorderStroke(
                                        1.5.dp,
                                        Brush.linearGradient(
                                            listOf(
                                                PeachOrange.copy(alpha = 0.5f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(20.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            tint = PeachOrange,
                                            contentDescription = null,
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Column(
                                            horizontalAlignment = Alignment.End,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            RtlText(
                                                text = "عضویت هنرآموز جدید (معلم)",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isDarkTheme) BrightWhite else Color(0xFF130933)
                                            )
                                            RtlText(
                                                text = "ثبت نمرات کلاسی و دسترسی به دبیرخانه هوشمند",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (isDarkTheme) TextSecondary else Color(0xFF5A526E)
                                            )
                                        }
                                    }
                                }

                                // Admin Registration entry portal card
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                        .clickable { 
                                            registerRole = "ADMIN"
                                            regId = ""
                                            regName = ""
                                            regPassword = ""
                                            viewModel.setRegisterStatusIdle()
                                        }
                                        .shadow(8.dp, RoundedCornerShape(18.dp)),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isDarkTheme) Color(0xFF2C1032).copy(alpha = 0.45f) else Color(0xFFF3E5F5).copy(alpha = 0.75f)
                                    ),
                                    border = BorderStroke(
                                        1.5.dp,
                                        Brush.linearGradient(
                                            listOf(
                                                AccentGold.copy(alpha = 0.5f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(20.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Settings,
                                            tint = AccentGold,
                                            contentDescription = null,
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Column(
                                            horizontalAlignment = Alignment.End,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            RtlText(
                                                text = "عضویت مدیر جدید (اداری)",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isDarkTheme) BrightWhite else Color(0xFF130933)
                                            )
                                            RtlText(
                                                text = "دسترسی مدیریت تام مدرسه، پاسخ به نظرات و کارنامه کل هنرجویان",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (isDarkTheme) TextSecondary else Color(0xFF5A526E)
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            // FORM IS VISIBLE: STUDENT, TEACHER OR ADMIN FORM
                            val isStudentForm = registerRole == "STUDENT"
                            val isTeacherForm = registerRole == "TEACHER"
                            val isAdminForm = registerRole == "ADMIN"
                            
                            val formColor = when (registerRole) {
                                "STUDENT" -> NeonPink
                                "TEACHER" -> PeachOrange
                                else -> AccentGold
                            }
                            val formHeader = when (registerRole) {
                                "STUDENT" -> "ثبت‌نام هنرجو (دانش‌آموز)"
                                "TEACHER" -> "ثبت‌نام هنرآموز (معلم)"
                                else -> "ثبت‌نام مدیر جدید (اداری)"
                            }
                            val formIdLabel = when (registerRole) {
                                "STUDENT" -> "شماره هنرجویی / کدملی (مثال: 1005)"
                                "TEACHER" -> "کد پرسنلی / کد هنرآموزی (مثال: 2005)"
                                else -> "شناسه اختصاصی مدیر عالی (مثال: 3001)"
                            }

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .scale(cardTransitionScale)
                                    .shadow(20.dp, RoundedCornerShape(22.dp)),
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isDarkTheme) CardBg.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.35f)
                                ),
                                border = BorderStroke(
                                    1.5.dp,
                                    Brush.linearGradient(
                                        listOf(
                                            formColor.copy(alpha = 0.8f),
                                            formColor.copy(alpha = 0.15f)
                                        )
                                    )
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    RtlText(
                                        text = formHeader,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = formColor
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Unique Code Field
                                    OutlinedTextField(
                                        value = regId,
                                        onValueChange = { regId = it },
                                        modifier = Modifier.fillMaxWidth(),
                                        label = { RtlText(formIdLabel, color = if (isDarkTheme) TextSecondary else Color(0xFF5A526E)) },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = formColor,
                                            unfocusedBorderColor = Color.Gray.copy(alpha = 0.4f),
                                            focusedTextColor = if (isDarkTheme) BrightWhite else Color(0xFF130933),
                                            unfocusedTextColor = if (isDarkTheme) BrightWhite else Color(0xFF130933),
                                            focusedLabelColor = formColor
                                        ),
                                        singleLine = true,
                                        leadingIcon = { Icon(Icons.Default.Person, tint = formColor, contentDescription = null) }
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Full Name Field
                                    OutlinedTextField(
                                        value = regName,
                                        onValueChange = { regName = it },
                                        modifier = Modifier.fillMaxWidth(),
                                        label = { RtlText("نام و نام خانوادگی", color = if (isDarkTheme) TextSecondary else Color(0xFF5A526E)) },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = formColor,
                                            unfocusedBorderColor = Color.Gray.copy(alpha = 0.4f),
                                            focusedTextColor = if (isDarkTheme) BrightWhite else Color(0xFF130933),
                                            unfocusedTextColor = if (isDarkTheme) BrightWhite else Color(0xFF130933),
                                            focusedLabelColor = formColor
                                        ),
                                        singleLine = true,
                                        leadingIcon = { Icon(Icons.Default.Check, tint = formColor, contentDescription = null) }
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Password Field
                                    OutlinedTextField(
                                        value = regPassword,
                                        onValueChange = { regPassword = it },
                                        modifier = Modifier.fillMaxWidth(),
                                        label = { RtlText("گذرواژه انتخابی", color = if (isDarkTheme) TextSecondary else Color(0xFF5A526E)) },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = formColor,
                                            unfocusedBorderColor = Color.Gray.copy(alpha = 0.4f),
                                            focusedTextColor = if (isDarkTheme) BrightWhite else Color(0xFF130933),
                                            unfocusedTextColor = if (isDarkTheme) BrightWhite else Color(0xFF130933),
                                            focusedLabelColor = formColor
                                        ),
                                        singleLine = true,
                                        leadingIcon = { Icon(Icons.Default.Lock, tint = formColor, contentDescription = null) }
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // MAJOR GRID SELECTOR (Differentiated majors depending on role)
                                    if (!isAdminForm) {
                                        RtlText(
                                            text = "رشته تخصصی:",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (isDarkTheme) BrightWhite else Color(0xFF130933),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 4.dp, end = 4.dp)
                                        )
                                        val majorOptions = listOf("کامپیوتر", "تربیت بدنی", "حسابداری", "نقشه کشی عمومی")
                                        ChipSelector(
                                            options = majorOptions,
                                            selectedOption = regMajor,
                                            onOptionSelected = { regMajor = it },
                                            activeColor = formColor
                                        )
                                    }

                                    // GRADE LEVEL ROW: Only visible for students! Absolutely absent for teachers & admins!
                                    if (isStudentForm) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        RtlText(
                                            text = "پایه تحصیلی:",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (isDarkTheme) BrightWhite else Color(0xFF130933),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 4.dp, end = 4.dp)
                                        )
                                        ChipSelector(
                                            options = listOf("دهم", "یازدهم", "دوازدهم"),
                                            selectedOption = regGradeLevel,
                                            onOptionSelected = { regGradeLevel = it },
                                            activeColor = NeonPink
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Display error box if registry fails
                                    if (registerStatus is RegisterStatus.Failure) {
                                        RtlText(
                                            text = (registerStatus as RegisterStatus.Failure).error,
                                            color = DeepRose,
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.padding(bottom = 12.dp)
                                        )
                                    }

                                    // Sign Up Trigger Action Button
                                    Button(
                                        onClick = {
                                            if (isStudentForm) {
                                                viewModel.registerStudent(regId, regName, regPassword, regMajor, regGradeLevel)
                                            } else if (isTeacherForm) {
                                                viewModel.registerTeacher(regId, regName, regPassword, regMajor)
                                            } else {
                                                viewModel.registerAdmin(regId, regName, regPassword)
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = formColor),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        if (registerStatus is RegisterStatus.Checking) {
                                            CircularProgressIndicator(color = BrightWhite, modifier = Modifier.size(24.dp))
                                        } else {
                                            Text(
                                                text = "تکمیل و ثبت‌نام نهایی",
                                                fontWeight = FontWeight.Bold,
                                                color = if (isStudentForm || isAdminForm) BrightWhite else DarkBg,
                                                fontSize = 15.sp
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Back button
                                    TextButton(onClick = { 
                                        registerRole = null 
                                        viewModel.setRegisterStatusIdle()
                                    }) {
                                        RtlText("بازگشت به انتخاب گروه", color = if (isDarkTheme) TextSecondary else Color(0xFF5A526E), style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // ---------------- REGULAR LOGIN WORKSPACE ----------------
                    if (loginStatus is LoginStatus.Success) {
                        val user = (loginStatus as LoginStatus.Success).user
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(24.dp, RoundedCornerShape(24.dp)),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = CardBg.copy(alpha = 0.95f)),
                            border = BorderStroke(1.5.dp, Color(0xFF10B981).copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF10B981),
                                    modifier = Modifier.size(64.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                RtlText(
                                    text = "خوش آمدید، ${user.name}!",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = BrightWhite,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                val explanation = when (user.role) {
                                    "STUDENT" -> "بررسی کارنامه، برنامه و ارتباط با دبیر فعال شد."
                                    "TEACHER" -> "پنل ورود نمرات و کارخواست کلاسی بارگذاری شد."
                                    else -> "پنل مدیریت تام هنرستان پاپلی بارگذاری شد."
                                }
                                RtlText(
                                    text = explanation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                LinearProgressIndicator(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp)),
                                    color = Color(0xFF10B981),
                                    trackColor = Color.Gray.copy(alpha = 0.15f)
                                )
                            }
                        }
                    } else {
                        // Role door choices versus actual inputs
                        if (selectedRole == null) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                RtlText(
                                    text = "لطفاً نقش خود را جهت ورود انتخاب کنید:",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isDarkTheme) BrightWhite else Color(0xFF1E0A28),
                                    modifier = Modifier.padding(bottom = 16.dp, end = 4.dp)
                                )

                                // Student login choice card
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                        .clickable { 
                                            selectedRole = "STUDENT"
                                            userId = ""
                                            password = ""
                                            viewModel.setLoginStatusIdle()
                                        }
                                        .shadow(6.dp, RoundedCornerShape(16.dp)),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isDarkTheme) Color(0xFF0F2C59).copy(alpha = 0.45f) else Color(0xFFE3F2FD).copy(alpha = 0.7f)
                                    ),
                                    border = BorderStroke(
                                        1.dp,
                                        Brush.linearGradient(
                                            listOf(
                                                NeonPink.copy(alpha = 0.5f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(20.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null,
                                            tint = NeonPink,
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Column(
                                            horizontalAlignment = Alignment.End,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            RtlText(
                                                text = "ورود هنرجویان (دانش‌آموزان)",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isDarkTheme) BrightWhite else Color(0xFF130933)
                                            )
                                             RtlText(
                                                text = "مشاهده کارنامه، نمرات کلاسی و پیام‌های دبیران",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (isDarkTheme) TextSecondary else Color(0xFF5A526E)
                                            )
                                        }
                                    }
                                }

                                // Teacher login choice card
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                        .clickable { 
                                            selectedRole = "TEACHER"
                                            userId = ""
                                            password = ""
                                            viewModel.setLoginStatusIdle()
                                        }
                                        .shadow(6.dp, RoundedCornerShape(16.dp)),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isDarkTheme) Color(0xFF3C2A21).copy(alpha = 0.45f) else Color(0xFFEFEBE9).copy(alpha = 0.7f)
                                    ),
                                    border = BorderStroke(
                                        1.dp,
                                        Brush.linearGradient(
                                            listOf(
                                                PeachOrange.copy(alpha = 0.5f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(20.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = null,
                                            tint = PeachOrange,
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Column(
                                            horizontalAlignment = Alignment.End,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            RtlText(
                                                text = "ورود هنرآموزان (معلمان)",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isDarkTheme) BrightWhite else Color(0xFF130933)
                                            )
                                            RtlText(
                                                text = "ثبت/ویرایش نمرات درسی و ارسال پیام گروهی",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (isDarkTheme) TextSecondary else Color(0xFF5A526E)
                                            )
                                        }
                                    }
                                }

                                // Admin login choice card
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                        .clickable { 
                                            selectedRole = "ADMIN"
                                            userId = ""
                                            password = ""
                                            viewModel.setLoginStatusIdle()
                                        }
                                        .shadow(6.dp, RoundedCornerShape(16.dp)),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isDarkTheme) Color(0xFF2C1032).copy(alpha = 0.45f) else Color(0xFFF3E5F5).copy(alpha = 0.7f)
                                    ),
                                    border = BorderStroke(
                                        1.dp,
                                        Brush.linearGradient(
                                            listOf(
                                                AccentGold.copy(alpha = 0.5f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(20.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DateRange,
                                            contentDescription = null,
                                            tint = AccentGold,
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Column(
                                            horizontalAlignment = Alignment.End,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            RtlText(
                                                text = "ورود کادر مدیریت هنرستان",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isDarkTheme) BrightWhite else Color(0xFF130933)
                                            )
                                            RtlText(
                                                text = "کنترل کاربران، برنامه درسی و بازخوردهای عمومی",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (isDarkTheme) TextSecondary else Color(0xFF5A526E)
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            // Selected role input form
                            val currentRole = selectedRole!!
                            val themeColor = when (currentRole) {
                                "STUDENT" -> NeonPink
                                "TEACHER" -> PeachOrange
                                else -> AccentGold
                            }
                            
                            val headerLabel = when (currentRole) {
                                "STUDENT" -> "پنل هنرجویان"
                                "TEACHER" -> "پنل هنرآموزان"
                                else -> "دسترسی پورتال مدیریت"
                            }

                            val idLabelText = when (currentRole) {
                                "STUDENT" -> "کد هنرجویی / کدملی"
                                "TEACHER" -> "کد هنرآموزی / پرسنلی"
                                else -> "نام کاربری مدیریت"
                            }

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(16.dp, RoundedCornerShape(24.dp)),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isDarkTheme) CardBg.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.35f)
                                ),
                                border = BorderStroke(
                                    1.5.dp,
                                    Brush.linearGradient(
                                        listOf(
                                            themeColor.copy(alpha = 0.82f),
                                            themeColor.copy(alpha = 0.15f)
                                        )
                                    )
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    RtlText(
                                        text = "ورود به $headerLabel",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = themeColor
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Username Input
                                    OutlinedTextField(
                                        value = userId,
                                        onValueChange = { userId = it },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("username_input"),
                                        label = { RtlText(idLabelText, color = if (isDarkTheme) TextSecondary else Color(0xFF5A526E)) },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = themeColor,
                                            unfocusedBorderColor = Color.Gray.copy(alpha = 0.4f),
                                            focusedTextColor = if (isDarkTheme) BrightWhite else Color(0xFF130933),
                                            unfocusedTextColor = if (isDarkTheme) BrightWhite else Color(0xFF130933),
                                            focusedLabelColor = themeColor
                                        ),
                                        singleLine = true,
                                        leadingIcon = { Icon(Icons.Default.Person, tint = themeColor, contentDescription = null) }
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Password Input
                                    OutlinedTextField(
                                        value = password,
                                        onValueChange = { password = it },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("password_input"),
                                        label = { RtlText("رمز عبور (مثال: 123)", color = if (isDarkTheme) TextSecondary else Color(0xFF5A526E)) },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = themeColor,
                                            unfocusedBorderColor = Color.Gray.copy(alpha = 0.4f),
                                            focusedTextColor = if (isDarkTheme) BrightWhite else Color(0xFF130933),
                                            unfocusedTextColor = if (isDarkTheme) BrightWhite else Color(0xFF130933),
                                            focusedLabelColor = themeColor
                                        ),
                                        singleLine = true,
                                        leadingIcon = { Icon(Icons.Default.Lock, tint = themeColor, contentDescription = null) }
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Error feedback
                                    if (loginError != null) {
                                        RtlText(
                                            text = loginError ?: "",
                                            color = DeepRose,
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        )
                                    }

                                    // Submit Sign-In Button
                                    Button(
                                        onClick = { viewModel.loginWithRole(userId, password, currentRole) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("login_button")
                                            .height(50.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (loginStatus is LoginStatus.Failure) DeepRose else themeColor
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        if (loginStatus is LoginStatus.Checking) {
                                            CircularProgressIndicator(
                                                color = if (currentRole == "TEACHER" || currentRole == "ADMIN") DarkBg else BrightWhite,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        } else {
                                            Text(
                                                text = "ورود به سامانه",
                                                fontWeight = FontWeight.Bold,
                                                color = if (currentRole == "TEACHER" || currentRole == "ADMIN") DarkBg else BrightWhite,
                                                fontSize = 16.sp
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Back to doors selection
                                    TextButton(onClick = { 
                                        selectedRole = null
                                        viewModel.setLoginStatusIdle()
                                    }) {
                                        RtlText(
                                            text = "بازگشت به انتخاب نقش‌ها",
                                            color = if (isDarkTheme) TextSecondary else Color(0xFF5A526E),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // -- QUICK ACCOUNTS HELP SELECTOR ACCORDION (With neon borders) --
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg.copy(alpha = 0.5f)),
                border = BorderStroke(1.dp, NeonPink.copy(alpha = 0.15f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showQuickLogin = !showQuickLogin },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (showQuickLogin) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = PastelPink
                        )
                        RtlText(
                            text = "راهنمای ورود: انتخاب سریع حساب‌های پیش‌فرض",
                            style = MaterialTheme.typography.labelSmall,
                            color = PastelPink,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (showQuickLogin) {
                        Spacer(modifier = Modifier.height(12.dp))
                        listOf(
                            Triple("1001", "123", "ورود هنرجو: زهرا رضایی (دهم کامپیوتر)"),
                            Triple("1002", "123", "ورود هنرجو: فاطمه حسینی (یازدهم کامپیوتر)"),
                            Triple("2001", "123", "ورود هنرآموز: خانم مهندس الهام جلالی (کامپیوتر)"),
                            Triple("admin", "123", "ورود مدیریت: سرکار خانم مریم کمالی")
                        ).forEach { (u, p, label) ->
                            OutlinedButton(
                                onClick = {
                                    userId = u
                                    password = p
                                    val r = when {
                                        u == "admin" -> "ADMIN"
                                        u.startsWith("1") -> "STUDENT"
                                        else -> "TEACHER"
                                    }
                                    selectedRole = r
                                    isRegisterMode = false
                                    viewModel.loginWithRole(u, p, r)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                border = BorderStroke(1.dp, PeachOrange.copy(alpha = 0.35f))
                            ) {
                                Text(text = label, color = BrightWhite, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}


// ---------------- HEADER COMPONENT ----------------
@Composable
fun SchoolHeader(
    userName: String,
    roleTitle: String,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onLogout: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp),
        colors = CardDefaults.cardColors(containerColor = if (isDark) CardBg else Color(0xFFF1E6F7)),
        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onLogout,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Red.copy(alpha = 0.1f))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = "Logout",
                        tint = Color.Red
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isDark) Color.White.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.05f))
                ) {
                    Icon(
                        imageVector = if (isDark) Icons.Default.Settings else Icons.Default.Star,
                        contentDescription = "Theme Toggle",
                        tint = if (isDark) AccentGold else NeonPink,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                RtlText(
                    text = userName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) BrightWhite else Color(0xFF1E0A28)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    RtlText(
                        text = roleTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isDark) NeonPink else Color(0xFF9D4EDD),
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (isDark) NeonPink else Color(0xFF9D4EDD))
                    )
                }
            }
        }
    }
}

// ---------------- STUDENT DASHBOARD ----------------
@Composable
fun StudentDashboard(viewModel: SchoolViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val grades by viewModel.studentGrades.collectAsState()
    val schedules by viewModel.classSchedules.collectAsState()
    val messages by viewModel.userMessages.collectAsState()
    val teachers by viewModel.teachers.collectAsState()
    val isDarkTheme by viewModel.isDarkMode.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val student = currentUser ?: return

    val tabs = listOf("نمرات و کارنامه", "برنامه کلاسی", "کتابخانه", "پیام‌رسان", "ثبت انتقاد/پیشنهاد")

    val studentGroupChat = UserEntity(
        id = "GROUP_${student.gradeLevel}_${student.major}",
        name = "کانال اطلاعیه پایه ${student.gradeLevel} ${student.major} 📢",
        role = "STUDENT",
        password = "",
        major = student.major,
        gradeLevel = student.gradeLevel
    )
    val studentRecipients = listOf(studentGroupChat) + teachers + UserEntity("admin", "کیان پارسا (مدیریت هنرستان)", "ADMIN", "")

    Scaffold(
        topBar = {
            SchoolHeader(
                userName = student.name,
                roleTitle = "هنرجو پایه ${student.gradeLevel} - رشته ${student.major}",
                isDark = isDarkTheme,
                onToggleTheme = { viewModel.toggleTheme() },
                onLogout = { viewModel.logout() }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = if (isDarkTheme) CardBg else Color(0xFFF1E6F7)) {
                tabs.forEachIndexed { index, title ->
                    val selected = selectedTab == index
                    val icon = when (index) {
                        0 -> Icons.Default.List
                        1 -> Icons.Default.DateRange
                        2 -> Icons.Default.Favorite
                        3 -> Icons.Default.Email
                        else -> Icons.Default.Star
                    }
                    NavigationBarItem(
                        selected = selected,
                        onClick = { selectedTab = index },
                        icon = { Icon(icon, contentDescription = title) },
                        label = { Text(title, fontSize = 8.sp, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = if (isDarkTheme) BrightWhite else Color(0xFF1E0A28),
                            selectedTextColor = if (isDarkTheme) NeonPink else Color(0xFF9D4EDD),
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray,
                            indicatorColor = (if (isDarkTheme) NeonPink else Color(0xFF9D4EDD)).copy(alpha = 0.25f)
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(if (isDarkTheme) DarkBg else MaterialTheme.colorScheme.background)
        ) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(400)) + slideInHorizontally(animationSpec = tween(400)) { if (targetState > initialState) it else -it } togetherWith
                    fadeOut(animationSpec = tween(400)) + slideOutHorizontally(animationSpec = tween(400)) { if (targetState > initialState) -it else it }
                },
                label = "student_tabs"
            ) { targetTab ->
                Box(modifier = Modifier.fillMaxSize()) {
                    when (targetTab) {
                        0 -> StudentGradesTab(grades = grades, isDark = isDarkTheme)
                        1 -> StudentScheduleTab(schedules = schedules, isDark = isDarkTheme)
                        2 -> StudentLibraryTab(isDark = isDarkTheme)
                        3 -> MessengerTab(
                            messages = messages,
                            currentUserId = student.id,
                            recipients = studentRecipients,
                            onSendMessage = { receiverId, name, text -> viewModel.sendMessage(receiverId, name, text) }
                        )
                        4 -> SuggestionTab(onSubmit = { title, desc, anon ->
                            viewModel.submitSuggestion(title, desc, anon)
                        }, isDark = isDarkTheme)
                    }
                }
            }
        }
    }
}

@Composable
fun StaggeredFadeInUp(
    index: Int,
    content: @Composable () -> Unit
) {
    val visible = remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(index * 120L)
        visible.value = true
    }
    AnimatedVisibility(
        visible = visible.value,
        enter = fadeIn(animationSpec = tween(450)) + slideInVertically(
            initialOffsetY = { 60 },
            animationSpec = tween(450, easing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f))
        ),
        exit = fadeOut()
    ) {
        content()
    }
}

@Composable
fun GradePerformanceChart(grades: List<GradeEntity>, isDark: Boolean) {
    val validGrades = grades.filter { it.score in 0.0..20.0 }.reversed()
    if (validGrades.isEmpty()) return

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .shadow(4.dp, shape = RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = if (isDark) CardBg.copy(alpha = 0.9f) else Color.White),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, (if (isDark) NeonPink else Color(0xFF9D4EDD)).copy(alpha = 0.15f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            RtlText(
                text = "نمودار رشد و عملکرد تحصیلی",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isDark) BrightWhite else Color(0xFF1E0A28)
            )
            Spacer(modifier = Modifier.height(16.dp))

            val animationProgress = remember { Animatable(0f) }
            LaunchedEffect(validGrades) {
                animationProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(1200, easing = CubicBezierEasing(0.42f, 0f, 0.58f, 1f))
                )
            }

            val accentColor = if (isDark) NeonPink else Color(0xFF9D4EDD)

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .padding(horizontal = 8.dp)
            ) {
                val width = size.width
                val height = size.height
                val paddingBottom = 20.dp.toPx()
                val paddingTop = 12.dp.toPx()
                val paddingLeft = 24.dp.toPx()
                val paddingRight = 12.dp.toPx()

                val chartWidth = width - paddingLeft - paddingRight
                val chartHeight = height - paddingTop - paddingBottom

                // Grid lines (0, 10, 15, 20)
                val yLevels = listOf(0f, 10f, 15f, 20f)
                yLevels.forEach { level ->
                    val y = paddingTop + chartHeight * (1f - level / 20f)
                    drawLine(
                        color = (if (isDark) Color.White else Color.Black).copy(alpha = 0.07f),
                        start = androidx.compose.ui.geometry.Offset(paddingLeft, y),
                        end = androidx.compose.ui.geometry.Offset(width - paddingRight, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val pointsCount = validGrades.size
                if (pointsCount > 1) {
                    val xInterval = chartWidth / (pointsCount - 1)
                    val points = validGrades.mapIndexed { idx, grade ->
                        val x = paddingLeft + idx * xInterval
                        val y = paddingTop + chartHeight * (1f - (grade.score.toFloat() / 20f))
                        androidx.compose.ui.geometry.Offset(x, y)
                    }

                    val fillPath = androidx.compose.ui.graphics.Path().apply {
                        moveTo(paddingLeft, paddingTop + chartHeight)
                        points.forEachIndexed { idx, pt ->
                            val progressX = paddingLeft + (pt.x - paddingLeft) * animationProgress.value
                            val progressY = paddingTop + chartHeight + (pt.y - (paddingTop + chartHeight)) * animationProgress.value
                            lineTo(progressX, progressY)
                        }
                        lineTo(paddingLeft + (points.last().x - paddingLeft) * animationProgress.value, paddingTop + chartHeight)
                        close()
                    }

                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(accentColor.copy(alpha = 0.25f), Color.Transparent),
                            startY = paddingTop,
                            endY = paddingTop + chartHeight
                        )
                    )

                    val linePath = androidx.compose.ui.graphics.Path().apply {
                        points.forEachIndexed { idx, pt ->
                            val progressX = paddingLeft + (pt.x - paddingLeft) * animationProgress.value
                            val progressY = paddingTop + chartHeight + (pt.y - (paddingTop + chartHeight)) * animationProgress.value
                            if (idx == 0) {
                                moveTo(progressX, progressY)
                            } else {
                                lineTo(progressX, progressY)
                            }
                        }
                    }

                    drawPath(
                        path = linePath,
                        color = accentColor,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = 3.dp.toPx(),
                            cap = androidx.compose.ui.graphics.StrokeCap.Round
                        )
                    )

                    points.forEach { pt ->
                        val progressX = paddingLeft + (pt.x - paddingLeft) * animationProgress.value
                        val progressY = paddingTop + chartHeight + (pt.y - (paddingTop + chartHeight)) * animationProgress.value
                        
                        drawCircle(
                            color = if (isDark) BrightWhite else Color.White,
                            radius = 5.dp.toPx(),
                            center = androidx.compose.ui.geometry.Offset(progressX, progressY)
                        )
                        drawCircle(
                            color = accentColor,
                            radius = 3.dp.toPx(),
                            center = androidx.compose.ui.geometry.Offset(progressX, progressY)
                        )
                    }
                } else if (pointsCount == 1) {
                    val x = paddingLeft + chartWidth / 2f
                    val y = paddingTop + chartHeight * (1f - (validGrades[0].score.toFloat() / 20f))
                    val progressY = paddingTop + chartHeight + (y - (paddingTop + chartHeight)) * animationProgress.value

                    drawCircle(
                        color = accentColor,
                        radius = 6.dp.toPx(),
                        center = androidx.compose.ui.geometry.Offset(x, progressY)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                validGrades.forEach { grade ->
                    Text(
                        text = if (grade.subjectName.length > 8) grade.subjectName.take(8) + ".." else grade.subjectName,
                        color = if (isDark) TextSecondary else Color(0xFF5A526E),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun StudentGradesTab(grades: List<GradeEntity>, isDark: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        RtlText(
            text = "کارنامه و نمرات هنرجو",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = if (isDark) BrightWhite else Color(0xFF1E0A28)
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Average GPA Card
        val validGrades = grades.filter { it.score in 0.0..20.0 }
        val average = if (validGrades.isNotEmpty()) validGrades.map { it.score }.average() else 0.0
        val avgFormated = String.format(Locale.ENGLISH, "%.2f", average)

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = if (isDark) CardBg else Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, (if (isDark) NeonPink else Color(0xFF9D4EDD)).copy(alpha = 0.1f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    RtlText(
                        text = if (average >= 12.0) "وضعیت: مجاز / قبول" else if (grades.isEmpty()) "در انتظار ثبت نمره" else "وضعیت: نیاز به تلاش",
                        color = if (average >= 12.0) Color(0xFF10B981) else if (grades.isEmpty()) Color.LightGray else Color.Red,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    RtlText(
                        text = "معدل نمرات کل نوبت جاری",
                        color = if (isDark) TextSecondary else Color(0xFF5A526E),
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(if (average >= 12.0) Color(0xFF10B981) else Color(0xFFDC2626)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = avgFormated,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Dynamic Growth Chart
        if (grades.isNotEmpty()) {
            GradePerformanceChart(grades = grades, isDark = isDark)
        }

        Spacer(modifier = Modifier.height(16.dp))

        RtlText(
            text = "ریز نمرات به تفکیک درس (برای جزئیات کلیک کنید)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (isDark) BrightWhite else Color(0xFF1E0A28)
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (grades.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                contentAlignment = Alignment.Center
            ) {
                RtlText("هنوز هیچ نمره‌ای برای شما ثبت نشده است.", color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            grades.forEachIndexed { index, grade ->
                StaggeredFadeInUp(index = index) {
                    GradeItem(grade = grade, isDark = isDark)
                }
            }
        }
    }
}

@Composable
fun GradeItem(grade: GradeEntity, isDark: Boolean) {
    var expanded by remember { mutableStateOf(false) }
    val heightScale by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "expansion"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { expanded = !expanded }
            .shadow(if (expanded) 6.dp else 1.dp, shape = RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = if (isDark) CardBg else Color.White),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.dp,
            if (expanded) (if (isDark) NeonPink else Color(0xFF9D4EDD)).copy(alpha = 0.5f)
            else (if (isDark) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.05f))
        )
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            if (grade.score >= 12.0) Color(0xFF10B981).copy(alpha = 0.15f)
                            else Color(0xFFEF4444).copy(alpha = 0.15f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = String.format(Locale.ENGLISH, "%.1f", grade.score),
                        color = if (grade.score >= 12.0) Color(0xFF10B981) else Color(0xFFEF4444),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.weight(1f).padding(horizontal = 16.dp)
                ) {
                    RtlText(
                        text = grade.subjectName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) BrightWhite else Color(0xFF1E0A28)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RtlText(
                            text = grade.term,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isDark) TextSecondary else Color(0xFF5A526E)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(if (isDark) Color.Gray else Color.LightGray))
                        Spacer(modifier = Modifier.width(6.dp))
                        RtlText(
                            text = "نمره: ${if (grade.score >= 12.0) "قبول" else "مردود"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (grade.score >= 12.0) Color(0xFF10B981) else Color(0xFFEF4444)
                        )
                    }
                }

                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "Details",
                    tint = if (isDark) TextSecondary else Color(0xFF5A526E)
                )
            }

            if (heightScale > 0.01f) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 16.dp)
                        .scale(scaleX = 1f, scaleY = heightScale)
                        .alpha(heightScale)
                ) {
                    HorizontalDivider(color = (if (isDark) Color.White else Color.Black).copy(alpha = 0.08f))
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        RtlText(
                            text = "تاریخ ثبت نمره: ${grade.date}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isDark) Color.LightGray else Color(0xFF5A526E)
                        )
                        RtlText(
                            text = "کد دبیر ثبت‌کننده: ${grade.addedByTeacherId}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isDark) Color.LightGray else Color(0xFF5A526E)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StudentScheduleTab(schedules: List<ScheduleEntity>, isDark: Boolean) {
    val weekDays = listOf("شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنج‌شنبه")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        RtlText(
            text = "برنامه کلاسی و هفتگی شما",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = if (isDark) BrightWhite else Color(0xFF1E0A28)
        )
        Spacer(modifier = Modifier.height(16.dp))

        weekDays.forEach { day ->
            val dayLessons = schedules.filter { it.dayOfWeek == day }

            RtlText(
                text = day,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isDark) NeonPink else Color(0xFF9D4EDD),
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
            )

            if (dayLessons.isEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = (if (isDark) CardBg else Color.White).copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    RtlText(
                        text = "بدون برنامه کلاسی در این روز",
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    )
                }
            } else {
                dayLessons.forEachIndexed { index, lesson ->
                    StaggeredFadeInUp(index = index) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            colors = CardDefaults.cardColors(containerColor = if (isDark) CardBg else Color.White),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, (if (isDark) Color.White else Color.Black).copy(alpha = 0.05f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RtlText(
                                    text = lesson.timeSlot,
                                    color = if (isDark) NeonPink else Color(0xFF9D4EDD),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                Column(horizontalAlignment = Alignment.End) {
                                    RtlText(
                                        text = lesson.subjectName,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = if (isDark) BrightWhite else Color(0xFF1E0A28),
                                        fontWeight = FontWeight.Bold
                                    )
                                    RtlText(
                                        text = "هنرآموز: ${lesson.teacherName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isDark) TextSecondary else Color(0xFF5A526E)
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

// Data structures for books
data class Textbook(val title: String, val author: String, val pages: List<String>)

@Composable
fun StudentLibraryTab(isDark: Boolean) {
    val grades = listOf("پایه دهم", "پایه یازدهم", "پایه دوازدهم")
    var selectedGradeIdx by remember { mutableIntStateOf(0) }

    // Hardcoded beautiful simulated textbook page paragraphs
    val grade10Books = listOf(
        Textbook(
            "طراحی وب و تولید محتوا",
            "وزارت آموزش و پرورش - دهم کامپیوتر",
            listOf(
                "فصل اول: آشنایی با مبانی تار جهان‌گستر (Web) و مرورگرهای مدرن. کدهای HTML ساختار اصلی صفحات را پدید می‌آورند.",
                "فصل دوم: طراحی استایل با زبان CSS. استفاده از رنگ، فونت و طرح‌بندی‌ها، چهره زیبایی به برنامه‌ها می‌بخشد.",
                "فصل سوم: بکارگیری متغیرها و کدهای پایه JavaScript. پویاسازی دکمه‌ها و فرم‌ها با رویدادهای کاربری صورت می‌پذیرد."
            )
        ),
        Textbook(
            "نصب و راه‌اندازی سیستم‌های رایانه‌ای",
            "دهم شبکه و نرم‌افزار",
            listOf(
                "فصل اول: مونتاژ قطعات سخت‌افزاری شامل پردازنده (CPU)، مادربورد، رم و کارت گرافیک به همراه اصول ایمنی.",
                "فصل دوم: پیکربندی و نصب سیستم‌عامل‌های ویندوز و لینوکس توزیع اوبونتو به صورت موازی.",
                "فصل سوم: نگهداری دوره‌ای سخت‌افزارها، عیب‌یابی خرابی‌های منبع تغذیه و مانیتور با ابزارهای تست فنی."
            )
        ),
        Textbook(
            "ریاضی ۱ عمومی هنرجویان",
            "پایه دهم فنی و حرفه‌ای",
            listOf(
                "فصل اول: محاسبات مجموعه و بازه‌های حقیقی به همراه توابع خطی و رسم نمودارهای دو بعدی بر روی محورها.",
                "فصل دوم: محاسبات نسبت‌های مثلثاتی سینوس، کسینوس، تانژانت و کتانژانت در دایره مثلثاتی.",
                "فصل سوم: معادلات درجه دوم و روش‌های حل سریع به کمک فرمول‌های دلتا و ریشه‌یابی فاکتورگیری."
            )
        ),
        Textbook(
            "نقشه‌کشی فنی رایانه‌ای",
            "دهم کلیه رشته‌های صنعت",
            listOf(
                "فصل اول: اصول اولیه نقشه‌کشی دستی، استانداردهای کاغذ، ابعاد و کادر، بکارگیری خط‌کش و مداد طراح.",
                "فصل دوم: ترسیم‌های هندسی دوبعدی، پرسپکتیو و تصاویر موازی قطعات مکانیکی پیچیده.",
                "فصل سوم: ورود به نرم‌افزار AutoCAD و ترسیم لایه‌بندی شده نقشه به کمک دستورات ترسیمی."
            )
        )
    )

    val grade11Books = listOf(
        Textbook(
            "توسعه برنامه‌سازی و پایگاه داده",
            "یازدهم کامپیوتر فنی",
            listOf(
                "فصل اول: یادگیری زبان سی‌شارپ (#C)، اصول شیءگرایی (OOP) شامل کلاس‌ها، توابع، کپسوله‌سازی و وراثت.",
                "فصل دوم: مدیریت پایگاه داده SQL Server، ایجاد جدول‌ها، نوشتن پرس‌وجوهای SELECT، INSERT و کلیدهای اصلی.",
                "فصل سوم: اتصال برنامه به دیتابیس به روش ADO.NET و ساخت فرم‌های تعاملی مدیریت هنرجویان."
            )
        ),
        Textbook(
            "پیاده‌سازی سیستم‌های اطلاعاتی",
            "یازدهم نرم‌افزار کامپیوتر",
            listOf(
                "فصل اول: معرفی ساختار صفحات پویا در وب و زبان برنامه‌نویسی PHP جهت توسعه سیستم‌های متصل به پایگاه داده.",
                "فصل دوم: تعامل با بانک اطلاعاتی MySQL، ساخت پنل مدیریت کاربری و احراز هویت نشست‌ها با Session.",
                "فصل سوم: طراحی و پیاده‌سازی پروژه‌های ساده فروشگاهی و مدیریت کتابخانه تحت شبکه کارگاه مدرسه."
            )
        ),
        Textbook(
            "کارگاه حسابداری وجوه نقد",
            "یازدهم رشته حسابداری",
            listOf(
                "فصل اول: ثبت حسابداری عملیات صندوق، وجوه نقد و بانک‌ها به همراه نحوه پر کردن سندهای مالی استاندارد.",
                "فصل دوم: تهیه صورت مغایرت بانکی، بررسی اقلام باز و تسویه حساب‌های تنخواه‌گردان کارگاهی.",
                "فصل سوم: آشنایی با قوانین چک، فاکتورهای رسمی و استانداردهای مالیاتی دفاتر روزنامه هنرستان."
            )
        ),
        Textbook(
            "تربیت بدنی و علوم ورزشی",
            "یازدهم رشته تربیت بدنی",
            listOf(
                "فصل اول: آناتومی عمومی بدن انسان، ساختار استخوان‌ها و عضلات فعال در تمرینات ورزشی و بدنسازی علمی.",
                "فصل دوم: اصول تغذیه، کالری‌سنجی روزانه و برنامه‌ریزی تمرینات هوازی و بی‌هوازی جهت افزایش استقامت.",
                "فصل سوم: پیشگیری از آسیب‌های ورزشی، کمک‌های اولیه در هنگام پیچ‌خوردگی یا گرفتگی عضلات دانش‌آموز."
            )
        )
    )

    val grade12Books = listOf(
        Textbook(
            "نصب و نگهداری تجهیزات شبکه",
            "دوازدهم نرم‌افزار و شبکه",
            listOf(
                "فصل اول: مفاهیم شبکه و مدل OSI، کابل‌کشی مسی و سوکت‌زنی استاندارد کابل‌های شبکه Cat6.",
                "فصل دوم: پیکربندی سوئیچ‌ها و روترهای سیسکو به صورت نرم‌افزاری در بستر Cisco Packet Tracer.",
                "فصل سوم: راه‌اندازی سرویس‌های ویندوز سرور شامل DHCP، DNS، Active Directory و فایل سرور اشتراکی."
            )
        ),
        Textbook(
            "تجارت الکترونیک و امنیت شبکه",
            "دوازدهم کامپیوتر",
            listOf(
                "فصل اول: کسب‌وکارهای نوین اینترنتی، درگاه‌های پرداخت، روش‌های بازاریابی دیجیتال و بهینه‌سازی موتور جستجو (SEO).",
                "فصل دوم: مفاهیم پایه‌ای امنیت داده، رمزنگاری متقارن و نامتقارن، پروتکل‌های HTTPS و فایروال‌های سخت‌افزاری.",
                "فصل سوم: پیکربندی و ایمن‌سازی وب‌سرورها در برابر حملات شایع پایگاه داده SQL Injection."
            )
        ),
        Textbook(
            "سلامت و بهداشت عمومی",
            "دوازدهم کلیه رشته‌ها",
            listOf(
                "فصل اول: بهداشت فردی، الگوهای صحیح خواب، ارگونومی نشستن پشت سیستم‌های رایانه‌ای کارگاه مدرسه.",
                "فصل دوم: پیشگیری از بیماری‌های واگیردار و غیرواگیر، نقش واکسیناسیون همگانی و الگوهای تغذیه سالم سالمندان.",
                "فصل سوم: سلامت روان، مدیریت استرس شب‌های امتحانات کنکور و ارتقای بهداشت روانی جمعی."
            )
        ),
        Textbook(
            "مدیریت تولید و کارآفرینی",
            "دوازدهم فنی و حرفه‌ای",
            listOf(
                "فصل اول: طراحی بوم کسب‌وکار (Canvas)، ایده‌یابی نوآورانه، سنجش نیازهای بازار کار منطقه‌ای.",
                "فصل دوم: برنامه‌ریزی تولید، تامین زنجیره کالا و مدیریت هزینه‌های ثابت و متغیر کارگاه‌های صنعتی.",
                "فصل سوم: ثبت برند تجاری، روش‌های اخذ جواز کسب و فرآیندهای مالی بیمه تامین اجتماعی کارکنان."
            )
        )
    )

    val currentBooks = when (selectedGradeIdx) {
        0 -> grade10Books
        1 -> grade11Books
        else -> grade12Books
    }

    var readingBook by remember { mutableStateOf<Textbook?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        RtlText(
            text = "کتابخانه دیجیتال هنرستان",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = if (isDark) BrightWhite else Color(0xFF1E0A28)
        )
        RtlText(
            text = "نسخه کامل کتاب‌های درسی و کارگاهی برای دانلود و مطالعه سریع بدون نیاز به اینترنت:",
            style = MaterialTheme.typography.bodySmall,
            color = if (isDark) TextSecondary else Color(0xFF5A526E),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Grade Level Switcher Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            grades.forEachIndexed { idx, label ->
                val selected = selectedGradeIdx == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            if (selected) (if (isDark) NeonPink else Color(0xFF9D4EDD))
                            else (if (isDark) CardBg else Color.White)
                        )
                        .clickable { selectedGradeIdx = idx }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (selected) Color.White else (if (isDark) TextSecondary else Color(0xFF1E0A28)),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Books Grid
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(currentBooks) { book ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(2.dp, shape = RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = if (isDark) CardBg else Color.White),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, (if (isDark) Color.White else Color.Black).copy(alpha = 0.05f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Beautiful mini cover
                        Box(
                            modifier = Modifier
                                .size(70.dp, 100.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            if (selectedGradeIdx == 0) Color(0xFFBD34FE) else if (selectedGradeIdx == 1) Color(0xFFE11D48) else Color(0xFFFBBF24),
                                            Color(0xFF3C096C)
                                        )
                                    )
                                )
                                .padding(8.dp),
                            contentAlignment = Alignment.BottomEnd
                        ) {
                            Text(
                                text = "PDF",
                                color = Color.White.copy(alpha = 0.8f),
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.End
                        ) {
                            RtlText(
                                text = book.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) BrightWhite else Color(0xFF1E0A28)
                            )
                            RtlText(
                                text = book.author,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isDark) TextSecondary else Color(0xFF5A526E)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            
                            Button(
                                onClick = { readingBook = book },
                                modifier = Modifier.height(34.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDark) NeonPink else Color(0xFF9D4EDD)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                RtlText(
                                    text = "مطالعه و مرور کتاب 📖",
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (readingBook != null) {
        BookReaderDialog(book = readingBook!!, isDark = isDark, onDismiss = { readingBook = null })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookReaderDialog(book: Textbook, isDark: Boolean, onDismiss: () -> Unit) {
    var currentPageIdx by remember { mutableIntStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxSize()
            .background(if (isDark) DarkBg else MaterialTheme.colorScheme.background),
        content = {
            Scaffold(
                topBar = {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = book.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) BrightWhite else Color(0xFF1E0A28)
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = if (isDark) BrightWhite else Color(0xFF1E0A28))
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = if (isDark) CardBg else Color(0xFFF1E6F7)
                        )
                    )
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Header Status
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "فصل ${currentPageIdx + 1}",
                            color = if (isDark) NeonPink else Color(0xFF9D4EDD),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "صفحه ${currentPageIdx + 1} از ${book.pages.size}",
                            color = if (isDark) TextSecondary else Color(0xFF5A526E),
                            fontSize = 14.sp
                        )
                    }

                    // Reading Viewport
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(vertical = 16.dp)
                            .shadow(4.dp, shape = RoundedCornerShape(20.dp)),
                        colors = CardDefaults.cardColors(containerColor = if (isDark) CardBg else Color.White),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, (if (isDark) NeonPink else Color(0xFF9D4EDD)).copy(alpha = 0.15f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.TopEnd
                        ) {
                            AnimatedContent(
                                targetState = currentPageIdx,
                                transitionSpec = {
                                    fadeIn(animationSpec = tween(300)) + slideInVertically(animationSpec = tween(300)) { if (targetState > initialState) it else -it } togetherWith
                                    fadeOut(animationSpec = tween(300)) + slideOutVertically(animationSpec = tween(300)) { if (targetState > initialState) -it else it }
                                },
                                label = "page_flip"
                            ) { pageIndex ->
                                Column(modifier = Modifier.fillMaxSize()) {
                                    RtlText(
                                        text = book.pages[pageIndex],
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = if (isDark) BrightWhite else Color(0xFF1E0A28),
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Right
                                    )
                                    Spacer(modifier = Modifier.height(24.dp))
                                    RtlText(
                                        text = "توجه: این متن شبیه‌سازی نسخه چاپی کتاب است و برای تمرین تئوری و یادگیری سرفصل‌های کارگاهی در هنرستان پاپلی طراحی شده است.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Gray,
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Right
                                    )
                                }
                            }
                        }
                    }

                    // Navigation buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Button(
                            onClick = {
                                if (currentPageIdx > 0) {
                                    currentPageIdx--
                                }
                            },
                            enabled = currentPageIdx > 0,
                            modifier = Modifier.weight(1f).height(48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDark) CardBg else Color(0xFFF1E6F7),
                                contentColor = if (isDark) BrightWhite else Color(0xFF1E0A28)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("صفحه قبل ⬅", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                if (currentPageIdx < book.pages.size - 1) {
                                    currentPageIdx++
                                }
                            },
                            enabled = currentPageIdx < book.pages.size - 1,
                            modifier = Modifier.weight(1f).height(48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDark) NeonPink else Color(0xFF9D4EDD)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("صفحه بعد ➡", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    )
}

// ---------------- MESSENGER COMPONENT (USED BY ALL) ----------------
@Composable
fun MessengerTab(
    messages: List<MessageEntity>,
    currentUserId: String,
    recipients: List<UserEntity>,
    onSendMessage: (String, String, String) -> Unit
) {
    var selectedUser by remember { mutableStateOf<UserEntity?>(null) }
    var chatText by remember { mutableStateOf("") }

    if (selectedUser == null) {
        // Conversation List Screen
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            RtlText(
                text = "ارتباط مستقیم و صندوق پیام‌ها",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            RtlText(
                text = "مخاطب خود را برای شروع یا ادامه گفتگو انتخاب کنید:",
                style = MaterialTheme.typography.bodySmall,
                color = Color.LightGray,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(recipients) { recipient ->
                    val lastMsg = messages.filter {
                        (it.senderId == recipient.id && it.receiverId == currentUserId) ||
                        (it.senderId == currentUserId && it.receiverId == recipient.id) ||
                        (it.receiverId == "ALL_STUDENTS" && recipient.id == "admin") ||
                        (it.receiverId == "ALL_TEACHERS" && recipient.id == "admin")
                    }.lastOrNull()

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable { selectedUser = recipient },
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = null,
                                tint = Color(0xFF06B6D4)
                            )

                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                RtlText(
                                    text = recipient.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                RtlText(
                                    text = when (recipient.role) {
                                        "ADMIN" -> "مدیریت مدرسه"
                                        "TEACHER" -> "هنرآموز رشته ${recipient.major}"
                                        else -> "هنرجو پایه ${recipient.gradeLevel}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.LightGray
                                )
                                if (lastMsg != null) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    RtlText(
                                        text = lastMsg.content,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Gray,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        // Conversational Chat Log
        val activeRecipient = selectedUser!!
        val chatLogs = messages.filter {
            (it.senderId == activeRecipient.id && it.receiverId == currentUserId) ||
            (it.senderId == currentUserId && it.receiverId == activeRecipient.id) ||
            (activeRecipient.id == "admin" && (it.receiverId == "ALL_STUDENTS" || it.receiverId == "ALL_TEACHERS"))
        }

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Chat Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E293B))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { selectedUser = null }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Return", tint = Color.White)
                }

                RtlText(
                    text = activeRecipient.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            // Message Bubble list
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                reverseLayout = false
            ) {
                items(chatLogs) { msg ->
                    val isMine = msg.senderId == currentUserId
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        contentAlignment = if (isMine) Alignment.CenterStart else Alignment.CenterEnd
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isMine) Color(0xFF0369A1) else Color(0xFF334155)
                            ),
                            shape = RoundedCornerShape(
                                topStart = 12.dp,
                                topEnd = 12.dp,
                                bottomStart = if (isMine) 0.dp else 12.dp,
                                bottomEnd = if (isMine) 12.dp else 0.dp
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                RtlText(
                                    text = msg.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                RtlText(
                                    text = if (isMine) "فرستاده شده" else msg.senderName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.LightGray
                                )
                            }
                        }
                    }
                }
            }

            // Input Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E293B))
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        if (chatText.isNotBlank()) {
                            onSendMessage(activeRecipient.id, activeRecipient.name, chatText)
                            chatText = ""
                        }
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFF06B6D4))
                        .size(44.dp)
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                }

                Spacer(modifier = Modifier.width(8.dp))

                TextField(
                    value = chatText,
                    onValueChange = { chatText = it },
                    placeholder = { RtlText("پیام خود را بنویسید...", color = Color.Gray) },
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF0F172A),
                        unfocusedContainerColor = Color(0xFF0F172A),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    singleLine = true
                )
            }
        }
    }
}

// ---------------- STUDENT SUBMIT SUGGESTIONS TAB ----------------
@Composable
fun SuggestionTab(
    isDark: Boolean,
    onSubmit: (String, String, Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var isAnonymous by remember { mutableStateOf(true) }
    var submittedSuccess by remember { mutableStateOf(false) }

    val primaryColor = if (isDark) NeonPink else Color(0xFF9D4EDD)
    val textColor = if (isDark) BrightWhite else Color(0xFF1E0A28)
    val labelColor = if (isDark) Color.LightGray else Color(0xFF5A526E)
    val cardBg = if (isDark) CardBg else Color.White

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        RtlText(
            text = "صندوق انتقادات و پیشنهادات",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
        RtlText(
            text = "نظرات سازنده شما به رشد کیفی هنرستان پاپلی کمک شایانی خواهد کرد. می‌توانید نظرات را به صورت ناشناس ارسال کنید.",
            style = MaterialTheme.typography.bodySmall,
            color = labelColor,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (submittedSuccess) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF1E293B) else Color(0xFFECFDF5)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    RtlText(
                        text = "پیام شما با موفقیت ثبت شد و به اطلاع مدیریت خواهد رسید. تشکر از همکاری شما.",
                        color = if (isDark) BrightWhite else Color(0xFF065F46),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { submittedSuccess = false },
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
                    ) {
                        Text("ارسال پیام جدید", color = Color.White)
                    }
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth().shadow(4.dp, shape = RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { RtlText("موضوع پیشنهاد/انتقاد", color = labelColor) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryColor,
                            unfocusedBorderColor = if (isDark) Color.DarkGray else Color.LightGray,
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        label = { RtlText("متن پیام شما", color = labelColor) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryColor,
                            unfocusedBorderColor = if (isDark) Color.DarkGray else Color.LightGray,
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor
                        ),
                        maxLines = 5
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RtlText("ارسال پیام به شیوه ناشناس (بدون درج اسم)", color = labelColor, style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.width(8.dp))
                        Checkbox(
                            checked = isAnonymous,
                            onCheckedChange = { isAnonymous = it },
                            colors = CheckboxDefaults.colors(checkedColor = primaryColor)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (title.isNotBlank() && content.isNotBlank()) {
                                onSubmit(title, content, isAnonymous)
                                title = ""
                                content = ""
                                submittedSuccess = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
                    ) {
                        Text("ثبت و ارسال به مدیریت", color = Color.White)
                    }
                }
            }
        }
    }
}

// ---------------- TEACHER DASHBOARD ----------------
@Composable
fun TeacherDashboard(viewModel: SchoolViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val students by viewModel.students.collectAsState()
    val allGrades by viewModel.allGrades.collectAsState()
    val messages by viewModel.userMessages.collectAsState()
    val isDarkTheme by viewModel.isDarkMode.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val teacher = currentUser ?: return

    val tabs = listOf("ثبت نمرات", "پیام‌رسان")

    Scaffold(
        topBar = {
            SchoolHeader(
                userName = teacher.name,
                roleTitle = "هنرآموز رشته ${teacher.major}",
                isDark = isDarkTheme,
                onToggleTheme = { viewModel.toggleTheme() },
                onLogout = { viewModel.logout() }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF0F172A)) {
                tabs.forEachIndexed { index, title ->
                    val selected = selectedTab == index
                    val icon = if (index == 0) Icons.Default.Edit else Icons.Default.Email
                    NavigationBarItem(
                        selected = selected,
                        onClick = { selectedTab = index },
                        icon = { Icon(icon, contentDescription = title) },
                        label = { Text(title, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = Color(0xFF06B6D4),
                            unselectedIconColor = Color.LightGray,
                            unselectedTextColor = Color.LightGray,
                            indicatorColor = Color(0xFF06B6D4).copy(alpha = 0.5f)
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFF0F172A))
        ) {
            when (selectedTab) {
                0 -> TeacherGradesTab(
                    students = students.filter { it.major == teacher.major || teacher.major == "عمومی" },
                    allGrades = allGrades.filter { it.addedByTeacherId == teacher.id },
                    onAddGrade = { studentId, studentName, subject, score, term ->
                        viewModel.addGrade(studentId, studentName, subject, score, term)
                    },
                    onDeleteGrade = { viewModel.deleteGrade(it) }
                )
                1 -> {
                    // Chat with admin or students
                    val allUsers by viewModel.allUsers.collectAsState()
                    val recipients = allUsers.filter { it.id != teacher.id }
                    MessengerTab(
                        messages = messages,
                        currentUserId = teacher.id,
                        recipients = recipients,
                        onSendMessage = { receiverId, name, text -> viewModel.sendMessage(receiverId, name, text) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherGradesTab(
    students: List<UserEntity>,
    allGrades: List<GradeEntity>,
    onAddGrade: (String, String, String, Double, String) -> Unit,
    onDeleteGrade: (Int) -> Unit
) {
    var selectedStudent by remember { mutableStateOf<UserEntity?>(null) }
    var selectedSubject by remember { mutableStateOf("") }
    var scoreInput by remember { mutableStateOf("") }
    var selectedTerm by remember { mutableStateOf("مستمر اول") }
    var studentDropdownExpanded by remember { mutableStateOf(false) }
    var termDropdownExpanded by remember { mutableStateOf(false) }

    val terms = listOf("مستمر اول", "نوبت اول", "مستمر دوم", "نوبت دوم")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        RtlText(
            text = "میز ثبت نمرات هنرجویان",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.End
            ) {
                RtlText("فرم ثبت نمره جدید:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(12.dp))

                // Student Selector
                RtlText("انتخاب هنرجو", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { studentDropdownExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, Color.Gray)
                    ) {
                        Text(
                            text = selectedStudent?.name ?: "هنرجویی انتخاب نشده است",
                            color = if (selectedStudent != null) Color.White else Color.Gray,
                            textAlign = TextAlign.Right
                        )
                    }
                    DropdownMenu(
                        expanded = studentDropdownExpanded,
                        onDismissRequest = { studentDropdownExpanded = false },
                        modifier = Modifier.fillMaxWidth(0.85f).background(Color(0xFF1E293B))
                    ) {
                        students.forEach { st ->
                            DropdownMenuItem(
                                text = { Text(text = "${st.name} (پایه ${st.gradeLevel})", color = Color.White) },
                                onClick = {
                                    selectedStudent = st
                                    studentDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Subject Input
                OutlinedTextField(
                    value = selectedSubject,
                    onValueChange = { selectedSubject = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { RtlText("نام درس / کارگاه", color = Color.LightGray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF06B6D4),
                        unfocusedBorderColor = Color.Gray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Score Input
                OutlinedTextField(
                    value = scoreInput,
                    onValueChange = { scoreInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { RtlText("نمره هنرجو (از ۲۰ الی ۰)", color = Color.LightGray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF06B6D4),
                        unfocusedBorderColor = Color.Gray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Term Selector
                RtlText("نوبت ارزشیابی", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { termDropdownExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, Color.Gray)
                    ) {
                        Text(text = selectedTerm, color = Color.White)
                    }
                    DropdownMenu(
                        expanded = termDropdownExpanded,
                        onDismissRequest = { termDropdownExpanded = false },
                        modifier = Modifier.background(Color(0xFF1E293B))
                    ) {
                        terms.forEach { t ->
                            DropdownMenuItem(
                                text = { Text(text = t, color = Color.White) },
                                onClick = {
                                    selectedTerm = t
                                    termDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val score = scoreInput.toDoubleOrNull()
                        val studentObj = selectedStudent
                        if (studentObj != null && selectedSubject.isNotBlank() && score != null && score in 0.0..20.0) {
                            onAddGrade(studentObj.id, studentObj.name, selectedSubject, score, selectedTerm)
                            // Clear inputs
                            scoreInput = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06B6D4))
                ) {
                    Text("ثبت نمره نهایی", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        RtlText(
            text = "لیست نمراتی که ثبت کرده‌اید:",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (allGrades.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                contentAlignment = Alignment.Center
            ) {
                RtlText("تاکنون هیچ نمره‌ای ثبت نکرده‌اید.", color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            allGrades.forEach { gr ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B).copy(alpha = 0.8f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { onDeleteGrade(gr.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            RtlText(
                                text = "${gr.studentName}: ${gr.score}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            RtlText(
                                text = "${gr.subjectName} • ${gr.term}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.LightGray
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------------- SCHOOL ADMIN DASHBOARD ----------------
@Composable
fun AdminDashboard(viewModel: SchoolViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()
    val suggestions by viewModel.allSuggestions.collectAsState()
    val messages by viewModel.userMessages.collectAsState()
    val schedules by viewModel.allSchedules.collectAsState()
    val isDarkTheme by viewModel.isDarkMode.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val admin = currentUser ?: return

    val tabs = listOf("مدیریت کاربران", "صندوق پیشنهادات", "برنامه هفتگی", "اعلانات سراسری")

    Scaffold(
        topBar = {
            SchoolHeader(
                userName = admin.name,
                roleTitle = "مدیریت کل هنرستان",
                isDark = isDarkTheme,
                onToggleTheme = { viewModel.toggleTheme() },
                onLogout = { viewModel.logout() }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF0F172A)) {
                tabs.forEachIndexed { index, title ->
                    val selected = selectedTab == index
                    val icon = when (index) {
                        0 -> Icons.Default.Person
                        1 -> Icons.Default.Email
                        2 -> Icons.Default.DateRange
                        else -> Icons.Default.Info
                    }
                    NavigationBarItem(
                        selected = selected,
                        onClick = { selectedTab = index },
                        icon = { Icon(icon, contentDescription = title) },
                        label = { Text(title, fontSize = 9.sp, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = Color(0xFF06B6D4),
                            unselectedIconColor = Color.LightGray,
                            unselectedTextColor = Color.LightGray,
                            indicatorColor = Color(0xFF06B6D4).copy(alpha = 0.5f)
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFF0F172A))
        ) {
            when (selectedTab) {
                0 -> AdminUsersTab(
                    users = allUsers,
                    onAddUser = { viewModel.registerUser(it) },
                    onDeleteUser = { viewModel.removeUser(it) }
                )
                1 -> AdminSuggestionsTab(
                    suggestions = suggestions,
                    onDelete = { viewModel.deleteSuggestion(it) }
                )
                2 -> AdminScheduleTab(
                    schedules = schedules,
                    onDeleteSchedule = { viewModel.deleteSchedule(it) },
                    onAddSchedule = { viewModel.addSchedule(it) }
                )
                3 -> AdminBroadcastTab(
                    messages = messages,
                    onBroadcast = { target, text ->
                        // Broadcast targets: "ALL_STUDENTS", "ALL_TEACHERS", "ALL"
                        viewModel.sendMessage(target, "بخشنامه / اعلان مدیریت", text)
                    }
                )
            }
        }
    }
}

@Composable
fun AdminUsersTab(
    users: List<UserEntity>,
    onAddUser: (UserEntity) -> Unit,
    onDeleteUser: (String) -> Unit
) {
    var userId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("STUDENT") }
    var major by remember { mutableStateOf("کامپیوتر") }
    var gradeLevel by remember { mutableStateOf("دهم") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        RtlText("ثبت نام و مدیریت کاربران", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(12.dp))

        // Create user form
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.End
            ) {
                RtlText("ثبت کاربر جدید (هنرجو یا هنرآموز):", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = userId,
                    onValueChange = { userId = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { RtlText("شماره کاربری (نام کاربری ورود)", color = Color.LightGray) },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { RtlText("نام و نام خانوادگی", color = Color.LightGray) },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { RtlText("رمز عبور ورود", color = Color.LightGray) },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Role Row Selector
                RtlText("نقش کاربری:", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RtlText("معلم (هنرآموز)", color = Color.White, style = MaterialTheme.typography.bodySmall)
                    RadioButton(
                        selected = role == "TEACHER",
                        onClick = { role = "TEACHER" },
                        colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF06B6D4))
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    RtlText("دانش‌آموز (هنرجو)", color = Color.White, style = MaterialTheme.typography.bodySmall)
                    RadioButton(
                        selected = role == "STUDENT",
                        onClick = { role = "STUDENT" },
                        colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF06B6D4))
                    )
                }

                if (role == "STUDENT") {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = gradeLevel,
                        onValueChange = { gradeLevel = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { RtlText("پایه تحصیلی (دهم، یازدهم...)", color = Color.LightGray) },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = major,
                    onValueChange = { major = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { RtlText("رشته تحصیلی (کامپیوتر، حسابداری...)", color = Color.LightGray) },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (userId.isNotBlank() && name.isNotBlank() && password.isNotBlank()) {
                            onAddUser(
                                UserEntity(
                                    id = userId.trim(),
                                    name = name,
                                    role = role,
                                    password = password,
                                    major = major,
                                    gradeLevel = if (role == "STUDENT") gradeLevel else ""
                                )
                            )
                            userId = ""
                            password = ""
                            name = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06B6D4))
                ) {
                    Text("ثبت و ذخیره در سیستم", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Users listing
        RtlText("لیست کل کاربران هنرستان:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(8.dp))

        users.forEach { usr ->
            if (usr.id != "admin") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B).copy(alpha = 0.8f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { onDeleteUser(usr.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            RtlText(text = usr.name, style = MaterialTheme.typography.bodyLarge, color = Color.White, fontWeight = FontWeight.Bold)
                            Row {
                                RtlText(text = "شناسه: ${usr.id}", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                                RtlText(text = " • نقش: " + if (usr.role == "STUDENT") "هنرجو" else "هنرآموز", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                                if (usr.major.isNotBlank()) {
                                    RtlText(text = " • رشته: ${usr.major}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF06B6D4))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminSuggestionsTab(
    suggestions: List<SuggestionEntity>,
    onDelete: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        RtlText("صندوق صندوق انتقادات و پیشنهادات واصله", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
        RtlText("پیام‌های ثبت شده توسط هنرجویان، اولیاء یا همکاران هنرستان:", style = MaterialTheme.typography.bodySmall, color = Color.LightGray, modifier = Modifier.padding(bottom = 12.dp))

        if (suggestions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                RtlText("صندوق پیشنهادات در حال حاضر خالی است.", color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            suggestions.forEach { sug ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { onDelete(sug.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Archive", tint = Color.Red)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                RtlText(text = sug.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                                RtlText(text = "فرستنده: ${sug.senderName}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF06B6D4))
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        RtlText(
                            text = sug.content,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.LightGray,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminScheduleTab(
    schedules: List<ScheduleEntity>,
    onAddSchedule: (ScheduleEntity) -> Unit,
    onDeleteSchedule: (Int) -> Unit
) {
    var major by remember { mutableStateOf("") }
    var gradeLevel by remember { mutableStateOf("") }
    var dayOfWeek by remember { mutableStateOf("شنبه") }
    var timeSlot by remember { mutableStateOf("") }
    var subjectName by remember { mutableStateOf("") }
    var teacherName by remember { mutableStateOf("") }

    val days = listOf("شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنج‌شنبه")
    var dayMenuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        RtlText("مدیریت برنامه هفتگی کلاسی", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(12.dp))

        // Save Schedule Form
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.End
            ) {
                RtlText("افزودن زنگ کلاسی جدید:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = major,
                    onValueChange = { major = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { RtlText("رشته تحصیلی (مثال: کامپیوتر)", color = Color.LightGray) },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = gradeLevel,
                    onValueChange = { gradeLevel = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { RtlText("پایه تحصیلی (مثال: دهم)", color = Color.LightGray) },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )

                Spacer(modifier = Modifier.height(8.dp))

                RtlText("روز هفته:", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { dayMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, Color.Gray)
                    ) {
                        Text(text = dayOfWeek, color = Color.White)
                    }
                    DropdownMenu(
                        expanded = dayMenuExpanded,
                        onDismissRequest = { dayMenuExpanded = false },
                        modifier = Modifier.background(Color(0xFF1E293B))
                    ) {
                        days.forEach { d ->
                            DropdownMenuItem(
                                text = { Text(text = d, color = Color.White) },
                                onClick = {
                                    dayOfWeek = d
                                    dayMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = timeSlot,
                    onValueChange = { timeSlot = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { RtlText("ساعت کلاسی (مثال: 08:00 - 09:30)", color = Color.LightGray) },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = subjectName,
                    onValueChange = { subjectName = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { RtlText("نام درس نهایی", color = Color.LightGray) },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = teacherName,
                    onValueChange = { teacherName = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { RtlText("نام هنرآموز / دبیر مربوطه", color = Color.LightGray) },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (major.isNotBlank() && gradeLevel.isNotBlank() && timeSlot.isNotBlank() && subjectName.isNotBlank() && teacherName.isNotBlank()) {
                            onAddSchedule(
                                ScheduleEntity(
                                    major = major,
                                    gradeLevel = gradeLevel,
                                    dayOfWeek = dayOfWeek,
                                    timeSlot = timeSlot,
                                    subjectName = subjectName,
                                    teacherName = teacherName
                                )
                            )
                            major = ""
                            gradeLevel = ""
                            timeSlot = ""
                            subjectName = ""
                            teacherName = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06B6D4))
                ) {
                    Text("ثبت در جدول هفتگی", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        RtlText("جدول کل زنگ‌های هفتگی ثبت‌شده:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(8.dp))

        schedules.forEach { s ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B).copy(alpha = 0.8f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { onDeleteSchedule(s.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        RtlText(
                            text = "${s.subjectName} (${s.major} - ${s.gradeLevel})",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        RtlText(
                            text = "${s.dayOfWeek} • ${s.timeSlot} • هنرآموز: ${s.teacherName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.LightGray
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminBroadcastTab(
    messages: List<MessageEntity>,
    onBroadcast: (String, String) -> Unit
) {
    var text by remember { mutableStateOf("") }
    var selectedTarget by remember { mutableStateOf("ALL_STUDENTS") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        RtlText("فرستنده اعلانات سراسری و بخشنامه", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.End
            ) {
                RtlText("ارسال پیام همگانی به اعضای هنرستان", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(12.dp))

                RtlText("جامعه هدف دریافت‌کننده:", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RtlText("کل همکاران (هنرآموزان)", color = Color.White, style = MaterialTheme.typography.bodySmall)
                    RadioButton(
                        selected = selectedTarget == "ALL_TEACHERS",
                        onClick = { selectedTarget = "ALL_TEACHERS" },
                        colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF06B6D4))
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    RtlText("کل هنرجویان (دانش‌آموزان)", color = Color.White, style = MaterialTheme.typography.bodySmall)
                    RadioButton(
                        selected = selectedTarget == "ALL_STUDENTS",
                        onClick = { selectedTarget = "ALL_STUDENTS" },
                        colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF06B6D4))
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    label = { RtlText("متن بخشنامه / پیام اطلاع رسانی", color = Color.LightGray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF06B6D4),
                        unfocusedBorderColor = Color.Gray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    maxLines = 5
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (text.isNotBlank()) {
                            onBroadcast(selectedTarget, text)
                            text = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06B6D4))
                ) {
                    Text("انتشار و ارسال اعلان", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        RtlText("آرشیو اعلانات و بخشنامه‌های صادر شده:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(8.dp))

        val broadcasts = messages.filter { it.receiverId in listOf("ALL_STUDENTS", "ALL_TEACHERS", "ALL") }

        if (broadcasts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                contentAlignment = Alignment.Center
            ) {
                RtlText("هیچ اعلانی در آرشیو ثبت نشده است.", color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            broadcasts.forEach { msg ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B).copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RtlText(
                                text = "مخاطب: " + if (msg.receiverId == "ALL_STUDENTS") "کل هنرجویان" else "کل هنرآموزان",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF06B6D4)
                            )
                            RtlText(text = msg.senderName, style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        RtlText(text = msg.content, style = MaterialTheme.typography.bodyMedium, color = Color.White, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}
