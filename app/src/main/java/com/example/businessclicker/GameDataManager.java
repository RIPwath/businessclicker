package com.example.businessclicker;

import android.content.Context;
import android.content.SharedPreferences;

public class GameDataManager {
    private static final String PREFS_NAME = "game_prefs";
    
    // Data keys
    private static final String KEY_DOLLARS = "dollars";
    private static final String KEY_LEVEL = "level";
    private static final String KEY_LEVEL_PROGRESS = "level_progress";
    private static final String KEY_SOUND_VOLUME = "sound_volume";
    private static final String KEY_MUSIC_VOLUME = "music_volume";
    private static final String KEY_VIBRATION_ENABLED = "vibration_enabled";
    private static final String KEY_RAIN_ENABLED = "rain_enabled";
    private static final String KEY_SNOW_ENABLED = "snow_enabled";
    private static final String KEY_LANGUAGE = "language";
    private static final String KEY_BUSINESS_LEVEL_PREFIX = "business_level_";
    
    // Статистика
    private static final String KEY_TOTAL_EARNED = "total_earned";
    private static final String KEY_TOTAL_CLICKS = "total_clicks";
    private static final String KEY_PLAYTIME_SECONDS = "playtime_seconds";
    private static final String KEY_TOTAL_BUILDINGS = "total_buildings";
    
    private SharedPreferences prefs;
    
    public GameDataManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
    
    public void saveGameData(int dollars, int level, int levelProgress, float soundVolume, 
                            float musicVolume, boolean vibrationEnabled, boolean rainEnabled, 
                            boolean snowEnabled, String language, Business[] businesses) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(KEY_DOLLARS, dollars);
        editor.putInt(KEY_LEVEL, level);
        editor.putInt(KEY_LEVEL_PROGRESS, levelProgress);
        editor.putFloat(KEY_SOUND_VOLUME, soundVolume);
        editor.putFloat(KEY_MUSIC_VOLUME, musicVolume);
        editor.putBoolean(KEY_VIBRATION_ENABLED, vibrationEnabled);
        editor.putBoolean(KEY_RAIN_ENABLED, rainEnabled);
        editor.putBoolean(KEY_SNOW_ENABLED, snowEnabled);
        editor.putString(KEY_LANGUAGE, language);
        
        // Count total buildings
        int totalBuildings = 0;
        for (int i = 0; i < businesses.length; i++) {
            if (businesses[i].level > 0) {
                totalBuildings++;
            }
            editor.putInt(KEY_BUSINESS_LEVEL_PREFIX + i, businesses[i].level);
        }
        editor.putInt(KEY_TOTAL_BUILDINGS, totalBuildings);
        
        editor.apply();
    }
    
    public int loadDollars() {
        return prefs.getInt(KEY_DOLLARS, 1608);
    }
    
    public int loadLevel() {
        return prefs.getInt(KEY_LEVEL, 3);
    }
    
    public int loadLevelProgress() {
        return prefs.getInt(KEY_LEVEL_PROGRESS, 12);
    }
    
    public float loadSoundVolume() {
        return prefs.getFloat(KEY_SOUND_VOLUME, 1.0f);
    }
    
    public float loadMusicVolume() {
        return prefs.getFloat(KEY_MUSIC_VOLUME, 0.5f);
    }
    
    public boolean loadVibrationEnabled() {
        return prefs.getBoolean(KEY_VIBRATION_ENABLED, true);
    }
    
    public boolean loadRainEnabled() {
        return prefs.getBoolean(KEY_RAIN_ENABLED, false);
    }
    
    public boolean loadSnowEnabled() {
        return prefs.getBoolean(KEY_SNOW_ENABLED, false);
    }
    
    public String loadLanguage() {
        return prefs.getString(KEY_LANGUAGE, "en"); // Default to English
    }
    
    public void saveLanguage(String language) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_LANGUAGE, language);
        editor.apply();
    }
    
    public void loadBusinessLevels(Business[] businesses) {
        for (int i = 0; i < businesses.length; i++) {
            // Default values depend on the business index
            int defaultLevel = 0;
            if (i <= 1) {
                defaultLevel = i == 1 ? 5 : 0; // Software starts at level 5
            } else if (i == 2) {
                defaultLevel = 2; // Finance starts at level 2
            }
            
            businesses[i].level = prefs.getInt(KEY_BUSINESS_LEVEL_PREFIX + i, defaultLevel);
        }
    }
    
    // Методы для сохранения статистики
    public void saveTotalEarned(long totalEarned) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putLong(KEY_TOTAL_EARNED, totalEarned);
        editor.apply();
    }
    
    public void saveTotalClicks(int totalClicks) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(KEY_TOTAL_CLICKS, totalClicks);
        editor.apply();
    }
    
    public void savePlaytimeSeconds(long playtimeSeconds) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putLong(KEY_PLAYTIME_SECONDS, playtimeSeconds);
        editor.apply();
    }
    
    public void saveTotalBuildings(int totalBuildings) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(KEY_TOTAL_BUILDINGS, totalBuildings);
        editor.apply();
    }
    
    public int loadTotalBuildings() {
        return prefs.getInt(KEY_TOTAL_BUILDINGS, 0);
    }
    
    // Методы для загрузки статистики
    public long loadTotalEarned() {
        return prefs.getLong(KEY_TOTAL_EARNED, 0);
    }
    
    public int loadTotalClicks() {
        return prefs.getInt(KEY_TOTAL_CLICKS, 0);
    }
    
    public long loadPlaytimeSeconds() {
        return prefs.getLong(KEY_PLAYTIME_SECONDS, 0);
    }
}