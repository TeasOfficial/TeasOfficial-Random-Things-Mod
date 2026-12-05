package com.nekogan.teasofficial.registry;

import com.nekogan.teasofficial.Main;
import com.nekogan.teasofficial.item.FoodsSheep;
import com.nekogan.teasofficial.item.VajraItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

public class ModRegistry {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Main.MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Main.MODID);

    public static final RegistryObject<DiggerItem> VAJRA_ITEM = ITEMS.register(
            "vajra",
            () ->
                new VajraItem(
                        20.0F,
                        10.0F,
                        Tiers.NETHERITE,
                        BlockTags.MINEABLE_WITH_PICKAXE,
                        new Item.Properties()
                                .rarity(Rarity.EPIC)
                                .fireResistant()
                )
    );

    public static final RegistryObject<Item> HORN_O_PLENTY = ITEMS.register(
            "horn_o_plenty",
            () -> new Item(
                    new Item.Properties().food(FoodsSheep.HORN_O_PLENTY).stacksTo(1)
            ) {
                @Override
                public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
                    tooltip.add(Component.translatable("tooltip.teasofficial.horn_o_plenty.1"));
                }

                // 使用后不消耗物品
                @Override
                public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity entity) {
                    if(stack.isEdible()) {
                        entity.eat(world, stack.copy());
                    }
                    return stack;
                }

            }
    );

    public static final RegistryObject<CreativeModeTab> CREATIVE_TAB =
            CREATIVE_TABS.register(
                    "teasmc", () ->
                            CreativeModeTab.builder()
                                    .title(Component.translatable(Main.tab()))
                                    .icon(() -> VAJRA_ITEM.get().getDefaultInstance())
                                    .displayItems((parameters, output) -> ITEMS.getEntries().stream()
                                            .map(RegistryObject::get)
                                            .map(Item::getDefaultInstance)
                                            .forEach(output::accept))
                                    .build()
            );
}
