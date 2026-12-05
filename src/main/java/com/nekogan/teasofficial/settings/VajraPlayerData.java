package com.nekogan.teasofficial.settings;

import com.nekogan.teasofficial.Main;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;

public final class VajraPlayerData {
    public static final Capability<VajraSettings> PLAYER_SETTINGS =
            CapabilityManager.get(new CapabilityToken<>() {
            });

    private static final ResourceLocation CAPABILITY_ID =
            ResourceLocation.fromNamespaceAndPath(Main.MODID, "player_vajra_settings");

    private VajraPlayerData() {
    }

    public static VajraSettings get(Player player) {
        return player.getCapability(PLAYER_SETTINGS).orElseGet(VajraSettings::new);
    }

    public static final class Provider implements ICapabilitySerializable<CompoundTag> {
        private final VajraSettings settings = new VajraSettings();
        private final LazyOptional<VajraSettings> optional = LazyOptional.of(() -> settings);

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction side) {
            return capability == PLAYER_SETTINGS ? optional.cast() : LazyOptional.empty();
        }

        @Override
        public CompoundTag serializeNBT() {
            return settings.serializeNBT();
        }

        @Override
        public void deserializeNBT(CompoundTag tag) {
            settings.deserializeNBT(tag);
        }

        public void invalidate() {
            optional.invalidate();
        }
    }

    public static ResourceLocation capabilityId() {
        return CAPABILITY_ID;
    }
}
