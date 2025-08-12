package com.example.businessclicker;

public class Business {
    String name;
    int level;
    int baseCost;
    double incomePerSecond;
    Type type;
    double growthFactor;
    
    public enum Type {
        CLICK_POWER,      // Улучшение силы клика
        PASSIVE_INCOME    // Пассивный доход
    }

    public Business(String name, int baseCost, double incomePerSecond, Type type, double growthFactor) {
        this.name = name;
        this.baseCost = baseCost;
        this.incomePerSecond = incomePerSecond;
        this.level = 0;
        this.type = type;
        this.growthFactor = growthFactor;
    }

    public int getUpgradeCost() {
        return (int) (baseCost * Math.pow(growthFactor, level));
    }

    public double getIncome() {
        if (type == Type.PASSIVE_INCOME) {
            // Income increases by 1.2x with each level (exponential growth)
            return incomePerSecond * Math.pow(1.2, level - 1) * level;
        } else {
            return 0; // Улучшение силы клика не дает пассивный доход
        }
    }
} 