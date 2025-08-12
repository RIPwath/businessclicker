package com.example.businessclicker;

import android.animation.ValueAnimator;
import android.content.Context;
import android.os.Handler;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import java.util.Random;

public class RainManager {
    
    private Context context;
    private FrameLayout rainContainer;
    private Handler handler = new Handler();
    private Random random = new Random();
    private boolean isRaining = false;
    
    // Rain parameters
    private static final int MIN_DROPS = 20;
    private static final int MAX_DROPS = 40;
    private static final int DROP_GENERATION_INTERVAL = 200; // ms
    private static final int MIN_DURATION = 1000; // ms
    private static final int MAX_DURATION = 2000; // ms
    
    public RainManager(Context context, FrameLayout rainContainer) {
        this.context = context;
        this.rainContainer = rainContainer;
    }
    
    public boolean isRaining() {
        return isRaining;
    }
    
    public void toggleRainEffect(boolean enable) {
        if (enable && !isRaining) {
            startRain();
        } else if (!enable && isRaining) {
            stopRain();
        }
    }
    
    private void startRain() {
        isRaining = true;
        rainContainer.setVisibility(View.VISIBLE);
        scheduleRainDrops();
    }
    
    private void stopRain() {
        isRaining = false;
        handler.removeCallbacksAndMessages(null);
        
        // Animate rainContainer to fade out
        rainContainer.animate()
            .alpha(0f)
            .setDuration(500)
            .withEndAction(() -> {
                rainContainer.setVisibility(View.GONE);
                rainContainer.setAlpha(1f);
                rainContainer.removeAllViews();
                // Keep the dark overlay
                addDarkOverlay();
            })
            .start();
    }
    
    private void addDarkOverlay() {
        View darkOverlay = new View(context);
        darkOverlay.setBackgroundResource(R.drawable.rain_overlay);
        
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        );
        
        rainContainer.addView(darkOverlay, params);
    }
    
    private void scheduleRainDrops() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isRaining) {
                    createRainDrop();
                    scheduleRainDrops();
                }
            }
        }, DROP_GENERATION_INTERVAL);
    }
    
    private void createRainDrop() {
        // Check if the container is still available
        if (rainContainer == null || !isRaining) return;
        
        // Create a rain drop
        View raindrop = new View(context);
        raindrop.setBackgroundResource(R.drawable.rain_drop);
        
        // Randomize size
        int width = dpToPx(2 + random.nextInt(3));
        int height = dpToPx(10 + random.nextInt(15));
        
        // Set position
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(width, height);
        params.leftMargin = random.nextInt(rainContainer.getWidth());
        params.topMargin = -height;
        
        // Add to container
        rainContainer.addView(raindrop, params);
        
        // Animate falling
        int duration = MIN_DURATION + random.nextInt(MAX_DURATION - MIN_DURATION);
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(duration);
        animator.setInterpolator(new AccelerateInterpolator());
        
        animator.addUpdateListener(animation -> {
            float value = (float) animation.getAnimatedValue();
            raindrop.setTranslationY(value * (rainContainer.getHeight() + height));
            
            // Fade out at the end
            if (value > 0.8f) {
                raindrop.setAlpha(1f - (value - 0.8f) * 5f);
            }
        });
        
        animator.start();
        
        // Remove the drop after animation
        handler.postDelayed(() -> {
            if (rainContainer != null && raindrop.getParent() == rainContainer) {
                rainContainer.removeView(raindrop);
            }
        }, duration);
    }
    
    private int dpToPx(int dp) {
        float density = context.getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
} 