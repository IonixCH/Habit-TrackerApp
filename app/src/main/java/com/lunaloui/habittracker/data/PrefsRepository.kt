package com.lunaloui.habittracker.data

import android.content.Context
import android.content.SharedPreferences
import com.lunaloui.habittracker.model.Habit
import com.lunaloui.habittracker.model.UserProfile
import org.json.JSONArray
import org.json.JSONObject

/**
 * Penyimpanan lokal sederhana berbasis SharedPreferences. Tidak butuh login
 * atau koneksi internet — semua data tersimpan di perangkat pengguna.
 */
class PrefsRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadProfile(): UserProfile? {
        val raw = prefs.getString(KEY_PROFILE, null) ?: return null
        return try {
            UserProfile.fromJson(JSONObject(raw))
        } catch (e: Exception) {
            null
        }
    }

    fun saveProfile(profile: UserProfile) {
        prefs.edit().putString(KEY_PROFILE, profile.toJson().toString()).apply()
    }

    fun loadHabits(): MutableList<Habit> {
        val raw = prefs.getString(KEY_HABITS, null) ?: return mutableListOf()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<Habit>()
            for (i in 0 until arr.length()) {
                list.add(Habit.fromJson(arr.getJSONObject(i)))
            }
            list
        } catch (e: Exception) {
            mutableListOf()
        }
    }

    fun saveHabits(habits: List<Habit>) {
        val arr = JSONArray()
        habits.forEach { arr.put(it.toJson()) }
        prefs.edit().putString(KEY_HABITS, arr.toString()).apply()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "habit_tracker_prefs"
        private const val KEY_PROFILE = "profile"
        private const val KEY_HABITS = "habits"
    }
}
