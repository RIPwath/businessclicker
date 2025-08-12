package com.example.businessclicker;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.os.Handler;
import android.util.DisplayMetrics;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

public class BonusManager {
    private MainActivity activity;
    private ImageView fallingBonus;
    private RelativeLayout mainContainer;
    private Handler bonusHandler = new Handler();
    private Runnable bonusRunnable;
    private boolean isBonusActive = false;
    private int bonusValue = 0;
    private Business[] businesses;
    private SoundVibrationManager soundVibrationManager;
    
    // Constants
    private static final int MIN_BONUS_DELAY = 1 * 60 * 1000; // 1 minute in milliseconds
    private static final int MAX_BONUS_DELAY = 4 * 60 * 1000; // 4 minutes in milliseconds
    private static final int BONUS_FALL_DURATION = 6000; // Duration for the bonus to fall

    public BonusManager(MainActivity activity, ImageView fallingBonus, RelativeLayout mainContainer, 
                        Business[] businesses, SoundVibrationManager soundVibrationManager) {
        this.activity = activity;
        this.fallingBonus = fallingBonus;
        this.mainContainer = mainContainer;
        this.businesses = businesses;
        this.soundVibrationManager = soundVibrationManager;
        
        initBonusListener();
    }
    
    // Initialize click listener for bonus
    private void initBonusListener() {
        fallingBonus.setOnClickListener(v -> {
            if (isBonusActive) {
                collectBonus();
            }
        });
    }
    
    // Start the scheduler for random bonus appearances
    public void startBonusScheduler() {
        if (bonusRunnable == null) {
            bonusRunnable = new Runnable() {
                @Override
                public void run() {
                    showRandomBonus();
                    // Schedule next appearance after random delay
                    int nextDelay = (int) (MIN_BONUS_DELAY + Math.random() * (MAX_BONUS_DELAY - MIN_BONUS_DELAY));
                    bonusHandler.postDelayed(this, nextDelay);
                }
            };
            
            // Start the first bonus after a random delay
            int initialDelay = (int) (MIN_BONUS_DELAY + Math.random() * (MAX_BONUS_DELAY - MIN_BONUS_DELAY));
            bonusHandler.postDelayed(bonusRunnable, initialDelay);
        }
    }
    
    // Stop the bonus scheduler (for onPause/onDestroy)
    public void stopBonusScheduler() {
        if (bonusRunnable != null) {
            bonusHandler.removeCallbacks(bonusRunnable);
        }
    }
    
    // Show a bonus at a random horizontal position on screen
    private void showRandomBonus() {
        if (isBonusActive) return; // Don't show if one is already active
        
        // Calculate a random x position for the bonus
        DisplayMetrics metrics = new DisplayMetrics();
        activity.getWindowManager().getDefaultDisplay().getMetrics(metrics);
        int screenWidth = metrics.widthPixels;
        int bonusWidth = fallingBonus.getLayoutParams().width;
        int maxX = screenWidth - bonusWidth;
        int randomX = (int) (Math.random() * maxX);
        
        // Position the bonus at the top of the screen at random x
        fallingBonus.setX(randomX);
        fallingBonus.setY(-bonusWidth); // Start slightly above the screen
        fallingBonus.setVisibility(View.VISIBLE);
        
        // Calculate bonus value based on player level and earnings
        calculateBonusValue();
        
        // Start the falling animation
        isBonusActive = true;
        ObjectAnimator fallAnimation = ObjectAnimator.ofFloat(
            fallingBonus, 
            "translationY", 
            -bonusWidth, 
            metrics.heightPixels + bonusWidth // Fall past the bottom of screen
        );
        fallAnimation.setDuration(BONUS_FALL_DURATION);
        fallAnimation.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                // Hide the bonus when animation completes
                fallingBonus.setVisibility(View.GONE);
                isBonusActive = false;
            }
        });
        fallAnimation.start();
    }
    
    // Calculate the value of the bonus based on player progress
    private void calculateBonusValue() {
        try {
            // Get player level from activity
            int level = activity.getLevel();
            
            // Calculate total passive income per second
            double passiveIncomePerSecond = 0;
            for (int i = 1; i < businesses.length; i++) { // Skip click power (index 0)
                passiveIncomePerSecond += businesses[i].getIncome();
            }
            
            // If passive income equals 0 (game start), set minimum value
            if (passiveIncomePerSecond <= 0) {
                passiveIncomePerSecond = 1;
            }
            
            // Define random multiplier from 20 to 50
            int multiplier = 20 + (int)(Math.random() * 31); // From 20 to 50
            
            // Calculate bonus - income per second * multiplier
            // Use long for intermediate calculations
            long calculatedBonus = (long)(passiveIncomePerSecond * multiplier);
            
            // Make sure the value is in reasonable limits
            if (calculatedBonus <= 0) {
                // Minimum bonus depends on level
                bonusValue = 100 * level;
            } else if (calculatedBonus > 10000000) {
                // Maximum limit to avoid overflow problems
                bonusValue = 10000000;
            } else {
                bonusValue = (int)calculatedBonus;
            }
            
            // Minimum bonus depends on level
            int minBonus = 100 * level;
            if (bonusValue < minBonus) {
                bonusValue = minBonus;
            }
        } catch (Exception e) {
            // In case of any error, set a safe value
            bonusValue = 500 * activity.getLevel();
        }
    }
    
    // Called when player clicks on the bonus
    private void collectBonus() {
        if (!isBonusActive) return;
        
        // Hide the bonus
        fallingBonus.setVisibility(View.GONE);
        isBonusActive = false;
        
        // Calculate safe bonus value
        int safeBonus = (bonusValue > 0 && bonusValue < 10000000) ? bonusValue : 1000;
        
        // Show visual indicator of collected bonus
        showBonusCollected(safeBonus);
        
        // Play sound effect if enabled
        if (soundVibrationManager != null) {
            soundVibrationManager.playBonusSound();
        }
        
        // Tell the activity to add the bonus
        activity.addDollars(safeBonus);
    }
    
    // Show a visual indicator of collected bonus
    private void showBonusCollected(int amount) {
        // Create a temporary TextView for the collected amount
        TextView bonusTextView = new TextView(activity);
        bonusTextView.setText("+" + Utils.formatNumber(amount));
        bonusTextView.setTextColor(activity.getResources().getColor(R.color.bonus_collected));
        bonusTextView.setTextSize(24);
        
        // Add to the container at the position where the bonus was clicked
        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(
            RelativeLayout.LayoutParams.WRAP_CONTENT,
            RelativeLayout.LayoutParams.WRAP_CONTENT
        );
        params.leftMargin = (int) fallingBonus.getX();
        params.topMargin = (int) fallingBonus.getY();
        mainContainer.addView(bonusTextView, params);
        
        // Animate the text floating up and fading out
        ObjectAnimator moveUp = ObjectAnimator.ofFloat(
            bonusTextView, 
            "translationY", 
            0f, -200f
        );
        ObjectAnimator fadeOut = ObjectAnimator.ofFloat(
            bonusTextView,
            "alpha",
            1f, 0f
        );
        
        moveUp.setDuration(1500);
        fadeOut.setDuration(1500);
        
        moveUp.start();
        fadeOut.start();
        
        // Remove the TextView after animation completes
        new Handler().postDelayed(() -> {
            mainContainer.removeView(bonusTextView);
        }, 1500);
    }
} 