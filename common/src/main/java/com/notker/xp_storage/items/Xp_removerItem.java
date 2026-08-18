package com.notker.xp_storage.items;

import com.notker.xp_storage.regestry.ModComponents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.CommonColors;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.ChatFormatting;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.Consumer;

public class Xp_removerItem extends Item {
    public Xp_removerItem(Properties properties) {
        super(properties);
    }

    public boolean isRodMode(ItemStack stack) {
        return stack.getOrDefault(ModComponents.XP_REMOVER_MODE.get(), false);
    }

    /**
     * hasGlint and model predicates are gone in 26.1, both are data now:
     * glint override component and a custom_model_data float driving the item model.
     */
    private void applyMode(ItemStack stack, boolean rodMode) {
        if (rodMode) {
            stack.set(ModComponents.XP_REMOVER_MODE.get(), true);
            stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
            stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(1.0F), List.of(), List.of(), List.of()));
        } else {
            stack.remove(ModComponents.XP_REMOVER_MODE.get());
            stack.remove(DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
            stack.remove(DataComponents.CUSTOM_MODEL_DATA);
        }
    }

    @Override
    public InteractionResult use(Level level, Player user, InteractionHand hand) {
        ItemStack stack = (user.getMainHandItem().getItem() instanceof Xp_removerItem) ? user.getMainHandItem() : user.getOffhandItem();

        // Play sound when switching
        if (user.isShiftKeyDown()) {
            if (level.isClientSide()) {
                user.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F, 1.0F);
            }

            applyMode(stack, !isRodMode(stack));
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);

        if (com.notker.xp_storage.XpStorageClient.hasShiftDown()) {
            tooltip.accept(Component.translatable("item.tooltip.xp_remover_sneak").withStyle(ChatFormatting.RED));

            if (isRodMode(stack)) {
                tooltip.accept(Component.translatable("item.tooltip.xp_rod").withStyle(ChatFormatting.AQUA));
            } else {
                tooltip.accept(Component.translatable("item.tooltip.xp_remover").withStyle(ChatFormatting.AQUA));
            }
            tooltip.accept(Component.translatable("item.tooltip.stack_size"));
        } else {
            tooltip.accept(Component.translatable("item.xps.more.info.tooltip"));
        }
    }
}
