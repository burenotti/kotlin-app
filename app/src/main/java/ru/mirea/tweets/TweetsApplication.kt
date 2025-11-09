package ru.mirea.tweets

import android.app.Application
import ru.mirea.tweets.api.RetrofitInstance

class TweetsApplication : Application() {
    var darkTheme = false
        private set

    override fun onCreate() {
        super.onCreate()

        // Инициализируем Retrofit с TokenManager
        RetrofitInstance.initialize(this)

        // Загружаем сохраненную настройку темы
        val sharedPrefs = getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE)
        darkTheme = sharedPrefs.getBoolean(KEY_DARK_THEME, false)
    }

    fun switchTheme(darkThemeEnabled: Boolean) {
        darkTheme = darkThemeEnabled

        // Сохраняем настройку
        getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_DARK_THEME, darkThemeEnabled)
            .apply()
    }

    companion object {
        const val PREFERENCES_NAME = "tweets_preferences"
        const val KEY_DARK_THEME = "dark_theme"
        const val KEY_SEARCH_HISTORY = "search_history"
    }
}