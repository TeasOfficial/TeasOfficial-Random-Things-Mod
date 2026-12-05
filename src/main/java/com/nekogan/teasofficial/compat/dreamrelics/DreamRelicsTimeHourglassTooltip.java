package com.nekogan.teasofficial.compat.dreamrelics;

import com.nekogan.teasofficial.Main;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = Main.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class DreamRelicsTimeHourglassTooltip {
    private static final ResourceLocation TIME_HOURGLASS =
            ResourceLocation.fromNamespaceAndPath("dream_relics", "time_hourglass");

    private DreamRelicsTimeHourglassTooltip() {
    }

    @SubscribeEvent
    public static void addTooltip(ItemTooltipEvent event) {
        if (TIME_HOURGLASS.equals(ForgeRegistries.ITEMS.getKey(event.getItemStack().getItem()))) {
            event.getToolTip().add(Component.translatable(
                    "tooltip.teasofficial.dream_relics.time_hourglass.disabled")
                    .withStyle(ChatFormatting.RED));
            event.getToolTip().add(Component.translatable(
                    "tooltip.teasofficial.dream_relics.time_hourglass.reason")
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
