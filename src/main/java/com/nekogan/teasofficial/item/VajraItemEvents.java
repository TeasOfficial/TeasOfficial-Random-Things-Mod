package com.nekogan.teasofficial.item;

import com.nekogan.teasofficial.Main;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.GrindstoneEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Main.MODID)
public final class VajraItemEvents {
    private VajraItemEvents() {
    }

    @SubscribeEvent
    public static void preventGrindstoneDisenchanting(GrindstoneEvent.OnPlaceItem event) {
        if (isVajra(event.getTopItem()) || isVajra(event.getBottomItem())) {
            event.setOutput(ItemStack.EMPTY);
        }
    }

    private static boolean isVajra(ItemStack stack) {
        return stack.getItem() instanceof VajraItem;
    }
}
