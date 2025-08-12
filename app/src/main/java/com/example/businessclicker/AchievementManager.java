package com.example.businessclicker;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class AchievementManager {
    private static final String PREFS_NAME = "AchievementPrefs";
    private final Context context;
    private final SharedPreferences prefs;
    private final LinearLayout achievementsList;
    private int currentClicks = 0;
    private long currentMoney = 0;
    private int currentUpgrades = 0;
    private int currentBuildings = 0;
    private int currentPlaytime = 0;

    // Добавляем новые поля для отслеживания UI элементов достижений
    private TextView firstClickProgress;
    private TextView clickMasterProgress;
    private TextView moneyMakerProgress;
    private TextView businessTycoonProgress;
    private TextView realEstateMogulProgress;
    private TextView empireBuilderProgress;
    private TextView dedicatedManagerProgress;

    public AchievementManager(Context context, LinearLayout achievementsList) {
        this.context = context;
        this.achievementsList = achievementsList;
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        loadAchievements();
        updateAchievementsDisplay();
    }

    private void loadAchievements() {
        for (Achievement achievement : Achievement.values()) {
            boolean isUnlocked = prefs.getBoolean(achievement.name(), false);
            achievement.setUnlocked(isUnlocked);
        }
    }

    public void saveAchievements() {
        SharedPreferences.Editor editor = prefs.edit();
        for (Achievement achievement : Achievement.values()) {
            editor.putBoolean(achievement.name(), achievement.isUnlocked());
        }
        editor.apply();
    }

    private void checkAndUnlockAchievement(Achievement achievement, int currentValue) {
        if (!achievement.isUnlocked() && currentValue >= achievement.getRequirement()) {
            unlockAchievement(achievement);
        }
        // Обновляем прогресс после проверки достижения
        updateProgressTexts();
    }

    private void unlockAchievement(Achievement achievement) {
        achievement.setUnlocked(true);
        saveAchievements();
        showAchievementUnlockedToast(achievement);
        updateAchievementsDisplay();
    }

    private void showAchievementUnlockedToast(Achievement achievement) {
        String message = context.getString(R.string.achievement_unlocked, achievement.getTitle(context));
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }

    /**
     * Updates the achievements display with the current language
     * This method is called when the app is resumed or when the language changes
     */
    public void updateAchievementsDisplay() {
        if (achievementsList != null) {
            achievementsList.removeAllViews();
            for (Achievement achievement : Achievement.values()) {
                View achievementView = createAchievementView(achievement);
                achievementsList.addView(achievementView);
            }
        }
    }

    private View createAchievementView(Achievement achievement) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_achievement, null);
        
        ImageView iconView = view.findViewById(R.id.achievementIcon);
        TextView titleView = view.findViewById(R.id.achievementTitle);
        TextView descriptionView = view.findViewById(R.id.achievementDescription);
        TextView progressView = view.findViewById(R.id.achievementProgress);

        // Set different backgrounds for locked and unlocked achievements
        if (achievement.isUnlocked()) {
            // Unlocked achievement - make it colorful
            view.setBackgroundResource(R.drawable.achievement_unlocked_background);
            iconView.setImageResource(R.drawable.achievement_icon);
            titleView.setAlpha(1.0f);
            descriptionView.setAlpha(0.9f);
            titleView.setTextColor(context.getResources().getColor(R.color.gold));
            progressView.setText(context.getString(R.string.achievement_completed));
            progressView.setTextColor(context.getResources().getColor(R.color.bonus_collected));
        } else {
            // Locked achievement - keep it dark
            view.setBackgroundResource(R.drawable.achievement_locked_background);
            iconView.setImageResource(R.drawable.achievement_locked_icon);
            titleView.setAlpha(0.5f);
            descriptionView.setAlpha(0.5f);
            titleView.setTextColor(context.getResources().getColor(R.color.white));
            
            // Get current progress based on achievement type
            int currentProgress = getCurrentProgress(achievement);
            int requirement = achievement.getRequirement();
            progressView.setText(String.format("%,d/%,d", currentProgress, requirement));
            progressView.setTextColor(context.getResources().getColor(R.color.gold));
        }
        
        titleView.setText(achievement.getTitle(context));
        descriptionView.setText(achievement.getDescription(context));

        return view;
    }

    private int getCurrentProgress(Achievement achievement) {
        if (achievement == Achievement.FIRST_CLICK || 
            achievement == Achievement.CLICK_MASTER || 
            achievement == Achievement.CLICK_MILLIONAIRE) {
            return currentClicks;
        }
        if (achievement == Achievement.FIRST_INCOME || 
            achievement == Achievement.MONEY_MAKER || 
            achievement == Achievement.BUSINESS_TYCOON) {
            return (int)currentMoney;
        }
        if (achievement == Achievement.FIRST_UPGRADE || 
            achievement == Achievement.UPGRADE_ENTHUSIAST || 
            achievement == Achievement.UPGRADE_MASTER) {
            return currentUpgrades;
        }
        if (achievement == Achievement.FIRST_BUILDING || 
            achievement == Achievement.REAL_ESTATE_MOGUL || 
            achievement == Achievement.EMPIRE_BUILDER) {
            return currentBuildings;
        }
        if (achievement == Achievement.PROFITABLE_HOUR || 
            achievement == Achievement.DEDICATED_MANAGER || 
            achievement == Achievement.BUSINESS_LEGEND) {
            return currentPlaytime;
        }
        return 0;
    }

    public void checkGameStatistics(int totalClicks, long totalMoney, int totalUpgrades, 
                                  int totalBuildings, int playTimeMinutes) {
        this.currentClicks = totalClicks;
        this.currentMoney = totalMoney;
        this.currentUpgrades = totalUpgrades;
        this.currentBuildings = totalBuildings;
        this.currentPlaytime = playTimeMinutes;
                                      
        // Click achievements
        checkAndUnlockAchievement(Achievement.FIRST_CLICK, totalClicks);
        checkAndUnlockAchievement(Achievement.CLICK_MASTER, totalClicks);
        checkAndUnlockAchievement(Achievement.CLICK_MILLIONAIRE, totalClicks);

        // Money achievements
        checkAndUnlockAchievement(Achievement.FIRST_INCOME, (int)totalMoney);
        checkAndUnlockAchievement(Achievement.MONEY_MAKER, (int)totalMoney);
        checkAndUnlockAchievement(Achievement.BUSINESS_TYCOON, (int)totalMoney);

        // Upgrade achievements
        checkAndUnlockAchievement(Achievement.FIRST_UPGRADE, totalUpgrades);
        checkAndUnlockAchievement(Achievement.UPGRADE_ENTHUSIAST, totalUpgrades);
        checkAndUnlockAchievement(Achievement.UPGRADE_MASTER, totalUpgrades);

        // Building achievements
        checkAndUnlockAchievement(Achievement.FIRST_BUILDING, totalBuildings);
        checkAndUnlockAchievement(Achievement.REAL_ESTATE_MOGUL, totalBuildings);
        checkAndUnlockAchievement(Achievement.EMPIRE_BUILDER, totalBuildings);

        // Playtime achievements
        checkAndUnlockAchievement(Achievement.PROFITABLE_HOUR, playTimeMinutes);
        checkAndUnlockAchievement(Achievement.DEDICATED_MANAGER, playTimeMinutes);
        checkAndUnlockAchievement(Achievement.BUSINESS_LEGEND, playTimeMinutes);
        
        updateAchievementsDisplay();
    }

    public void setAchievementProgressViews(View dialogView) {
        firstClickProgress = dialogView.findViewById(R.id.firstClickProgress);
        clickMasterProgress = dialogView.findViewById(R.id.clickMasterProgress);
        moneyMakerProgress = dialogView.findViewById(R.id.moneyMakerProgress);
        businessTycoonProgress = dialogView.findViewById(R.id.businessTycoonProgress);
        realEstateMogulProgress = dialogView.findViewById(R.id.realEstateMogulProgress);
        empireBuilderProgress = dialogView.findViewById(R.id.empireBuilderProgress);
        dedicatedManagerProgress = dialogView.findViewById(R.id.dedicatedManagerProgress);
        updateProgressTexts();
    }

    /**
     * Update progress texts with current values and correct localization
     */
    private void updateProgressTexts() {
        if (firstClickProgress != null) {
            firstClickProgress.setText(String.format("%d/1", Math.min(currentClicks, 1)));
        }
        if (clickMasterProgress != null) {
            clickMasterProgress.setText(String.format("%d/1,000", Math.min(currentClicks, 1000)));
        }
        if (moneyMakerProgress != null) {
            moneyMakerProgress.setText(String.format("$%s/$100,000", 
                Utils.formatNumber(Math.min(currentMoney, 100000))));
        }
        if (businessTycoonProgress != null) {
            businessTycoonProgress.setText(String.format("$%s/$1,000,000", 
                Utils.formatNumber(Math.min(currentMoney, 1000000))));
        }
        if (realEstateMogulProgress != null) {
            realEstateMogulProgress.setText(String.format("%d/5", Math.min(currentBuildings, 5)));
        }
        if (empireBuilderProgress != null) {
            empireBuilderProgress.setText(String.format("%d/9", Math.min(currentBuildings, 9)));
        }
        if (dedicatedManagerProgress != null) {
            dedicatedManagerProgress.setText(String.format("%dh/24h", Math.min(currentPlaytime / 60, 24)));
        }
    }

    /**
     * Reset all achievements to locked state
     */
    public void resetAchievements() {
        // Reset all achievements to locked state
        for (Achievement achievement : Achievement.values()) {
            achievement.setUnlocked(false);
        }
        
        // Reset current progress tracking variables
        currentClicks = 0;
        currentMoney = 0;
        currentUpgrades = 0;
        currentBuildings = 0;
        currentPlaytime = 0;
        
        // Save the reset state
        saveAchievements();
        
        // Update the display
        updateAchievementsDisplay();
        
        // Update progress texts if they're initialized
        updateProgressTexts();
    }
}
