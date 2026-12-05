package com.nekogan.teasofficial.settings;

public final class VajraClientSettings {
    private static double miningSpeedMultiplier = VajraSettings.DEFAULT_MINING_SPEED_MULTIPLIER;
    private static boolean rightClickActions = VajraSettings.DEFAULT_RIGHT_CLICK_ACTIONS;
    private static boolean detailedTooltips = VajraSettings.DEFAULT_DETAILED_TOOLTIPS;

    private VajraClientSettings() {
    }

    public static double miningSpeedMultiplier() {
        return miningSpeedMultiplier;
    }

    public static boolean rightClickActions() {
        return rightClickActions;
    }

    public static boolean detailedTooltips() {
        return detailedTooltips;
    }

    public static void apply(double miningSpeed, boolean actions, boolean tooltips) {
        miningSpeedMultiplier = VajraSettings.clampMiningSpeed(miningSpeed);
        rightClickActions = actions;
        detailedTooltips = tooltips;
    }
}
