package com.sidhant.sikka.util

import java.net.URLEncoder
import java.util.Locale

object UpiUriBuilder {
    fun isValidUpiId(upiId: String): Boolean {
        val trimmed = upiId.trim()
        if (trimmed.isEmpty() || trimmed.contains(" ")) return false
        val parts = trimmed.split("@")
        return parts.size == 2 && parts[0].isNotEmpty() && parts[1].isNotEmpty()
    }

    fun formatAmount(amountInput: String?): String? {
        if (amountInput.isNullOrBlank()) return null
        val cleaned = amountInput.trim().replace(",", "")
        val parsed = cleaned.toDoubleOrNull() ?: return null
        if (parsed <= 0.0) return null
        return String.format(Locale.US, "%.2f", parsed)
    }

    fun buildUri(
        upiId: String,
        payeeName: String,
        amount: String? = null,
        note: String? = null
    ): String {
        val cleanUpi = upiId.trim()
        val cleanName = payeeName.trim()
        val formattedAmount = formatAmount(amount)
        val cleanNote = note?.trim()?.take(50)

        val builder = StringBuilder("upi://pay?")
        builder.append("pa=").append(encode(cleanUpi))
        builder.append("&pn=").append(encode(cleanName))
        builder.append("&cu=INR")

        if (formattedAmount != null) {
            builder.append("&am=").append(encode(formattedAmount))
        }

        if (!cleanNote.isNullOrBlank()) {
            builder.append("&tn=").append(encode(cleanNote))
        }

        return builder.toString()
    }

    private fun encode(value: String): String {
        return URLEncoder.encode(value, "UTF-8").replace("+", "%20")
    }
}
