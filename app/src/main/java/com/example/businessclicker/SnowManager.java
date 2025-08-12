package com.example.businessclicker;

import android.animation.ValueAnimator;
import android.content.Context;
import android.os.Handler;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import java.util.Random;

public class SnowManager {
    
    private Context context;
    private FrameLayout snowContainer;
    private Handler handler = new Handler();
    private Random random = new Random();
    private boolean isSnowing = false;
    
    // Snow parameters
    private static final int MIN_FLAKES = 30;
    private static final int MAX_FLAKES = 60;
    private static final int FLAKE_GENERATION_INTERVAL = 150; // ms
    private static final int MIN_DURATION = 3000; // ms
    private static final int MAX_DURATION = 6000; // ms
    
    public SnowManager(Context context, FrameLayout snowContainer) {
        this.context = context;
        this.snowContainer = snowContainer;
    }
    
    public boolean isSnowing() {
        return isSnowing;
    }
    
    public void toggleSnowEffect(boolean enable) {
        if (enable && !isSnowing) {
            startSnow();
        } else if (!enable && isSnowing) {
            stopSnow();
        }
    }
    
    private void startSnow() {
        isSnowing = true;
        snowContainer.setVisibility(View.VISIBLE);
        scheduleSnowflakes();
    }
    
    private void stopSnow() {
        isSnowing = false;
        handler.removeCallbacksAndMessages(null);
        
        // Animate snowContainer to fade out
        snowContainer.animate()
            .alpha(0f)
            .setDuration(500)
            .withEndAction(() -> {
                snowContainer.setVisibility(View.GONE);
                snowContainer.setAlpha(1f);
                snowContainer.removeAllViews();
                // Keep the foggy overlay
                addFoggyOverlay();
            })
            .start();
    }
    
    private void addFoggyOverlay() {
        View foggyOverlay = new View(context);
        foggyOverlay.setBackgroundResource(R.drawable.snow_overlay);
        
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        );
        
        snowContainer.addView(foggyOverlay, params);
    }
    
    private void scheduleSnowflakes() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isSnowing) {
                    createSnowflake();
                    scheduleSnowflakes();
                }
            }
        }, FLAKE_GENERATION_INTERVAL);
    }
    
    private void createSnowflake() {
        // Check if the container is still available
        if (snowContainer == null || !isSnowing) return;
        
        // Create a snowflake
        View snowflake = new View(context);
        snowflake.setBackgroundResource(R.drawable.snow_flake);
        
        // Randomize size
        int size = dpToPx(2 + random.nextInt(5));
        
        // Set position
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(size, size);
        params.leftMargin = random.nextInt(snowContainer.getWidth());
        params.topMargin = -size;
        
        // Add to container
        snowContainer.addView(snowflake, params);
        
        // Animate falling with swaying motion
        int duration = MIN_DURATION + random.nextInt(MAX_DURATION - MIN_DURATION);
        final float swayAmount = 20 + random.nextInt(60); // Amount of horizontal movement
        
        ValueAnimator verticalAnimator = ValueAnimator.ofFloat(0f, 1f);
        verticalAnimator.setDuration(duration);
        verticalAnimator.setInterpolator(new LinearInterpolator());
        
        verticalAnimator.addUpdateListener(animation -> {
            float value = (float) animation.getAnimatedValue();
            
            // Vertical movement
            snowflake.setTranslationY(value * (snowContainer.getHeight() + size));
            
            // Horizontal swaying (sine wave motion)
            float horizontalOffset = (float) Math.sin(value * Math.PI * 3) * swayAmount;
            snowflake.setTranslationX(horizontalOffset);
            
            // Fade out at the end
            if (value > 0.8f) {
                snowflake.setAlpha(1f - (value - 0.8f) * 5f);
            }
        });
        
        verticalAnimator.start();
        
        // Remove the flake after animation
        handler.postDelayed(() -> {
            if (snowContainer != null && snowflake.getParent() == snowContainer) {
                snowContainer.removeView(snowflake);
            }
        }, duration);
    }
    
    private int dpToPx(int dp) {
        float density = context.getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
} 