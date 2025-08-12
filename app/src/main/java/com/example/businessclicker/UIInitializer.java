package com.example.businessclicker;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

public class UIInitializer {
    private Activity activity;
    private View rootView;
    
    // UI elements
    private TextView moneyText, levelText, levelProgressText;
    private ImageView coinImage;
    private ImageView buildingClickArea;
    private LinearLayout upgradeButton, settingsButton;
    private LinearLayout customizationButton;
    private LinearLayout vibrationSettingButton;
    private Button resetProgressButton, closeUpgradesButton, closeCustomizationButton;
    private ProgressBar levelProgressBar;
    private TextView plusIncomeText, vibrationStatusText;
    private TextView languageStatusText;
    private LinearLayout rainSettingButton, snowSettingButton;
    private TextView rainStatusText, snowStatusText;
    
    // Business buttons
    private LinearLayout clickPowerButton, softwareButton, financeButton;
    private LinearLayout marketingButton, researchButton, expansionButton;
    private LinearLayout hardwareButton, networkButton, advertisingButton;
    
    // Cost texts
    private TextView clickPowerCostText, softwareCostText, financeCostText;
    private TextView marketingCostText, researchCostText, expansionCostText;
    private TextView hardwareCostText, networkCostText, advertisingCostText;
    
    // Level texts
    private TextView clickPowerLevelText, softwareLevelText, financeLevelText;
    private TextView marketingLevelText, researchLevelText, expansionLevelText;
    private TextView hardwareLevelText, networkLevelText, advertisingLevelText;
    
    // Value texts
    private TextView clickPowerValueText, softwareValueText, financeValueText;
    private TextView marketingValueText, researchValueText, expansionValueText;
    private TextView hardwareValueText, networkValueText, advertisingValueText;
    
    // Lock overlays and texts
    private ImageView softwareLockIcon, financeLockIcon, marketingLockIcon, researchLockIcon, expansionLockIcon;
    private ImageView hardwareLockIcon, networkLockIcon, advertisingLockIcon, clickPowerLockIcon;
    private TextView softwareLockText, financeLockText, marketingLockText, researchLockText, expansionLockText;
    private TextView hardwareLockText, networkLockText, advertisingLockText, clickPowerLockText;
    private View softwareLockOverlay, financeLockOverlay, marketingLockOverlay, researchLockOverlay, expansionLockOverlay;
    private View hardwareLockOverlay, networkLockOverlay, advertisingLockOverlay, clickPowerLockOverlay;
    
    // Arrays for easy access
    private TextView[] costTexts;
    private TextView[] levelTexts;
    private TextView[] valueTexts;
    private View[] lockOverlays;
    private TextView[] lockTexts;
    
    // Menus
    private View dimOverlay;
    private ScrollView upgradesMenu;
    private LinearLayout settingsMenu;
    
    // Container 
    private RelativeLayout mainContainer;
    
    // Volume controls
    private SeekBar soundVolumeSlider, musicVolumeSlider;
    private TextView soundVolumeText, musicVolumeText;
    
    // Floating elements
    private TextView floatingCoinText;
    
    // Bonus
    private ImageView fallingBonus;
    
    public UIInitializer(Activity activity) {
        this.activity = activity;
        this.rootView = activity.getWindow().getDecorView().findViewById(android.R.id.content);
    }
    
