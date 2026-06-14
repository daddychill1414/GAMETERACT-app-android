package com.gameteract.app.ui.onboarding

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gameteract.app.di.AppContainer
import com.gameteract.app.domain.model.Platform
import com.gameteract.app.domain.model.UserProfile
import com.gameteract.app.domain.repository.AuthRepository
import com.gameteract.app.domain.repository.ProfileRepository
import com.gameteract.app.domain.repository.StorageRepository
import android.net.Uri
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * ViewModel for the multi-step onboarding flow.
 * Manages state across 5 steps and saves the final profile to Firestore.
 */
class OnboardingViewModel(
    private val authRepository: AuthRepository = AppContainer.authRepository,
    private val profileRepository: ProfileRepository = AppContainer.profileRepository,
    private val storageRepository: StorageRepository = AppContainer.storageRepository
) : ViewModel() {

    companion object {
        const val TOTAL_STEPS = 5
    }

    // Current step (0-indexed)
    var currentStep by mutableIntStateOf(0)
        private set

    // Step 1: Gamer Tag
    var gamerTag by mutableStateOf("")
        private set

    // Step 2: Platform
    var selectedPlatform by mutableStateOf(Platform.PC)
        private set

    // Step 3: Top Games
    val topGames = mutableStateListOf<String>()
    var gameInput by mutableStateOf("")
        private set

    // Step 4: Playstyle Sliders
    var aggression by mutableFloatStateOf(0.5f)
        private set
    var teamwork by mutableFloatStateOf(0.5f)
        private set
    var strategy by mutableFloatStateOf(0.5f)
        private set

    // Step 5: Bio & Avatar
    var bio by mutableStateOf("")
        private set
    var avatarUri by mutableStateOf<Uri?>(null)
        private set

    // State
    var isLoading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var onboardingComplete by mutableStateOf(false)
        private set

    val progress: Float
        get() = (currentStep + 1).toFloat() / TOTAL_STEPS

    val canProceed: Boolean
        get() = when (currentStep) {
            0 -> gamerTag.isNotBlank() && gamerTag.length >= 3
            1 -> true // platform always has a default
            2 -> topGames.isNotEmpty()
            3 -> true // sliders always have values
            4 -> true // bio is optional
            else -> false
        }

    fun onGamerTagChange(value: String) {
        if (value.length <= 20) {
            gamerTag = value
        }
    }

    fun onPlatformSelect(platform: Platform) {
        selectedPlatform = platform
    }

    fun onGameInputChange(value: String) {
        gameInput = value
    }

    fun addGame() {
        val game = gameInput.trim()
        if (game.isNotBlank() && topGames.size < 5 && game !in topGames) {
            topGames.add(game)
            gameInput = ""
        }
    }

    fun removeGame(game: String) {
        topGames.remove(game)
    }

    fun onAggressionChange(value: Float) {
        aggression = value
    }

    fun onTeamworkChange(value: Float) {
        teamwork = value
    }

    fun onStrategyChange(value: Float) {
        strategy = value
    }

    fun onBioChange(value: String) {
        if (value.length <= 200) {
            bio = value
        }
    }

    fun onAvatarSelected(uri: Uri?) {
        avatarUri = uri
    }

    fun nextStep() {
        if (currentStep < TOTAL_STEPS - 1 && canProceed) {
            currentStep++
        } else if (currentStep == TOTAL_STEPS - 1) {
            saveProfile()
        }
    }

    fun previousStep() {
        if (currentStep > 0) {
            currentStep--
        }
    }

    private fun saveProfile() {
        val uid = authRepository.currentUserId ?: run {
            error = "Not authenticated"
            return
        }

        viewModelScope.launch {
            isLoading = true
            error = null
            
            val result = withTimeoutOrNull(15_000L) {
                var avatarUrl: String? = null
                if (avatarUri != null) {
                    val uploadResult = storageRepository.uploadProfilePicture(uid, avatarUri!!)
                    if (uploadResult.isSuccess) {
                        avatarUrl = uploadResult.getOrNull()
                    } else {
                        throw Exception(uploadResult.exceptionOrNull()?.message ?: "Failed to upload avatar")
                    }
                }

                val profile = UserProfile(
                    uid = uid,
                    gamerTag = gamerTag.trim(),
                    platform = selectedPlatform,
                    topGames = topGames.toList(),
                    aggression = aggression,
                    teamwork = teamwork,
                    strategy = strategy,
                    bio = bio.trim(),
                    avatarUrl = avatarUrl,
                    createdAt = System.currentTimeMillis()
                )

                profileRepository.saveProfile(profile)
            }

            if (result == null) {
                error = "Connection timed out. Please check your internet or Firebase Storage rules."
            } else {
                result.fold(
                    onSuccess = {
                        onboardingComplete = true
                    },
                    onFailure = { e ->
                        error = e.message ?: "Failed to save profile"
                    }
                )
            }
            isLoading = false
        }
    }
}
