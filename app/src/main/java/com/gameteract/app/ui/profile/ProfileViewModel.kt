package com.gameteract.app.ui.profile

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * ViewModel for the Profile screen.
 * Supports a read-only view mode and an edit mode that allows
 * changing the avatar, gamer tag, platform, top games, playstyle, and bio.
 */
class ProfileViewModel(
    private val authRepository: AuthRepository = AppContainer.authRepository,
    private val profileRepository: ProfileRepository = AppContainer.profileRepository,
    private val storageRepository: StorageRepository = AppContainer.storageRepository
) : ViewModel() {

    // ── Read-only state ─────────────────────────────────────────────────────

    var profile by mutableStateOf<UserProfile?>(null)
        private set

    var isLoading by mutableStateOf(true)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    // ── Edit mode state ─────────────────────────────────────────────────────

    var isEditing by mutableStateOf(false)
        private set

    var isSaving by mutableStateOf(false)
        private set

    var saveSuccess by mutableStateOf(false)
        private set

    // Editable field copies (populated when entering edit mode)
    var editGamerTag by mutableStateOf("")
        private set
    var editPlatform by mutableStateOf(Platform.PC)
        private set
    val editTopGames = mutableStateListOf<String>()
    var editGameInput by mutableStateOf("")
        private set
    var editAggression by mutableFloatStateOf(0.5f)
        private set
    var editTeamwork by mutableFloatStateOf(0.5f)
        private set
    var editStrategy by mutableFloatStateOf(0.5f)
        private set
    var editBio by mutableStateOf("")
        private set
    var editAvatarUri by mutableStateOf<Uri?>(null)
        private set

    init {
        loadProfile()
    }

    private fun loadProfile() {
        val uid = authRepository.currentUserId ?: return

        viewModelScope.launch {
            isLoading = true
            profileRepository.getProfile(uid).fold(
                onSuccess = { profile = it },
                onFailure = { error = it.message }
            )
            isLoading = false
        }
    }

    // ── Edit mode controls ──────────────────────────────────────────────────

    /** Enter edit mode — copies current profile values into editable fields. */
    fun startEditing() {
        val p = profile ?: return
        editGamerTag = p.gamerTag
        editPlatform = p.platform
        editTopGames.clear()
        editTopGames.addAll(p.topGames)
        editGameInput = ""
        editAggression = p.aggression
        editTeamwork = p.teamwork
        editStrategy = p.strategy
        editBio = p.bio
        editAvatarUri = null
        error = null
        saveSuccess = false
        isEditing = true
    }

    /** Cancel edit mode — discards all unsaved changes. */
    fun cancelEditing() {
        isEditing = false
        error = null
        saveSuccess = false
    }

    // ── Field change handlers ───────────────────────────────────────────────

    fun onEditGamerTagChange(value: String) {
        if (value.length <= 20) editGamerTag = value
    }

    fun onEditPlatformSelect(platform: Platform) {
        editPlatform = platform
    }

    fun onEditGameInputChange(value: String) {
        editGameInput = value
    }

    fun addEditGame() {
        val game = editGameInput.trim()
        if (game.isNotBlank() && editTopGames.size < 5 && game !in editTopGames) {
            editTopGames.add(game)
            editGameInput = ""
        }
    }

    fun removeEditGame(game: String) {
        editTopGames.remove(game)
    }

    fun onEditAggressionChange(value: Float) { editAggression = value }
    fun onEditTeamworkChange(value: Float) { editTeamwork = value }
    fun onEditStrategyChange(value: Float) { editStrategy = value }

    fun onEditBioChange(value: String) {
        if (value.length <= 200) editBio = value
    }

    fun onEditAvatarSelected(uri: Uri?) {
        editAvatarUri = uri
    }

    // ── Save ────────────────────────────────────────────────────────────────

    /** Validates and saves the edited profile. Uploads a new avatar if selected. */
    fun saveProfile() {
        val uid = authRepository.currentUserId ?: run {
            error = "Not authenticated"
            return
        }

        if (editGamerTag.isBlank() || editGamerTag.length < 3) {
            error = "Gamer Tag must be at least 3 characters"
            return
        }
        if (editTopGames.isEmpty()) {
            error = "Add at least one game"
            return
        }

        viewModelScope.launch {
            isSaving = true
            error = null
            saveSuccess = false

            val result = withTimeoutOrNull(15_000L) {
                // Upload new avatar if one was picked
                var avatarUrl = profile?.avatarUrl
                if (editAvatarUri != null) {
                    val uploadResult = storageRepository.uploadProfilePicture(uid, editAvatarUri!!)
                    if (uploadResult.isSuccess) {
                        avatarUrl = uploadResult.getOrNull()
                    } else {
                        return@withTimeoutOrNull Result.failure(
                            Exception(uploadResult.exceptionOrNull()?.message ?: "Failed to upload avatar")
                        )
                    }
                }

                val updatedProfile = UserProfile(
                    uid = uid,
                    gamerTag = editGamerTag.trim(),
                    platform = editPlatform,
                    topGames = editTopGames.toList(),
                    aggression = editAggression,
                    teamwork = editTeamwork,
                    strategy = editStrategy,
                    bio = editBio.trim(),
                    avatarUrl = avatarUrl,
                    createdAt = profile?.createdAt ?: System.currentTimeMillis()
                )

                profileRepository.saveProfile(updatedProfile)
            }

            if (result == null) {
                error = "Connection timed out. Please check your internet."
            } else {
                result.fold(
                    onSuccess = {
                        // Refresh the profile from the server to pick up any changes
                        loadProfile()
                        isEditing = false
                        saveSuccess = true
                    },
                    onFailure = { e ->
                        error = e.message ?: "Failed to save profile"
                    }
                )
            }
            isSaving = false
        }
    }

    // ── Logout ──────────────────────────────────────────────────────────────

    fun logOut(onLogOutSuccess: () -> Unit) {
        authRepository.signOut()
        onLogOutSuccess()
    }
}
