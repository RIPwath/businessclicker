package com.example.businessclicker;

import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.provider.Settings;
import android.app.AlarmManager;
import android.util.Log;

import androidx.work.Configuration;
import androidx.work.WorkManager;

public class BusinessClickerApplication extends Application implements Configuration.Provider {
    private static final String TAG = "BusinessClickerApp";

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "Application onCreate");
        
        try {
            // Initialize WorkManager
            WorkManager.getInstance(this);
            
            // scheduleNextAlarm ТОЛЬКО если разрешение уже есть или версия ниже Android 12
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                ((AlarmManager) getSystemService(Context.ALARM_SERVICE)).canScheduleExactAlarms()) {
                OfflineIncomeAlarmScheduler.scheduleNextAlarm(this);
                Log.d(TAG, "Scheduled initial offline income check");
            } else {
                Log.d(TAG, "Exact alarm permission not granted, skipping alarm scheduling");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error initializing WorkManager", e);
        }
    }

    public static void promptForExactAlarmPermission(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (alarmManager != null && !alarmManager.canScheduleExactAlarms()) {
                Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            }
        }
    }

    @Override
    public Configuration getWorkManagerConfiguration() {
        return new Configuration.Builder()
                .setMinimumLoggingLevel(Log.INFO)
                .build();
    }
}
