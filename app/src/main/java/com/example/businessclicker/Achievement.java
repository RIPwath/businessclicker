package com.example.businessclicker;

import android.content.Context;

public enum Achievement {
    FIRST_CLICK(R.string.achievement_first_click_title, R.string.achievement_first_click_desc, 1),
    CLICK_MASTER(R.string.achievement_click_master_title, R.string.achievement_click_master_desc, 1000),
    CLICK_MILLIONAIRE(R.string.achievement_click_millionaire_title, R.string.achievement_click_millionaire_desc, 1000000),
    
    FIRST_INCOME(R.string.achievement_first_income_title, R.string.achievement_first_income_desc, 1),
    MONEY_MAKER(R.string.achievement_money_maker_title, R.string.achievement_money_maker_desc, 10000),
    BUSINESS_TYCOON(R.string.achievement_business_tycoon_title, R.string.achievement_business_tycoon_desc, 1000000),
    
    FIRST_UPGRADE(R.string.achievement_first_upgrade_title, R.string.achievement_first_upgrade_desc, 1),
    UPGRADE_ENTHUSIAST(R.string.achievement_upgrade_enthusiast_title, R.string.achievement_upgrade_enthusiast_desc, 10),
    UPGRADE_MASTER(R.string.achievement_upgrade_master_title, R.string.achievement_upgrade_master_desc, 50),
    
    FIRST_BUILDING(R.string.achievement_first_building_title, R.string.achievement_first_building_desc, 1),
    REAL_ESTATE_MOGUL(R.string.achievement_real_estate_mogul_title, R.string.achievement_real_estate_mogul_desc, 5),
    EMPIRE_BUILDER(R.string.achievement_empire_builder_title, R.string.achievement_empire_builder_desc, 10),
    
    PROFITABLE_HOUR(R.string.achievement_profitable_hour_title, R.string.achievement_profitable_hour_desc, 60),
    DEDICATED_MANAGER(R.string.achievement_dedicated_manager_title, R.string.achievement_dedicated_manager_desc, 1440),
    BUSINESS_LEGEND(R.string.achievement_business_legend_title, R.string.achievement_business_legend_desc, 10080);

    private final int titleResId;
    private final int descriptionResId;
    private final int requirement;
    private boolean unlocked;

    Achievement(int titleResId, int descriptionResId, int requirement) {
        this.titleResId = titleResId;
        this.descriptionResId = descriptionResId;
        this.requirement = requirement;
        this.unlocked = false;
    }

    public String getTitle(Context context) {
        return context.getString(titleResId);
    }

    public String getDescription(Context context) {
        return context.getString(descriptionResId);
    }

    public int getRequirement() {
        return requirement;
    }

    public boolean isUnlocked() {
        return unlocked;
    }

    public void setUnlocked(boolean unlocked) {
        this.unlocked = unlocked;
    }
}
