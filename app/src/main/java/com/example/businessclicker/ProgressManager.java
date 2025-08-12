package com.example.businessclicker;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Toast;

public class ProgressManager {
    private Context context;
    private int level = 1;
    private int levelProgress = 0;
    private UpgradeManager upgradeManager;
    private SoundVibrationManager soundVibrationManager;
    private ImageView buildingClickArea;
    
    public ProgressManager(Context context, int initialLevel, int initialProgress, 
                          UpgradeManager upgradeManager, SoundVibrationManager soundVibrationManager,
                          ImageView buildingClickArea) {
        this.context = context;
        this.level = initialLevel;
        this.levelProgress = initialProgress;
        this.upgradeManager = upgradeManager;
        this.soundVibrationManager = soundVibrationManager;
        this.buildingClickArea = buildingClickArea;
    }
    
    /**
     * Add experience points to player progress
     * @param xpValue Experience points to add
     * @return true if level up occurred, false otherwise
     */
    public boolean addExperience(int xpValue) {
        levelProgress += xpValue;
        return checkLevelUp();
    }
    
    /**
     * Check if player has enough experience to level up
     * @return true if level up occurred, false otherwise
     */
    private boolean checkLevelUp() {
        int requiredProgress = GameMechanics.getRequiredProgressForNextLevel(level);
        
        if (levelProgress >= requiredProgress) {
            // Save previous level to check for building upgrade
            int previousLevel = level;
            
            // Level up
            level++;
            levelProgress = 0;
            Toast.makeText(context, context.getString(R.string.level_up, level), Toast.LENGTH_SHORT).show();
            
            // Check for new unlocks
            upgradeManager.checkLevelUpUnlocks(level);
            
            // Check if building changed
            boolean buildingUpgraded = false;
            int newBuildingResource = 0;
            
            // Check building transition (across level 7 and level 13 boundaries)
            if (previousLevel < 7 && level >= 7) {
                buildingUpgraded = true;
                newBuildingResource = R.drawable.building2;
            } else if (previousLevel < 13 && level >= 13) {
                buildingUpgraded = true;
                newBuildingResource = R.drawable.building3;
            }
            
            // Update building image
            updateBuildingImage();
            
            // If building was upgraded, show dialog
            if (buildingUpgraded) {
                showBuildingUpgradeDialog(newBuildingResource);
            }
            
            return true;
        }
        
        return false;
    }
    
    /**
     * Update building image based on current player level
     */
    public void updateBuildingImage() {
        // Get the layout parameters to modify margins
        RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) buildingClickArea.getLayoutParams();
        
        // Update building image and margins based on player level
        if (level >= 13) {
            buildingClickArea.setImageResource(R.drawable.building3);
            params.bottomMargin = -160; // Different margin for building3
        } else if (level >= 7) {
            buildingClickArea.setImageResource(R.drawable.building2);
            params.bottomMargin = -220; // Different margin for building2
        } else {
            buildingClickArea.setImageResource(R.drawable.building1);
            params.bottomMargin = -280; // Keep original margin for building1
        }
        
        // Apply the updated layout parameters
        buildingClickArea.setLayoutParams(params);
    }
    
    /**
     * Show dialog for building upgrade
     * @param buildingResource Resource ID of the new building image
     */
    private void showBuildingUpgradeDialog(int buildingResource) {
        // Create View from XML
        View dialogView = LayoutInflater.from(context).inflate(R.layout.layout_building_upgrade_dialog, null);
        
        // Find ImageView for building image
        ImageView buildingImageView = dialogView.findViewById(R.id.upgradedBuildingImage);
        
        // Set new building image
        buildingImageView.setImageResource(buildingResource);
        
        // Create dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.CustomDialogTheme);
        builder.setView(dialogView);
        
        // Make dialog non-cancelable (to ensure user sees the upgrade)
        builder.setCancelable(false);
        
        // Create and show dialog
        final AlertDialog dialog = builder.create();
        dialog.show();
        
        // Set handler for continue button
        Button continueButton = dialogView.findViewById(R.id.continueButton);
        continueButton.setOnClickListener(v -> {
            // Close dialog
            dialog.dismiss();
            
            // Play click sound
            soundVibrationManager.playClickSound();
        });
        
        // Play sound (bonus sound for feature)
        soundVibrationManager.playBonusSound();
    }
    
    // Getters and setters
    public int getLevel() {
        return level;
    }
    
    public void setLevel(int level) {
        this.level = level;
    }
    
    public int getLevelProgress() {
        return levelProgress;
    }
    
    public void setLevelProgress(int levelProgress) {
        this.levelProgress = levelProgress;
    }
} 