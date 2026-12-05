package com.nekogan.teasofficial.settings;

import net.minecraft.nbt.CompoundTag;

public final class VajraSettings {
    public static final double DEFAULT_MINING_SPEED_MULTIPLIER = 5.5D;
    public static final boolean DEFAULT_RIGHT_CLICK_ACTIONS = true;
    public static final boolean DEFAULT_DETAILED_TOOLTIPS = true;

    private static final String MINING_SPEED_KEY = "MiningSpeedMultiplier";
    private static final String RIGHT_CLICK_ACTIONS_KEY = "RightClickActions";
    private static final String DETAILED_TOOLTIPS_KEY = "DetailedTooltips";

    private double miningSpeedMultiplier = DEFAULT_MINING_SPEED_MULTIPLIER;
    private boolean rightClickActions = DEFAULT_RIGHT_CLICK_ACTIONS;
    private boolean detailedTooltips = DEFAULT_DETAILED_TOOLTIPS;

    public double getMiningSpeedMultiplier() {
        return miningSpeedMultiplier;
    }

    public void setMiningSpeedMultiplier(double value) {
        this.miningSpeedMultiplier = clampMiningSpeed(value);
    }

    public boolean hasRightClickActions() {
        return rightClickActions;
    }

    public void setRightClickActions(boolean value) {
        this.rightClickActions = value;
    }

    public boolean hasDetailedTooltips() {
        return detailedTooltips;
    }

    public void setDetailedTooltips(boolean value) {
        this.detailedTooltips = value;
    }

    public void reset() {
        miningSpeedMultiplier = DEFAULT_MINING_SPEED_MULTIPLIER;
        rightClickActions = DEFAULT_RIGHT_CLICK_ACTIONS;
        detailedTooltips = DEFAULT_DETAILED_TOOLTIPS;
    }

    public void copyFrom(VajraSettings other) {
        miningSpeedMultiplier = other.miningSpeedMultiplier;
        rightClickActions = other.rightClickActions;
        detailedTooltips = other.detailedTooltips;
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putDouble(MINING_SPEED_KEY, miningSpeedMultiplier);
        tag.putBoolean(RIGHT_CLICK_ACTIONS_KEY, rightClickActions);
        tag.putBoolean(DETAILED_TOOLTIPS_KEY, detailedTooltips);
        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        if (tag.contains(MINING_SPEED_KEY)) {
            setMiningSpeedMultiplier(tag.getDouble(MINING_SPEED_KEY));
        }
        if (tag.contains(RIGHT_CLICK_ACTIONS_KEY)) {
            rightClickActions = tag.getBoolean(RIGHT_CLICK_ACTIONS_KEY);
        }
        if (tag.contains(DETAILED_TOOLTIPS_KEY)) {
            detailedTooltips = tag.getBoolean(DETAILED_TOOLTIPS_KEY);
        }
    }

    public static double clampMiningSpeed(double value) {
        return Math.max(1.0D, Math.min(50.0D, value));
    }
}
