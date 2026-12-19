package com.sidhant.sikka.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sidhant.sikka.data.ProfileRepository
import com.sidhant.sikka.data.UpiProfile
import com.sidhant.sikka.util.QrCodeGenerator
import com.sidhant.sikka.util.ShareCardGenerator
import com.sidhant.sikka.util.UpiUriBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SikkaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProfileRepository(application)
    private val _uiState = MutableStateFlow(SikkaUiState())
    val uiState: StateFlow<SikkaUiState> = _uiState.asStateFlow()
    private var qrGenerationJob: Job? = null

    init {
        viewModelScope.launch {
            combine(
                repository.profilesFlow,
                repository.activeProfileIdFlow,
                repository.brightnessBoostFlow
            ) { profiles, activeId, brightness ->
                Triple(profiles, activeId, brightness)
            }.collect { (profiles, activeId, brightness) ->
                val targetId = when {
                    activeId != null && profiles.any { it.id == activeId } -> activeId
                    profiles.isNotEmpty() -> profiles.first().id
                    else -> null
                }
                _uiState.update { current ->
                    current.copy(
                        profiles = profiles,
                        selectedProfileId = targetId,
                        isBrightnessBoostEnabled = brightness
                    )
                }
                regenerateQrCode()
            }
        }
    }

    fun onAmountChange(input: String) {
        val filtered = input.filter { it.isDigit() || it == '.' }
        if (filtered.count { it == '.' } > 1) return
        val dotIndex = filtered.indexOf('.')
        if (dotIndex >= 0 && filtered.length - dotIndex - 1 > 2) return

        _uiState.update { it.copy(amount = filtered) }
        regenerateQrCode()
    }

    fun onNoteChange(input: String) {
        val truncated = input.take(50)
        _uiState.update { it.copy(note = truncated) }
        regenerateQrCode()
    }

    fun selectProfile(profileId: String) {
        viewModelScope.launch {
            repository.setActiveProfileId(profileId)
        }
    }

    fun openAddProfileDialog() {
        _uiState.update {
            it.copy(isAddEditDialogOpen = true, editingProfile = null)
        }
    }

    fun openEditProfileDialog(profile: UpiProfile) {
        _uiState.update {
            it.copy(isAddEditDialogOpen = true, editingProfile = profile)
        }
    }

    fun dismissProfileDialog() {
        _uiState.update {
            it.copy(isAddEditDialogOpen = false, editingProfile = null)
        }
    }

    fun saveProfile(label: String, payeeName: String, upiId: String, colorIndex: Int) {
        val trimmedLabel = label.trim()
        val trimmedName = payeeName.trim()
        val trimmedUpi = upiId.trim()

        if (trimmedLabel.isBlank() || trimmedName.isBlank()) {
            _uiState.update { it.copy(userMessage = "Label and name cannot be empty") }
            return
        }

        if (!UpiUriBuilder.isValidUpiId(trimmedUpi)) {
            _uiState.update { it.copy(userMessage = "Invalid UPI ID format") }
            return
        }

        viewModelScope.launch {
            val currentEditing = _uiState.value.editingProfile
            val profile = if (currentEditing != null) {
                currentEditing.copy(
                    label = trimmedLabel,
                    payeeName = trimmedName,
                    upiId = trimmedUpi,
                    colorIndex = colorIndex
                )
            } else {
                UpiProfile(
                    label = trimmedLabel,
                    payeeName = trimmedName,
                    upiId = trimmedUpi,
                    colorIndex = colorIndex
                )
            }
            repository.saveProfile(profile)
            repository.setActiveProfileId(profile.id)
            dismissProfileDialog()
        }
    }

    fun moveProfile(profileId: String, delta: Int) {
        viewModelScope.launch {
            repository.moveProfile(profileId, delta)
        }
    }

    fun deleteProfile(profileId: String) {
        viewModelScope.launch {
            repository.deleteProfile(profileId)
            dismissProfileDialog()
        }
    }

    fun toggleBrightnessBoost(enabled: Boolean) {
        viewModelScope.launch {
            repository.setBrightnessBoost(enabled)
        }
    }

    fun openSettings() {
        _uiState.update { it.copy(isSettingsOpen = true) }
    }

    fun dismissSettings() {
        _uiState.update { it.copy(isSettingsOpen = false) }
    }

    fun clearUserMessage() {
        _uiState.update { it.copy(userMessage = null) }
    }

    fun copyUpiId(context: Context) {
        val profile = _uiState.value.activeProfile ?: return
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("UPI ID", profile.upiId)
        clipboard.setPrimaryClip(clip)
        _uiState.update { it.copy(userMessage = "UPI ID copied to clipboard") }
    }

    fun sharePaymentCard(context: Context) {
        val state = _uiState.value
        val profile = state.activeProfile ?: return
        val qrBitmap = state.qrBitmap ?: return

        ShareCardGenerator.shareCard(
            context = context,
            payeeName = profile.payeeName,
            upiId = profile.upiId,
            amount = state.amount,
            note = state.note,
            qrBitmap = qrBitmap
        )
    }

    fun savePaymentCard(context: Context) {
        val state = _uiState.value
        val profile = state.activeProfile ?: return
        val qrBitmap = state.qrBitmap ?: return

        viewModelScope.launch(Dispatchers.IO) {
            val success = ShareCardGenerator.saveCardToDevice(
                context = context,
                payeeName = profile.payeeName,
                upiId = profile.upiId,
                amount = state.amount,
                note = state.note,
                qrBitmap = qrBitmap
            )
            _uiState.update {
                it.copy(
                    userMessage = if (success) {
                        "Payment card saved to Pictures/Sikka"
                    } else {
                        "Failed to save image"
                    }
                )
            }
        }
    }

    fun savePaymentCardAsPdf(context: Context) {
        val state = _uiState.value
        val profile = state.activeProfile ?: return
        val qrBitmap = state.qrBitmap ?: return

        viewModelScope.launch(Dispatchers.IO) {
            val success = ShareCardGenerator.saveCardAsPdf(
                context = context,
                payeeName = profile.payeeName,
                upiId = profile.upiId,
                amount = state.amount,
                note = state.note,
                qrBitmap = qrBitmap
            )
            _uiState.update {
                it.copy(
                    userMessage = if (success) {
                        "Payment card saved as PDF to Downloads"
                    } else {
                        "Failed to save PDF"
                    }
                )
            }
        }
    }

    private fun regenerateQrCode() {
        val state = _uiState.value
        val profile = state.activeProfile
        if (profile == null || !UpiUriBuilder.isValidUpiId(profile.upiId)) {
            qrGenerationJob?.cancel()
            _uiState.update { it.copy(qrBitmap = null, upiUri = "") }
            return
        }

        val uri = UpiUriBuilder.buildUri(
            upiId = profile.upiId,
            payeeName = profile.payeeName,
            amount = state.amount,
            note = state.note
        )

        if (uri == state.upiUri && state.qrBitmap != null) return

        qrGenerationJob?.cancel()
        _uiState.update { it.copy(qrBitmap = null, upiUri = uri) }

        qrGenerationJob = viewModelScope.launch {
            val bitmap = withContext(Dispatchers.Default) {
                QrCodeGenerator.generate(uri, 512)
            }

            _uiState.update { current ->
                if (current.upiUri == uri) {
                    current.copy(qrBitmap = bitmap)
                } else {
                    current
                }
            }
        }
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SikkaViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return SikkaViewModel(application) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
