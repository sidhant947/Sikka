package com.sidhant.sikka.data

import org.json.JSONObject
import java.util.UUID

data class UpiProfile(
    val id: String = UUID.randomUUID().toString(),
    val label: String,
    val payeeName: String,
    val upiId: String,
    val colorIndex: Int = 0
) {
    fun toJson(): JSONObject {
        return JSONObject().apply {
            put("id", id)
            put("label", label)
            put("payeeName", payeeName)
            put("upiId", upiId)
            put("colorIndex", colorIndex)
        }
    }

    companion object {
        fun fromJson(json: JSONObject): UpiProfile {
            return UpiProfile(
                id = json.optString("id", UUID.randomUUID().toString()),
                label = json.getString("label"),
                payeeName = json.getString("payeeName"),
                upiId = json.getString("upiId"),
                colorIndex = json.optInt("colorIndex", 0)
            )
        }
    }
}
