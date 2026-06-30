package com.lunaloui.habittracker.model

import org.json.JSONArray
import org.json.JSONObject

data class UserProfile(
    var role: String = "",
    var busyBlocks: MutableList<BusyBlock> = mutableListOf(),
    var onboarded: Boolean = false
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("role", role)
        put("onboarded", onboarded)
        val arr = JSONArray()
        busyBlocks.forEach { arr.put(it.toJson()) }
        put("busyBlocks", arr)
    }

    companion object {
        fun fromJson(json: JSONObject): UserProfile {
            val blocks = mutableListOf<BusyBlock>()
            val arr = json.optJSONArray("busyBlocks")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    blocks.add(BusyBlock.fromJson(arr.getJSONObject(i)))
                }
            }
            return UserProfile(
                role = json.optString("role", ""),
                busyBlocks = blocks,
                onboarded = json.optBoolean("onboarded", false)
            )
        }
    }
}