    /**
     * Initialize all UI elements
     */
    public void initializeUI() {
        // Main UI elements
        moneyText = activity.findViewById(R.id.moneyText);
        levelText = activity.findViewById(R.id.levelText);
        levelProgressText = activity.findViewById(R.id.levelProgressText);
        levelProgressBar = activity.findViewById(R.id.levelProgressBar);
        plusIncomeText = activity.findViewById(R.id.plusIncomeText);
        upgradeButton = activity.findViewById(R.id.upgradeButton);
        settingsButton = activity.findViewById(R.id.settingsButton);
        coinImage = activity.findViewById(R.id.coinImage);
        buildingClickArea = activity.findViewById(R.id.buildingClickArea);
        floatingCoinText = activity.findViewById(R.id.floatingCoinText);
        
        // Business buttons
        clickPowerButton = activity.findViewById(R.id.clickPowerButton);
        softwareButton = activity.findViewById(R.id.softwareButton);
        financeButton = activity.findViewById(R.id.financeButton);
        marketingButton = activity.findViewById(R.id.marketingButton);
        researchButton = activity.findViewById(R.id.researchButton);
        expansionButton = activity.findViewById(R.id.expansionButton);
        hardwareButton = activity.findViewById(R.id.hardwareButton);
        networkButton = activity.findViewById(R.id.networkButton);
        advertisingButton = activity.findViewById(R.id.advertisingButton);
        
        // Settings UI
        vibrationSettingButton = activity.findViewById(R.id.vibrationSettingButton);
        resetProgressButton = activity.findViewById(R.id.resetProgressButton);
        closeUpgradesButton = activity.findViewById(R.id.closeUpgradesButton);
        vibrationStatusText = activity.findViewById(R.id.vibrationStatusText);
        
        // Menus
        dimOverlay = activity.findViewById(R.id.dimOverlay);
        upgradesMenu = activity.findViewById(R.id.upgradesMenu);
        settingsMenu = activity.findViewById(R.id.settingsMenu);
        
        // Cost texts
        clickPowerCostText = activity.findViewById(R.id.clickPowerCostText);
        softwareCostText = activity.findViewById(R.id.softwareCostText);
        financeCostText = activity.findViewById(R.id.financeCostText);
        marketingCostText = activity.findViewById(R.id.marketingCostText);
        researchCostText = activity.findViewById(R.id.researchCostText);
        expansionCostText = activity.findViewById(R.id.expansionCostText);
        hardwareCostText = activity.findViewById(R.id.hardwareCostText);
        networkCostText = activity.findViewById(R.id.networkCostText);
        advertisingCostText = activity.findViewById(R.id.advertisingCostText);

        // Level texts
        clickPowerLevelText = activity.findViewById(R.id.clickPowerLevelText);
        softwareLevelText = activity.findViewById(R.id.softwareLevelText);
        financeLevelText = activity.findViewById(R.id.financeLevelText);
        marketingLevelText = activity.findViewById(R.id.marketingLevelText);
        researchLevelText = activity.findViewById(R.id.researchLevelText);
        expansionLevelText = activity.findViewById(R.id.expansionLevelText);
        hardwareLevelText = activity.findViewById(R.id.hardwareLevelText);
        networkLevelText = activity.findViewById(R.id.networkLevelText);
        advertisingLevelText = activity.findViewById(R.id.advertisingLevelText);
        
        // Value texts
        clickPowerValueText = activity.findViewById(R.id.clickPowerValueText);
        softwareValueText = activity.findViewById(R.id.softwareValueText);
        financeValueText = activity.findViewById(R.id.financeValueText);
        marketingValueText = activity.findViewById(R.id.marketingValueText);
        researchValueText = activity.findViewById(R.id.researchValueText);
        expansionValueText = activity.findViewById(R.id.expansionValueText);
        hardwareValueText = activity.findViewById(R.id.hardwareValueText);
        networkValueText = activity.findViewById(R.id.networkValueText);
        advertisingValueText = activity.findViewById(R.id.advertisingValueText);

        mainContainer = activity.findViewById(R.id.mainContainer);
        
        // Lock overlays and texts
        initLockViews();
        
        // Initialize arrays
        initArrays();
        
        // Volume sliders
        soundVolumeSlider = activity.findViewById(R.id.soundVolumeSlider);
        musicVolumeSlider = activity.findViewById(R.id.musicVolumeSlider);
        soundVolumeText = activity.findViewById(R.id.soundVolumeText);
        musicVolumeText = activity.findViewById(R.id.musicVolumeText);

        // Customization elements
        customizationButton = activity.findViewById(R.id.customizationButton);
        closeCustomizationButton = activity.findViewById(R.id.closeCustomizationButton);
        rainSettingButton = activity.findViewById(R.id.rainSettingButton);
        rainStatusText = activity.findViewById(R.id.rainStatusText);
        snowSettingButton = activity.findViewById(R.id.snowSettingButton);
        snowStatusText = activity.findViewById(R.id.snowStatusText);

        // Language
        languageStatusText = activity.findViewById(R.id.languageStatusText);
        
        // Progress bar click handler
        LinearLayout progressBarLayout = activity.findViewById(R.id.progressBarLayout);
        if (progressBarLayout != null) {
            progressBarLayout.setOnClickListener(v -> showProgressDialogHandler());
        }
        
        // Bonus
        fallingBonus = activity.findViewById(R.id.fallingBonus);
    }
    
