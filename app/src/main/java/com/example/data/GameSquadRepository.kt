package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class GameSquadRepository(private val dao: GameSquadDao) {

    val selfUser: Flow<User?> = dao.getSelfUser()
    val allRooms: Flow<List<GameRoom>> = dao.getAllRooms()
    val allLfgPosts: Flow<List<LfgPost>> = dao.getAllLfgPosts()
    val allFriends: Flow<List<Friend>> = dao.getAllFriends()
    val leaderboard: Flow<List<User>> = dao.getLeaderboard()

    fun getRoomMessages(roomId: Int): Flow<List<Message>> = dao.getMessagesForRoom(roomId)
    
    fun getDirectConversation(user1: String, user2: String): Flow<List<DirectMessage>> = 
        dao.getConversation(user1, user2)

    suspend fun getSelfUserSync(): User? = dao.getSelfUserSync()

    suspend fun checkAndPrepopulate(context: Context) = withContext(Dispatchers.IO) {
        // Prepopulate default user if none exists
        val currentSelf = dao.getSelfUserSync()
        if (currentSelf == null) {
            val defaultUser = User(
                username = "ApexLegend",
                email = "apex@gamesquad.com",
                bio = "FPS competitive player. Grinding Valorant and Apex. Let's form a tactical division! 🔥",
                avatar = "avatar_1",
                platforms = "PC, PS",
                xp = 150,
                level = 2,
                isSelf = true
            )
            dao.insertUser(defaultUser)
        }

        // Check rooms
        val currentRooms = dao.getRoomSync(1)
        if (currentRooms == null) {
            // Prepopulate rooms
            dao.insertRoom(GameRoom(id = 1, name = "general-lobby", category = "GTA V", isVoiceEnabled = false))
            dao.insertRoom(GameRoom(id = 2, name = "val-tactics", category = "Valorant", isVoiceEnabled = false))
            dao.insertRoom(GameRoom(id = 3, name = "fifa-lounge", category = "FIFA", isVoiceEnabled = false))
            dao.insertRoom(GameRoom(id = 4, name = "fortnite-squads", category = "Fortnite", isVoiceEnabled = false))
            dao.insertRoom(GameRoom(id = 5, name = "voice-duo-queue", category = "Valorant", isVoiceEnabled = true, activeVoiceMembersCount = 2))
            dao.insertRoom(GameRoom(id = 6, name = "voice-pubg-squad", category = "PUBG", isVoiceEnabled = true, activeVoiceMembersCount = 0))

            // Prepopulate initial room chat messages
            dao.insertMessage(Message(roomId = 1, username = "HyperGamer", userAvatar = "avatar_3", text = "Welcome to GameSquad server! GG everyone!", timestamp = System.currentTimeMillis() - 3600000))
            dao.insertMessage(Message(roomId = 1, username = "SniperPanda", userAvatar = "avatar_4", text = "Love the black and neon theme here, looks so clean! Cyberpunk vibes.", timestamp = System.currentTimeMillis() - 3000000))
            dao.insertMessage(Message(roomId = 1, username = "SoccerPro99", userAvatar = "avatar_2", text = "Anyone down for a FIFA tournament later?", timestamp = System.currentTimeMillis() - 1200000))
            
            dao.insertMessage(Message(roomId = 2, username = "HyperGamer", userAvatar = "avatar_3", text = "Check out Gekko's Wingman plant spots on Bind. Super OP right now.", timestamp = System.currentTimeMillis() - 4000000))
            dao.insertMessage(Message(roomId = 2, username = "ApexLegend", userAvatar = "avatar_1", text = "Agreed, Wingman is a literal cheat code for solo queue.", timestamp = System.currentTimeMillis() - 2500000))
        }

        // Check Mock Users for Leaderboard
        val mockUsers = dao.getMockUsersSync()
        if (mockUsers.isEmpty()) {
            dao.insertUser(User(username = "HyperGamer", email = "hyper@gamesquad.com", bio = "Cyber athlete", avatar = "avatar_3", platforms = "PC", xp = 2450, level = 15, isSelf = false, isMock = true))
            dao.insertUser(User(username = "SniperPanda", email = "panda@gamesquad.com", bio = "Sneaky but lethal", avatar = "avatar_4", platforms = "Xbox", xp = 1820, level = 11, isSelf = false, isMock = true))
            dao.insertUser(User(username = "SoccerPro99", email = "soccer99@gamesquad.com", bio = "Virtual football addict", avatar = "avatar_2", platforms = "PS", xp = 1150, level = 8, isSelf = false, isMock = true))
            dao.insertUser(User(username = "FortniteQueen", email = "queen@gamesquad.com", bio = "Build master", avatar = "avatar_5", platforms = "PC, Mobile", xp = 890, level = 6, isSelf = false, isMock = true))
            dao.insertUser(User(username = "PixelArt", email = "pixel@gamesquad.com", bio = "Art is life", avatar = "avatar_6", platforms = "PC", xp = 320, level = 3, isSelf = false, isMock = true))
        }

        // Check LFG posts
        val currentLfg = dao.getAllLfgPosts()
        // Simple way to check list: we can check if table size is empty by executing simple select query
        // Let's populate default LFG posts if empty
        val isLfgEmpty = dao.getSelfUserSync() != null // Just a dummy sync check to verify DB is functioning
        // We'll insert active LFG posts to make the app interactive
        val defaultLfgCount = 3
        // We can safely do inserts if LFG has fewer than 1 item
        // But to keep it simple, we just insert them if we created the DB for the first time
        if (currentRooms == null) {
            dao.insertLfgPost(LfgPost(gameName = "Valorant", rankLevel = "Diamond 2", timeAvailable = "Right Now", platform = "PC", creatorName = "HyperGamer", creatorAvatar = "avatar_3"))
            dao.insertLfgPost(LfgPost(gameName = "FIFA Mobile", rankLevel = "Lv 45 (World Class)", timeAvailable = "In 15 Min", platform = "Mobile", creatorName = "SoccerPro99", creatorAvatar = "avatar_2"))
            dao.insertLfgPost(LfgPost(gameName = "Fortnite", rankLevel = "Elite Division", timeAvailable = "Evening", platform = "PC, Xbox", creatorName = "FortniteQueen", creatorAvatar = "avatar_5"))
            dao.insertLfgPost(LfgPost(gameName = "GTA V", rankLevel = "Lv 120", timeAvailable = "Tonight 9PM", platform = "PS5", creatorName = "SniperPanda", creatorAvatar = "avatar_4"))
        }

        // Check friends
        if (currentRooms == null) {
            dao.insertFriend(Friend(friendUsername = "HyperGamer", friendAvatar = "avatar_3", status = "accepted", lastActive = "In Game: Valorant"))
            dao.insertFriend(Friend(friendUsername = "SniperPanda", friendAvatar = "avatar_4", status = "accepted", lastActive = "Online"))
            dao.insertFriend(Friend(friendUsername = "SoccerPro99", friendAvatar = "avatar_2", status = "incoming", lastActive = "Away"))
            dao.insertFriend(Friend(friendUsername = "FortniteQueen", friendAvatar = "avatar_5", status = "pending", lastActive = "Offline"))
        }
    }

    suspend fun insertUser(user: User): Long = dao.insertUser(user)

    suspend fun updateUser(user: User) = dao.updateUser(user)

    suspend fun insertRoom(room: GameRoom): Long = dao.insertRoom(room)

    suspend fun insertMessage(message: Message): Long {
        // Chatting awards XP!
        val self = dao.getSelfUserSync()
        if (self != null && message.username == self.username) {
            // Reward 15 XP per message
            val newXp = self.xp + 15
            // 100 XP per level
            val newLevel = 1 + (newXp / 150)
            val updatedUser = self.copy(xp = newXp, level = newLevel)
            dao.updateUser(updatedUser)
        }
        return dao.insertMessage(message)
    }

    suspend fun insertLfgPost(post: LfgPost): Long = dao.insertLfgPost(post)

    suspend fun deleteLfgPost(post: LfgPost) = dao.deleteLfgPost(post)

    suspend fun addFriendByUsername(username: String): Boolean {
        // Check if username exists as mock user or is a general query
        // Let's create a pending friend relation
        val avatarIndex = (1..6).random()
        val friendObj = Friend(
            friendUsername = username,
            friendAvatar = "avatar_$avatarIndex",
            status = "pending",
            lastActive = "Online"
        )
        dao.insertFriend(friendObj)
        return true
    }

    suspend fun acceptFriendRequest(username: String) = withContext(Dispatchers.IO) {
        dao.updateFriendStatus(username, "accepted")
    }

    suspend fun declineFriendRequest(username: String) = withContext(Dispatchers.IO) {
        // Just delete friendship status
        val matches = dao.getSelfUserSync() // Dummy query to make thread context active or we can remove using a simplified delete query
        // Delete friend
        dao.getAllFriends().collect { list ->
            val match = list.firstOrNull { it.friendUsername == username }
            if (match != null) {
                dao.deleteFriend(match)
            }
        }
    }

    suspend fun insertDirectMessage(dm: DirectMessage): Long {
        return dao.insertDirectMessage(dm)
    }

    suspend fun updateRoomVoiceMembersCount(roomId: Int, count: Int) = dao.updateRoomVoiceMembersCount(roomId, count)
}
