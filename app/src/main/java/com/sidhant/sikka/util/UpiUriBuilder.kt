package com.sidhant.sikka.util

import java.net.URLDecoder
import java.net.URLEncoder
import java.util.Locale

data class ScannedUpi(
    val upiId: String,
    val payeeName: String?,
    val amount: String?,
    val note: String?,
    val isValid: Boolean
)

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

    fun parseUpi(raw: String): ScannedUpi? {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("upi://", ignoreCase = true)) {
            return if (trimmed.contains("@")) {
                ScannedUpi(trimmed, null, null, null, isValidUpiId(trimmed))
            } else null
        }
        val params = mutableMapOf<String, String>()
        trimmed.substringAfter("?", "").split("&").forEach { part ->
            val key = part.substringBefore("=").lowercase(Locale.US)
            if (key.isNotEmpty()) {
                params[key] = URLDecoder.decode(part.substringAfter("=", ""), "UTF-8")
            }
        }
        val pa = params["pa"]?.trim().orEmpty()
        if (pa.isEmpty()) return null
        return ScannedUpi(
            upiId = pa,
            payeeName = params["pn"]?.trim()?.takeIf { it.isNotEmpty() },
            amount = params["am"]?.trim()?.takeIf { it.isNotEmpty() },
            note = params["tn"]?.trim()?.takeIf { it.isNotEmpty() },
            isValid = isValidUpiId(pa)
        )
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
