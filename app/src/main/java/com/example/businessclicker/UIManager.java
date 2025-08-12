package com.example.businessclicker;

import android.content.Context;
import android.content.res.Resources;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.SeekBar;
import java.util.Locale;

public class UIManager {

    /**
     * Update the money display
     */
    public static void updateMoneyText(TextView moneyText, int dollars) {
        // Проверка на null для избежания ошибок
        if (moneyText == null) return;
        
        // Используем символ доллара и форматированное число с учетом локали
        Context context = moneyText.getContext();
        moneyText.setText("$" + Utils.formatNumber(dollars));
    }
    
    /**
     * Update level progress display
     */
    public static void updateLevelProgress(TextView levelText, TextView levelProgressText, 
                                          ProgressBar levelProgressBar, int level, int levelProgress) {
        // Get required progress for the next level
        int requiredProgress = GameMechanics.getRequiredProgressForNextLevel(level);
        
        // Update level text
        if (levelText != null) {
            Context context = levelText.getContext();
            levelText.setText(context.getString(R.string.level) + " " + level);
        }
        
        // Update progress bar
        if (levelProgressBar != null) {
            levelProgressBar.setMax(requiredProgress);
            levelProgressBar.setProgress(levelProgress);
        }
        
        // Update progress text
        if (levelProgressText != null) {
            levelProgressText.setText(levelProgress + "/" + requiredProgress);
        }
    }
    
    /**
     * Update the income display
     */
    public static void updateIncomeText(TextView incomeText, Business[] businesses) {
        // Проверка на null
        if (incomeText == null || businesses == null) return;
        
        // Calculate total passive income
        double totalIncome = 0;
        for (Business b : businesses) {
            totalIncome += b.getIncome();
        }
        
        Context context = incomeText.getContext();
        incomeText.setText(context.getString(R.string.per_second, totalIncome));
    }
    
    /**
     * Update the UI for all upgrade buttons
     */
    public static void updateUpgradePrices(TextView[] costTexts, TextView[] levelTexts, 
                                          TextView[] valueTexts, Business[] businesses) {
        // Проверка на null
        if (costTexts == null || levelTexts == null || valueTexts == null || businesses == null) return;
        
        // Update costs
        for (int i = 0; i < businesses.length; i++) {
            if (i < costTexts.length && costTexts[i] != null) {
                costTexts[i].setText("$" + Utils.formatNumber(businesses[i].getUpgradeCost()));
            }
        }
        
        // Update levels
        for (int i = 0; i < businesses.length; i++) {
            if (i < levelTexts.length && levelTexts[i] != null) {
                levelTexts[i].setText(String.valueOf(businesses[i].level));
            }
        }
        
        // Update income values
        if (valueTexts.length > 0 && valueTexts[0] != null && businesses.length > 0) {
            Context context = valueTexts[0].getContext();
            int clickValue = GameMechanics.calculateClickValue(businesses[0].level);
            
            // Temporarily increase level to calculate next value
            businesses[0].level++;
            int nextClickValue = GameMechanics.calculateClickValue(businesses[0].level);
            businesses[0].level--; // Restore level
            
            int increase = nextClickValue - clickValue;
            String perClickText = context.getString(R.string.per_click, clickValue);
            valueTexts[0].setText(perClickText + " (+" + increase + "$)");
        }
        
        // Update passive income texts
        for (int i = 1; i < businesses.length && i < valueTexts.length; i++) {
            updatePassiveIncomeText(valueTexts[i], businesses[i]);
        }
    }
    
    /**
     * Helper method to update income text with growth forecast
     */
    private static void updatePassiveIncomeText(TextView valueText, Business business) {
        if (valueText == null || business == null) return;
        
        Context context = valueText.getContext();
        double currentIncome = business.getIncome();
        
        // Temporarily increase level to calculate next income
        business.level++;
        double nextIncome = business.getIncome();
        business.level--; // Restore level
        
        double increase = nextIncome - currentIncome;
        
        String currentIncomeText = context.getString(R.string.per_second, currentIncome);
        valueText.setText(currentIncomeText + " (+" + Utils.formatNumber((int)increase) + "$)");
    }
    
    /**
     * Update lock visibility based on player level
     */
    public static void updateLockState(View upgradeButton, View lockOverlay, 
                                     TextView levelText, int currentLevel, int requiredLevel) {
        // Проверка на null
        if (upgradeButton == null || lockOverlay == null || levelText == null) return;
        
        if (currentLevel >= requiredLevel) {
            // Upgrade is unlocked
            upgradeButton.setClickable(true);
            lockOverlay.setVisibility(View.GONE);
            // Restore normal opacity
            upgradeButton.setAlpha(1.0f);
        } else {
            // Upgrade is locked
            upgradeButton.setClickable(false);
            lockOverlay.setVisibility(View.VISIBLE);
            // Slightly darken the upgrade but don't hide it completely
            upgradeButton.setAlpha(0.7f);
            Context context = levelText.getContext();
            levelText.setText(context.getString(R.string.level_required, requiredLevel));
        }
    }
    
    /**
     * Update settings UI for volume sliders
     */
    public static void updateVolumeSettingsUI(SeekBar soundVolumeSlider, 
                                           SeekBar musicVolumeSlider,
                                           TextView soundVolumeText,
                                           TextView musicVolumeText,
                                           boolean vibrationEnabled,
                                           TextView vibrationStatusText,
                                           float soundVolume,
                                           float musicVolume) {
        // Проверка на null
        if (soundVolumeSlider == null || musicVolumeSlider == null || 
            soundVolumeText == null || musicVolumeText == null || vibrationStatusText == null) return;
        
        // Update sound volume slider and text
        int soundVolumePercent = (int)(soundVolume * 100);
        soundVolumeSlider.setProgress(soundVolumePercent);
        soundVolumeText.setText(soundVolumePercent + "%");

        // Update music volume slider and text
        int musicVolumePercent = (int)(musicVolume * 100);
        musicVolumeSlider.setProgress(musicVolumePercent);
        musicVolumeText.setText(musicVolumePercent + "%");
        
        // Update vibration status
        Context context = vibrationStatusText.getContext();
        vibrationStatusText.setText(vibrationEnabled ? 
                context.getString(R.string.on) : context.getString(R.string.off));
    }
} 