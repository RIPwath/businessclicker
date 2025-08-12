package com.example.businessclicker;

import android.content.Context;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

public class UpgradeManager {
    private Context context;
    private Business[] businesses;
    private int[] unlockLevels;
    private View[] upgradeButtons;
    private View[] lockOverlays;
    private TextView[] lockTexts;
    private TextView[] costTexts;
    private TextView[] levelTexts;
    private TextView[] valueTexts;
    
    public UpgradeManager(Context context, Business[] businesses, int[] unlockLevels) {
        this.context = context;
        this.businesses = businesses;
        this.unlockLevels = unlockLevels;
    }
    
    public void setUIReferences(View[] upgradeButtons, View[] lockOverlays, TextView[] lockTexts,
                                TextView[] costTexts, TextView[] levelTexts, TextView[] valueTexts) {
        this.upgradeButtons = upgradeButtons;
        this.lockOverlays = lockOverlays;
        this.lockTexts = lockTexts;
        this.costTexts = costTexts;
        this.levelTexts = levelTexts;
        this.valueTexts = valueTexts;
    }
    
    /**
     * Updates the visibility of all upgrades based on player level
     * @param playerLevel Current player level
     */
    public void updateUpgradesVisibility(int playerLevel) {
        if (upgradeButtons == null || lockOverlays == null || lockTexts == null) {
            return; // UI references not set
        }
        
        for (int i = 0; i < upgradeButtons.length; i++) {
            upgradeButtons[i].setVisibility(View.VISIBLE);
            UIManager.updateLockState(upgradeButtons[i], lockOverlays[i], lockTexts[i], playerLevel, unlockLevels[i]);
        }
    }
    
    /**
     * Updates costs and levels displayed on UI for all businesses
     */
    public void updateUpgradePrices() {
        if (costTexts == null || levelTexts == null || valueTexts == null) {
            return; // UI references not set
        }
        
        UIManager.updateUpgradePrices(costTexts, levelTexts, valueTexts, businesses);
    }
    
    /**
     * Handles business purchase logic
     * @param businessIndex Index of the business to purchase
     * @param dollars Current player money
     * @return Updated money after purchase (equal to input if purchase failed)
     */
    public int purchaseBusiness(int businessIndex, int dollars) {
        Business b = businesses[businessIndex];
        int cost = b.getUpgradeCost();
        
        if (dollars >= cost) {
            dollars -= cost;
            b.level++;
            Toast.makeText(context, 
                context.getString(R.string.upgrade_success, b.name, b.level), 
                Toast.LENGTH_SHORT).show();
            return dollars;
        } else {
            Toast.makeText(context, context.getString(R.string.not_enough_money), Toast.LENGTH_SHORT).show();
            return dollars;
        }
    }
    
    /**
     * Check if player level triggered new unlocks and show appropriate messages
     * @param playerLevel Current player level
     */
    public void checkLevelUpUnlocks(int playerLevel) {
        StringBuilder unlockMessages = new StringBuilder();
        
        for (int i = 0; i < unlockLevels.length; i++) {
            // If we reached necessary level and the upgrade wasn't opened before
            if (playerLevel == unlockLevels[i]) {
                unlockMessages.append(context.getString(R.string.unlock_message, businesses[i].name))
                    .append("\n");
            }
        }
        
        if (unlockMessages.length() > 0) {
            Toast.makeText(context, unlockMessages.toString(), Toast.LENGTH_LONG).show();
        }
    }
    
    /**
     * Calculate total passive income per second from all businesses
     * @return Total passive income per second
     */
    public double calculateTotalPassiveIncome() {
        double income = 0;
        for (int i = 1; i < businesses.length; i++) { // Skip click power (index 0)
            income += businesses[i].getIncome();
        }
        return income;
    }
} 