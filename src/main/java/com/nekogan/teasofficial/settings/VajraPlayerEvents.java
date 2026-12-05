package com.nekogan.teasofficial.settings;

import com.nekogan.teasofficial.Main;
import com.nekogan.teasofficial.item.VajraItem;
import com.nekogan.teasofficial.network.VajraNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Main.MODID)
public final class VajraPlayerEvents {
    private VajraPlayerEvents() {
    }

    @SubscribeEvent
    public static void attachCapability(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            event.addCapability(VajraPlayerData.capabilityId(), new VajraPlayerData.Provider());
        }
    }

    @SubscribeEvent
    public static void clonePlayer(PlayerEvent.Clone event) {
        event.getOriginal().reviveCaps();
        event.getOriginal().getCapability(VajraPlayerData.PLAYER_SETTINGS).ifPresent(original ->
                event.getEntity().getCapability(VajraPlayerData.PLAYER_SETTINGS).ifPresent(copy ->
                        copy.copyFrom(original)));
        event.getOriginal().invalidateCaps();
    }

    @SubscribeEvent
    public static void playerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            VajraNetwork.sendToPlayer(serverPlayer);
        }
    }

    @SubscribeEvent
    public static void adjustBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        ItemStack heldItem = player.getMainHandItem();
        if (!(heldItem.getItem() instanceof VajraItem) || event.getNewSpeed() <= 0.0F) {
            return;
        }

        double configured = VajraPlayerData.get(player).getMiningSpeedMultiplier();
        float adjustment = (float) (configured / VajraSettings.DEFAULT_MINING_SPEED_MULTIPLIER);
        event.setNewSpeed(event.getNewSpeed() * adjustment);
    }
}
