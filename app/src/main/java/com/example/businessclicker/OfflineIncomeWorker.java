package com.example.businessclicker;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.annotation.NonNull;

import java.util.concurrent.TimeUnit;

public class OfflineIncomeWorker {
    private static final String TAG = "OfflineIncomeWorker";
    private static final String GAME_DATA_PREFS = "game_data";
    private static final String OFFLINE_PREFS = "offline_income_prefs";
    private static final String KEY_BUSINESSES = "businesses_";
    private static final String KEY_LAST_ONLINE_TIME = "last_online_time";
    private static final long MAX_OFFLINE_TIME = java.util.concurrent.TimeUnit.HOURS.toMillis(8); // 8 hours maximum
    private static final long MIN_OFFLINE_TIME = java.util.concurrent.TimeUnit.MINUTES.toMillis(3); // 3 minutes minimum
    private static final long NOTIFICATION_THRESHOLD = TimeUnit.HOURS.toMillis(8);

    public OfflineIncomeWorker(@NonNull Context context) {
        // Initialize notification helper
        NotificationHelper notificationHelper = new NotificationHelper(context);
    }

    public void doWork(Context context) {
        Log.d(TAG, "OfflineIncomeWorker started");

        try {
            Log.d(TAG, "Starting offline income check");
            
            // Get last online time from offline_income_prefs
            SharedPreferences offlinePrefs = context.getSharedPreferences(OFFLINE_PREFS, Context.MODE_PRIVATE);
            long lastOnlineTime = offlinePrefs.getLong(KEY_LAST_ONLINE_TIME, System.currentTimeMillis());
            long currentTime = System.currentTimeMillis();
            
            Log.d(TAG, "Last online time: " + lastOnlineTime);
            Log.d(TAG, "Current time: " + currentTime);
            
            // If time is negative, сбрасываем last_online_time на текущее и продолжаем
            if (lastOnlineTime > currentTime) {
                Log.d(TAG, "Time is negative, resetting last_online_time to current time");
                offlinePrefs.edit().putLong(KEY_LAST_ONLINE_TIME, currentTime).apply();
                lastOnlineTime = currentTime;
                // Продолжаем работу, offlineTimeMillis = 0
                long offlineTimeMillis = 0;
                return;
            } else {
                // Calculate time difference
                long offlineTimeMillis = currentTime - lastOnlineTime;
                Log.d(TAG, "Offline time: " + offlineTimeMillis + " ms");
                Log.d(TAG, "NOTIFICATION_THRESHOLD: " + NOTIFICATION_THRESHOLD + " ms");
                
                // Check if enough time has passed to send a notification
                if (offlineTimeMillis < NOTIFICATION_THRESHOLD) {
                    Log.d(TAG, "Not enough time has passed for notification (" + offlineTimeMillis/60000 + " minutes), skipping");
                    return;
                }
                
                // Calculate passive income
                double totalPassiveIncomePerSecond = calculatePassiveIncome(context);
                Log.d(TAG, "totalPassiveIncomePerSecond: " + totalPassiveIncomePerSecond);
                
                // If there's no passive income, no need to show notification
                if (totalPassiveIncomePerSecond <= 0) {
                    Log.d(TAG, "No passive income, skipping notification");
                    return;
                }
                
                // Check if a notification was already shown for this offline period
                boolean notificationShown = offlinePrefs.getBoolean("notification_shown", false);
                Log.d(TAG, "notificationShown: " + notificationShown);
                
                // We've been offline for at least the notification threshold, calculate earnings
                boolean reachedMaxTime = false;
                
                // Limit the time to MAX_OFFLINE_TIME
                if (offlineTimeMillis > MAX_OFFLINE_TIME) {
                    Log.d(TAG, "Time exceeds max limit");
                    offlineTimeMillis = MAX_OFFLINE_TIME;
                    reachedMaxTime = true;
                }
                
                // Convert to seconds and calculate earnings
                long offlineSeconds = offlineTimeMillis / 1000;
                long calculatedEarnings = (long)(totalPassiveIncomePerSecond * offlineSeconds);
                
                // Check for reasonable limits
                if (calculatedEarnings < 0 || calculatedEarnings > Integer.MAX_VALUE / 2) {
                    calculatedEarnings = Math.min(
                        (long)(totalPassiveIncomePerSecond * Math.min(offlineSeconds, 3600)),
                        Integer.MAX_VALUE / 2
                    );
                }
                
                // Convert to int
                int offlineEarnings = (int)Math.min(calculatedEarnings, Integer.MAX_VALUE / 2);
                Log.d(TAG, "Calculated offline earnings: " + offlineEarnings);
                
                Log.d(TAG, "Offline earning result: " + offlineEarnings + 
                          ", reachedMaxTime: " + reachedMaxTime + 
                          ", offlineTime: " + offlineTimeMillis);
                
                // Show notification if there are earnings
                if (offlineTimeMillis >= NOTIFICATION_THRESHOLD && !notificationShown) {
                    // Update player's balance in shared preferences
                    SharedPreferences gameDataPrefs = context.getSharedPreferences(GAME_DATA_PREFS, Context.MODE_PRIVATE);
                    int currentDollars = gameDataPrefs.getInt("dollars", 0);
                    long totalEarned = gameDataPrefs.getLong("total_earned", 0);
                    
                    // Update values
                    currentDollars += offlineEarnings;
                    totalEarned += offlineEarnings;
                    
                    // Save updated values
                    gameDataPrefs.edit()
                        .putInt("dollars", currentDollars)
                        .putLong("total_earned", totalEarned)
                        .apply();
                    
                    Log.d(TAG, "Updated player balance: " + currentDollars);
                    
                    // Show notification (NotificationHelper will set the notification_shown flag)
                    NotificationHelper notificationHelper = new NotificationHelper(context);
                    notificationHelper.showOfflineIncomeNotification(
                        offlineEarnings, 
                        reachedMaxTime,
                        offlineTimeMillis
                    );
                    
                    Log.d(TAG, "Notification sent for offline income");
                    
                    // Сохраняем, что уведомление отправлено
                    offlinePrefs.edit().putBoolean("notification_shown", true).apply();
                    // Обновляем last_online_time только после отправки уведомления
                    offlinePrefs.edit().putLong(KEY_LAST_ONLINE_TIME, System.currentTimeMillis()).apply();
                } else {
                    Log.d(TAG, "Not showing notification - condition not met");
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in OfflineIncomeWorker", e);
        }
    }
    
    /**
     * Calculate total passive income per second from all businesses
     */
    private double calculatePassiveIncome(Context context) {
        double totalPassiveIncomePerSecond = 0;
        
        try {
            // Load business levels from SharedPreferences
            SharedPreferences prefs = context.getSharedPreferences(GAME_DATA_PREFS, Context.MODE_PRIVATE);
            
            // Create temporary business objects to calculate income
            Business[] businesses = new Business[9]; // Assuming 9 businesses as in MainActivity
            
            // Initialize businesses with default values
            businesses[0] = new Business("Click Power", 200, 0.0, Business.Type.CLICK_POWER, 2.5);
            businesses[1] = new Business("Software", 50, 2.0, Business.Type.PASSIVE_INCOME, 1.5);
            businesses[2] = new Business("Finance", 150, 5.0, Business.Type.PASSIVE_INCOME, 1.5);
            businesses[3] = new Business("Hardware", 350, 6.0, Business.Type.PASSIVE_INCOME, 1.5);
            businesses[4] = new Business("Marketing", 950, 9.0, Business.Type.PASSIVE_INCOME, 1.5);
            businesses[5] = new Business("Network", 1700, 12.0, Business.Type.PASSIVE_INCOME, 1.5);
            businesses[6] = new Business("Advertising", 3200, 15.0, Business.Type.PASSIVE_INCOME, 1.5);
            businesses[7] = new Business("Research", 13500, 50.0, Business.Type.PASSIVE_INCOME, 1.5);
            businesses[8] = new Business("Expansion", 100000, 200.0, Business.Type.PASSIVE_INCOME, 1.5);
            
            // Load business levels
            for (int i = 0; i < businesses.length; i++) {
                businesses[i].level = prefs.getInt(KEY_BUSINESSES + i, 0);
            }
            
            // Calculate total passive income
            for (int i = 1; i < businesses.length; i++) { // Skip click power (index 0)
                totalPassiveIncomePerSecond += businesses[i].getIncome();
            }
            
            Log.d(TAG, "Total passive income per second: " + totalPassiveIncomePerSecond);
        } catch (Exception e) {
            Log.e(TAG, "Error calculating passive income", e);
        }
        
        return totalPassiveIncomePerSecond;
    }
}
