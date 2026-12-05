package com.nekogan.teasofficial.item;

import com.nekogan.teasofficial.settings.VajraClientSettings;
import com.nekogan.teasofficial.settings.VajraPlayerData;
import net.minecraft.core.BlockPos;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class VajraItem extends DiggerItem {
    private static final Map<Block, BlockState> FLATTENABLES = new HashMap<>();

    static {
        FLATTENABLES.put(Blocks.GRASS_BLOCK, Blocks.DIRT_PATH.defaultBlockState());
        FLATTENABLES.put(Blocks.DIRT, Blocks.DIRT_PATH.defaultBlockState());
        FLATTENABLES.put(Blocks.PODZOL, Blocks.DIRT_PATH.defaultBlockState());
        FLATTENABLES.put(Blocks.COARSE_DIRT, Blocks.DIRT_PATH.defaultBlockState());
        FLATTENABLES.put(Blocks.MYCELIUM, Blocks.DIRT_PATH.defaultBlockState());
    }

    public VajraItem(float attackDamage, float attackSpeed, Tier tier, TagKey<Block> effectiveBlocks, Properties properties) {
        super(attackDamage, attackSpeed, tier, effectiveBlocks, properties);
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        BlockState state = level.getBlockState(pos);

        if (player != null && isShieldConflicting(context)) {
            return InteractionResult.PASS;
        }

        Optional<BlockState> newState = tryToolActions(level, pos, player, state, context);
        if (newState.isPresent()) {
            level.setBlock(pos, newState.get(), 11);
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, newState.get()));
            stack.hurtAndBreak(1, player, entity -> entity.broadcastBreakEvent(context.getHand()));
            if (player instanceof ServerPlayer serverPlayer) {
                net.minecraft.advancements.CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return super.useOn(context);
    }

    private boolean isShieldConflicting(UseOnContext context) {
        Player player = context.getPlayer();
        return player != null
                && context.getHand() == InteractionHand.MAIN_HAND
                && player.getOffhandItem().is(Items.SHIELD)
                && !player.isSecondaryUseActive();
    }

    private Optional<BlockState> tryToolActions(Level level, BlockPos pos, Player player, BlockState state, UseOnContext context) {
        if (player != null && !VajraPlayerData.get(player).hasRightClickActions()) {
            return Optional.empty();
        }

        Optional<BlockState> stripped = Optional.ofNullable(state.getToolModifiedState(context, ToolActions.AXE_STRIP, false));
        if (stripped.isPresent()) {
            level.playSound(player, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 1.0F, 1.0F);
            return stripped;
        }

        Optional<BlockState> scraped = Optional.ofNullable(state.getToolModifiedState(context, ToolActions.AXE_SCRAPE, false));
        if (scraped.isPresent()) {
            level.playSound(player, pos, SoundEvents.AXE_SCRAPE, SoundSource.BLOCKS, 1.0F, 1.0F);
            return scraped;
        }

        Optional<BlockState> waxed = Optional.ofNullable(state.getToolModifiedState(context, ToolActions.AXE_WAX_OFF, false));
        if (waxed.isPresent()) {
            level.playSound(player, pos, SoundEvents.AXE_WAX_OFF, SoundSource.BLOCKS, 1.0F, 1.0F);
            return waxed;
        }

        if (FLATTENABLES.containsKey(state.getBlock())) {
            BlockState flattened = FLATTENABLES.get(state.getBlock());
            level.playSound(player, pos, SoundEvents.SHOVEL_FLATTEN, SoundSource.BLOCKS, 1.0F, 1.0F);
            return Optional.of(flattened);
        }

        if (state.getBlock() instanceof CampfireBlock && state.getValue(CampfireBlock.LIT)) {
            level.playSound(player, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
            return Optional.of(state.setValue(CampfireBlock.LIT, false));
        }

        return Optional.empty();
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ToolAction ability) {
        return ToolActions.DEFAULT_AXE_ACTIONS.contains(ability)
                || ToolActions.DEFAULT_SHOVEL_ACTIONS.contains(ability);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return Math.max(state.getBlock().defaultDestroyTime(), 0.0F) * 5.5F;
    }

    @Override
    public ItemStack getDefaultInstance() {
        ItemStack stack = super.getDefaultInstance();
        applyPermanentEnchantments(stack);
        return stack;
    }

    @Override
    public void onCraftedBy(ItemStack stack, Level level, Player player) {
        super.onCraftedBy(stack, level, player);
        applyPermanentEnchantments(stack);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (!level.isClientSide) {
            applyPermanentEnchantments(stack);
        }
    }

    private void applyPermanentEnchantments(ItemStack stack) {
        if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BLOCK_FORTUNE, stack) == 0) {
            stack.enchant(Enchantments.BLOCK_FORTUNE, 4);
        }
        stack.hideTooltipPart(ItemStack.TooltipPart.ENCHANTMENTS);
    }

    @Override
    public boolean canBeDepleted() {
        return false;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.teasofficial.vajra.summary")
                .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        tooltip.add(Component.empty());
        if (!VajraClientSettings.detailedTooltips()) {
            tooltip.add(Component.translatable("tooltip.teasofficial.vajra.durability")
                    .withStyle(ChatFormatting.RED));
            return;
        }

        tooltip.add(Component.translatable("tooltip.teasofficial.vajra.mining")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.teasofficial.vajra.applications")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.teasofficial.vajra.actions")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.teasofficial.vajra.durability")
                .withStyle(ChatFormatting.RED));
    }

}
