package com.example.businessclicker;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class NotificationHelper {
    
    private static final String CHANNEL_ID = "business_clicker_channel";
    private static final int OFFLINE_INCOME_NOTIFICATION_ID = 1;
    
    private Context context;
    
    public NotificationHelper(Context context) {
        this.context = context;
        createNotificationChannel();
    }
    
    /**
     * Создание канала уведомлений (требуется для Android 8.0+)
     */
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Business Clicker";
            String description = "Уведомления о доходе и событиях в игре";
            int importance = NotificationManager.IMPORTANCE_HIGH; // Повышаем важность уведомления
            
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            channel.enableLights(true); // Включаем световой индикатор
            channel.setLightColor(Color.YELLOW); // Устанавливаем цвет индикатора
            channel.enableVibration(true); // Включаем вибрацию
            
            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }
    
    /**
     * Проверяет наличие разрешения на отправку уведомлений
     * @return true если разрешение есть, false в противном случае
     */
    private boolean checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Для Android 13+ требуется явное разрешение на отправку уведомлений
            return context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == 
                    android.content.pm.PackageManager.PERMISSION_GRANTED;
        } else {
            // Для более старых версий Android отдельное разрешение не требуется
            return true;
        }
    }
    
    /**
     * Показать уведомление о доходе, полученном в офлайн-режиме
     * @param earnedMoney сумма заработанных денег
     * @param reachedMaxTime достигнут ли максимальный лимит времени
     * @param offlineTimeMillis время отсутствия в миллисекундах
     */
    public void showOfflineIncomeNotification(int earnedMoney, boolean reachedMaxTime, long offlineTimeMillis) {
        // Создаем интент для открытия приложения при нажатии на уведомление
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        
        // Создаем PendingIntent с флагом mutable или immutable в зависимости от версии Android
        int pendingIntentFlag = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ? 
                PendingIntent.FLAG_IMMUTABLE : PendingIntent.FLAG_UPDATE_CURRENT;
                
        PendingIntent pendingIntent = PendingIntent.getActivity(
            context, 0, intent, pendingIntentFlag);
        
        // Форматируем время отсутствия
        int hours = (int) (offlineTimeMillis / (1000 * 60 * 60));
        int minutes = (int) ((offlineTimeMillis / (1000 * 60)) % 60);
        int seconds = (int) ((offlineTimeMillis / 1000) % 60);
        
        String timeFormat = context.getString(R.string.offline_time_format, hours, minutes, seconds);
        
        // Форматируем текст уведомления
        String title = context.getString(R.string.offline_income_title);
        String message = context.getString(R.string.offline_income_message, Utils.formatNumber(earnedMoney));
        
        // Базовый текст уведомления
        StringBuilder notificationText = new StringBuilder();
        notificationText.append(message).append("\n").append(timeFormat);
        
        // Если достигнут лимит времени, добавляем информацию о лимите
        if (reachedMaxTime) {
            notificationText.append("\n")
                          .append(context.getString(R.string.offline_income_limit));
        }
        
        // Создаем развернутый текст с информацией о времени отсутствия
        NotificationCompat.BigTextStyle bigTextStyle = new NotificationCompat.BigTextStyle()
            .bigText(notificationText.toString());
        
        // Пытаемся загрузить изображение для уведомления
        int iconResId = R.drawable.bonus; // Здесь используем иконку бонуса, которая уже есть в проекте
        
        // Создаем и показываем уведомление
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // Маленькая иконка в статус-баре
            .setContentTitle(title)
            .setContentText(notificationText.toString())
            .setStyle(bigTextStyle) // Устанавливаем расширенный стиль с большим текстом
            .setPriority(NotificationCompat.PRIORITY_HIGH) // Высокий приоритет
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true) // Закрывать уведомление при нажатии
            .setColor(Color.parseColor("#FFD700")); // Золотой цвет для акцента
        
        // Пробуем добавить большую иконку (если ресурс существует)
        try {
            builder.setLargeIcon(BitmapFactory.decodeResource(context.getResources(), iconResId));
        } catch (Exception ignored) {
            // Если ресурс не найден, просто игнорируем эту опцию
        }
        
        try {
            // Создаём канал уведомлений (требуется для Android 8.0+)
            createNotificationChannel();
            
            // Получаем менеджер уведомлений
            NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
            
            // Проверяем разрешение на отправку уведомлений
            if (checkNotificationPermission()) {
                // Отправляем уведомление
                notificationManager.notify(OFFLINE_INCOME_NOTIFICATION_ID, builder.build());
                
                // Сохраняем флаг, что уведомление показано
                SharedPreferences offlinePrefs = context.getSharedPreferences("offline_income_prefs", Context.MODE_PRIVATE);
                offlinePrefs.edit()
                    .putBoolean("notification_shown", true)
                    .putInt("offline_income_amount", earnedMoney)
                    .putBoolean("reached_max_time", reachedMaxTime)
                    .putLong("offline_time_millis", offlineTimeMillis)
                    .apply();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
