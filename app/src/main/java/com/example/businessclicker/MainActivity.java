package com.example.businessclicker;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.app.AlarmManager;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.util.DisplayMetrics;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewPropertyAnimator;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.DecimalFormat;
import android.widget.SeekBar;
import android.widget.FrameLayout;
import android.os.Build;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Window;
import android.app.Dialog;
import android.view.Gravity;

public class MainActivity extends AppCompatActivity {

    private TextView moneyText, levelText, levelProgressText;
    private ImageView coinImage;
    private ImageView buildingClickArea;
    private LinearLayout upgradeButton, settingsButton;
    private LinearLayout clickPowerButton, softwareButton, financeButton;
    private LinearLayout marketingButton, researchButton, expansionButton;
    private LinearLayout hardwareButton, networkButton, advertisingButton;
    private LinearLayout vibrationSettingButton;
    private Button resetProgressButton;
    private Button closeUpgradesButton;
    private ProgressBar levelProgressBar;
    private TextView plusIncomeText, vibrationStatusText;
    
    private TextView clickPowerCostText, softwareCostText, financeCostText;
    private TextView marketingCostText, researchCostText, expansionCostText;
    private TextView hardwareCostText, networkCostText, advertisingCostText;
    
    // TextView для отображения уровней улучшений
    private TextView clickPowerLevelText, softwareLevelText, financeLevelText;
    private TextView marketingLevelText, researchLevelText, expansionLevelText;
    private TextView hardwareLevelText, networkLevelText, advertisingLevelText;
    
    // TextView для отображения текущего дохода улучшений
    private TextView clickPowerValueText, softwareValueText, financeValueText;
    private TextView marketingValueText, researchValueText, expansionValueText;
    private TextView hardwareValueText, networkValueText, advertisingValueText;
    
    // Arrays to hold all TextViews for easier management
    private TextView[] costTexts;
    private TextView[] levelTexts;
    private TextView[] valueTexts;
    
    private int dollars = 0;
    private int level = 1;
    private int levelProgress = 0;
    private Handler handler = new Handler();
    
    private boolean soundEnabled = true;
    private boolean vibrationEnabled = true;

    private Business[] businesses;

    // Track which businesses are unlocked based on player level
    private int[] unlockLevels = {1, 1, 3, 5, 7, 9, 12, 13, 14}; // Уровни разблокировки для всех улучшений
    
    private View dimOverlay;
    private ScrollView upgradesMenu;
    private ScrollView settingsMenu;
    
    private GameDataManager dataManager;
    private MenuManager menuManager;
    
    private TextView floatingCoinText;
    private RelativeLayout mainContainer;

    // Добавим переменные для замков
    private ImageView softwareLockIcon, financeLockIcon, marketingLockIcon, researchLockIcon, expansionLockIcon, clickPowerLockIcon;
    private ImageView hardwareLockIcon, networkLockIcon, advertisingLockIcon;
    private TextView softwareLockText, financeLockText, marketingLockText, researchLockText, expansionLockText, clickPowerLockText;
    private TextView hardwareLockText, networkLockText, advertisingLockText;
    private View softwareLockOverlay, financeLockOverlay, marketingLockOverlay, researchLockOverlay, expansionLockOverlay, clickPowerLockOverlay;
    private View hardwareLockOverlay, networkLockOverlay, advertisingLockOverlay;
    
    private View[] lockOverlays;
    private TextView[] lockTexts;

    private SoundVibrationManager soundVibrationManager;
    private SeekBar soundVolumeSlider, musicVolumeSlider;
    private TextView soundVolumeText, musicVolumeText;

    // Add these lines after the declaration of the existing variables
    private LinearLayout customizationButton;
    private Button closeCustomizationButton;
    private LinearLayout rainSettingButton;
    private TextView rainStatusText;
    private FrameLayout rainEffectContainer;
    private RainManager rainManager;
    private boolean rainEnabled = false;

    // Add these lines after the rain effect variables
    private LinearLayout snowSettingButton;
    private TextView snowStatusText;
    private FrameLayout snowEffectContainer;
    private SnowManager snowManager;
    private boolean snowEnabled = false;

    // Добавим переменные для работы с офлайн-доходом и уведомлениями
    private OfflineIncomeManager offlineIncomeManager;
    private NotificationHelper notificationHelper;
    private static final int NOTIFICATION_PERMISSION_REQUEST_CODE = 100;
    
    // Add language management
    private LanguageManager languageManager;
    private String currentLanguage;
    private TextView languageStatusText;
    private boolean isLanguageChange = false; // Flag to track language change

    // Переменные для статистики
    private long totalEarned = 0;
    private int totalClicks = 0;
    private long playtimeSeconds = 0;
    private long startTimeMillis = 0;
    private Handler playtimeHandler = new Handler();
    private Runnable playtimeRunnable;
    
    // Falling bonus variables
    private ImageView fallingBonus;
    private Handler bonusHandler = new Handler();
    private Runnable bonusRunnable;
    private boolean isBonusActive = false;
    private int bonusValue = 0;
    private static final int MIN_BONUS_DELAY = 1 * 60 * 1000; // 1 minute in milliseconds
    private static final int MAX_BONUS_DELAY = 4 * 60 * 1000; // 4 minutes in milliseconds
    private static final int BONUS_FALL_DURATION = 6000; // Duration for the bonus to fall down the screen

    private AchievementManager achievementManager;
    private StatisticsManager statisticsManager;
    private BonusManager bonusManager;  // Add BonusManager field

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Инициализация менеджера данных перед всем остальным
        dataManager = new GameDataManager(this);
        
        // Инициализация и применение настроек языка перед отображением UI
        languageManager = new LanguageManager(this, dataManager);
        currentLanguage = languageManager.applyLanguage();
        
        setContentView(R.layout.activity_main);
        
        // Запросы разрешений
        requestNotificationPermission();
        
        // Запросить разрешение на точные будильники
        BusinessClickerApplication.promptForExactAlarmPermission(this);

