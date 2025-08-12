package com.example.businessclicker;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import java.util.Locale;

public class LanguageManager {
    
    private static final String ENGLISH = "en";
    private static final String RUSSIAN = "ru";
    
    private Context context;
    private GameDataManager dataManager;
    
    public LanguageManager(Context context, GameDataManager dataManager) {
        this.context = context;
        this.dataManager = dataManager;
    }
    
    /**
     * Sets the app's locale to the saved language preference
     * @return The language code that was applied
     */
    public String applyLanguage() {
        String languageCode = dataManager.loadLanguage();
        setLocale(languageCode);
        return languageCode;
    }
    
    /**
     * Toggle between English and Russian
     * @return The new language code after toggling
     */
    public String toggleLanguage() {
        String currentLanguage = dataManager.loadLanguage();
        String newLanguage = ENGLISH.equals(currentLanguage) ? RUSSIAN : ENGLISH;
        
        // Save the new language preference
        dataManager.saveLanguage(newLanguage);
        
        // Apply the new language
        setLocale(newLanguage);
        
        return newLanguage;
    }
    
    /**
     * Change the app's locale based on language code
     * @param languageCode The language code (e.g., "en", "ru")
     */
    private void setLocale(String languageCode) {
        Locale locale = new Locale(languageCode);
        Locale.setDefault(locale);
        
        Resources resources = context.getResources();
        Configuration config = new Configuration(resources.getConfiguration());
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            config.setLocale(locale);
        } else {
            config.locale = locale;
        }
        
        resources.updateConfiguration(config, resources.getDisplayMetrics());
    }
    
    /**
     * Get the name of the current language in that language
     * @return Language name (e.g., "English" or "Русский")
     */
    public String getCurrentLanguageName() {
        String languageCode = dataManager.loadLanguage();
        if (RUSSIAN.equals(languageCode)) {
            return "Русский";
        } else {
            return "English";
        }
    }
}
