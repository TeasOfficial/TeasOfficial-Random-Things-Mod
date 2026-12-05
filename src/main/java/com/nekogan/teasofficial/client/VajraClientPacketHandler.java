package com.nekogan.teasofficial.client;

import com.nekogan.teasofficial.settings.VajraClientSettings;
import com.nekogan.teasofficial.settings.VajraPlayerData;
import com.nekogan.teasofficial.settings.VajraSettings;
import net.minecraft.client.Minecraft;

public final class VajraClientPacketHandler {
    private VajraClientPacketHandler() {
    }

    public static void handleSync(double miningSpeed, boolean rightClickActions, boolean detailedTooltips) {
        VajraClientSettings.apply(miningSpeed, rightClickActions, detailedTooltips);
        if (Minecraft.getInstance().player != null) {
            VajraSettings settings = VajraPlayerData.get(Minecraft.getInstance().player);
            settings.setMiningSpeedMultiplier(miningSpeed);
            settings.setRightClickActions(rightClickActions);
            settings.setDetailedTooltips(detailedTooltips);
        }
    }
}
