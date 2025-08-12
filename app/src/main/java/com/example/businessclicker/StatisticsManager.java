package com.example.businessclicker;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.widget.ImageView;

public class StatisticsManager {
    private Context context;
    private SoundVibrationManager soundVibrationManager;
    private GameDataManager dataManager;
    private AchievementManager achievementManager;
    
    // Statistics
    private long totalEarned = 0;
    private int totalClicks = 0;
    private long playtimeSeconds = 0;
    private long startTimeMillis = 0;
    
    // Playtime tracking
    private Handler playtimeHandler = new Handler();
    private Runnable playtimeRunnable;
    
    // Reference to the currently shown progress dialog (if any)
    private AlertDialog currentProgressDialog = null;
    
    /**
     * Refresh language for any open dialogs or UI elements
     * This method is called when the app language changes
     */
    public void refreshLanguage() {
        // If there's an open progress dialog, close it and reopen with updated language
        if (currentProgressDialog != null && currentProgressDialog.isShowing()) {
            currentProgressDialog.dismiss();
            showProgressDialog();
        }
    }
    
    public StatisticsManager(Context context, SoundVibrationManager soundVibrationManager, 
                           GameDataManager dataManager, AchievementManager achievementManager) {
        this.context = context;
        this.soundVibrationManager = soundVibrationManager;
        this.dataManager = dataManager;
        this.achievementManager = achievementManager;
        
        // Load statistics
        loadStats();
    }
    
    /**
     * Load statistics from game data manager
     */
    private void loadStats() {
        totalEarned = dataManager.loadTotalEarned();
        totalClicks = dataManager.loadTotalClicks();
        playtimeSeconds = dataManager.loadPlaytimeSeconds();
    }
    
    /**
     * Save statistics to game data manager
     */
    public void saveStats() {
        dataManager.saveTotalEarned(totalEarned);
        dataManager.saveTotalClicks(totalClicks);
        dataManager.savePlaytimeSeconds(playtimeSeconds);
    }
    
    /**
     * Start tracking playtime
     */
    public void startPlaytimeCounter() {
        // Record start time
        startTimeMillis = System.currentTimeMillis();
        
        // Setup recurring counter
        playtimeRunnable = new Runnable() {
            @Override
            public void run() {
                // Update playtime every 10 seconds
                playtimeSeconds += 10;
                saveStats();
                playtimeHandler.postDelayed(this, 10000);
            }
        };
        playtimeHandler.postDelayed(playtimeRunnable, 10000);
    }
    
    /**
     * Record playtime when game is paused or closed
     */
    public void updatePlaytimeOnPause() {
        // Add current session to total time
        long currentTimeMillis = System.currentTimeMillis();
        long sessionTimeSeconds = (currentTimeMillis - startTimeMillis) / 1000;
        playtimeSeconds += sessionTimeSeconds;
        
        // Reset session timer
        startTimeMillis = currentTimeMillis;
    }
    
    /**
     * Stop playtime counter
     */
    public void stopPlaytimeCounter() {
        if (playtimeRunnable != null) {
            playtimeHandler.removeCallbacks(playtimeRunnable);
        }
    }
    
    /**
     * Add to total earnings
     * @param amount Amount to add
     */
    public void addToTotalEarned(long amount) {
        totalEarned += amount;
    }
    
    /**
     * Increment total clicks
     */
    public void incrementTotalClicks() {
        totalClicks++;
    }
    
    /**
     * Show progress dialog with player statistics
     */
    public void showProgressDialog() {
        // If there's already a dialog showing, dismiss it
        if (currentProgressDialog != null && currentProgressDialog.isShowing()) {
            currentProgressDialog.dismiss();
        }
        
        View dialogView = LayoutInflater.from(context).inflate(R.layout.layout_progress_dialog, null);
        
        TextView levelText = dialogView.findViewById(R.id.profileLevelText);
        TextView totalEarnedText = dialogView.findViewById(R.id.profileTotalEarnedText);
        TextView totalClicksText = dialogView.findViewById(R.id.profileTotalClicksText);
        TextView playtimeText = dialogView.findViewById(R.id.profilePlaytimeText);
        
        // Update achievements progress before showing dialog
        updateAchievements();
        
        // Update achievements progress in UI
        updateAchievementsProgress(dialogView);
        
        updatePlaytimeOnPause();
        
        int level = dataManager.loadLevel();
        
        levelText.setText(String.valueOf(level));
        totalEarnedText.setText("$" + Utils.formatNumber(totalEarned));
        totalClicksText.setText(Utils.formatNumber(totalClicks));
        
        long hours = playtimeSeconds / 3600;
        long minutes = (playtimeSeconds % 3600) / 60;
        playtimeText.setText(hours + context.getString(R.string.profile_hours) + " " + 
                           minutes + context.getString(R.string.profile_minutes));
        
        AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.CustomDialogTheme);
        builder.setView(dialogView);
        
        // Store reference to the dialog so we can refresh it when language changes
        currentProgressDialog = builder.create();
        
        // Set a dismiss listener to clear the reference when dialog is closed
        currentProgressDialog.setOnDismissListener(dialog -> {
            currentProgressDialog = null;
        });
        
        currentProgressDialog.show();
        
