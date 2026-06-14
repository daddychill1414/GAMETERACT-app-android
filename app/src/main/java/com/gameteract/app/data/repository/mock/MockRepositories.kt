package com.gameteract.app.data.repository.mock

import android.net.Uri
import com.gameteract.app.domain.model.*
import com.gameteract.app.domain.repository.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.util.UUID

// Global state for mocks so it persists during the app session
object MockData {
    var currentUserUid: String? = null
    val users = mutableMapOf<String, UserProfile>()
    val swipes = mutableMapOf<Pair<String, String>, SwipeAction>() // Pair(swiper, swiped) -> Action
    val matchesFlow = MutableStateFlow<List<Match>>(emptyList())
    val messagesFlow = MutableStateFlow<Map<String, List<Message>>>(emptyMap()) // matchId -> List<Message>

    init {
        // Create 5 dummy users to discover
        val dummies = listOf(
            UserProfile(uid = "user1", gamerTag = "xX_Sniper_Xx", platform = Platform.PC, topGames = listOf("Valorant", "CS:GO"), bio = "Clicking heads 24/7.", aggression = 0.9f, teamwork = 0.4f, strategy = 0.7f, avatarUrl = "https://i.pravatar.cc/150?u=user1"),
            UserProfile(uid = "user2", gamerTag = "HealMePls", platform = Platform.PLAYSTATION, topGames = listOf("Overwatch 2", "Apex Legends"), bio = "I play support so you don't have to.", aggression = 0.2f, teamwork = 0.9f, strategy = 0.8f, avatarUrl = "https://i.pravatar.cc/150?u=user2"),
            UserProfile(uid = "user3", gamerTag = "ChillGamer99", platform = Platform.XBOX, topGames = listOf("Minecraft", "Sea of Thieves"), bio = "Just here for a good time.", aggression = 0.1f, teamwork = 0.8f, strategy = 0.2f, avatarUrl = "https://i.pravatar.cc/150?u=user3"),
            UserProfile(uid = "user4", gamerTag = "TryHardLarry", platform = Platform.PC, topGames = listOf("League of Legends"), bio = "Diamond or bust.", aggression = 0.8f, teamwork = 0.2f, strategy = 0.9f, avatarUrl = "https://i.pravatar.cc/150?u=user4"),
            UserProfile(uid = "user5", gamerTag = "NintyFan", platform = Platform.NINTENDO, topGames = listOf("Smash Bros", "Mario Kart"), bio = "Looking for a duo.", aggression = 0.5f, teamwork = 0.5f, strategy = 0.5f, avatarUrl = "https://i.pravatar.cc/150?u=user5")
        )
        dummies.forEach { users[it.uid] = it }
        // Pre-swipe them to like the current user, so any right swipe results in a match!
        dummies.forEach { swipes[Pair(it.uid, "MOCK_USER_ID")] = SwipeAction.RIGHT }
    }
}

class MockAuthRepository : AuthRepository {
    override val currentUserId: String?
        get() = MockData.currentUserUid

    override val isAuthenticated: Boolean
        get() = MockData.currentUserUid != null

    override suspend fun signUp(email: String, username: String, password: String): Result<String> {
        delay(500)
        MockData.currentUserUid = "MOCK_USER_ID"
        return Result.success("MOCK_USER_ID")
    }

    override suspend fun signIn(email: String, password: String): Result<String> {
        delay(500)
        MockData.currentUserUid = "MOCK_USER_ID"
        return Result.success("MOCK_USER_ID")
    }

    override suspend fun verifyEmailOtp(email: String, otp: String): Result<Unit> {
        delay(500)
        return Result.success(Unit)
    }

    override fun signOut() {
        MockData.currentUserUid = null
    }
}

class MockProfileRepository : ProfileRepository {
    override suspend fun saveProfile(profile: UserProfile): Result<Unit> {
        delay(500)
        MockData.users[profile.uid] = profile
        return Result.success(Unit)
    }

    override suspend fun getProfile(uid: String): Result<UserProfile> {
        delay(300)
        val p = MockData.users[uid]
        return if (p != null) Result.success(p) else Result.failure(Exception("Not found"))
    }

    override fun getDiscoverableProfiles(currentUid: String): Flow<List<UserProfile>> {
        val flow = MutableStateFlow<List<UserProfile>>(emptyList())
        val discoverable = MockData.users.values.filter { 
            it.uid != currentUid && !MockData.swipes.containsKey(Pair(currentUid, it.uid))
        }
        flow.value = discoverable
        return flow
    }
}

class MockStorageRepository : StorageRepository {
    override suspend fun uploadProfilePicture(uid: String, uri: Uri): Result<String> {
        delay(500)
        // Return a valid image URL for the mock avatar
        return Result.success("https://picsum.photos/seed/$uid/400/400")
    }
}

class MockMatchRepository : MatchRepository {
    override suspend fun recordSwipe(swiperId: String, swipedId: String, action: SwipeAction): Result<Match?> {
        delay(200)
        MockData.swipes[Pair(swiperId, swipedId)] = action
        
        // Check for mutual match
        if (action == SwipeAction.RIGHT && MockData.swipes[Pair(swipedId, swiperId)] == SwipeAction.RIGHT) {
            val matchId = UUID.randomUUID().toString()
            val newMatch = Match(matchId = matchId, users = listOf(swiperId, swipedId), matchedAt = System.currentTimeMillis())
            val currentList = MockData.matchesFlow.value.toMutableList()
            currentList.add(0, newMatch)
            MockData.matchesFlow.value = currentList
            return Result.success(newMatch)
        }
        return Result.success(null)
    }

    override fun observeMatches(userId: String): Flow<List<Match>> {
        return MockData.matchesFlow.map { list -> list.filter { it.users.contains(userId) } }
    }

    override suspend fun blockUser(blockerId: String, blockedId: String): Result<Unit> {
        delay(200)
        return Result.success(Unit)
    }

    override suspend fun reportUser(reporterId: String, reportedId: String, reason: String): Result<Unit> {
        delay(200)
        return Result.success(Unit)
    }

    override suspend fun getBlockedUserIds(userId: String): Result<Set<String>> {
        delay(100)
        return Result.success(emptySet())
    }
}

class MockChatRepository : ChatRepository {
    override fun observeMessages(matchId: String): Flow<List<Message>> {
        // Return a mapped flow of the messages for this match
        return MockData.messagesFlow.map { it[matchId] ?: emptyList() }
    }

    override suspend fun sendMessage(matchId: String, senderId: String, text: String): Result<Unit> {
        val msg = Message(
            id = UUID.randomUUID().toString(),
            matchId = matchId,
            senderId = senderId,
            text = text,
            timestamp = System.currentTimeMillis()
        )
        val map = MockData.messagesFlow.value.toMutableMap()
        val list = map[matchId]?.toMutableList() ?: mutableListOf()
        list.add(msg)
        map[matchId] = list
        MockData.messagesFlow.value = map

        // Update match's last message
        val matches = MockData.matchesFlow.value.toMutableList()
        val index = matches.indexOfFirst { it.matchId == matchId }
        if (index != -1) {
            matches[index] = matches[index].copy(lastMessage = text)
            MockData.matchesFlow.value = matches
        }
        return Result.success(Unit)
    }
}
