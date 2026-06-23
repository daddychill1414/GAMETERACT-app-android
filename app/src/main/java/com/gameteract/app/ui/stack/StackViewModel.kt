package com.gameteract.app.ui.stack

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gameteract.app.di.AppContainer
import com.gameteract.app.domain.model.Match
import com.gameteract.app.domain.model.SwipeAction
import com.gameteract.app.domain.model.UserProfile
import com.gameteract.app.domain.repository.AuthRepository
import com.gameteract.app.domain.repository.MatchRepository
import com.gameteract.app.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

/**
 * ViewModel for The Stack (swipe card deck).
 * Manages the discoverable profiles list, swipe actions, and match detection.
 */
class StackViewModel(
    private val authRepository: AuthRepository = AppContainer.authRepository,
    private val profileRepository: ProfileRepository = AppContainer.profileRepository,
    private val matchRepository: MatchRepository = AppContainer.matchRepository
) : ViewModel() {

    var profiles by mutableStateOf<List<UserProfile>>(emptyList())
        private set
    var currentIndex by mutableStateOf(0)
        private set
    var isLoading by mutableStateOf(true)
        private set
    var matchPopup by mutableStateOf<Match?>(null)
        private set
    var swipedIds by mutableStateOf<Set<String>>(emptySet())
        private set

    val currentProfile: UserProfile?
        get() {
            val available = profiles.filter { it.uid !in swipedIds }
            return available.getOrNull(0)
        }

    val nextProfile: UserProfile?
        get() {
            val available = profiles.filter { it.uid !in swipedIds }
            return available.getOrNull(1)
        }

    val hasProfiles: Boolean
        get() = currentProfile != null

    init {
        loadProfiles()
    }

    private fun loadProfiles() {
        val uid = authRepository.currentUserId ?: return

        viewModelScope.launch {
            // 1. Fetch blocked users
            val blockedIds = matchRepository.getBlockedUserIds(uid).getOrDefault(emptySet())
            
            // 2. Fetch matched users (so we don't show them again)
            val matchedIds = matchRepository.getMatchedUserIds(uid).getOrDefault(emptySet())

            // 3. Fetch recently swiped users (24 hour cooldown)
            // 24 hours * 60 minutes * 60 seconds * 1000 ms
            val cooldownMs = 24 * 60 * 60 * 1000L
            val recentSwipedIds = matchRepository.getRecentlySwipedIds(uid, cooldownMs).getOrDefault(emptySet())

            // Pre-populate swipedIds with recently swiped so they don't appear
            swipedIds = swipedIds + recentSwipedIds
            
            val excludedIds = blockedIds + matchedIds

            // 4. Fetch discoverable profiles
            profileRepository.getDiscoverableProfiles(uid)
                .catch { /* handle error silently for now */ }
                .collect { discoveredProfiles ->
                    profiles = discoveredProfiles.filter { it.uid !in excludedIds }
                    isLoading = false
                }
        }
    }

    fun onSwipe(direction: SwipeAction) {
        val uid = authRepository.currentUserId ?: return
        val profile = currentProfile ?: return

        // Immediately add to swiped set for UI responsiveness
        swipedIds = swipedIds + profile.uid

        viewModelScope.launch {
            matchRepository.recordSwipe(uid, profile.uid, direction).fold(
                onSuccess = { match ->
                    if (match != null) {
                        matchPopup = match
                    }
                },
                onFailure = { /* handle error */ }
            )
        }
    }

    fun dismissMatchPopup() {
        matchPopup = null
    }
}