        soundVibrationManager.playClickSound();
    }

    private void updateAchievements() {
        // Update achievement manager with current statistics
        int playtimeMinutes = (int)(playtimeSeconds / 60);
        achievementManager.checkGameStatistics(
            totalClicks,
            totalEarned,
            0, // totalUpgrades - можно добавить позже
            dataManager.loadTotalBuildings(),
            playtimeMinutes
        );
    }

    private void updateAchievementsProgress(View dialogView) {
        // First update the achievements status
        updateAchievements();
        
        // Set progress views and update their text
        achievementManager.setAchievementProgressViews(dialogView);
        
        // Update achievement items in the progress dialog to match our colorful style
        updateAchievementItemsStyle(dialogView);
    }
    
    /**
     * Updates the visual style of achievement items in the progress dialog
     * to match our colorful style for unlocked achievements
     */
    private void updateAchievementItemsStyle(View dialogView) {
        // Get references to all achievement items in the dialog
        updateSingleAchievementStyle(dialogView, R.id.firstClickProgress, 
                                    Achievement.FIRST_CLICK);
        updateSingleAchievementStyle(dialogView, R.id.clickMasterProgress, 
                                    Achievement.CLICK_MASTER);
        updateSingleAchievementStyle(dialogView, R.id.moneyMakerProgress, 
                                    Achievement.MONEY_MAKER);
        updateSingleAchievementStyle(dialogView, R.id.businessTycoonProgress, 
                                    Achievement.BUSINESS_TYCOON);
        updateSingleAchievementStyle(dialogView, R.id.realEstateMogulProgress, 
                                    Achievement.REAL_ESTATE_MOGUL);
        updateSingleAchievementStyle(dialogView, R.id.empireBuilderProgress, 
                                    Achievement.EMPIRE_BUILDER);
        updateSingleAchievementStyle(dialogView, R.id.dedicatedManagerProgress, 
                                    Achievement.DEDICATED_MANAGER);
    }
    
    /**
     * Updates the style of a single achievement item based on whether it's unlocked
     */
    private void updateSingleAchievementStyle(View dialogView, int progressViewId, 
                                            Achievement achievement) {
        try {
            // Find the progress text view
            TextView progressView = dialogView.findViewById(progressViewId);
            if (progressView == null) return;
            
            // Get the parent of the progress view (should be a LinearLayout containing title, description, progress)
            View parent = (View) progressView.getParent();
            if (!(parent instanceof LinearLayout)) return;
            
            LinearLayout textContainer = (LinearLayout) parent;
            
            // Get the parent of the text container (should be a LinearLayout containing icon and text container)
            View grandParent = (View) textContainer.getParent();
            if (!(grandParent instanceof LinearLayout)) return;
            
            LinearLayout achievementItem = (LinearLayout) grandParent;
            
            // Find the icon view (should be the first child of the achievement item)
            if (achievementItem.getChildCount() < 1) return;
            View iconView = achievementItem.getChildAt(0);
            if (!(iconView instanceof ImageView)) return;
            
            // Find the title and description views
            if (textContainer.getChildCount() < 3) return;
            View titleView = textContainer.getChildAt(0);
            View descriptionView = textContainer.getChildAt(1);
            
            if (!(titleView instanceof TextView) || !(descriptionView instanceof TextView)) return;
            
            // Now we have all the views, update their appearance based on achievement status
            if (achievement.isUnlocked()) {
                // Unlocked achievement - make it colorful
                achievementItem.setBackgroundResource(R.drawable.achievement_unlocked_background);
                ((ImageView) iconView).setImageResource(R.drawable.achievement_icon);
                ((TextView) titleView).setAlpha(1.0f);
                ((TextView) descriptionView).setAlpha(0.9f);
                ((TextView) titleView).setTextColor(context.getResources().getColor(R.color.gold));
                progressView.setText(context.getString(R.string.achievement_completed));
                progressView.setTextColor(context.getResources().getColor(R.color.bonus_collected));
                
                // Update title and description with localized text
                ((TextView) titleView).setText(achievement.getTitle(context));
                ((TextView) descriptionView).setText(achievement.getDescription(context));
            } else {
                // Locked achievement - keep it dark
                achievementItem.setBackgroundResource(R.drawable.achievement_locked_background);
                ((ImageView) iconView).setImageResource(R.drawable.achievement_locked_icon);
                ((TextView) titleView).setAlpha(0.5f);
                ((TextView) descriptionView).setAlpha(0.5f);
                ((TextView) titleView).setTextColor(context.getResources().getColor(R.color.white));
                
                // Update title and description with localized text
                ((TextView) titleView).setText(achievement.getTitle(context));
                ((TextView) descriptionView).setText(achievement.getDescription(context));
            }
        } catch (Exception e) {
            // If anything goes wrong, just skip styling this achievement
            // This prevents the app from crashing
        }
    }
    
    // Getters and setters
    public long getTotalEarned() {
        return totalEarned;
    }
    
    public int getTotalClicks() {
        return totalClicks;
    }
    
    public long getPlaytimeSeconds() {
        return playtimeSeconds;
    }

    /**
     * Reset all statistics to initial values
     */
    public void resetStats() {
        totalEarned = 0;
        totalClicks = 0;
        playtimeSeconds = 0;
        startTimeMillis = System.currentTimeMillis();
        
        // Save the reset statistics immediately
        saveStats();
        
        // Reset achievement unlocks
        achievementManager.resetAchievements();
        
        // Update achievements with reset statistics
        int playtimeMinutes = 0;
        achievementManager.checkGameStatistics(
            totalClicks,
            totalEarned,
            0,
            0,
            playtimeMinutes
        );
    }
}
