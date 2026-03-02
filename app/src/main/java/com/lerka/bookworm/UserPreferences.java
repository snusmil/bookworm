package com.lerka.bookworm;

import android.content.Context;
import android.content.SharedPreferences;

public class UserPreferences {

    private static final String PREFS_NAME = "BookwormPrefs";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USER_NAME = "userName";
    private static final String KEY_DAILY_GOAL = "dailyGoal";
    private static final String KEY_THEME = "theme";
    private static final String KEY_WISHLIST = "wishlist";

    private SharedPreferences prefs;

    public UserPreferences(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    // Сохранение ID пользователя
    public void saveUserId(int userId) {
        prefs.edit().putInt(KEY_USER_ID, userId).apply();
    }

    public int getUserId() {
        return prefs.getInt(KEY_USER_ID, -1);
    }

    // Сохранение имени пользователя
    public void saveUserName(String name) {
        prefs.edit().putString(KEY_USER_NAME, name).apply();
    }

    public String getUserName() {
        return prefs.getString(KEY_USER_NAME, "");
    }

    // Дневная цель чтения (в минутах)
    public void saveDailyGoal(int minutes) {
        prefs.edit().putInt(KEY_DAILY_GOAL, minutes).apply();
    }

    public int getDailyGoal() {
        return prefs.getInt(KEY_DAILY_GOAL, 60); // 60 минут по умолчанию
    }

    // Тема приложения (0=светлая, 1=темная, 2=системная)
    public void saveTheme(int theme) {
        prefs.edit().putInt(KEY_THEME, theme).apply();
    }

    public int getTheme() {
        return prefs.getInt(KEY_THEME, 2); // Системная по умолчанию
    }

    // Список желаний
    public void saveWishlist(String wishlist) {
        prefs.edit().putString(KEY_WISHLIST, wishlist).apply();
    }

    public String getWishlist() {
        return prefs.getString(KEY_WISHLIST, "");
    }

    // Очистка всех данных (для выхода)
    public void clearAll() {
        prefs.edit().clear().apply();
    }

    // Проверка, авторизован ли пользователь
    public boolean isLoggedIn() {
        return getUserId() != -1;
    }
}