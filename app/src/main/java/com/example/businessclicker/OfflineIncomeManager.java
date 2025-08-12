package com.example.businessclicker;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.concurrent.TimeUnit;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.ViewGroup;
import android.view.Window;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Button;
import android.view.View;
import android.app.Activity;

public class OfflineIncomeManager {
    private static final String PREFS_NAME = "offline_income_prefs";
    private static final String KEY_LAST_ONLINE_TIME = "last_online_time";
    private static final long MAX_OFFLINE_TIME = java.util.concurrent.TimeUnit.HOURS.toMillis(8); // 8 часов максимум
    private static final long MIN_OFFLINE_TIME = java.util.concurrent.TimeUnit.MINUTES.toMillis(3); // 3 минуты для начисления при входе в игру
    
    private Context context;
    private SharedPreferences prefs;
    
    public OfflineIncomeManager(Context context) {
        this.context = context;
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
    
    /**
     * Записать текущее время в качестве времени последнего выхода из приложения
     */
    public void saveLastOnlineTime() {
        long currentTime = System.currentTimeMillis();
        prefs.edit().putLong(KEY_LAST_ONLINE_TIME, currentTime).apply();
        
        // Also save to game_data prefs for OfflineIncomeWorker
        SharedPreferences gameDataPrefs = context.getSharedPreferences("game_data", Context.MODE_PRIVATE);
        gameDataPrefs.edit().putLong(KEY_LAST_ONLINE_TIME, currentTime).apply();
        
        android.util.Log.d("OfflineIncome", "Saved last online time: " + currentTime);
    }
    
    /**
     * Рассчитать, сколько денег пользователь заработал в офлайне
     * @param passiveIncomePerSecond пассивный доход в секунду
     * @return результат расчета офлайн-дохода с информацией о деньгах и времени
     */
    public OfflineEarningResult calculateOfflineEarnings(double passiveIncomePerSecond) {
        long lastOnlineTime = prefs.getLong(KEY_LAST_ONLINE_TIME, System.currentTimeMillis());
        long currentTime = System.currentTimeMillis();
        
        // Выводим отладочную информацию о времени (можно убрать в релизе)
        android.util.Log.d("OfflineIncome", "Last online time: " + lastOnlineTime);
        android.util.Log.d("OfflineIncome", "Current time: " + currentTime);
        android.util.Log.d("OfflineIncome", "Difference: " + (currentTime - lastOnlineTime) + " ms");
        
        // Проверяем, чтобы время не было отрицательным (в случае смены часового пояса или сбоя системы)
        if (lastOnlineTime > currentTime) {
            android.util.Log.d("OfflineIncome", "Time is negative, resetting");
            lastOnlineTime = currentTime;
            saveLastOnlineTime(); // Исправляем сохраненное время
            return new OfflineEarningResult(0, false, 0, 0); // Нет дохода в этом случае
        }
        
        long offlineTimeMillis = currentTime - lastOnlineTime;
        
        // Сохраняем исходное время для отображения в уведомлении
        long originalOfflineTime = offlineTimeMillis;
        
        android.util.Log.d("OfflineIncome", "Original offline time: " + originalOfflineTime);
        android.util.Log.d("OfflineIncome", "Min offline time: " + MIN_OFFLINE_TIME);
        
        // Если прошло слишком мало времени, не начисляем доход
        if (offlineTimeMillis < MIN_OFFLINE_TIME) {
            android.util.Log.d("OfflineIncome", "Time is too short for income");
            return new OfflineEarningResult(0, false, originalOfflineTime, originalOfflineTime);
        }
        
        // Проверяем, не превышает ли время офлайна максимально допустимое
        boolean reachedMaxTime = false;
        long cappedOfflineTimeMillis = offlineTimeMillis;
        
        if (offlineTimeMillis > MAX_OFFLINE_TIME) {
            android.util.Log.d("OfflineIncome", "Time exceeds max limit");
            cappedOfflineTimeMillis = MAX_OFFLINE_TIME;
            reachedMaxTime = true;
        }
        
        // Конвертируем миллисекунды в секунды и умножаем на пассивный доход
        long offlineSeconds = cappedOfflineTimeMillis / 1000;
        android.util.Log.d("OfflineIncome", "Offline seconds (capped): " + offlineSeconds);
        android.util.Log.d("OfflineIncome", "Passive income per second: " + passiveIncomePerSecond);
        
        // Рассчитываем доход с проверкой на переполнение
        long calculatedEarnings = 0;
        try {
            calculatedEarnings = (long)(passiveIncomePerSecond * offlineSeconds);
            android.util.Log.d("OfflineIncome", "Calculated earnings: " + calculatedEarnings);
            
            // Проверка на разумные пределы
            if (calculatedEarnings < 0 || calculatedEarnings > Integer.MAX_VALUE / 2) {
                // Если результат отрицательный или слишком большой, ограничиваем его
                android.util.Log.d("OfflineIncome", "Earnings out of range, limiting");
                calculatedEarnings = Math.min(
                    (long)(passiveIncomePerSecond * Math.min(offlineSeconds, 3600)), // Максимум 1 час дохода
                    Integer.MAX_VALUE / 2
                );
            }
        } catch (Exception e) {
            // В случае любых ошибок при расчете, ограничиваем доход
            android.util.Log.e("OfflineIncome", "Error calculating income", e);
            calculatedEarnings = (long)(passiveIncomePerSecond * Math.min(offlineSeconds, 1800)); // 30 минут
        }
        
        // Приводим к int с проверкой на диапазон
        int offlineEarnings = (int)Math.min(calculatedEarnings, Integer.MAX_VALUE / 2);
        android.util.Log.d("OfflineIncome", "Final offline earnings: " + offlineEarnings);
        
        return new OfflineEarningResult(offlineEarnings, reachedMaxTime, originalOfflineTime, cappedOfflineTimeMillis);
    }
    
    /**
     * Show dialog with information about income received in offline mode
     */
    public void showOfflineIncomeDialog(Context context, OfflineEarningResult result, SoundVibrationManager soundVibrationManager) {
        // Create and show custom dialog using our theme
        final Dialog offlineDialog = new Dialog(context, R.style.CustomDialogTheme);
        
        // Disable standard title
        offlineDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        
        // Set custom layout
        offlineDialog.setContentView(R.layout.layout_offline_income_dialog);
        
        // Ensure dialog is not canceled when clicked outside
        offlineDialog.setCanceledOnTouchOutside(true);
        
        // Configure dialog size (takes 90% of screen width)
        Window window = offlineDialog.getWindow();
        if (window != null) {
            // Get screen dimensions
            DisplayMetrics displayMetrics = new DisplayMetrics();
            ((Activity)context).getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
            int width = (int)(displayMetrics.widthPixels * 0.8);
            
            // Set dialog width as percentage of screen width
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
            
            // Transparent background around dialog
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            
            // Set gravity to center of screen (horizontally and vertically)
            window.setGravity(Gravity.CENTER);
            
            // Ensure dialog doesn't shift due to soft keyboard or other UI elements
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            
            // Set flags for better display
            window.setFlags(
                WindowManager.LayoutParams.FLAG_DIM_BEHIND,
                WindowManager.LayoutParams.FLAG_DIM_BEHIND
            );
            
            // Set background dimming behind dialog
            WindowManager.LayoutParams params = window.getAttributes();
            params.dimAmount = 0.7f; // dimming level (0-1)
            window.setAttributes(params);
        }
        
        // Find TextView to display earned amount
        TextView amountText = offlineDialog.findViewById(R.id.offlineIncomeAmount);
        amountText.setText("+" + Utils.formatNumber(result.earnings) + "$");
        
        // Находим TextView для отображения времени отсутствия
        TextView timeText = offlineDialog.findViewById(R.id.offlineIncomeTime);
        
        // Если не достигнут лимит времени, показываем обычное сообщение
        if (!result.reachedMaxTime) {
            timeText.setText(result.getFormattedOfflineTime(context));
        } else {
            // При достижении лимита показываем реальное время отсутствия
            // Форматируем сообщение с полным временем отсутствия
            timeText.setText(context.getString(R.string.offline_time_format, 
                    result.getHours(), result.getMinutes(), result.getSeconds()));
        }
        
        // Если достигнут лимит времени, показываем соответствующее сообщение
        TextView limitText = offlineDialog.findViewById(R.id.offlineLimitMessage);
        if (result.reachedMaxTime) {
            // Показываем только сообщение о лимите без дублирования информации о времени
            limitText.setText(context.getString(R.string.offline_income_limit));
            limitText.setVisibility(View.VISIBLE);
        } else {
            limitText.setVisibility(View.GONE);
        }
        
        // Configure close button
        Button closeButton = offlineDialog.findViewById(R.id.offlineIncomeButton);
        closeButton.setOnClickListener(v -> {
            // Play sound when pressed
            if (soundVibrationManager != null) {
                soundVibrationManager.playClickSound();
            }
            
            // Close dialog
            offlineDialog.dismiss();
        });
        
        // Play sound when opening dialog (as for bonus)
        if (soundVibrationManager != null) {
            soundVibrationManager.playBonusSound();
        }
        
        // Show dialog
        offlineDialog.show();
    }
    
    /**
     * Получить общий пассивный доход в секунду со всех бизнесов
     */
    public static double getPassiveIncome(Context context) {
        double totalPassiveIncomePerSecond = 0;
        try {
            // Используем те же prefs и ключи, что и GameDataManager
            SharedPreferences prefs = context.getSharedPreferences("game_prefs", Context.MODE_PRIVATE);
            // Создаём временные объекты бизнесов (как в OfflineIncomeWorker)
            Business[] businesses = new Business[9];
            businesses[0] = new Business("Click Power", 200, 0.0, Business.Type.CLICK_POWER, 2.5);
            businesses[1] = new Business("Software", 50, 2.0, Business.Type.PASSIVE_INCOME, 1.5);
            businesses[2] = new Business("Finance", 150, 5.0, Business.Type.PASSIVE_INCOME, 1.5);
            businesses[3] = new Business("Hardware", 350, 6.0, Business.Type.PASSIVE_INCOME, 1.5);
            businesses[4] = new Business("Marketing", 950, 9.0, Business.Type.PASSIVE_INCOME, 1.5);
            businesses[5] = new Business("Network", 1700, 12.0, Business.Type.PASSIVE_INCOME, 1.5);
            businesses[6] = new Business("Advertising", 3200, 15.0, Business.Type.PASSIVE_INCOME, 1.5);
            businesses[7] = new Business("Research", 13500, 50.0, Business.Type.PASSIVE_INCOME, 1.5);
            businesses[8] = new Business("Expansion", 100000, 200.0, Business.Type.PASSIVE_INCOME, 1.5);
            // Загружаем уровни бизнесов из game_prefs
            for (int i = 0; i < businesses.length; i++) {
                int defaultLevel = 0;
                if (i == 1) defaultLevel = 5;
                else if (i == 2) defaultLevel = 2;
                businesses[i].level = prefs.getInt("business_level_" + i, defaultLevel);
            }
            // Считаем пассивный доход (пропускаем click power)
            for (int i = 1; i < businesses.length; i++) {
                totalPassiveIncomePerSecond += businesses[i].getIncome();
            }
            android.util.Log.d("OfflineIncome", "Total passive income per second: " + totalPassiveIncomePerSecond);
        } catch (Exception e) {
            android.util.Log.e("OfflineIncome", "Error calculating passive income", e);
        }
        return totalPassiveIncomePerSecond;
    }
    
    /**
     * Класс, содержащий результат расчета офлайн-дохода
     */
    public static class OfflineEarningResult {
        public final int earnings;
        public final boolean reachedMaxTime;
        public final long offlineTimeMillis; // Полное время отсутствия в миллисекундах
        public final long cappedOfflineTimeMillis; // Ограниченное время для расчета дохода
        
        public OfflineEarningResult(int earnings, boolean reachedMaxTime, long offlineTimeMillis, long cappedOfflineTimeMillis) {
            this.earnings = earnings;
            this.reachedMaxTime = reachedMaxTime;
            this.offlineTimeMillis = offlineTimeMillis;
            this.cappedOfflineTimeMillis = cappedOfflineTimeMillis;
        }
        
        /**
         * Получить время отсутствия в часах
         */
        public int getHours() {
            return (int) (offlineTimeMillis / (1000 * 60 * 60));
        }
        
        /**
         * Получить время отсутствия в минутах (без часов)
         */
        public int getMinutes() {
            return (int) ((offlineTimeMillis / (1000 * 60)) % 60);
        }
        
        /**
         * Получить время отсутствия в секундах (без часов и минут)
         */
        public int getSeconds() {
            return (int) ((offlineTimeMillis / 1000) % 60);
        }
        
        /**
         * Получить форматированное время отсутствия
         */
        public String getFormattedOfflineTime(Context context) {
            return context.getString(R.string.offline_time_format, 
                    getHours(), getMinutes(), getSeconds());
        }
    }
}
