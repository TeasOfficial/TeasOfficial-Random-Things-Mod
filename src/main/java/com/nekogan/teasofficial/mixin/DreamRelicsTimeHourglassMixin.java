package com.nekogan.teasofficial.mixin;

import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Disables the unbounded Time Hourglass block scan before it can run.
 */
@Mixin(targets = "com.bmt.dream_relics.common.EventHandler$ForgeEventHandler", remap = false)
public abstract class DreamRelicsTimeHourglassMixin {
    @Inject(
            method = "accelerateBlockTicksAroundPlayer",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void teaso$disableTimeHourglass(Player player, CallbackInfo callback) {
        callback.cancel();
    }
}
