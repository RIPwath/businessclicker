package com.example.businessclicker;

public class GameMechanics {

    // Константы для усложнения игры с уровнями
    private static final int BASE_LEVEL_PROGRESS = 100;
    
    // Множители больше не используются как общая константа
    // private static final float LEVEL_DIFFICULTY_MULTIPLIER = 1.5f;

    /**
     * Получить необходимое количество прогресса для достижения следующего уровня
     * Новая система множителей:
     * - Уровень 1: базовое значение (100)
     * - Уровень 2: x3 от базового (300)
     * - Уровень 3: x2 от предыдущего (600)
     * - Уровень 4-6: x1.5 от предыдущего
     * - Уровень 7+: x1.2 от предыдущего
     */
    public static int getRequiredProgressForNextLevel(int currentLevel) {
        // Для перехода на 1-й уровень не требуется прогресс (игрок начинает с 1 уровня)
        // Для перехода на 2-й уровень нужно BASE_LEVEL_PROGRESS (100)
        if (currentLevel == 1) {
            return BASE_LEVEL_PROGRESS;
        }
        
        // Для перехода со 2-го на 3-й уровень: 100 * 3 = 300
        else if (currentLevel == 2) {
            return BASE_LEVEL_PROGRESS * 3;
        }
        
        // Для перехода с 3-го на 4-й уровень: 300 * 2 = 600
        else if (currentLevel == 3) {
            return BASE_LEVEL_PROGRESS * 3 * 2;
        }
        
        // Для перехода с 4-го по 6-й уровень: применяем множитель 1.5
        else if (currentLevel >= 4 && currentLevel <= 6) {
            float baseProgress = BASE_LEVEL_PROGRESS * 3 * 2; // 600 для 4-го уровня
            float multiplier = 1.0f;
            
            // Применяем множитель 1.5 для каждого уровня после 4-го
            for (int i = 4; i <= currentLevel; i++) {
                multiplier *= 1.5f;
            }
            
            return (int)(baseProgress * multiplier);
        }
        
        // Для перехода с 7-го уровня и выше: применяем множитель 1.2
        else {
            // Начальная база для 7-го уровня: 600 * 1.5 * 1.5 * 1.5
            float baseProgress = BASE_LEVEL_PROGRESS * 3 * 2 * 1.5f * 1.5f * 1.5f;
            float multiplier = 1.0f;
            
            // Применяем множитель 1.2 для каждого уровня после 7-го
            for (int i = 7; i <= currentLevel; i++) {
                multiplier *= 1.2f;
            }
            
            return (int)(baseProgress * multiplier);
        }
    }

    /**
     * Вычисляет значение клика с учетом уровня улучшения силы клика
     */
    public static int calculateClickValue(int clickPowerLevel) {
        // Базовое значение за клик
        int baseClickValue = 1;
        return baseClickValue * (int)Math.pow(2, clickPowerLevel);
    }
    
    /**
     * Вычисляет количество опыта за клик в зависимости от уровня
     */
    public static int calculateXpPerClick(int playerLevel) {
        // Базовое значение опыта за клик
        int baseXpValue = 1;
        return baseXpValue + (playerLevel - 1);
    }
    
    /**
     * Формирует текст для плавающей монеты
     */
    public static String getFloatingCoinText(int value) {
        return "+" + value + "$";
    }
} 