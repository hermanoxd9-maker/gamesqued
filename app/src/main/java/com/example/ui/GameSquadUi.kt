package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.theme.*

@Composable
fun GameSquadApp(viewModel: GameSquadViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = CyberBlack
    ) {
        Crossfade(targetState = currentScreen, label = "screen_navigation") { screen ->
            when (screen) {
                "splash" -> SplashScreen()
                "auth_login" -> AuthLoginScreen(viewModel)
                "auth_signup" -> AuthSignupScreen(viewModel)
                "main_dashboard" -> MainDashboard(viewModel)
                else -> SplashScreen()
            }
        }
    }
}

// --- BEAUTIFUL HERO AVATAR DISPLAY ---
@Composable
fun GamerAvatar(
    avatarName: String,
    modifier: Modifier = Modifier,
    size: Int = 40,
    isSpeaking: Boolean = false,
    showOnlineStatus: Boolean = false,
    status: String = "Online"
) {
    val avatarBg = when (avatarName) {
        "avatar_1" -> Color(0xFFE91E63) // Pinkish
        "avatar_2" -> Color(0xFF4CAF50) // Soccer Green
        "avatar_3" -> Color(0xFF2196F3) // Neon Blue
        "avatar_4" -> Color(0xFFFFEB3B) // Yellow
        "avatar_5" -> Color(0xFF9C27B0) // Purple
        "avatar_bot" -> CyberMagenta       // SquadBot Glowing Purple
        else -> Color(0xFF757575)       // default Gray
    }

    val initials = when (avatarName) {
        "avatar_1" -> "AP"
        "avatar_2" -> "SP"
        "avatar_3" -> "HG"
        "avatar_4" -> "PA"
        "avatar_5" -> "FQ"
        "avatar_bot" -> "🤖"
        else -> "G"
    }

    // Glowing rim for speaking users
    val speakingOffset by rememberInfiniteTransition(label = "").animateFloat(
        initialValue = 1f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = ""
    )

    Box(
        modifier = modifier
            .size(size.dp)
            .then(
                if (isSpeaking) {
                    Modifier.border(
                        width = (2 * speakingOffset).dp,
                        color = NeonGreen,
                        shape = CircleShape
                    )
                } else if (avatarName == "avatar_bot") {
                    Modifier.border(
                        width = 1.5.dp,
                        color = NeonCyan,
                        shape = CircleShape
                    )
                } else {
                    Modifier
                }
            )
            .clip(CircleShape)
            .background(avatarBg),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            color = if (avatarName == "avatar_4") Color.Black else Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = (size * 0.42f).sp,
            fontFamily = FontFamily.Monospace
        )

        if (showOnlineStatus) {
            val statusColor = when {
                status.startsWith("Online") -> NeonGreen
                status.startsWith("In Game") -> NeonCyan
                status.startsWith("Away") -> Color.Yellow
                else -> MutedGray
            }
            Box(
                modifier = Modifier
                    .size((size * 0.3f).dp)
                    .align(Alignment.BottomEnd)
                    .background(statusColor, CircleShape)
                    .border(1.5.dp, CyberBlack, CircleShape)
            )
        }
    }
}

// --- SPLASH SCREEN ---
@Composable
fun SplashScreen() {
    val infiniteTransition = rememberInfiniteTransition(label = "")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(CyberBlack, NeutralDark)
                )
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Neon GameSquad Shield Icon
        Box(
            modifier = Modifier
                .size(130.dp)
                .background(Color.Transparent, CircleShape)
                .border(2.dp, NeonCyan, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.SportsEsports,
                contentDescription = "GameSquad Logo",
                tint = NeonCyan,
                modifier = Modifier
                    .size(72.dp)
                    .animateContentSize()
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "GAME_SQUAD",
            color = Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.SansSerif,
            letterSpacing = 4.sp,
            modifier = Modifier.testTag("splash_title")
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "READY FOR MATCHMAKING...",
            color = NeonGreen,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 2.sp
        )
    }
}

