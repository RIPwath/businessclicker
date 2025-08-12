package com.example.businessclicker;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

public class BootCompletedReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            // Reschedule offline income alarm
            // scheduleNextAlarm только если разрешение уже есть
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                ((android.app.AlarmManager) context.getSystemService(Context.ALARM_SERVICE)).canScheduleExactAlarms()) {
                OfflineIncomeAlarmScheduler.scheduleNextAlarm(context);
            }
        }
    }
}