        // После выдачи разрешения — запланировать Alarm
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S
            || ((AlarmManager) getSystemService(Context.ALARM_SERVICE)).canScheduleExactAlarms()) {
            OfflineIncomeAlarmScheduler.scheduleNextAlarm(this);
        }
        
        // Установка ориентации на основе соотношения сторон экрана
        setOrientationBasedOnScreenRatio();
        
        // Инициализация бизнесов (должна быть перед инициализацией UI)
        initBusinesses();
        
        // Инициализация UI компонентов
        initUI();
        
        // Инициализация view для "замков" на улучшениях
        initLockViews();
        
        // Инициализация менеджера меню
        menuManager = new MenuManager(dimOverlay, upgradesMenu, settingsMenu, findViewById(R.id.customizationMenu));
        
        // Инициализация менеджера звуков и вибрации
        soundVibrationManager = new SoundVibrationManager(this);
        
        // Инициализация менеджера дождя
        rainEffectContainer = findViewById(R.id.rainEffectContainer);
        rainManager = new RainManager(this, rainEffectContainer);
        
        // Инициализация менеджера снега
        snowEffectContainer = findViewById(R.id.snowEffectContainer);
        snowManager = new SnowManager(this, snowEffectContainer);
        
        // Инициализация менеджера уведомлений
        notificationHelper = new NotificationHelper(this);
        
        // Инициализация менеджера офлайн-дохода
        offlineIncomeManager = new OfflineIncomeManager(this);
        
        // Initialize achievements before other UI elements
        LinearLayout achievementsList = findViewById(R.id.achievementsList);
        achievementManager = new AchievementManager(this, achievementsList);
        
        // Initialize statistics manager
        statisticsManager = new StatisticsManager(this, soundVibrationManager, dataManager, achievementManager);
        
        // Initialize bonus manager with the already initialized fallingBonus
        bonusManager = new BonusManager(this, fallingBonus, mainContainer, businesses, soundVibrationManager);
        
        // Загрузка сохраненных данных
        loadData();
        
        // Настройка обработчиков нажатия
        setupClickHandlers();
        
        // Обновление интерфейса с учетом загруженных данных
        updateUI();
        updateUpgradesVisibility();
        
        // Проверка офлайн-дохода
        checkOfflineIncome();
        
        // Запуск обработчика пассивного дохода
        handler.postDelayed(passiveIncomeRunnable, 1000);
        
        // Запуск счетчика времени игры
        startPlaytimeCounter();
        
        // Start the bonus scheduler
        bonusManager.startBonusScheduler();
    }
    
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        // Check if orientation needs to be adjusted based on screen ratio
        setOrientationBasedOnScreenRatio();
    }
    
    private void setOrientationBasedOnScreenRatio() {
        DisplayMetrics metrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(metrics);
        
        float screenRatio = (float) metrics.widthPixels / metrics.heightPixels;
        
        // For nearly square devices (like Pixel Fold), allow both orientations
        if (screenRatio >= 0.85 && screenRatio <= 1.15) {
            // For square-ish devices, allow any orientation
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_FULL_USER);
        } else {
            // For regular devices, force landscape as before
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        }
    }
    
    private void initBusinesses() {
        businesses = new Business[]{
            new Business(getString(R.string.click_power), 200, 0.0, Business.Type.CLICK_POWER, 2.5),
            new Business(getString(R.string.software), 50, 2.0, Business.Type.PASSIVE_INCOME, 1.5),
            new Business(getString(R.string.finance), 150, 5.0, Business.Type.PASSIVE_INCOME, 1.5),
            new Business(getString(R.string.hardware), 350, 6.0, Business.Type.PASSIVE_INCOME, 1.5),
            new Business(getString(R.string.marketing), 950, 9.0, Business.Type.PASSIVE_INCOME, 1.5),
            new Business(getString(R.string.network), 1700, 12.0, Business.Type.PASSIVE_INCOME, 1.5),
            new Business(getString(R.string.advertising), 3200, 15.0, Business.Type.PASSIVE_INCOME, 1.5),
            new Business(getString(R.string.research), 13500, 50.0, Business.Type.PASSIVE_INCOME, 1.5),
            new Business(getString(R.string.expansion), 100000, 200.0, Business.Type.PASSIVE_INCOME, 1.5)
        };
    }
    
    private void initUI() {
        // Инициализируем основные элементы интерфейса
        moneyText = findViewById(R.id.moneyText);
        levelText = findViewById(R.id.levelText);
        levelProgressText = findViewById(R.id.levelProgressText);
        levelProgressBar = findViewById(R.id.levelProgressBar);
        plusIncomeText = findViewById(R.id.plusIncomeText);
        upgradeButton = findViewById(R.id.upgradeButton);
        settingsButton = findViewById(R.id.settingsButton);
        coinImage = findViewById(R.id.coinImage);
        buildingClickArea = findViewById(R.id.buildingClickArea);
        floatingCoinText = findViewById(R.id.floatingCoinText);
        clickPowerButton = findViewById(R.id.clickPowerButton);
        softwareButton = findViewById(R.id.softwareButton);
        financeButton = findViewById(R.id.financeButton);
        marketingButton = findViewById(R.id.marketingButton);
        researchButton = findViewById(R.id.researchButton);
        expansionButton = findViewById(R.id.expansionButton);
        hardwareButton = findViewById(R.id.hardwareButton);
        networkButton = findViewById(R.id.networkButton);
        advertisingButton = findViewById(R.id.advertisingButton);
        vibrationSettingButton = findViewById(R.id.vibrationSettingButton);
        resetProgressButton = findViewById(R.id.resetProgressButton);
        vibrationStatusText = findViewById(R.id.vibrationStatusText);
        dimOverlay = findViewById(R.id.dimOverlay);
        upgradesMenu = findViewById(R.id.upgradesMenu);
        settingsMenu = findViewById(R.id.settingsMenu);
        
        // Initialize fallingBonus for BonusManager
        fallingBonus = findViewById(R.id.fallingBonus);
        
        // Находим TextView для стоимости улучшений
        clickPowerCostText = findViewById(R.id.clickPowerCostText);
        softwareCostText = findViewById(R.id.softwareCostText);
        financeCostText = findViewById(R.id.financeCostText);
        marketingCostText = findViewById(R.id.marketingCostText);
        researchCostText = findViewById(R.id.researchCostText);
        expansionCostText = findViewById(R.id.expansionCostText);
        hardwareCostText = findViewById(R.id.hardwareCostText);
        networkCostText = findViewById(R.id.networkCostText);
        advertisingCostText = findViewById(R.id.advertisingCostText);

        // Находим TextView для уровней улучшений
        clickPowerLevelText = findViewById(R.id.clickPowerLevelText);
        softwareLevelText = findViewById(R.id.softwareLevelText);
        financeLevelText = findViewById(R.id.financeLevelText);
        marketingLevelText = findViewById(R.id.marketingLevelText);
        researchLevelText = findViewById(R.id.researchLevelText);
        expansionLevelText = findViewById(R.id.expansionLevelText);
        hardwareLevelText = findViewById(R.id.hardwareLevelText);
        networkLevelText = findViewById(R.id.networkLevelText);
        advertisingLevelText = findViewById(R.id.advertisingLevelText);
        
        // Находим TextView для доходов улучшений
        clickPowerValueText = findViewById(R.id.clickPowerValueText);
        softwareValueText = findViewById(R.id.softwareValueText);
        financeValueText = findViewById(R.id.financeValueText);
        marketingValueText = findViewById(R.id.marketingValueText);
        researchValueText = findViewById(R.id.researchValueText);
        expansionValueText = findViewById(R.id.expansionValueText);
        hardwareValueText = findViewById(R.id.hardwareValueText);
        networkValueText = findViewById(R.id.networkValueText);
        advertisingValueText = findViewById(R.id.advertisingValueText);

        mainContainer = findViewById(R.id.mainContainer);
        
        // Initialize arrays for TextViews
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
        
        // Initialize lock views
        initLockViews();

        // Add these lines to find the new UI elements
        soundVolumeSlider = findViewById(R.id.soundVolumeSlider);
        musicVolumeSlider = findViewById(R.id.musicVolumeSlider);
        soundVolumeText = findViewById(R.id.soundVolumeText);
        musicVolumeText = findViewById(R.id.musicVolumeText);

        // Find customization UI elements
        customizationButton = findViewById(R.id.customizationButton);
        closeCustomizationButton = findViewById(R.id.closeCustomizationButton);
        rainSettingButton = findViewById(R.id.rainSettingButton);
        rainStatusText = findViewById(R.id.rainStatusText);
        snowSettingButton = findViewById(R.id.snowSettingButton);
        snowStatusText = findViewById(R.id.snowStatusText);

        // Display current language
        languageStatusText = findViewById(R.id.languageStatusText);
        languageStatusText.setText(languageManager.getCurrentLanguageName());

        // Найдем корневой элемент панели прогресса для обработки кликов
        LinearLayout progressBarLayout = findViewById(R.id.progressBarLayout);
        if (progressBarLayout != null) {
            progressBarLayout.setOnClickListener(v -> showProgressDialog());
        }
        
        closeUpgradesButton = findViewById(R.id.closeUpgradesButton);
    }
    
    // Инициализация элементов для отображения заблокированных улучшений
    private void initLockViews() {
        // Находим LinearLayout, которые будут служить оверлеями для заблокированных улучшений
        clickPowerLockOverlay = findViewById(R.id.clickPowerLockOverlay);
        softwareLockOverlay = findViewById(R.id.softwareLockOverlay);
        financeLockOverlay = findViewById(R.id.financeLockOverlay);
        hardwareLockOverlay = findViewById(R.id.hardwareLockOverlay);
        marketingLockOverlay = findViewById(R.id.marketingLockOverlay);
        networkLockOverlay = findViewById(R.id.networkLockOverlay);
        advertisingLockOverlay = findViewById(R.id.advertisingLockOverlay);
        researchLockOverlay = findViewById(R.id.researchLockOverlay);
        expansionLockOverlay = findViewById(R.id.expansionLockOverlay);
        
        // Находим ImageView для отображения иконок замков
        clickPowerLockIcon = findViewById(R.id.clickPowerLockIcon);
        softwareLockIcon = findViewById(R.id.softwareLockIcon);
        financeLockIcon = findViewById(R.id.financeLockIcon);
        hardwareLockIcon = findViewById(R.id.hardwareLockIcon);
        marketingLockIcon = findViewById(R.id.marketingLockIcon);
        networkLockIcon = findViewById(R.id.networkLockIcon);
        advertisingLockIcon = findViewById(R.id.advertisingLockIcon);
        researchLockIcon = findViewById(R.id.researchLockIcon);
        expansionLockIcon = findViewById(R.id.expansionLockIcon);
        
        // Находим TextView для отображения требуемого уровня
        clickPowerLockText = findViewById(R.id.clickPowerLockText);
        softwareLockText = findViewById(R.id.softwareLockText);
        financeLockText = findViewById(R.id.financeLockText);
        hardwareLockText = findViewById(R.id.hardwareLockText);
        marketingLockText = findViewById(R.id.marketingLockText);
        networkLockText = findViewById(R.id.networkLockText);
        advertisingLockText = findViewById(R.id.advertisingLockText);
        researchLockText = findViewById(R.id.researchLockText);
        expansionLockText = findViewById(R.id.expansionLockText);
        
        // Initialize arrays
        lockOverlays = new View[] {
            clickPowerLockOverlay, softwareLockOverlay, financeLockOverlay, hardwareLockOverlay, 
            marketingLockOverlay, networkLockOverlay, advertisingLockOverlay, researchLockOverlay, expansionLockOverlay
        };
        
        lockTexts = new TextView[] {
            clickPowerLockText, softwareLockText, financeLockText, hardwareLockText, 
            marketingLockText, networkLockText, advertisingLockText, researchLockText, expansionLockText
        };
    }
    
    private void setupClickHandlers() {
        // Добавляем обработчик клика по основному контейнеру для закрытия меню
        mainContainer.setOnClickListener(v -> {
            // Закрываем меню при клике на пустое место
            if (menuManager.getCurrentMenuState() != MenuManager.MenuState.CLOSED) {
                menuManager.toggleMenu(MenuManager.MenuState.CLOSED);
            }
        });
        
        // Обработка клика по основной области для закрытия меню
        View mainClickArea = findViewById(R.id.buildingClickArea);
        mainClickArea.setOnTouchListener((v, event) -> {
            // Если меню открыто, закрываем его
            if (menuManager.getCurrentMenuState() != MenuManager.MenuState.CLOSED) {
                menuManager.toggleMenu(MenuManager.MenuState.CLOSED);
                return true;
            }
            
            // Определяем координаты в пределах View
            float x = event.getX();
            float y = event.getY();
            
            // Определяем центр изображения по горизонтали
            float centerX = v.getWidth() / 2f;
            
            // Проверяем, находится ли клик в пределах горизонтальных границ здания
            // Используем коэффициент для ограничения ширины кликабельной области
            float horizontalLimit;
            if (level >= 13) {
                horizontalLimit = centerX * 0.6f; // 60% от полуширины для здания 3
            } else if (level >= 7) {
                horizontalLimit = centerX * 0.5f; // 50% от полуширины для здания 2
            } else {
                horizontalLimit = centerX * 0.45f; // 45% от полуширины для здания 1
            }
            
            // Проверяем только горизонтальные границы
            if (Math.abs(x - centerX) > horizontalLimit) {
                return false; // Клик за пределами горизонтальных границ здания
            }
            
            // Обрабатываем клик только при НАЖАТИИ (ACTION_DOWN)
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                // Анимируем нажатие монеты
                animateCoinPress();
                
                // Рассчитываем деньги и опыт за клик
                int clickValue = GameMechanics.calculateClickValue(businesses[0].level);
                int xpValue = GameMechanics.calculateXpPerClick(level);
                
                // Обновляем значения и статистику
                dollars += clickValue;
                totalEarned += clickValue;
                totalClicks++;
                levelProgress += xpValue;
                
                // Play sound and vibration
                soundVibrationManager.playCoinEffects(vibrationEnabled);
                
                // Конвертируем координаты из системы координат mainClickArea в mainContainer
                float[] clickCoord = new float[2];
                clickCoord[0] = event.getX();
                clickCoord[1] = event.getY();
                
                // Массив для хранения координат в родительском представлении
                int[] locationInWindow = new int[2];
                v.getLocationInWindow(locationInWindow);
                
                int[] containerLocationInWindow = new int[2];
                mainContainer.getLocationInWindow(containerLocationInWindow);
                
                // Вычисляем абсолютные координаты в контексте контейнера
                float containerX = clickCoord[0] + locationInWindow[0] - containerLocationInWindow[0];
                float containerY = clickCoord[1] + locationInWindow[1] - containerLocationInWindow[1];
                
                // Показываем анимированную монету в месте клика и текст с заработком
                UIAnimator.showFloatingCoin(this, mainContainer, containerX, containerY, clickValue);
                
                // Проверяем повышение уровня
                checkLevelUp();
                
                // Обновляем UI
                updateGameState();
                return true;
            } else if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                // Анимируем отпускание монеты
                animateCoinRelease();
            }
            return false;
        });
        
        // Делаем монету только визуальной, без обработки кликов
        coinImage.setClickable(false);
        coinImage.setFocusable(false);

        // Показать меню улучшений
        upgradeButton.setOnClickListener(v -> {
            menuManager.toggleMenu(MenuManager.MenuState.UPGRADES_OPEN);
            updateUpgradesVisibility();
            updateUpgradePrices();
        });
        
        // Показать меню настроек
        settingsButton.setOnClickListener(v -> {
            menuManager.toggleMenu(MenuManager.MenuState.SETTINGS_OPEN);
        });
        
        // Кнопки закрытия меню
        closeUpgradesButton.setOnClickListener(v -> {
            menuManager.toggleMenu(MenuManager.MenuState.CLOSED);
        });
        
        // Затемнение закрывает меню при клике
        dimOverlay.setOnClickListener(v -> {
            // Просто закрываем меню
            menuManager.toggleMenu(MenuManager.MenuState.CLOSED);
        });
        
        // Обработчики кнопок улучшений
        clickPowerButton.setOnClickListener(v -> purchaseBusiness(0));
        softwareButton.setOnClickListener(v -> purchaseBusiness(1));
        financeButton.setOnClickListener(v -> purchaseBusiness(2));
        hardwareButton.setOnClickListener(v -> purchaseBusiness(3));
        marketingButton.setOnClickListener(v -> purchaseBusiness(4));
        networkButton.setOnClickListener(v -> purchaseBusiness(5));
        advertisingButton.setOnClickListener(v -> purchaseBusiness(6));
        researchButton.setOnClickListener(v -> purchaseBusiness(7));
        expansionButton.setOnClickListener(v -> purchaseBusiness(8));
        
        // Обработчики кнопок настроек
        soundVolumeSlider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                float volume = progress / 100f;
                soundVibrationManager.setSoundVolume(volume);
                soundVolumeText.setText(progress + "%");
            }
            
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                // Save the settings when the user finishes adjusting
                saveData();
            }
        });
        
        musicVolumeSlider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                float volume = progress / 100f;
                soundVibrationManager.setMusicVolume(volume);
                musicVolumeText.setText(progress + "%");
                
                // Start or stop music based on volume
                if (volume > 0) {
                    soundVibrationManager.startBackgroundMusic();
                } else {
                    soundVibrationManager.pauseBackgroundMusic();
                }
            }
            
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                // Save the settings when the user finishes adjusting
                saveData();
            }
        });
        
        vibrationSettingButton.setOnClickListener(v -> {
            vibrationEnabled = !vibrationEnabled;
            vibrationStatusText.setText(vibrationEnabled ? getString(R.string.on) : getString(R.string.off));
            String message = getString(R.string.vibration_status, 
                    vibrationEnabled ? getString(R.string.enabled) : getString(R.string.disabled));
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            saveData();
        });
        
        resetProgressButton.setOnClickListener(v -> {
            showResetConfirmDialog();
        });

        // Показать меню кастомизации
        customizationButton.setOnClickListener(v -> {
            menuManager.toggleMenu(MenuManager.MenuState.CUSTOMIZATION_OPEN);
        });
        
        // Кнопка закрытия меню кастомизации
        closeCustomizationButton.setOnClickListener(v -> {
            menuManager.toggleMenu(MenuManager.MenuState.CLOSED);
        });
        
        // Toggle rain effect
        rainSettingButton.setOnClickListener(v -> {
            // Turn off snow if it's on
            if (snowEnabled) {
                snowEnabled = false;
                snowStatusText.setText(getString(R.string.off));
                snowManager.toggleSnowEffect(false);
            }
            
            rainEnabled = !rainEnabled;
            rainStatusText.setText(rainEnabled ? getString(R.string.on) : getString(R.string.off));
            rainManager.toggleRainEffect(rainEnabled);
            saveData();
            String message = getString(R.string.rain_status, 
                    rainEnabled ? getString(R.string.enabled) : getString(R.string.disabled));
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        });
        
        // Toggle snow effect
        snowSettingButton.setOnClickListener(v -> {
            // Turn off rain if it's on
            if (rainEnabled) {
                rainEnabled = false;
                rainStatusText.setText(getString(R.string.off));
                rainManager.toggleRainEffect(false);
            }
            
            snowEnabled = !snowEnabled;
            snowStatusText.setText(snowEnabled ? getString(R.string.on) : getString(R.string.off));
            snowManager.toggleSnowEffect(snowEnabled);
            saveData();
            String message = getString(R.string.snow_status, 
                    snowEnabled ? getString(R.string.enabled) : getString(R.string.disabled));
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        });
        
        // Кнопка переключения языка в виде элемента списка
        LinearLayout languageSettingButton = findViewById(R.id.languageSettingButton);
        languageSettingButton.setOnClickListener(v -> {
            // Set flag to prevent offline income notification
            isLanguageChange = true;
            
            // Toggle language
            currentLanguage = languageManager.toggleLanguage();
            
            // Update language display
            languageStatusText.setText(languageManager.getCurrentLanguageName());
            
            // Recreate activity to apply language change
            recreate();
        });
    }
    
    private void showResetConfirmDialog() {
        new AlertDialog.Builder(this)
            .setTitle(R.string.reset_confirm_title)
            .setMessage(R.string.reset_progress)
            .setPositiveButton(R.string.confirm_button, (dialog, which) -> {
                // Reset all upgrades
                for (Business b : businesses) {
                    b.level = 0;
                }
                
                // Reset game currency
                dollars = 0;
                
                // Reset player level
                level = 1;
                levelProgress = 0;
                
                // Reset all statistics
                statisticsManager.resetStats();
                
                // Update local statistics variables to match the reset values
                totalEarned = 0;
                totalClicks = 0;
                playtimeSeconds = 0;
                startTimeMillis = System.currentTimeMillis();
                
                // Update UI
                updateUI();
                updateUpgradesVisibility();
                
                // Reset weather effects settings
                rainEnabled = false;
                snowEnabled = false;
                rainManager.toggleRainEffect(false);
                snowManager.toggleSnowEffect(false);
                
                if (rainStatusText != null) {
                    rainStatusText.setText(getString(R.string.off));
                }
                if (snowStatusText != null) {
                    snowStatusText.setText(getString(R.string.off));
                }
                
                // Save reset data
                saveData();
                Toast.makeText(MainActivity.this, R.string.reset_progress, Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton(R.string.close, null)
            .show();
    }
    
    private void updateUpgradesVisibility() {
        // Показываем все улучшения, но некоторые из них заблокированы
        View[] upgradeButtons = {
            clickPowerButton, softwareButton, financeButton, hardwareButton, 
            marketingButton, networkButton, advertisingButton, researchButton, expansionButton
        };
        
        for (int i = 0; i < upgradeButtons.length; i++) {
            upgradeButtons[i].setVisibility(View.VISIBLE);
            UIManager.updateLockState(upgradeButtons[i], lockOverlays[i], lockTexts[i], level, unlockLevels[i]);
        }
    }
    
    private void updateUpgradePrices() {
        // Update UI for all upgrade buttons
        UIManager.updateUpgradePrices(costTexts, levelTexts, valueTexts, businesses);
    }
    
    // Check if player leveled up enough to unlock new upgrades
    private void checkLevelUpUnlocks() {
        StringBuilder unlockMessages = new StringBuilder();
        
        for (int i = 0; i < unlockLevels.length; i++) {
            // Если достигли необходимого уровня и улучшение не было открыто ранее
            if (level == unlockLevels[i]) {
                unlockMessages.append(getString(R.string.unlock_message, businesses[i].name))
                    .append("\n");
            }
        }
        
        if (unlockMessages.length() > 0) {
            Toast.makeText(this, unlockMessages.toString(), Toast.LENGTH_LONG).show();
        }
    }

    private void purchaseBusiness(int businessIndex) {
        Business b = businesses[businessIndex];
        int cost = b.getUpgradeCost();
        if (dollars >= cost) {
            dollars -= cost;
            totalEarned += cost; // Добавляем потраченные на улучшение деньги к общему заработку
            b.level++;
            Toast.makeText(this, getString(R.string.upgrade_success, b.name, b.level), Toast.LENGTH_SHORT).show();
            updateGameState();
            updateUpgradePrices();
        } else {
            Toast.makeText(this, getString(R.string.not_enough_money), Toast.LENGTH_SHORT).show();
        }
    }

    private void updateGameState() {
        // Обновляем UI
        updateUI();
        
        // Проверяем достижения через StatisticsManager
        int totalUpgrades = getTotalUpgrades();
        int totalBuildings = getTotalBuildings();
        
        // Update achievement manager with current statistics
        achievementManager.checkGameStatistics(
            totalClicks,
            totalEarned,
            totalUpgrades,
            totalBuildings,
            (int)(playtimeSeconds / 60)
        );
        
        // Сохраняем данные
        saveData();
    }

    public void updateUI() {
        // Update money display
        UIManager.updateMoneyText(moneyText, dollars);
        
        // Update level progress
        UIManager.updateLevelProgress(levelText, levelProgressText, levelProgressBar, level, levelProgress);
        
        // Update income display
        UIManager.updateIncomeText(plusIncomeText, businesses);
        
        // Update business levels and incomes
        updateUpgradePrices();
        
        // Update building image
        updateBuildingImage();
        
        // Save data
        saveData();
    }

    private int getTotalUpgrades() {
        int total = 0;
        for (Business business : businesses) {
            total += business.level;
        }
        return total;
    }

    private int getTotalBuildings() {
        int total = 0;
        for (Business business : businesses) {
            if (business.level > 0) {
                total++;
            }
        }
        return total;
    }

    private void saveData() {
        dataManager.saveGameData(dollars, level, levelProgress, 
                               soundVibrationManager.getSoundVolume(), 
                               soundVibrationManager.getMusicVolume(), 
                               vibrationEnabled, rainEnabled, snowEnabled, 
                               currentLanguage, businesses);
        
        // Сохраняем статистику вместе с основными данными
        dataManager.saveTotalEarned(totalEarned);
        dataManager.saveTotalClicks(totalClicks);
        dataManager.savePlaytimeSeconds(playtimeSeconds);
    }

    private Runnable passiveIncomeRunnable = new Runnable() {
        @Override
        public void run() {
            double income = 0;
            for (Business b : businesses) {
                income += b.getIncome();
            }
            int incomeInt = (int) income;
            dollars += incomeInt;
            totalEarned += incomeInt; // Добавляем пассивный доход к общему заработку
            updateGameState();
            handler.postDelayed(this, 1000);
        }
    };
    
    // Проверяет, достигнут ли следующий уровень
    private void checkLevelUp() {
        int requiredProgress = GameMechanics.getRequiredProgressForNextLevel(level);
        
        if (levelProgress >= requiredProgress) {
            // Сохраняем предыдущий уровень для проверки изменения здания
            int previousLevel = level;
            
            // Повышаем уровень
            level++;
            levelProgress = 0;
            Toast.makeText(this, getString(R.string.level_up, level), Toast.LENGTH_SHORT).show();
            
            // Check for new unlocks on level up
            checkLevelUpUnlocks();
            
            // Проверяем изменение здания
            boolean buildingUpgraded = false;
            int newBuildingResource = 0;
            
            // Проверка на смену здания (переход через границы 7 и 13 уровней)
            if (previousLevel < 7 && level >= 7) {
                buildingUpgraded = true;
                newBuildingResource = R.drawable.building2;
            } else if (previousLevel < 13 && level >= 13) {
                buildingUpgraded = true;
                newBuildingResource = R.drawable.building3;
            }
            
            // Update building image when level changes
            updateBuildingImage();
            
            // Если здание улучшено, показываем диалог
            if (buildingUpgraded) {
                showBuildingUpgradeDialog(newBuildingResource);
            }
        }
    }
    
    // Метод для отображения диалога улучшения здания
    private void showBuildingUpgradeDialog(int buildingResource) {
        // Создаем View из XML
        View dialogView = getLayoutInflater().inflate(R.layout.layout_building_upgrade_dialog, null);
        
        // Находим ImageView для изображения здания
        ImageView buildingImageView = dialogView.findViewById(R.id.upgradedBuildingImage);
        
        // Устанавливаем изображение нового здания
        buildingImageView.setImageResource(buildingResource);
        
        // Создаем диалог
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.CustomDialogTheme);
        builder.setView(dialogView);
        
        // Делаем диалог неканцелируемым (чтобы пользователь обязательно увидел улучшение)
        builder.setCancelable(false);
        
        // Создаем и показываем диалог
        final AlertDialog dialog = builder.create();
        dialog.show();
        
        // Настраиваем обработчик нажатия на кнопку продолжения
        Button continueButton = dialogView.findViewById(R.id.continueButton);
        continueButton.setOnClickListener(v -> {
            // Закрываем диалог
            dialog.dismiss();
            
            // Воспроизводим звук клика
            soundVibrationManager.playClickSound();
        });
        
        // Воспроизводим звук (бонусный звук для особенности)
        soundVibrationManager.playBonusSound();
    }

    private void loadData() {
        dollars = dataManager.loadDollars();
        level = dataManager.loadLevel();
        levelProgress = dataManager.loadLevelProgress();
        float soundVolume = dataManager.loadSoundVolume();
        float musicVolume = dataManager.loadMusicVolume();
        vibrationEnabled = dataManager.loadVibrationEnabled();
        rainEnabled = dataManager.loadRainEnabled();
        snowEnabled = dataManager.loadSnowEnabled();
        currentLanguage = dataManager.loadLanguage();
        
        // Загружаем статистику
        totalEarned = dataManager.loadTotalEarned();
        totalClicks = dataManager.loadTotalClicks();
        playtimeSeconds = dataManager.loadPlaytimeSeconds();
        
        // Load business levels
        dataManager.loadBusinessLevels(businesses);

        // Apply loaded settings
        soundVibrationManager.setSoundVolume(soundVolume);
        soundVibrationManager.setMusicVolume(musicVolume);
        
        // Set UI components to match loaded settings
        soundVolumeSlider.setProgress((int)(soundVolume * 100));
        soundVolumeText.setText((int)(soundVolume * 100) + "%");
        
        musicVolumeSlider.setProgress((int)(musicVolume * 100));
        musicVolumeText.setText((int)(musicVolume * 100) + "%");
        
        vibrationStatusText.setText(vibrationEnabled ? getString(R.string.on) : getString(R.string.off));
        
        // Explicitly update income text with localized format
        if (plusIncomeText != null) {
            UIManager.updateIncomeText(plusIncomeText, businesses);
        }
        
        // Set weather effects status
        if (rainStatusText != null) {
            rainStatusText.setText(rainEnabled ? getString(R.string.on) : getString(R.string.off));
            if (rainEnabled) {
                rainManager.toggleRainEffect(true);
            }
        }
        
        if (snowStatusText != null) {
            snowStatusText.setText(snowEnabled ? getString(R.string.on) : getString(R.string.off));
            if (snowEnabled) {
                snowManager.toggleSnowEffect(true);
            }
        }
        
        // Set language display
        if (languageStatusText != null) {
            languageStatusText.setText(languageManager.getCurrentLanguageName());
        }
        
        // Ensure background music starts if volume > 0
        if (musicVolume > 0) {
            soundVibrationManager.startBackgroundMusic();
        } else {
            soundVibrationManager.pauseBackgroundMusic();
        }
    }

    /**
     * Запрос разрешения на отправку уведомлений (для Android 13+)
     */
    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != 
                    android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(
                    new String[] { android.Manifest.permission.POST_NOTIFICATIONS },
                    NOTIFICATION_PERMISSION_REQUEST_CODE
                );
            }
        }
    }

    /**
     * Обработка результата запроса разрешений
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (requestCode == NOTIFICATION_PERMISSION_REQUEST_CODE) {
            // Мы получили ответ на запрос разрешения отправки уведомлений
            // Можно добавить логику обработки, если нужно
        }
    }

    /**
     * Проверяет и начисляет офлайн-доход, если игрок возвращается после отсутствия
     */
    private void checkOfflineIncome() {
        android.util.Log.d("MainActivity", "Checking offline income");
        
        // Skip offline income check if this is a language change
        if (isLanguageChange) {
            android.util.Log.d("MainActivity", "Skipping offline income check - language change");
            return;
        }
        
        // Получаем SharedPreferences для проверки статуса уведомления
        SharedPreferences offlinePrefs = getSharedPreferences("offline_income_prefs", Context.MODE_PRIVATE);
        boolean notificationShown = offlinePrefs.getBoolean("notification_shown", false);
        
        android.util.Log.d("MainActivity", "Notification shown flag: " + notificationShown);
        
        // Если уведомление уже показано через Worker/AlarmReceiver, но доход еще не начислен в игре
        if (notificationShown) {
            // Получаем данные, сохраненные в NotificationHelper
            int offlineEarnings = offlinePrefs.getInt("offline_income_amount", 0);
            boolean reachedMaxTime = offlinePrefs.getBoolean("reached_max_time", false);
            long offlineTimeMillis = offlinePrefs.getLong("offline_time_millis", 0);
            
            android.util.Log.d("MainActivity", "Using saved notification data: " + offlineEarnings + 
                              ", reachedMaxTime: " + reachedMaxTime + 
                              ", offlineTime: " + offlineTimeMillis);
            
            // Начисляем доход, если он есть
            if (offlineEarnings > 0) {
                android.util.Log.d("MainActivity", "Adding offline income from notification: " + offlineEarnings);
                dollars += offlineEarnings;
                totalEarned += offlineEarnings;
                updateGameState();
                
                // Показываем диалог с заработанной суммой
                OfflineIncomeManager.OfflineEarningResult result = 
                    new OfflineIncomeManager.OfflineEarningResult(offlineEarnings, reachedMaxTime, offlineTimeMillis, 
                        reachedMaxTime ? java.util.concurrent.TimeUnit.HOURS.toMillis(8) : offlineTimeMillis);
                showOfflineIncomeDialog(result);
            }
            
            // Сбрасываем флаг уведомления и сохраненные данные
            offlinePrefs.edit()
                .putBoolean("notification_shown", false)
                .putInt("offline_income_amount", 0)
                .putBoolean("reached_max_time", false)
                .putLong("offline_time_millis", 0)
                .apply();
            
            // Обновляем время последнего входа
            offlineIncomeManager.saveLastOnlineTime();
            return;
        }
        
        // Получаем сумму пассивного дохода со всех бизнесов в секунду (если нет сохраненного дохода)
        double totalPassiveIncomePerSecond = 0;
        for (Business business : businesses) {
            totalPassiveIncomePerSecond += business.getIncome();
        }
        
        android.util.Log.d("MainActivity", "Total passive income per second: " + totalPassiveIncomePerSecond);
        
        // Если пассивный доход равен нулю, нет смысла что-то считать
        if (totalPassiveIncomePerSecond <= 0) {
            android.util.Log.d("MainActivity", "No passive income, skipping");
            return;
        }
        
        // Если уведомление не было показано, обрабатываем как обычно
        OfflineIncomeManager.OfflineEarningResult result = 
            offlineIncomeManager.calculateOfflineEarnings(totalPassiveIncomePerSecond);
        
        android.util.Log.d("MainActivity", "Offline earning result: " + result.earnings + 
                          ", reachedMaxTime: " + result.reachedMaxTime + 
                          ", offlineTime: " + result.offlineTimeMillis);
        
        // Начисляем доход, если он есть
        if (result.earnings > 0) {
            android.util.Log.d("MainActivity", "Adding offline income: " + result.earnings);
            dollars += result.earnings;
            totalEarned += result.earnings;
            updateGameState();
            
            // Показываем диалог с заработанной суммой
            showOfflineIncomeDialog(result);
        } else {
            android.util.Log.d("MainActivity", "No offline income to add");
        }
        
        // Сохраняем текущее время как последнее время онлайна
        offlineIncomeManager.saveLastOnlineTime();
        
        // Сбрасываем флаг уведомления в любом случае
        offlinePrefs.edit().putBoolean("notification_shown", false).apply();
    }

    /**
     * Показывает диалог с информацией о доходе, полученном в офлайн-режиме
     */
    private void showOfflineIncomeDialog(OfflineIncomeManager.OfflineEarningResult result) {
        // Создаем и показываем кастомный диалог с использованием нашей темы
        final Dialog offlineDialog = new Dialog(this, R.style.CustomDialogTheme);
        
        // Отключаем стандартный заголовок
        offlineDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        
        // Устанавливаем кастомный макет
        offlineDialog.setContentView(R.layout.layout_offline_income_dialog);
        
        // Убеждаемся, что диалог не отменяется при клике вне его
        offlineDialog.setCanceledOnTouchOutside(true);
        
        // Настраиваем размер диалога (занимает 90% ширины экрана)
        Window window = offlineDialog.getWindow();
        if (window != null) {
            // Получаем размеры экрана
            DisplayMetrics displayMetrics = new DisplayMetrics();
            getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
            int width = (int)(displayMetrics.widthPixels * 0.8);
            
            // Устанавливаем ширину диалога в процентах от ширины экрана
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
            
            // Прозрачный фон вокруг диалога
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            
            // Устанавливаем гравитацию по центру экрана (горизонтально и вертикально)
            window.setGravity(Gravity.CENTER);
            
            // Убеждаемся, что диалог не съезжает из-за мягкой клавиатуры или других UI элементов
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            
            // Устанавливаем флаги для лучшего отображения
            window.setFlags(
                WindowManager.LayoutParams.FLAG_DIM_BEHIND,
                WindowManager.LayoutParams.FLAG_DIM_BEHIND
            );
            
            // Устанавливаем затемнение фона позади диалога
            WindowManager.LayoutParams params = window.getAttributes();
            params.dimAmount = 0.7f; // уровень затемнения (0-1)
            window.setAttributes(params);
        }
        
        // Находим TextView для отображения заработанной суммы
        TextView amountText = offlineDialog.findViewById(R.id.offlineIncomeAmount);
        amountText.setText("+" + Utils.formatNumber(result.earnings) + "$");
        
        // Находим TextView для отображения времени отсутствия
        TextView timeText = offlineDialog.findViewById(R.id.offlineIncomeTime);
        
        // Если не достигнут лимит времени, показываем обычное сообщение
        if (!result.reachedMaxTime) {
            timeText.setText(result.getFormattedOfflineTime(this));
        } else {
            // При достижении лимита показываем реальное время отсутствия
            // Форматируем сообщение с полным временем отсутствия
            timeText.setText(getString(R.string.offline_time_format, 
                    result.getHours(), result.getMinutes(), result.getSeconds()));
        }
        
        // Если достигнут лимит времени, показываем соответствующее сообщение
        TextView limitText = offlineDialog.findViewById(R.id.offlineLimitMessage);
        if (result.reachedMaxTime) {
            // Показываем только сообщение о лимите
            limitText.setText(getString(R.string.offline_income_limit));
            limitText.setVisibility(View.VISIBLE);
        } else {
            limitText.setVisibility(View.GONE);
        }
        
        // Настраиваем кнопку закрытия
        Button closeButton = offlineDialog.findViewById(R.id.offlineIncomeButton);
        closeButton.setOnClickListener(v -> {
            // Воспроизводим звук при нажатии
            if (soundVibrationManager != null) {
                soundVibrationManager.playClickSound();
            }
            
            // Закрываем диалог
            offlineDialog.dismiss();
        });
        
        // Воспроизводим звук при открытии диалога (как для бонуса)
        if (soundVibrationManager != null) {
            soundVibrationManager.playBonusSound();
        }
        
        // Показываем диалог
        offlineDialog.show();
    }

    @Override
    protected void onStop() {
        super.onStop();
        
        // Сохраняем данные и время выхода из приложения
        saveData();
        offlineIncomeManager.saveLastOnlineTime();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(passiveIncomeRunnable);
        playtimeHandler.removeCallbacks(playtimeRunnable);
        
        // Ensure background music is stopped
        if (soundVibrationManager != null) {
            soundVibrationManager.pauseBackgroundMusic();
        }
        
        // Обновляем время игры перед выходом
        updatePlaytimeOnPause();
        saveData(); // Сохраняем все данные, включая статистику
        
        // Release sound resources
        if (soundVibrationManager != null) {
            soundVibrationManager.release();
        }
        
        // Сохраняем время выхода из приложения
        offlineIncomeManager.saveLastOnlineTime();
        
        bonusManager.stopBonusScheduler();
    }

    // Add this method to update building based on level
    private void updateBuildingImage() {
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

    // Add this helper method to animate coin press
    private void animateCoinPress() {
        coinImage.animate()
            .scaleX(0.85f)
            .scaleY(0.85f)
            .setDuration(100)
            .start();
    }
    
    // Add this helper method to animate coin release
    private void animateCoinRelease() {
        coinImage.animate()
            .scaleX(1.0f)
            .scaleY(1.0f)
            .setDuration(100)
            .start();
    }

    private void showProgressDialog() {
        // Use the StatisticsManager to show the progress dialog
        statisticsManager.showProgressDialog();
    }

    private void startPlaytimeCounter() {
        // Use the StatisticsManager to start playtime counter
        statisticsManager.startPlaytimeCounter();
    }
    
    @Override
    protected void onPause() {
        super.onPause();

        // Pause background music when app is minimized
        if (soundVibrationManager != null) {
            soundVibrationManager.pauseBackgroundMusic();
        }
        
        // ...existing code...
        updatePlaytimeOnPause();
        saveData(); // Сохраняем все данные, включая статистику
        bonusManager.stopBonusScheduler();
        achievementManager.saveAchievements();
    }
    
    private void updatePlaytimeOnPause() {
        // Use the StatisticsManager to update playtime
        statisticsManager.updatePlaytimeOnPause();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        
        // Проверяем инициализацию languageManager и применяем язык
        if (languageManager != null) {
            // Apply language and update currentLanguage variable
            currentLanguage = languageManager.applyLanguage();
            
            // Reload businesses with localized names after language change
            if (businesses != null) {
                for (int i = 0; i < businesses.length; i++) {
                    businesses[i].name = getString(getBusinessNameResourceId(i));
                }
            }
        }
        
        // Resume background music if volume > 0
        if (soundVibrationManager != null) {
            float musicVolume = soundVibrationManager.getMusicVolume();
            if (musicVolume > 0) {
                soundVibrationManager.startBackgroundMusic();
            }
        }
        
        // Запускаем счетчик времени через StatisticsManager
        startPlaytimeCounter();
        
        // Запускаем падающие бонусы
        bonusManager.startBonusScheduler();
        
        // Обновляем UI только после полной инициализации
        if (businesses != null && moneyText != null) {
            // Force complete UI update to ensure all localized strings are updated
            updateUI();
            // Also explicitly update the upgrade prices and visibility to refresh all text
            updateUpgradesVisibility();
            updateUpgradePrices();
            
            // Update achievement display to refresh localized strings
            if (achievementManager != null) {
                achievementManager.updateAchievementsDisplay();
            }
            
            // Update statistics display with current language
            if (statisticsManager != null) {
                statisticsManager.refreshLanguage();
            }
        }
        
        // Сбрасываем флаг смены языка
        isLanguageChange = false;
    }
    
    /**
     * Get the string resource ID for a business name based on its index
     */
    private int getBusinessNameResourceId(int businessIndex) {
        switch (businessIndex) {
            case 0: return R.string.click_power;
            case 1: return R.string.software;
            case 2: return R.string.finance;
            case 3: return R.string.hardware;
            case 4: return R.string.marketing;
            case 5: return R.string.network;
            case 6: return R.string.advertising;
            case 7: return R.string.research;
            case 8: return R.string.expansion;
            default: return R.string.click_power;
        }
    }

    // Public methods for external components like BonusManager
    
    /**
     * Get the current player level
     * @return The current level
     */
    public int getLevel() {
        return level;
    }
    
    /**
     * Add dollars to the player balance
     * @param amount Amount to add
     */
    public void addDollars(int amount) {
        dollars += amount;
        updateGameState();
    }
}