    /**
     * Initialize lock views for upgrades
     */
    private void initLockViews() {
        // Lock overlays
        clickPowerLockOverlay = activity.findViewById(R.id.clickPowerLockOverlay);
        softwareLockOverlay = activity.findViewById(R.id.softwareLockOverlay);
        financeLockOverlay = activity.findViewById(R.id.financeLockOverlay);
        hardwareLockOverlay = activity.findViewById(R.id.hardwareLockOverlay);
        marketingLockOverlay = activity.findViewById(R.id.marketingLockOverlay);
        networkLockOverlay = activity.findViewById(R.id.networkLockOverlay);
        advertisingLockOverlay = activity.findViewById(R.id.advertisingLockOverlay);
        researchLockOverlay = activity.findViewById(R.id.researchLockOverlay);
        expansionLockOverlay = activity.findViewById(R.id.expansionLockOverlay);
        
        // Lock icons
        clickPowerLockIcon = activity.findViewById(R.id.clickPowerLockIcon);
        softwareLockIcon = activity.findViewById(R.id.softwareLockIcon);
        financeLockIcon = activity.findViewById(R.id.financeLockIcon);
        hardwareLockIcon = activity.findViewById(R.id.hardwareLockIcon);
        marketingLockIcon = activity.findViewById(R.id.marketingLockIcon);
        networkLockIcon = activity.findViewById(R.id.networkLockIcon);
        advertisingLockIcon = activity.findViewById(R.id.advertisingLockIcon);
        researchLockIcon = activity.findViewById(R.id.researchLockIcon);
        expansionLockIcon = activity.findViewById(R.id.expansionLockIcon);
        
        // Lock texts
        clickPowerLockText = activity.findViewById(R.id.clickPowerLockText);
        softwareLockText = activity.findViewById(R.id.softwareLockText);
        financeLockText = activity.findViewById(R.id.financeLockText);
        hardwareLockText = activity.findViewById(R.id.hardwareLockText);
        marketingLockText = activity.findViewById(R.id.marketingLockText);
        networkLockText = activity.findViewById(R.id.networkLockText);
        advertisingLockText = activity.findViewById(R.id.advertisingLockText);
        researchLockText = activity.findViewById(R.id.researchLockText);
        expansionLockText = activity.findViewById(R.id.expansionLockText);
    }
    
    /**
     * Initialize arrays of UI elements for easier management
     */
    private void initArrays() {
        costTexts = new TextView[] {
            clickPowerCostText, softwareCostText, financeCostText, hardwareCostText, 
            marketingCostText, networkCostText, advertisingCostText, researchCostText, expansionCostText
        };
        
        levelTexts = new TextView[] {
            clickPowerLevelText, softwareLevelText, financeLevelText, hardwareLevelText, 
            marketingLevelText, networkLevelText, advertisingLevelText, researchLevelText, expansionLevelText
        };
        
        valueTexts = new TextView[] {
            clickPowerValueText, softwareValueText, financeValueText, hardwareValueText, 
            marketingValueText, networkValueText, advertisingValueText, researchValueText, expansionValueText
        };
        
        lockOverlays = new View[] {
            clickPowerLockOverlay, softwareLockOverlay, financeLockOverlay, hardwareLockOverlay, 
            marketingLockOverlay, networkLockOverlay, advertisingLockOverlay, researchLockOverlay, expansionLockOverlay
        };
        
        lockTexts = new TextView[] {
            clickPowerLockText, softwareLockText, financeLockText, hardwareLockText, 
            marketingLockText, networkLockText, advertisingLockText, researchLockText, expansionLockText
        };
    }
    
    // Placeholder for progress dialog handler interface - will be implemented by MainActivity
    public interface ProgressDialogHandler {
        void showProgressDialog();
    }
    
