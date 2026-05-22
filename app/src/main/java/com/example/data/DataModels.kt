package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val email: String,
    val bio: String = "",
    val avatar: String = "avatar_1", // avatar_1, avatar_2, etc.
    val platforms: String = "", // PC, PS, Xbox, Mobile
    val xp: Int = 0,
    val level: Int = 1,
    val isSelf: Boolean = false,
    val isMock: Boolean = false
)

@Entity(tableName = "game_rooms")
data class GameRoom(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String, // FIFA, Fortnite, GTA, Valorant, etc.
    val isVoiceEnabled: Boolean = false,
    val activeVoiceMembersCount: Int = 0
)

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val roomId: Int,
    val username: String,
    val userAvatar: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isSystem: Boolean = false,
    val isAi: Boolean = false
)

@Entity(tableName = "lfg_posts")
data class LfgPost(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val gameName: String, // FIFA, Fortnite, GTA, Valorant, Apex, general
    val rankLevel: String, // Bronze, Silver, Pro, Level 50, etc.
    val timeAvailable: String, // "Now", "In 1 hour", "Evening"
    val platform: String, // PC, PS, Xbox, Mobile
    val creatorName: String,
    val creatorAvatar: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "friends")
data class Friend(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val friendUsername: String,
    val friendAvatar: String,
    val status: String, // "pending", "incoming", "accepted"
    val lastActive: String = "Online"
)

@Entity(tableName = "direct_messages")
data class DirectMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderUsername: String,
    val receiverUsername: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)
