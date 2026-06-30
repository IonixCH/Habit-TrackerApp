package com.lunaloui.habittracker.model

import org.json.JSONObject
import java.util.UUID

/**
 * Satu kebiasaan (habit) yang dilacak pengguna setiap hari.
 *
 * [lastDoneDate] disimpan dalam format "yyyy-MM-dd". Habit dianggap selesai
 * hari ini jika lastDoneDate sama dengan tanggal hari ini.
 */
data class Habit(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val timeLabel: String,
    var streak: Int = 0,
    var lastDoneDate: String? = null,
    var isCustom: Boolean = false
) {
    fun isDoneOn(todayKey: String): Boolean = lastDoneDate == todayKey

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("timeLabel", timeLabel)
        put("streak", streak)
        put("lastDoneDate", lastDoneDate ?: "")
        put("isCustom", isCustom)
    }

    companion object {
        fun fromJson(json: JSONObject): Habit = Habit(
            id = json.getString("id"),
            name = json.getString("name"),
            timeLabel = json.getString("timeLabel"),
            streak = json.optInt("streak", 0),
            lastDoneDate = json.optString("lastDoneDate", "").ifEmpty { null },
            isCustom = json.optBoolean("isCustom", false)
        )
    }
}