    private ProgressDialogHandler progressDialogHandler;
    
    public void setProgressDialogHandler(ProgressDialogHandler handler) {
        this.progressDialogHandler = handler;
    }
    
    private void showProgressDialogHandler() {
        if (progressDialogHandler != null) {
            progressDialogHandler.showProgressDialog();
        }
    }
    
    // Getters for UI elements that need to be accessed by MainActivity
    
    public TextView getMoneyText() {
        return moneyText;
    }
    
    public TextView getLevelText() {
        return levelText;
    }
    
    public TextView getLevelProgressText() {
        return levelProgressText;
    }
    
    public ProgressBar getLevelProgressBar() {
        return levelProgressBar;
    }
    
    public TextView getPlusIncomeText() {
        return plusIncomeText;
    }
    
    public ImageView getBuildingClickArea() {
        return buildingClickArea;
    }
    
    public ImageView getCoinImage() {
        return coinImage;
    }
    
    public RelativeLayout getMainContainer() {
        return mainContainer;
    }
    
    public TextView getVibrationStatusText() {
        return vibrationStatusText;
    }
    
    public TextView getRainStatusText() {
        return rainStatusText;
    }
    
    public TextView getSnowStatusText() {
        return snowStatusText;
    }
    
    public TextView getLanguageStatusText() {
        return languageStatusText;
    }
    
    public SeekBar getSoundVolumeSlider() {
        return soundVolumeSlider;
    }
    
    public SeekBar getMusicVolumeSlider() {
        return musicVolumeSlider;
    }
    
    public TextView getSoundVolumeText() {
        return soundVolumeText;
    }
    
    public TextView getMusicVolumeText() {
        return musicVolumeText;
    }
    
    public ImageView getFallingBonus() {
        return fallingBonus;
    }

    // Methods to get UI element groups
    
    public View[] getUpgradeButtons() {
        return new View[] {
            clickPowerButton, softwareButton, financeButton, hardwareButton, 
            marketingButton, networkButton, advertisingButton, researchButton, expansionButton
        };
    }
    
    public View[] getLockOverlays() {
        return lockOverlays;
    }
    
    public TextView[] getLockTexts() {
        return lockTexts;
    }
    
    public TextView[] getCostTexts() {
        return costTexts;
    }
    
    public TextView[] getLevelTexts() {
        return levelTexts;
    }
    
    public TextView[] getValueTexts() {
        return valueTexts;
    }
    
    public View getDimOverlay() {
        return dimOverlay;
    }
    
    public ScrollView getUpgradesMenu() {
        return upgradesMenu;
    }
    
    public LinearLayout getSettingsMenu() {
        return settingsMenu;
    }
    
    public LinearLayout getClickPowerButton() {
        return clickPowerButton;
    }
    
    public LinearLayout getSoftwareButton() {
        return softwareButton;
    }
    
    public LinearLayout getFinanceButton() {
        return financeButton;
    }
    
    public LinearLayout getHardwareButton() {
        return hardwareButton;
    }
    
    public LinearLayout getMarketingButton() {
        return marketingButton;
    }
    
    public LinearLayout getNetworkButton() {
        return networkButton;
    }
    
    public LinearLayout getAdvertisingButton() {
        return advertisingButton;
    }
    
    public LinearLayout getResearchButton() {
        return researchButton;
    }
    
    public LinearLayout getExpansionButton() {
        return expansionButton;
    }
    
    public LinearLayout getUpgradeButton() {
        return upgradeButton;
    }
    
    public LinearLayout getSettingsButton() {
        return settingsButton;
    }
    
    public LinearLayout getCustomizationButton() {
        return customizationButton;
    }
    
    public Button getCloseUpgradesButton() {
        return closeUpgradesButton;
    }
    
    public Button getCloseCustomizationButton() {
        return closeCustomizationButton;
    }
    
    public Button getResetProgressButton() {
        return resetProgressButton;
    }
    
    public LinearLayout getVibrationSettingButton() {
        return vibrationSettingButton;
    }
    
    public LinearLayout getRainSettingButton() {
        return rainSettingButton;
    }
    
    public LinearLayout getSnowSettingButton() {
        return snowSettingButton;
    }
} 