// --- AUTH: LOGIN SCREEN ---
@Composable
fun AuthLoginScreen(viewModel: GameSquadViewModel) {
    var email by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .navigationBarsPadding()
            .statusBarsPadding(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.SportsEsports,
            contentDescription = null,
            tint = NeonCyan,
            modifier = Modifier.size(64.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "SQUAD UP",
            color = SoftWhite,
            fontSize = 28.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 2.sp
        )

        Text(
            text = "Sign in to connect with your team",
            color = MutedGray,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DarkBorder, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = CardDark)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; errorMessage = null },
                    label = { Text("Email Address", color = MutedGray) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = SoftWhite,
                        unfocusedTextColor = SoftWhite,
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = DarkBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("email_input"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it; errorMessage = null },
                    label = { Text("Username", color = MutedGray) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = SoftWhite,
                        unfocusedTextColor = SoftWhite,
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = DarkBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("username_input")
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = errorMessage!!,
                        color = Color.Red,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        viewModel.login(email, username) { success, error ->
                            if (!success) errorMessage = error
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("login_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCyan,
                        contentColor = CyberBlack
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "ENTER CHANNELS",
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        TextButton(
            onClick = { viewModel.navigateTo("auth_signup") },
            modifier = Modifier.testTag("goto_signup")
        ) {
            Text(
                text = "New platform rider? Sign up now!",
                color = NeonCyan,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// --- AUTH: SIGN UP SCREEN ---
@Composable
fun AuthSignupScreen(viewModel: GameSquadViewModel) {
    var email by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var favoritePlatform by remember { mutableStateOf("PC") } // PC, PS, Xbox, Mobile
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val platforms = listOf("PC", "PS", "Xbox", "Mobile")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .navigationBarsPadding()
            .statusBarsPadding(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "CREATE ACCOUNT",
            color = SoftWhite,
            fontSize = 26.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 2.sp
        )

        Text(
            text = "Design your GameSquad profiles",
            color = MutedGray,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DarkBorder, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = CardDark)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; errorMessage = null },
                    label = { Text("Email Address", color = MutedGray) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = SoftWhite,
                        unfocusedTextColor = SoftWhite,
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = DarkBorder
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it; errorMessage = null },
                    label = { Text("Choose Username", color = MutedGray) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = SoftWhite,
                        unfocusedTextColor = SoftWhite,
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = DarkBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "FAVORITE PLAYING ECOSYSTEM:",
                    color = SoftWhite,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    platforms.forEach { platform ->
                        val selected = favoritePlatform == platform
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) DarkCyan else Color.Transparent)
                                .border(
                                    width = 1.dp,
                                    color = if (selected) NeonCyan else DarkBorder,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { favoritePlatform = platform }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = platform,
                                color = if (selected) NeonCyan else SoftWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = errorMessage!!,
                        color = Color.Red,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        viewModel.signup(email, username, favoritePlatform) { success, error ->
                            if (!success) errorMessage = error
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("signup_submit_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonGreen,
                        contentColor = CyberBlack
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "START GAMING",
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        TextButton(
            onClick = { viewModel.navigateTo("auth_login") }
        ) {
            Text(
                text = "Already have a squad badge? Sign in",
                color = NeonCyan,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// --- HIGH DENSITY TOP APP BAR ---
@Composable
fun GameSquadTopAppBar(selfUser: com.example.data.User?, onNotificationClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CyberBlack)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // High Glow esports shield
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(NeonCyan, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.SportsEsports,
                    contentDescription = "GameSquad",
                    tint = CyberBlack,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column {
                Text(
                    text = "GameSquad",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp
                )
                val gamerTier = when {
                    selfUser == null -> "Loading badge..."
                    selfUser.level >= 10 -> "Elite Gamer"
                    selfUser.level >= 5 -> "Pro Gamer"
                    else -> "Newbie Gamer"
                }
                Text(
                    text = if (selfUser != null) "$gamerTier • Level ${selfUser.level}" else "",
                    color = NeonGreen,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1E293B).copy(alpha = 0.7f))
                    .clickable { onNotificationClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Notifications",
                    tint = SoftWhite,
                    modifier = Modifier.size(18.dp)
                )
            }

            // High Density Avatar rim indicator
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(CardDark)
                    .border(2.dp, NeonGreen, CircleShape)
                    .padding(2.dp),
                contentAlignment = Alignment.Center
            ) {
                GamerAvatar(
                    avatarName = selfUser?.avatar ?: "avatar_1",
                    size = 32
                )
            }
        }
    }
}

// --- MAIN DASHBOARD (SCAFFOLDED AREA) ---
@Composable
fun MainDashboard(viewModel: GameSquadViewModel) {
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val selfUser by viewModel.selfUser.collectAsStateWithLifecycle()

    // Simulated Voice Overlay at Bottom
    val isInVoice by viewModel.isInSimulatedVoice.collectAsStateWithLifecycle()
    val isMuted by viewModel.isMuted.collectAsStateWithLifecycle()
    val speakingUsers by viewModel.speakingUsers.collectAsStateWithLifecycle()
    val activeVoiceRoomId by viewModel.activeVoiceRoomId.collectAsStateWithLifecycle()
    val allRooms by viewModel.allRooms.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = CyberBlack,
        topBar = {
            GameSquadTopAppBar(selfUser = selfUser)
        },
        bottomBar = {
            Column {
                // Voice Status Bar Overlay
                AnimatedVisibility(
                    visible = isInVoice,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    val activeVoiceRoom = allRooms.firstOrNull { it.id == activeVoiceRoomId }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DarkCyan)
                            .border(width = (0.5).dp, color = NeonCyan)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(NeonGreen, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Connected to Voice: ${activeVoiceRoom?.name ?: "Duo Queue"}",
                                color = SoftWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (speakingUsers.isNotEmpty()) {
                                Text(
                                    text = "Speaking: ${speakingUsers.joinToString(", ")}",
                                    color = NeonGreen,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } else {
                                Text(
                                    text = "Quiet channel...",
                                    color = MutedGray,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        // Mute button
                        IconButton(
                            onClick = { viewModel.toggleMute() }
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                                contentDescription = "Simulated Mute button",
                                tint = if (isMuted) Color.Red else NeonCyan
                            )
                        }

                        // Leave button
                        IconButton(
                            onClick = { viewModel.leaveVoiceChannel() }
                        ) {
                            Icon(
                                imageVector = Icons.Default.CallEnd,
                                contentDescription = "Simulated Disconnect button",
                                tint = Color.Red
                            )
                        }
                    }
                }

                // Interactive Navigation Bottom Bar
                NavigationBar(
                    containerColor = CyberBlack,
                    tonalElevation = 8.dp,
                    modifier = Modifier.navigationBarsPadding()
                ) {
                    NavigationBarItem(
                        selected = activeTab == "channels",
                        onClick = { viewModel.selectTab("channels") },
                        icon = { Icon(Icons.Default.Chat, contentDescription = "Lobby") },
                        label = { Text("Lobbies") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonCyan,
                            unselectedIconColor = MutedGray,
                            selectedTextColor = NeonCyan,
                            unselectedTextColor = MutedGray,
                            indicatorColor = DarkCyan
                        )
                    )

                    NavigationBarItem(
                        selected = activeTab == "lfg",
                        onClick = { viewModel.selectTab("lfg") },
                        icon = { Icon(Icons.Default.GroupAdd, contentDescription = "LFG") },
                        label = { Text("Team LFG") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonCyan,
                            unselectedIconColor = MutedGray,
                            selectedTextColor = NeonCyan,
                            unselectedTextColor = MutedGray,
                            indicatorColor = DarkCyan
                        )
                    )

                    NavigationBarItem(
                        selected = activeTab == "social",
                        onClick = { viewModel.selectTab("social") },
                        icon = { Icon(Icons.Default.People, contentDescription = "Social") },
                        label = { Text("Friends") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonCyan,
                            unselectedIconColor = MutedGray,
                            selectedTextColor = NeonCyan,
                            unselectedTextColor = MutedGray,
                            indicatorColor = DarkCyan
                        )
                    )

                    NavigationBarItem(
                        selected = activeTab == "leaderboard",
                        onClick = { viewModel.selectTab("leaderboard") },
                        icon = { Icon(Icons.Default.EmojiEvents, contentDescription = "Ranks") },
                        label = { Text("Leaderboard") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonGreen,
                            unselectedIconColor = MutedGray,
                            selectedTextColor = NeonGreen,
                            unselectedTextColor = MutedGray,
                            indicatorColor = DarkGreen
                        )
                    )

                    NavigationBarItem(
                        selected = activeTab == "profile",
                        onClick = { viewModel.selectTab("profile") },
                        icon = {
                            GamerAvatar(
                                avatarName = selfUser?.avatar ?: "avatar_1",
                                size = 24
                            )
                        },
                        label = { Text("Profile") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonCyan,
                            unselectedIconColor = MutedGray,
                            selectedTextColor = NeonCyan,
                            unselectedTextColor = MutedGray,
                            indicatorColor = DarkBorder
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(targetState = activeTab, label = "tab_navigation") { tab ->
                when (tab) {
                    "channels" -> ChannelsTab(viewModel)
                    "lfg" -> LfgTab(viewModel)
                    "social" -> SocialTab(viewModel)
                    "leaderboard" -> LeaderboardTab(viewModel)
                    "profile" -> ProfileTab(viewModel)
                    else -> ChannelsTab(viewModel)
                }
            }
        }
    }
}

// --- CHANNELS & TEXT CHAT TAB ---
@Composable
fun ChannelsTab(viewModel: GameSquadViewModel) {
    val rooms by viewModel.allRooms.collectAsStateWithLifecycle()
    val selectedId by viewModel.selectedRoomId.collectAsStateWithLifecycle()
    val messages by viewModel.currentRoomMessages.collectAsStateWithLifecycle()
    val selfUser by viewModel.selfUser.collectAsStateWithLifecycle()
    val isAiTyping by viewModel.isAiTyping.collectAsStateWithLifecycle()

    var chatText by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current
    val listState = rememberLazyListState()

    // Auto scroll chat to bottom when lists change
    LaunchedEffect(messages.size, isAiTyping) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Row(modifier = Modifier.fillMaxSize()) {
        // Rooms Sidebar Drawer (Simulating Discord Server channels panel layout)
        Column(
            modifier = Modifier
                .width(135.dp)
                .fillMaxHeight()
                .background(NeutralDark)
                .border(width = 0.5.dp, color = DarkBorder)
                .padding(top = 12.dp)
        ) {
            Text(
                text = "GAMESQUAD",
                color = MutedGray,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )

            HorizontalDivider(color = DarkBorder, modifier = Modifier.padding(bottom = 8.dp))

            // Scrollable List of Rooms grouped by design
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Text lobbies
                item {
                    Text(
                        text = "💬 TEXT LOBBIES",
                        color = MutedGray,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                items(rooms.filter { !it.isVoiceEnabled }) { room ->
                    val selected = room.id == selectedId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (selected) DarkCyan else Color.Transparent)
                            .clickable { viewModel.selectRoom(room.id) }
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "#",
                            color = if (selected) NeonCyan else MutedGray,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = room.name,
                            color = if (selected) SoftWhite else MutedGray,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }

                // Voice Channels
                item {
                    Text(
                        text = "🔊 VOICE CHANNELS",
                        color = MutedGray,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                items(rooms.filter { it.isVoiceEnabled }) { room ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { viewModel.joinVoiceChannel(room.id) }
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = null,
                            tint = NeonGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = room.name,
                                color = SoftWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (room.activeVoiceMembersCount > 0) {
                                Text(
                                    text = "👥 Active: ${room.activeVoiceMembersCount}",
                                    color = NeonGreen,
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Active Chat Space
        val activeRoom = rooms.firstOrNull { it.id == selectedId }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(topStart = 24.dp))
                .background(DetailPanelDark)
                .border(width = 0.5.dp, color = DarkBorder, shape = RoundedCornerShape(topStart = 24.dp))
                .padding(14.dp)
        ) {
            // Channel Header bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "# " + (activeRoom?.name ?: "general-lobby"),
                    color = SoftWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                if (activeRoom != null) {
                    Box(
                        modifier = Modifier
                            .background(DarkCyan, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = activeRoom.category.uppercase(),
                            color = NeonCyan,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            HorizontalDivider(color = DarkBorder)

            // Chat feed scroll list
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                state = listState,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages) { message ->
                    val isOwn = message.username == selfUser?.username

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isOwn) Arrangement.End else Arrangement.Start
                    ) {
                        if (!isOwn) {
                            GamerAvatar(
                                avatarName = message.userAvatar,
                                size = 32,
                                modifier = Modifier.align(Alignment.Top)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }

                        Column(horizontalAlignment = if (isOwn) Alignment.End else Alignment.Start) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = message.username,
                                    color = if (message.isAi) CyberMagenta else NeonCyan,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                                if (message.isAi) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .background(CyberMagenta, RoundedCornerShape(4.dp))
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = "TACTICBOT",
                                            color = Color.White,
                                            fontSize = 7.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            Box(
                                modifier = Modifier
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 8.dp,
                                            topEnd = 8.dp,
                                            bottomStart = if (isOwn) 8.dp else 0.dp,
                                            bottomEnd = if (isOwn) 0.dp else 8.dp
                                        )
                                    )
                                    .background(if (isOwn) DarkCyan else CardDark)
                                    .border(0.5.dp, DarkBorder, RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                                    .widthIn(max = 200.dp)
                            ) {
                                Text(
                                    text = message.text,
                                    color = SoftWhite,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        if (isOwn) {
                            Spacer(modifier = Modifier.width(8.dp))
                            GamerAvatar(
                                avatarName = message.userAvatar,
                                size = 32,
                                modifier = Modifier.align(Alignment.Top)
                            )
                        }
                    }
                }

                if (isAiTyping) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            GamerAvatar("avatar_bot", size = 28)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "SquadBot is computing gaming logic...",
                                color = CyberMagenta,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("ai_typing_indicator")
                            )
                        }
                    }
                }
            }

            // Chat input bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = chatText,
                    onValueChange = { chatText = it },
                    placeholder = {
                        Text(
                            text = if (selectedId == 5) "Discuss mechanics with SquadBot..." else "Message #${activeRoom?.name ?: ""}",
                            color = MutedGray,
                            fontSize = 13.sp
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = SoftWhite,
                        unfocusedTextColor = SoftWhite,
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = DarkBorder,
                        focusedContainerColor = InputDark,
                        unfocusedContainerColor = InputDark
                    ),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = {
                        if (chatText.isNotBlank()) {
                            viewModel.sendMessageInRoom(chatText)
                            chatText = ""
                            keyboardController?.hide()
                        }
                    })
                )

                Spacer(modifier = Modifier.width(8.dp))

                FloatingActionButton(
                    onClick = {
                        if (chatText.isNotBlank()) {
                            viewModel.sendMessageInRoom(chatText)
                            chatText = ""
                            keyboardController?.hide()
                        }
                    },
                    containerColor = NeonCyan,
                    contentColor = CyberBlack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("send_button"),
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send Message",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// --- TEAM LFG (LOOKING FOR TEAM) TAB ---
@Composable
fun LfgTab(viewModel: GameSquadViewModel) {
    val lfgList by viewModel.allLfgPosts.collectAsStateWithLifecycle()
    val selfUser by viewModel.selfUser.collectAsStateWithLifecycle()

    var showCreateDialog by remember { mutableStateOf(false) }

    // Dialog inputs
    var dGame by remember { mutableStateOf("") }
    var dRank by remember { mutableStateOf("") }
    var dTime by remember { mutableStateOf("Ready Now") }
    var dPlatform by remember { mutableStateOf("PC") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .background(DetailPanelDark)
            .border(width = 0.5.dp, color = DarkBorder, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .padding(16.dp)
    ) {
        // Tab Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "🚨 SQUAD MATCHMAKER",
                    color = SoftWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "Broadcast your specifications or join players instantly",
                    color = MutedGray,
                    fontSize = 11.sp
                )
            }

            Button(
                onClick = { showCreateDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = CyberBlack),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("open_create_lfg_dialog")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Broadcast LFG", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // LFG Post list
        if (lfgList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Currently no open matchmaking broadcasts.\nCreate one using the button above!",
                    color = MutedGray,
                    textAlign = TextAlign.Center,
                    fontSize = 13.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(lfgList) { post ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, DarkBorder, RoundedCornerShape(12.dp)),
                        colors = CardDefaults.cardColors(containerColor = CardDark)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                GamerAvatar(avatarName = post.creatorAvatar, size = 36)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = post.creatorName,
                                        color = SoftWhite,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "Wants to play on: ${post.platform}",
                                        color = MutedGray,
                                        fontSize = 10.sp
                                    )
                                }

                                // Delete option if self created
                                if (post.creatorName == selfUser?.username) {
                                    IconButton(
                                        onClick = { viewModel.deleteLfg(post) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete LFG Post",
                                            tint = Color.Red,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column {
                                    Text(
                                        text = post.gameName,
                                        color = NeonCyan,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 15.sp
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "Rank: ",
                                            color = MutedGray,
                                            fontSize = 11.sp
                                        )
                                        Text(
                                            text = post.rankLevel,
                                            color = SoftWhite,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Box(
                                        modifier = Modifier
                                            .background(DarkGreen, RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = post.timeAvailable,
                                            color = NeonGreen,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Button(
                                        onClick = { viewModel.selectFriendForDm(post.creatorName) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = NeonCyan,
                                            contentColor = CyberBlack
                                        ),
                                        modifier = Modifier.height(28.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                    ) {
                                        Text("ACCEPT CALL", fontSize = 9.sp, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // CREATE LFG BROADCST DIALOG
    if (showCreateDialog) {
        Dialog(onDismissRequest = { showCreateDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .border(1.dp, DarkBorder, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = NeutralDark),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "NEW MATCHMAKING BROADCAST",
                        color = SoftWhite,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = dGame,
                        onValueChange = { dGame = it },
                        label = { Text("Game Name (FIFA, Fortnite, etc.)", color = MutedGray) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = SoftWhite,
                            unfocusedTextColor = SoftWhite,
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = DarkBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lfg_game_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = dRank,
                        onValueChange = { dRank = it },
                        label = { Text("Rank / Experience Level", color = MutedGray) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = SoftWhite,
                            unfocusedTextColor = SoftWhite,
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = DarkBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lfg_rank_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = dTime,
                        onValueChange = { dTime = it },
                        label = { Text("Time Available (Now, 8 PM, etc.)", color = MutedGray) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = SoftWhite,
                            unfocusedTextColor = SoftWhite,
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = DarkBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = dPlatform,
                        onValueChange = { dPlatform = it },
                        label = { Text("Playing Platform (PC/PS5/Xbox/Mobile)", color = MutedGray) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = SoftWhite,
                            unfocusedTextColor = SoftWhite,
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = DarkBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showCreateDialog = false }) {
                            Text("CANCEL", color = MutedGray)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (dGame.isNotBlank() && dRank.isNotBlank()) {
                                    viewModel.createLfgPost(dGame, dRank, dTime, dPlatform)
                                    showCreateDialog = false
                                    dGame = ""
                                    dRank = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = CyberBlack),
                            modifier = Modifier.testTag("broadcast_lfg_button")
                        ) {
                            Text("BROADCAST", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// --- SOCIAL / FRIENDS TAB CONTENT ---
@Composable
fun SocialTab(viewModel: GameSquadViewModel) {
    val friends by viewModel.allFriends.collectAsStateWithLifecycle()
    val selfUser by viewModel.selfUser.collectAsStateWithLifecycle()
    val activeFriendDmUsername by viewModel.selectedFriendUsername.collectAsStateWithLifecycle()
    val currentDms by viewModel.currentDirectMessages.collectAsStateWithLifecycle()

    var showAddFriendDialog by remember { mutableStateOf(false) }
    var friendUsernameInput by remember { mutableStateOf("") }
    var feedbackMsg by remember { mutableStateOf<String?>(null) }

    var dmInputText by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current

    Row(modifier = Modifier.fillMaxSize()) {
        // Friends Side Navigation Panel
        Column(
            modifier = Modifier
                .width(135.dp)
                .fillMaxHeight()
                .background(NeutralDark)
                .border(width = 0.5.dp, color = DarkBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "FRIENDS",
                    color = SoftWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )

                IconButton(
                    onClick = { showAddFriendDialog = true },
                    modifier = Modifier
                        .size(24.dp)
                        .testTag("add_friend_icon_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.PersonAdd,
                        contentDescription = "Add friend",
                        tint = NeonCyan,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            HorizontalDivider(color = DarkBorder)

            // Scrollable list of friend relationships
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Incoming Relationship
                val incoming = friends.filter { it.status == "incoming" }
                if (incoming.isNotEmpty()) {
                    item {
                        Text(
                            text = "📥 REQ INCOMING",
                            color = MutedGray,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    items(incoming) { request ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                .background(DarkBorder, RoundedCornerShape(4.dp))
                                .padding(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = request.friendUsername,
                                color = SoftWhite,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Row {
                                IconButton(
                                    onClick = { viewModel.acceptFriend(request.friendUsername) },
                                    modifier = Modifier.size(18.dp)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = "Accept Request", tint = NeonGreen, modifier = Modifier.size(12.dp))
                                }
                                IconButton(
                                    onClick = { viewModel.declineOrRemoveFriend(request.friendUsername) },
                                    modifier = Modifier.size(18.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Decline Request", tint = Color.Red, modifier = Modifier.size(12.dp))
                                }
                            }
                        }
                    }
                }

                // Standard Friend relations
                val accepted = friends.filter { it.status == "accepted" || it.status == "pending" }
                if (accepted.isNotEmpty()) {
                    item {
                        Text(
                            text = "👥 ALL FRIENDS",
                            color = MutedGray,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    items(accepted) { friend ->
                        val selected = friend.friendUsername == activeFriendDmUsername
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (selected) DarkCyan else Color.Transparent)
                                .clickable { viewModel.selectFriendForDm(friend.friendUsername) }
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GamerAvatar(
                                avatarName = friend.friendAvatar,
                                size = 24,
                                showOnlineStatus = true,
                                status = friend.lastActive
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = friend.friendUsername,
                                    color = if (selected) SoftWhite else MutedGray,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (friend.status == "pending") "Pending" else friend.lastActive,
                                    color = if (friend.status == "pending") Color.Yellow else MutedGray,
                                    fontSize = 7.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Friend Chat Feed Space
        if (activeFriendDmUsername == null) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topStart = 24.dp))
                    .background(DetailPanelDark)
                    .border(width = 0.5.dp, color = DarkBorder, shape = RoundedCornerShape(topStart = 24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.ChatBubble,
                        contentDescription = null,
                        tint = MutedGray,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Pick a friend from sidebar\nto establish secure direct connection.",
                        color = MutedGray,
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topStart = 24.dp))
                    .background(DetailPanelDark)
                    .border(width = 0.5.dp, color = DarkBorder, shape = RoundedCornerShape(topStart = 24.dp))
                    .padding(14.dp)
            ) {
                // Header bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val matchingFriend = friends.firstOrNull { it.friendUsername == activeFriendDmUsername }
                    GamerAvatar(
                        avatarName = matchingFriend?.friendAvatar ?: "avatar_1",
                        size = 32
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeFriendDmUsername!!,
                            color = SoftWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Direct Connection Status Offline Secure",
                            color = MutedGray,
                            fontSize = 8.sp,
                            letterSpacing = 0.5.sp
                        )
                    }

                    IconButton(
                        onClick = { viewModel.selectFriendForDm(null) }
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close DM", tint = MutedGray)
                    }
                }

                HorizontalDivider(color = DarkBorder, modifier = Modifier.padding(vertical = 4.dp))

                // Chat DMs List
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(currentDms) { message ->
                        val isOwn = message.senderUsername == selfUser?.username
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isOwn) Arrangement.End else Arrangement.Start
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 8.dp,
                                            topEnd = 8.dp,
                                            bottomStart = if (isOwn) 8.dp else 0.dp,
                                            bottomEnd = if (isOwn) 0.dp else 8.dp
                                        )
                                    )
                                    .background(if (isOwn) DarkCyan else CardDark)
                                    .border(0.5.dp, DarkBorder, RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                                    .widthIn(max = 200.dp)
                            ) {
                                Text(
                                    text = message.message,
                                    color = SoftWhite,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                // Chat Input Bar
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = dmInputText,
                        onValueChange = { dmInputText = it },
                        placeholder = { Text("Send private message...", color = MutedGray, fontSize = 12.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dm_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = SoftWhite,
                            unfocusedTextColor = SoftWhite,
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = DarkBorder,
                            focusedContainerColor = InputDark,
                            unfocusedContainerColor = InputDark
                        ),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = {
                            if (dmInputText.isNotBlank()) {
                                viewModel.sendDirectMessage(dmInputText)
                                dmInputText = ""
                                keyboardController?.hide()
                            }
                        })
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    IconButton(
                        onClick = {
                            if (dmInputText.isNotBlank()) {
                                viewModel.sendDirectMessage(dmInputText)
                                dmInputText = ""
                                keyboardController?.hide()
                            }
                        },
                        modifier = Modifier
                            .background(NeonCyan, CircleShape)
                            .size(40.dp)
                            .testTag("dm_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send Direct Message",
                            tint = CyberBlack,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }

    // ADD FRIEND DIALOG
    if (showAddFriendDialog) {
        Dialog(onDismissRequest = { showAddFriendDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .border(1.dp, DarkBorder, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = NeutralDark)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "ADD GAME SQUAD COMPANION",
                        color = SoftWhite,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = friendUsernameInput,
                        onValueChange = { friendUsernameInput = it; feedbackMsg = null },
                        label = { Text("Enter Player Username", color = MutedGray) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = SoftWhite,
                            unfocusedTextColor = SoftWhite,
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = DarkBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_friend_username_input")
                    )

                    if (feedbackMsg != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = feedbackMsg!!,
                            color = NeonGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = {
                                showAddFriendDialog = false
                                friendUsernameInput = ""
                                feedbackMsg = null
                            }
                        ) {
                            Text("CLOSE", color = MutedGray)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                viewModel.addFriend(friendUsernameInput) { success, msg ->
                                    feedbackMsg = msg
                                    if (success) {
                                        friendUsernameInput = ""
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = CyberBlack),
                            modifier = Modifier.testTag("submit_add_friend")
                        ) {
                            Text("SEND REQUEST", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// --- GLOBAL LEADERBOARD TAB ---
@Composable
fun LeaderboardTab(viewModel: GameSquadViewModel) {
    val rankingList by viewModel.leaderboard.collectAsStateWithLifecycle()
    val selfUser by viewModel.selfUser.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .background(DetailPanelDark)
            .border(width = 0.5.dp, color = DarkBorder, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .padding(16.dp)
    ) {
        Text(
            text = "🏆 GLOBAL LEADERS",
            color = SoftWhite,
            fontSize = 18.sp,
            fontWeight = FontWeight.Black
        )
        Text(
            text = "Most active gamers ranked by total XP earned through communications",
            color = MutedGray,
            fontSize = 11.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Ranking headers
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("RANK / GAMER", color = MutedGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("TOTAL LEVEL & XP", color = MutedGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }

        HorizontalDivider(color = DarkBorder)

        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            // Sort database content by XP desc
            val sortedList = rankingList.sortedByDescending { it.xp }

            items(sortedList.size) { index ->
                val user = sortedList[index]
                val isSelf = user.username == selfUser?.username

                val badge = when {
                    user.level >= 10 -> "Elite Gamer"
                    user.level >= 5 -> "Pro Gamer"
                    else -> "Newbie"
                }

                val badgeColor = when {
                    user.level >= 10 -> CyberMagenta
                    user.level >= 5 -> NeonCyan
                    else -> MutedGray
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (isSelf) Modifier.border(1.dp, NeonGreen, RoundedCornerShape(10.dp))
                            else Modifier.border(0.5.dp, DarkBorder, RoundedCornerShape(10.dp))
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelf) DarkGreen else CardDark
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Gold Cup or Placement Badge
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(
                                        when (index) {
                                            0 -> Color(0xFFFFD700) // Gold
                                            1 -> Color(0xFFC0C0C0) // Silver
                                            2 -> Color(0xFFCD7F32) // Bronze
                                            else -> Color.Transparent
                                        },
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    color = if (index < 3) CyberBlack else SoftWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            GamerAvatar(avatarName = user.avatar, size = 32)

                            Spacer(modifier = Modifier.width(8.dp))

                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = user.username,
                                        color = SoftWhite,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    if (isSelf) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .background(NeonGreen, RoundedCornerShape(4.dp))
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = "YOU",
                                                color = CyberBlack,
                                                fontSize = 7.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = badge,
                                    color = badgeColor,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "LEVEL ${user.level}",
                                color = NeonGreen,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "${user.xp} XP",
                                color = MutedGray,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- SELF PROFILE TAB ---
@Composable
fun ProfileTab(viewModel: GameSquadViewModel) {
    val selfUser by viewModel.selfUser.collectAsStateWithLifecycle()

    var bioText by remember { mutableStateOf("") }
    var platformInput by remember { mutableStateOf("") }
    var selectedAvatarName by remember { mutableStateOf("avatar_1") }
    var initialized by remember { mutableStateOf(false) }

    val avatarsList = listOf("avatar_1", "avatar_2", "avatar_3", "avatar_4", "avatar_5")

    // Sync input once user is loaded
    LaunchedEffect(selfUser) {
        val user = selfUser
        if (user != null && !initialized) {
            bioText = user.bio
            platformInput = user.platforms
            selectedAvatarName = user.avatar
            initialized = true
        }
    }

    if (selfUser == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = NeonCyan)
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(DetailPanelDark)
                .border(width = 0.5.dp, color = DarkBorder, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .verticalScroll(androidx.compose.foundation.rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "🛡️ PLAYER IDENTIFICATION",
                color = SoftWhite,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "Manage your global gaming ID, avatar config, and platforms",
                color = MutedGray,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            // VIP Info Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, DarkBorder, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = CardDark)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GamerAvatar(avatarName = selectedAvatarName, size = 64)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = selfUser!!.username,
                            color = SoftWhite,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = selfUser!!.email,
                            color = MutedGray,
                            fontSize = 12.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        // LEVEL PROGRESS METER
                        val requiredXp = selfUser!!.level * 150
                        val rawProgress = if (requiredXp > 0) selfUser!!.xp.toFloat() / requiredXp else 0f
                        // Cap progress at 1f for display
                        val progress = rawProgress.coerceIn(0f, 1f)

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "LEVEL ${selfUser!!.level}",
                                color = NeonGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .width(100.dp)
                                    .height(6.dp)
                                    .clip(CircleShape),
                                color = NeonGreen,
                                trackColor = DarkBorder,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${selfUser!!.xp} XP",
                                color = MutedGray,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Avatar Choices
            Text(
                text = "SELECT SQUAD AVATAR:",
                color = SoftWhite,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                avatarsList.forEach { avName ->
                    val chosen = selectedAvatarName == avName
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .border(
                                width = if (chosen) 2.dp else 0.dp,
                                color = if (chosen) NeonCyan else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { selectedAvatarName = avName }
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        GamerAvatar(avatarName = avName, size = 42)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bio Form
            OutlinedTextField(
                value = bioText,
                onValueChange = { bioText = it },
                label = { Text("Profile Bio (Gamer Description)", color = MutedGray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = SoftWhite,
                    unfocusedTextColor = SoftWhite,
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = DarkBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .testTag("bio_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Platforms Form
            OutlinedTextField(
                value = platformInput,
                onValueChange = { platformInput = it },
                label = { Text("Active Platforms (comma separated: PC, Xbox, PS, Mobile)", color = MutedGray) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = SoftWhite,
                    unfocusedTextColor = SoftWhite,
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = DarkBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("platforms_input")
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { viewModel.updateProfile(bioText, platformInput, selectedAvatarName) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("save_profile_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = CyberBlack),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("SAVE CHANGES", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { viewModel.logout() },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("logout_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red, contentColor = Color.White),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("LOGOUT", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
