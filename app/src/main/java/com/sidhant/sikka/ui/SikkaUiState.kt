package com.sidhant.sikka.ui

import android.graphics.Bitmap
import com.sidhant.sikka.data.UpiProfile
import com.sidhant.sikka.util.UpiUriBuilder

data class SikkaUiState(
    val profiles: List<UpiProfile> = emptyList(),
    val selectedProfileId: String? = null,
    val amount: String = "",
    val note: String = "",
    val qrBitmap: Bitmap? = null,
    val upiUri: String = "",
    val isBrightnessBoostEnabled: Boolean = false,
    val isAddEditDialogOpen: Boolean = false,
    val editingProfile: UpiProfile? = null,
    val isSettingsOpen: Boolean = false,
    val userMessage: String? = null
) {
    val activeProfile: UpiProfile?
        get() = profiles.firstOrNull { it.id == selectedProfileId } ?: profiles.firstOrNull()

    val isValidPayment: Boolean
        get() {
            val current = activeProfile ?: return false
            return UpiUriBuilder.isValidUpiId(current.upiId) && current.payeeName.isNotBlank()
        }
}
