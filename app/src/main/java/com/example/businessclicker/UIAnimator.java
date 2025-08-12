package com.example.businessclicker;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Context;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;

public class UIAnimator {

    /**
     * Показывает анимированную монету в указанном месте
     */
    public static void showFloatingCoin(Context context, ViewGroup container, float rawX, float rawY, int clickValue) {
        // Создаем новый экземпляр TextView для каждой анимации
        TextView coinAnim = new TextView(context);
        coinAnim.setLayoutParams(new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.WRAP_CONTENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT));
        
        // Установка атрибутов
        setupFloatingCoinView(context, coinAnim, clickValue);
        
        // Добавляем созданную TextView на экран в точке касания
        container.addView(coinAnim);
        coinAnim.bringToFront();
        
        // После добавления view в контейнер, но до анимации,
        // ждем, пока оно отрисуется для правильного расположения
        new Handler(Looper.getMainLooper()).post(() -> {
            // Получаем настоящие размеры
            int width = coinAnim.getWidth();
            int height = coinAnim.getHeight();
            
            // Позиционируем прямо в месте касания, но центрируем по горизонтали
            // и немного сдвигаем вверх для видимости
            coinAnim.setX(rawX - width / 2);
            coinAnim.setY(rawY - height / 2);
            
            // Начинаем анимацию
            startFloatingCoinAnimation(container, coinAnim);
        });
    }
    
    /**
     * Настройка внешнего вида текстового представления плавающей монеты
     */
    private static void setupFloatingCoinView(Context context, TextView coinAnim, int clickValue) {
        // Копируем атрибуты из шаблона
        coinAnim.setBackground(context.getDrawable(R.drawable.locked_menu_item_background));
        
        // Создаем drawable с нужным размером
        Drawable coinDrawable = context.getDrawable(R.drawable.coin);
        if (coinDrawable != null) {
            // Устанавливаем размер drawable
            coinDrawable.setBounds(0, 0, 48, 48);
            
            // Устанавливаем drawable
            coinAnim.setCompoundDrawables(coinDrawable, null, null, null);
        }
        
        coinAnim.setCompoundDrawablePadding(2);
        coinAnim.setPadding(32, 16, 32, 16);
        
        // Отображаем заработок денег
        String text = GameMechanics.getFloatingCoinText(clickValue);
        coinAnim.setText(text);
        
        coinAnim.setTextColor(context.getResources().getColor(R.color.gold, null));
        coinAnim.setTextSize(16);
        coinAnim.setTypeface(coinAnim.getTypeface(), android.graphics.Typeface.BOLD);
        coinAnim.setElevation(100);
        
        // Начальное состояние для анимации
        coinAnim.setScaleX(0.1f);
        coinAnim.setScaleY(0.1f);
        coinAnim.setAlpha(0f);
    }
    
    /**
     * Запускает анимацию появления и исчезновения плавающей монеты
     */
    private static void startFloatingCoinAnimation(ViewGroup container, TextView coinAnim) {
        // Анимация появления
        coinAnim.animate()
            .scaleX(1.0f)
            .scaleY(1.0f)
            .alpha(1.0f)
            .setDuration(200)
            .setListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    // Анимация движения вверх и исчезновения
                    coinAnim.animate()
                        .translationYBy(-70)
                        .alpha(0.0f)
                        .setDuration(800)
                        .setListener(new AnimatorListenerAdapter() {
                            @Override
                            public void onAnimationEnd(Animator animation) {
                                // Удаляем элемент после завершения анимации
                                container.removeView(coinAnim);
                            }
                        })
                        .start();
                }
            })
            .start();
    }
} 