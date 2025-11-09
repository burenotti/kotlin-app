package ru.mirea.tweets.utils

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import ru.mirea.tweets.TweetsApplication

class SharedPreferencesManager(context: Context) {
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(
        TweetsApplication.PREFERENCES_NAME,
        Context.MODE_PRIVATE
    )
    private val gson = Gson()

    fun saveSearchHistory(history: List<String>) {
        val json = gson.toJson(history)
        sharedPreferences.edit()
            .putString(TweetsApplication.KEY_SEARCH_HISTORY, json)
            .apply()
    }

    fun getSearchHistory(): List<String> {
        val json = sharedPreferences.getString(TweetsApplication.KEY_SEARCH_HISTORY, null)
        return if (json != null) {
            val type = object : TypeToken<List<String>>() {}.type
            gson.fromJson(json, type)
        } else {
            emptyList()
        }
    }

    fun clearSearchHistory() {
        sharedPreferences.edit()
            .remove(TweetsApplication.KEY_SEARCH_HISTORY)
            .apply()
    }

    fun isDarkTheme(): Boolean {
        return sharedPreferences.getBoolean(TweetsApplication.KEY_DARK_THEME, false)
    }
}
