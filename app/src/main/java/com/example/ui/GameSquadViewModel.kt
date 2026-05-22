package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Delay
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class GameSquadViewModel(application: Application) : AndroidViewModel(application) {

    private val db = GameSquadDatabase.getDatabase(application)
    private val repository = GameSquadRepository(db.dao)

    // --- State Observables ---
    val selfUser: StateFlow<User?> = repository.selfUser.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val allRooms: StateFlow<List<GameRoom>> = repository.allRooms.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allLfgPosts: StateFlow<List<LfgPost>> = repository.allLfgPosts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allFriends: StateFlow<List<Friend>> = repository.allFriends.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val leaderboard: StateFlow<List<User>> = repository.leaderboard.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // --- UI Navigation State ---
    private val _currentScreen = MutableStateFlow("splash") // splash, auth_login, auth_signup, main_dashboard
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    private val _activeTab = MutableStateFlow("channels") // channels, lfg, social, leaderboard, profile
    val activeTab: StateFlow<String> = _activeTab.asStateFlow()

    // --- Active Channels / Messaging State ---
    private val _selectedRoomId = MutableStateFlow<Int?>(1)
    val selectedRoomId: StateFlow<Int?> = _selectedRoomId.asStateFlow()

    val currentRoomMessages: StateFlow<List<Message>> = _selectedRoomId.flatMapLatest { roomId ->
        if (roomId != null) {
            repository.getRoomMessages(roomId)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _selectedFriendUsername = MutableStateFlow<String?>(null)
    val selectedFriendUsername: StateFlow<String?> = _selectedFriendUsername.asStateFlow()

    val currentDirectMessages: StateFlow<List<DirectMessage>> = combine(
        selfUser, _selectedFriendUsername
    ) { self, friend ->
        if (self != null && friend != null) {
            repository.getDirectConversation(self.username, friend)
        } else {
            flowOf(emptyList())
        }
    }.flatMapLatest { it }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // --- Voice Chat Simulation State ---
    private val _isInSimulatedVoice = MutableStateFlow(false)
    val isInSimulatedVoice: StateFlow<Boolean> = _isInSimulatedVoice.asStateFlow()

    private val _activeVoiceRoomId = MutableStateFlow<Int?>(null)
    val activeVoiceRoomId: StateFlow<Int?> = _activeVoiceRoomId.asStateFlow()

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val _speakingUsers = MutableStateFlow<List<String>>(emptyList())
    val speakingUsers: StateFlow<List<String>> = _speakingUsers.asStateFlow()

    // --- AI typing feedback ---
    private val _isAiTyping = MutableStateFlow(false)
    val isAiTyping: StateFlow<Boolean> = _isAiTyping.asStateFlow()

    init {
        // Initialize database with default items
        viewModelScope.launch {
            repository.checkAndPrepopulate(application)
            delay(1500) // Simulated splash screen timer
            val self = repository.getSelfUserSync()
            if (self != null) {
                _currentScreen.value = "main_dashboard"
            } else {
                _currentScreen.value = "auth_login"
            }
        }

        // Start Voice Simulation loop if voice is active
        startSimulatedVoiceMetricsLoop()
    }

    // --- Action Methods ---

    fun navigateTo(screen: String) {
        _currentScreen.value = screen
    }

    fun selectTab(tab: String) {
        _activeTab.value = tab
    }

    fun selectRoom(roomId: Int) {
        _selectedRoomId.value = roomId
    }

    fun selectFriendForDm(username: String?) {
        _selectedFriendUsername.value = username
        if (username != null) {
            _activeTab.value = "social"
        }
    }

    // --- Auth Logic ---
    fun login(email: String, username: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            if (email.isBlank() || username.isBlank()) {
                onResult(false, "Please fill in all fields.")
                return@launch
            }
            // Check if username already exists in mock accounts, otherwise create/load
            val existing = db.dao.getUserByUsernameSync(username)
            if (existing != null) {
                // Login as existing
                val updated = existing.copy(isSelf = true)
                repository.insertUser(updated)
                _currentScreen.value = "main_dashboard"
                onResult(true, null)
            } else {
                // Setup user
                val newUser = User(
                    username = username,
                    email = email,
                    bio = "New gamer on GameSquad! Let's get to work! 🎮",
                    avatar = "avatar_${(1..6).random()}",
                    isSelf = true
                )
                repository.insertUser(newUser)
                _currentScreen.value = "main_dashboard"
                onResult(true, null)
            }
        }
    }

    fun signup(email: String, username: String, favoritePlatform: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            if (email.isBlank() || username.isBlank() || favoritePlatform.isBlank()) {
                onResult(false, "Please fill in all fields.")
                return@launch
            }
            val existing = db.dao.getUserByUsernameSync(username)
            if (existing != null) {
                onResult(false, "Username already taken.")
                return@launch
            }

            val newUser = User(
                username = username,
                email = email,
                platforms = favoritePlatform,
                bio = "Competitive player. Maining $favoritePlatform. Add me down! Let's play. 🔥",
                avatar = "avatar_${(1..6).random()}",
                isSelf = true,
                xp = 0,
                level = 1
            )
            repository.insertUser(newUser)
            _currentScreen.value = "main_dashboard"
            onResult(true, null)
        }
    }

    fun logout() {
        viewModelScope.launch {
            val self = repository.getSelfUserSync()
            if (self != null) {
                // Clear self flag
                repository.updateUser(self.copy(isSelf = false))
            }
            _currentScreen.value = "auth_login"
        }
    }

    fun updateProfile(bio: String, platforms: String, avatar: String) {
        viewModelScope.launch {
            val self = repository.getSelfUserSync()
            if (self != null) {
                val updated = self.copy(bio = bio, platforms = platforms, avatar = avatar)
                repository.updateUser(updated)
            }
        }
    }

    // --- Core Chat Operations ---
    fun sendMessageInRoom(text: String) {
        if (text.isBlank()) return
        val roomId = _selectedRoomId.value ?: return

        viewModelScope.launch {
            val self = repository.getSelfUserSync() ?: return@launch
            val newMessage = Message(
                roomId = roomId,
                username = self.username,
                userAvatar = self.avatar,
                text = text
            )
            repository.insertMessage(newMessage)

            // Special: If Selected Room is `5` (Voice/SquadBot AI lounge) or the name contains bot, trigger AI Response
            if (roomId == 5) {
                triggerSquadBotResponse(text)
            } else {
                // Otherwise support a random friendly simulated teammate response 1.5 seconds later
                triggerSimulatedTeammateResponse(roomId, text)
            }
        }
    }

    private suspend fun triggerSquadBotResponse(userPrompt: String) {
        _isAiTyping.value = true
        // Collect existing messages to build clean model history context
        val messagesList = currentRoomMessages.value.takeLast(10)
        val chatHistory = messagesList.filter { !it.isSystem }.map { msg ->
            GeminiContent(
                parts = listOf(GeminiPart(text = "${msg.username}: ${msg.text}"))
            )
        }

        val response = GeminiClient.getSquadBotResponse(userPrompt, chatHistory)
        delay(1200) // Aesthetic human-like thinking delay
        _isAiTyping.value = false

        repository.insertMessage(
            Message(
                roomId = 5,
                username = "SquadBot",
                userAvatar = "avatar_bot",
                text = response,
                isAi = true
            )
        )
    }

    private suspend fun triggerSimulatedTeammateResponse(roomId: Int, userMessage: String) {
        delay(1800) // Teammate thinking delay
        val friendsList = listOf("HyperGamer", "SniperPanda", "SoccerPro99", "FortniteQueen")
        val chosenTeammate = friendsList.random()
        val matchAvatar = when(chosenTeammate) {
            "HyperGamer" -> "avatar_3"
            "SniperPanda" -> "avatar_4"
            "SoccerPro99" -> "avatar_2"
            else -> "avatar_5"
        }

        // Generate dynamic gaming related reaction
        val userTextLower = userMessage.lowercase()
        val replyText = when {
            userTextLower.contains("tactics") || userTextLower.contains("play") || userTextLower.contains("game") -> {
                listOf(
                    "Count me in! What is the rotation style?",
                    "I am ready. Sending invite in 2 mins.",
                    "Let's play and carry this victory. Go squad!"
                ).random()
            }
            userTextLower.contains("noob") || userTextLower.contains("hard") || userTextLower.contains("lost") -> {
                listOf(
                    "It is tough, need to analyze our positioning better.",
                    "Don't worry, GG anyway. We run it back!",
                    "That's gaming. Let's adjust and adapt!"
                ).random()
            }
            else -> {
                listOf(
                    "GG! Let's get some matches going.",
                    "True! Absolutely correct.",
                    "Anyone in LFG for a quick lobby?",
                    "Add me in, ready to squad up."
                ).random()
            }
        }

        repository.insertMessage(
            Message(
                roomId = roomId,
                username = chosenTeammate,
                userAvatar = matchAvatar,
                text = replyText
            )
        )
    }

    // --- Direct Messaging Logic ---
    fun sendDirectMessage(text: String) {
        if (text.isBlank()) return
        val friendUsername = _selectedFriendUsername.value ?: return

        viewModelScope.launch {
            val self = repository.getSelfUserSync() ?: return@launch
            val dm = DirectMessage(
                senderUsername = self.username,
                receiverUsername = friendUsername,
                message = text
            )
            repository.insertDirectMessage(dm)

            // Auto reply Simulation inside direct messages from friend
            delay(1500)
            val autoReply = listOf(
                "Hey! Let's queue up soon.",
                "Yes! Totally. HMU when you are in lobby.",
                "Perfect! Talk to you soon.",
                "GG, that sounds amazing!"
            ).random()

            repository.insertDirectMessage(
                DirectMessage(
                    senderUsername = friendUsername,
                    receiverUsername = self.username,
                    message = autoReply
                )
            )
        }
    }

    // --- LFG Posts Logic ---
    fun createLfgPost(gameName: String, rankLevel: String, timeAvailable: String, platform: String) {
        viewModelScope.launch {
            val self = repository.getSelfUserSync() ?: return@launch
            val newPost = LfgPost(
                gameName = gameName,
                rankLevel = rankLevel,
                timeAvailable = timeAvailable,
                platform = platform,
                creatorName = self.username,
                creatorAvatar = self.avatar
            )
            repository.insertLfgPost(newPost)
        }
    }

    fun deleteLfg(post: LfgPost) {
        viewModelScope.launch {
            repository.deleteLfgPost(post)
        }
    }

    // --- Friends/Social System operations ---
    fun addFriend(friendUsername: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            if (friendUsername.isBlank()) {
                onResult(false, "Please enter a username.")
                return@launch
            }
            val self = repository.getSelfUserSync()
            if (self != null && friendUsername.equals(self.username, ignoreCase = true)) {
                onResult(false, "You cannot add yourself as a friend.")
                return@launch
            }

            // Check if already in list
            val current = allFriends.value
            if (current.any { it.friendUsername.equals(friendUsername, ignoreCase = true) }) {
                onResult(false, "Account is already interactive.")
                return@launch
            }

            repository.addFriendByUsername(friendUsername)
            onResult(true, "Friend request sent to $friendUsername!")
        }
    }

    fun acceptFriend(username: String) {
        viewModelScope.launch {
            repository.acceptFriendRequest(username)
        }
    }

    fun declineOrRemoveFriend(username: String) {
        viewModelScope.launch {
            repository.declineFriendRequest(username)
        }
    }

    // --- Voice simulation logics ---
    fun joinVoiceChannel(roomId: Int) {
        viewModelScope.launch {
            // Join voice simulation
            _isInSimulatedVoice.value = true
            _activeVoiceRoomId.value = roomId
            repository.updateRoomVoiceMembersCount(roomId, 3) // Set count to show simulated activity
        }
    }

    fun leaveVoiceChannel() {
        viewModelScope.launch {
            val rId = _activeVoiceRoomId.value
            if (rId != null) {
                repository.updateRoomVoiceMembersCount(rId, 2) // Revert
            }
            _isInSimulatedVoice.value = false
            _activeVoiceRoomId.value = null
            _speakingUsers.value = emptyList()
        }
    }

    fun toggleMute() {
        _isMuted.value = !_isMuted.value
    }

    private fun startSimulatedVoiceMetricsLoop() {
        viewModelScope.launch {
            while (true) {
                if (_isInSimulatedVoice.value && !_isMuted.value) {
                    // Randomly cycle list of speaking people
                    val voices = listOf("You", "HyperGamer", "SniperPanda")
                    val activelySpeaking = mutableListOf<String>()
                    if (Math.random() > 0.3) activelySpeaking.add("You")
                    if (Math.random() > 0.4) activelySpeaking.add("HyperGamer")
                    if (Math.random() > 0.5) activelySpeaking.add("SniperPanda")
                    _speakingUsers.value = activelySpeaking
                } else if (_isInSimulatedVoice.value && _isMuted.value) {
                    // Only other users speak
                    val activelySpeaking = mutableListOf<String>()
                    if (Math.random() > 0.4) activelySpeaking.add("HyperGamer")
                    if (Math.random() > 0.5) activelySpeaking.add("SniperPanda")
                    _speakingUsers.value = activelySpeaking
                } else {
                    _speakingUsers.value = emptyList()
                }
                delay(2000)
            }
        }
    }
}
