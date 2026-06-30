package com.lunaloui.habittracker.model

import org.json.JSONObject

/**
 * Satu rentang waktu sibuk pengguna, misalnya "Sekolah 07:00 - 15:00".
 */
data class BusyBlock(
    val label: String,
    val startHour: Int,
    val startMinute: Int,
    val endHour: Int,
    val endMinute: Int
) {
    fun displayRange(): String {
        val start = String.format("%02d:%02d", startHour, startMinute)
        val end = String.format("%02d:%02d", endHour, endMinute)
        return "$start–$end"
    }

    fun toJson(): JSONObject = JSONObject().apply {
        put("label", label)
        put("startHour", startHour)
        put("startMinute", startMinute)
        put("endHour", endHour)
        put("endMinute", endMinute)
    }

    companion object {
        fun fromJson(json: JSONObject): BusyBlock = BusyBlock(
            label = json.getString("label"),
            startHour = json.getInt("startHour"),
            startMinute = json.getInt("startMinute"),
            endHour = json.getInt("endHour"),
            endMinute = json.getInt("endMinute")
        )
    }
}
