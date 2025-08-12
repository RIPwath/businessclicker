package com.example.businessclicker;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;

public class MenuManager {

    public enum MenuState {
        CLOSED,
        UPGRADES_OPEN,
        SETTINGS_OPEN,
        CUSTOMIZATION_OPEN
    }
    
    private MenuState currentMenuState = MenuState.CLOSED;
    private View dimOverlay;
    private ScrollView upgradesMenu;
    private ScrollView settingsMenu;
    private LinearLayout customizationMenu;
    
    public MenuManager(View dimOverlay, ScrollView upgradesMenu, ScrollView settingsMenu, LinearLayout customizationMenu) {
        this.dimOverlay = dimOverlay;
        this.upgradesMenu = upgradesMenu;
        this.settingsMenu = settingsMenu;
        this.customizationMenu = customizationMenu;
        
        // Initially hide menus
        dimOverlay.setVisibility(View.GONE);
        upgradesMenu.setVisibility(View.GONE);
        settingsMenu.setVisibility(View.GONE);
        customizationMenu.setVisibility(View.GONE);
    }
    
    public MenuState getCurrentMenuState() {
        return currentMenuState;
    }
    
    public void toggleMenu(MenuState newState) {
        if (currentMenuState == newState) {
            // If same menu, close it
            newState = MenuState.CLOSED;
        }
        
        // First hide all menus with animation
        if (currentMenuState != MenuState.CLOSED) {
            hideCurrentMenu();
        }
        
        currentMenuState = newState;
        
        switch (newState) {
            case CLOSED:
                // Already hidden all menus above
                break;
            case UPGRADES_OPEN:
                showUpgradesMenu();
                break;
            case SETTINGS_OPEN:
                showSettingsMenu();
                break;
            case CUSTOMIZATION_OPEN:
                showCustomizationMenu();
                break;
        }
    }
    
    private void hideCurrentMenu() {
        // Hide overlay with animation
        dimOverlay.animate().alpha(0f).setDuration(300)
            .withEndAction(() -> dimOverlay.setVisibility(View.GONE)).start();
        
        // Based on which menu is open, animate its closing
        switch (currentMenuState) {
            case UPGRADES_OPEN:
                upgradesMenu.animate()
                    .translationX(300f)
                    .setDuration(300)
                    .withEndAction(() -> upgradesMenu.setVisibility(View.GONE))
                    .start();
                break;
            case SETTINGS_OPEN:
                settingsMenu.animate()
                    .translationX(300f)
                    .setDuration(300)
                    .withEndAction(() -> settingsMenu.setVisibility(View.GONE))
                    .start();
                break;
            case CUSTOMIZATION_OPEN:
                customizationMenu.animate()
                    .translationX(300f)
                    .setDuration(300)
                    .withEndAction(() -> customizationMenu.setVisibility(View.GONE))
                    .start();
                break;
        }
    }
    
    private void showUpgradesMenu() {
        // Show overlay with animation
        dimOverlay.setVisibility(View.VISIBLE);
        dimOverlay.setAlpha(0f);
        dimOverlay.animate().alpha(0.7f).setDuration(300).start();
        
        // Show upgrades menu with animation
        upgradesMenu.setVisibility(View.VISIBLE);
        upgradesMenu.setTranslationX(300f);
        upgradesMenu.animate()
            .translationX(0f)
            .setDuration(300)
            .start();
    }
    
    private void showSettingsMenu() {
        // Show overlay with animation
        dimOverlay.setVisibility(View.VISIBLE);
        dimOverlay.setAlpha(0f);
        dimOverlay.animate().alpha(0.7f).setDuration(300).start();
        
        // Show settings menu with animation
        settingsMenu.setVisibility(View.VISIBLE);
        settingsMenu.setTranslationX(300f);
        settingsMenu.animate()
            .translationX(0f)
            .setDuration(300)
            .start();
    }
    
    private void showCustomizationMenu() {
        // Show overlay with animation
        dimOverlay.setVisibility(View.VISIBLE);
        dimOverlay.setAlpha(0f);
        dimOverlay.animate().alpha(0.7f).setDuration(300).start();
        
        // Show customization menu with animation
        customizationMenu.setVisibility(View.VISIBLE);
        customizationMenu.setTranslationX(300f);
        customizationMenu.animate()
            .translationX(0f)
            .setDuration(300)
            .start();
    }
} 