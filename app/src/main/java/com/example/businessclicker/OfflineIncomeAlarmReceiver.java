package com.example.businessclicker;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;
import java.util.concurrent.TimeUnit;

public class OfflineIncomeAlarmReceiver extends BroadcastReceiver {
    private static final String TAG = "OfflineIncomeAlarmReceiver";
    private static final String OFFLINE_PREFS = "offline_income_prefs";
    private static final String KEY_LAST_ONLINE_TIME = "last_online_time";
    private static final long MAX_OFFLINE_TIME = TimeUnit.HOURS.toMillis(8); // 8 hours maximum
    private static final long MIN_OFFLINE_TIME = TimeUnit.MINUTES.toMillis(3); // 3 minutes minimum

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(TAG, "Alarm received, checking offline income");
        SharedPreferences offlinePrefs = context.getSharedPreferences(OFFLINE_PREFS, Context.MODE_PRIVATE);
        long lastOnlineTime = offlinePrefs.getLong(KEY_LAST_ONLINE_TIME, System.currentTimeMillis());
        long currentTime = System.currentTimeMillis();
        long offlineTimeMillis = currentTime - lastOnlineTime;

        Log.d(TAG, "Last online time: " + lastOnlineTime);
        Log.d(TAG, "Current time: " + currentTime);
        Log.d(TAG, "Offline time: " + offlineTimeMillis + " ms");

        // Check if enough time has passed
        if (offlineTimeMillis < MIN_OFFLINE_TIME) {
            Log.d(TAG, "Not enough time has passed, skipping");
            return;
        }

        // Limit the time to MAX_OFFLINE_TIME
        boolean reachedMaxTime = false;
        if (offlineTimeMillis > MAX_OFFLINE_TIME) {
            Log.d(TAG, "Time exceeds max limit");
            offlineTimeMillis = MAX_OFFLINE_TIME;
            reachedMaxTime = true;
        }

        // Get passive income
        double totalPassiveIncomePerSecond = OfflineIncomeManager.getPassiveIncome(context);
        Log.d(TAG, "Passive income per second: " + totalPassiveIncomePerSecond);

        if (totalPassiveIncomePerSecond > 0) {
            // Calculate earnings
            long offlineSeconds = offlineTimeMillis / 1000;
            long calculatedEarnings = (long)(totalPassiveIncomePerSecond * offlineSeconds);
            
            // Check for reasonable limits
            if (calculatedEarnings < 0 || calculatedEarnings > Integer.MAX_VALUE / 2) {
                calculatedEarnings = Math.min(
                    (long)(totalPassiveIncomePerSecond * Math.min(offlineSeconds, 3600)),
                    Integer.MAX_VALUE / 2
                );
            }
            
            int offlineEarnings = (int)Math.min(calculatedEarnings, Integer.MAX_VALUE / 2);
            Log.d(TAG, "Calculated offline earnings: " + offlineEarnings);

            // Show notification
            NotificationHelper notificationHelper = new NotificationHelper(context);
            notificationHelper.showOfflineIncomeNotification(offlineEarnings, reachedMaxTime, offlineTimeMillis);
            
            // Mark notification as shown in SharedPreferences
            offlinePrefs.edit()
                .putBoolean("notification_shown", true)
                .putInt("offline_income_amount", offlineEarnings)
                .putBoolean("reached_max_time", reachedMaxTime)
                .putLong("offline_time_millis", offlineTimeMillis)
                .putLong(KEY_LAST_ONLINE_TIME, currentTime)
                .apply();
            
            Log.d(TAG, "Notification sent for offline income");
        } else {
            Log.d(TAG, "No passive income, skipping notification");
        }

        // Reschedule next alarm
        OfflineIncomeAlarmScheduler.scheduleNextAlarm(context);
    }
}
