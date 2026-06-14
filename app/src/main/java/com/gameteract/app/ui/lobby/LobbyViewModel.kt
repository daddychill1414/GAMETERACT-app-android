package com.gameteract.app.ui.lobby

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gameteract.app.di.AppContainer
import com.gameteract.app.domain.model.Match
import com.gameteract.app.domain.model.UserProfile
import com.gameteract.app.domain.repository.AuthRepository
import com.gameteract.app.domain.repository.MatchRepository
import com.gameteract.app.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

/**
 * Represents a match enriched with the other user's profile data for display.
 */
data class MatchItem(
    val match: Match,
    val otherProfile: UserProfile
)

/**
 * ViewModel for the Lobby screen.
 * Observes matches in real-time and fetches the associated user profiles.
 */
class LobbyViewModel(
    private val authRepository: AuthRepository = AppContainer.authRepository,
    private val matchRepository: MatchRepository = AppContainer.matchRepository,
    private val profileRepository: ProfileRepository = AppContainer.profileRepository
) : ViewModel() {

    var matches by mutableStateOf<List<MatchItem>>(emptyList())
        private set
    var isLoading by mutableStateOf(true)
        private set

    init {
        observeMatches()
    }

    private fun observeMatches() {
        val currentUserId = authRepository.currentUserId ?: return

        viewModelScope.launch {
            val blockedIds = matchRepository.getBlockedUserIds(currentUserId).getOrDefault(emptySet())
            
            matchRepository.observeMatches(currentUserId)
                .catch {
                    isLoading = false
                    // Handle error
                }
                .collect { matchList ->
                    // For each match, we need to load the other user's profile
                    val enrichedMatches = mutableListOf<MatchItem>()

                    for (match in matchList) {
                        val otherUserId = match.users.firstOrNull { it != currentUserId }
                        if (otherUserId != null && otherUserId !in blockedIds) {
                            val profileResult = profileRepository.getProfile(otherUserId)
                            profileResult.onSuccess { profile ->
                                enrichedMatches.add(MatchItem(match, profile))
                            }
                        }
                    }

                    matches = enrichedMatches.sortedByDescending { it.match.matchedAt }
                    isLoading = false
                }
        }
    }
}
