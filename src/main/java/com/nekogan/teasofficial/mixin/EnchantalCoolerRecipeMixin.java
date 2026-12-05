package com.nekogan.teasofficial.mixin;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Replaces the single control-flow correction made by the old Hotai
 * EnchantalCoolerRecipe.badiff.
 *
 * <p>In Immortalers Delight 1.2.3, a recipe with a required container reports a
 * match even when slot 4 contains the wrong item. The original delta patch
 * short-circuits that case to false. This injection only adds that guard; the
 * remaining unordered ingredient matching and empty-slot handling stay in the
 * target mod.</p>
 */
@Pseudo
@Mixin(
        targets = "com.renyigesai.immortalers_delight.recipe.EnchantalCoolerRecipe",
        remap = false
)
public abstract class EnchantalCoolerRecipeMixin {
    private static final int CONTAINER_SLOT = 4;

    @Shadow(remap = false)
    public abstract ItemStack getContainer();

    @Inject(
            method = "m_5818_(Lnet/minecraft/world/Container;Lnet/minecraft/world/level/Level;)Z",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void teaso$rejectWrongContainer(
            Container container, Level level, CallbackInfoReturnable<Boolean> callback) {
        ItemStack requiredContainer = getContainer();
        ItemStack suppliedContainer = container.getItem(CONTAINER_SLOT);

        // Preserve the 1.2.3/Hotai semantics: compare the required item type
        // only. NBT-bearing container variants are not changed by this fix.
        if (!requiredContainer.isEmpty() && !suppliedContainer.is(requiredContainer.getItem())) {
            callback.setReturnValue(false);
        }
    }
}
