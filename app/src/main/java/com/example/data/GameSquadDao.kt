package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GameSquadDao {

    // --- User operations ---
    @Query("SELECT * FROM users WHERE isSelf = 1 LIMIT 1")
    fun getSelfUser(): Flow<User?>

    @Query("SELECT * FROM users WHERE isSelf = 1 LIMIT 1")
    suspend fun getSelfUserSync(): User?

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsernameSync(username: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User): Long

    @Update
    suspend fun updateUser(user: User)

    @Query("SELECT * FROM users ORDER BY xp DESC LIMIT 20")
    fun getLeaderboard(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE isMock = 1")
    suspend fun getMockUsersSync(): List<User>

    // --- Game Room operations ---
    @Query("SELECT * FROM game_rooms")
    fun getAllRooms(): Flow<List<GameRoom>>

    @Query("SELECT * FROM game_rooms WHERE id = :roomId LIMIT 1")
    suspend fun getRoomSync(roomId: Int): GameRoom?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoom(room: GameRoom): Long

    @Query("UPDATE game_rooms SET activeVoiceMembersCount = :count WHERE id = :roomId")
    suspend fun updateRoomVoiceMembersCount(roomId: Int, count: Int)

    // --- Message operations ---
    @Query("SELECT * FROM messages WHERE roomId = :roomId ORDER BY timestamp ASC")
    fun getMessagesForRoom(roomId: Int): Flow<List<Message>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: Message): Long

    @Query("DELETE FROM messages WHERE roomId = :roomId")
    suspend fun clearMessagesForRoom(roomId: Int)

    // --- LFG Post operations ---
    @Query("SELECT * FROM lfg_posts ORDER BY timestamp DESC")
    fun getAllLfgPosts(): Flow<List<LfgPost>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLfgPost(post: LfgPost): Long

    @Delete
    suspend fun deleteLfgPost(post: LfgPost)

    // --- Friends operations ---
    @Query("SELECT * FROM friends")
    fun getAllFriends(): Flow<List<Friend>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFriend(friend: Friend): Long

    @Query("UPDATE friends SET status = :status WHERE friendUsername = :username")
    suspend fun updateFriendStatus(username: String, status: String)

    @Delete
    suspend fun deleteFriend(friend: Friend)

    // --- Direct Messaging operations ---
    @Query("""
        SELECT * FROM direct_messages 
        WHERE (senderUsername = :user1 AND receiverUsername = :user2) 
           OR (senderUsername = :user2 AND receiverUsername = :user1) 
        ORDER BY timestamp ASC
    """)
    fun getConversation(user1: String, user2: String): Flow<List<DirectMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDirectMessage(dm: DirectMessage): Long
}
