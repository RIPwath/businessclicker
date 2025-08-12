package com.example.businessclicker;

import android.content.Context;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;

public class SoundVibrationManager {
    
    private Context context;
    private MediaPlayer coinSoundPlayer;
    private MediaPlayer backgroundMusicPlayer;
    private MediaPlayer bonusSoundPlayer;
    private Vibrator vibrator;
    
    private float soundVolume = 1.0f;
    private float musicVolume = 0.5f;
    
    public SoundVibrationManager(Context context) {
        this.context = context;
        
        // Initialize the coin sound player
        coinSoundPlayer = MediaPlayer.create(context, R.raw.coinsound);
        
        // Initialize bonus sound player (using dedicated bonus sound)
        bonusSoundPlayer = MediaPlayer.create(context, R.raw.bonus);
        if (bonusSoundPlayer != null) {
            bonusSoundPlayer.setVolume(soundVolume, soundVolume);
        }
        
        // Initialize background music player
        try {
            backgroundMusicPlayer = MediaPlayer.create(context, R.raw.soundtrack);
            backgroundMusicPlayer.setLooping(true);
            backgroundMusicPlayer.setVolume(musicVolume, musicVolume);
        } catch (Exception e) {
            // In case the music file doesn't exist yet
            backgroundMusicPlayer = null;
        }
        
        // Get the vibrator service depending on Android version
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager vibratorManager = (VibratorManager) context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
            vibrator = vibratorManager.getDefaultVibrator();
        } else {
            vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        }
    }
    
    /**
     * Set sound effects volume (0.0f to 1.0f)
     */
    public void setSoundVolume(float volume) {
        this.soundVolume = Math.max(0.0f, Math.min(1.0f, volume));
        if (coinSoundPlayer != null) {
            coinSoundPlayer.setVolume(soundVolume, soundVolume);
        }
        if (bonusSoundPlayer != null) {
            bonusSoundPlayer.setVolume(soundVolume, soundVolume);
        }
    }
    
    /**
     * Set music volume (0.0f to 1.0f)
     */
    public void setMusicVolume(float volume) {
        this.musicVolume = Math.max(0.0f, Math.min(1.0f, volume));
        if (backgroundMusicPlayer != null) {
            backgroundMusicPlayer.setVolume(musicVolume, musicVolume);
        }
    }
    
    /**
     * Start playing background music
     */
    public void startBackgroundMusic() {
        if (backgroundMusicPlayer != null && !backgroundMusicPlayer.isPlaying() && musicVolume > 0) {
            backgroundMusicPlayer.start();
        }
    }
    
    /**
     * Pause background music
     */
    public void pauseBackgroundMusic() {
        if (backgroundMusicPlayer != null && backgroundMusicPlayer.isPlaying()) {
            backgroundMusicPlayer.pause();
        }
    }
    
    /**
     * Play coin sound if volume is greater than 0
     */
    public void playCoinSound() {
        if (coinSoundPlayer != null && soundVolume > 0) {
            // Reset position to start of the sound
            coinSoundPlayer.seekTo(0);
            coinSoundPlayer.start();
        }
    }
    
    /**
     * Play bonus sound if volume is greater than 0
     */
    public void playBonusSound() {
        if (bonusSoundPlayer != null && soundVolume > 0) {
            // Reset position to start of the sound
            bonusSoundPlayer.seekTo(0);
            bonusSoundPlayer.start();
        }
    }
    
    /**
     * Play click sound (using the same sound as coin sound)
     */
    public void playClickSound() {
        playCoinSound();
    }
    
    /**
     * Vibrate if enabled
     * @param vibrationEnabled whether vibration is enabled
     */
    public void vibrate(boolean vibrationEnabled) {
        if (vibrationEnabled && vibrator != null && vibrator.hasVibrator()) {
            // Create a short, gentle vibration
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                // Deprecated in API 26
                vibrator.vibrate(50);
            }
        }
    }
    
    /**
     * Play coin sound and vibration
     */
    public void playCoinEffects(boolean vibrationEnabled) {
        playCoinSound();
        vibrate(vibrationEnabled);
    }
    
    /**
     * Get current sound volume
     */
    public float getSoundVolume() {
        return soundVolume;
    }
    
    /**
     * Get current music volume
     */
    public float getMusicVolume() {
        return musicVolume;
    }
    
    /**
     * Release resources when no longer needed
     */
    public void release() {
        if (coinSoundPlayer != null) {
            coinSoundPlayer.release();
            coinSoundPlayer = null;
        }
        if (bonusSoundPlayer != null) {
            bonusSoundPlayer.release();
            bonusSoundPlayer = null;
        }
        if (backgroundMusicPlayer != null) {
            backgroundMusicPlayer.release();
            backgroundMusicPlayer = null;
        }
    }
} 