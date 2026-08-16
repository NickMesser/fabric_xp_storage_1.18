package com.notker.xp_storage.items;

import com.notker.xp_storage.XpStorage;
import com.notker.xp_storage.regestry.ModComponents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;

public class Xp_removerItem extends Item {
    public Xp_removerItem(Settings settings) {
        super(settings);
    }

    public boolean isRodMode(ItemStack stack) {
        return stack.getOrDefault(ModComponents.XP_REMOVER_MODE.get(), false);
    }

    @Override
    public boolean hasGlint(ItemStack stack) {
        return isRodMode(stack);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = (user.getMainHandStack().getItem() instanceof Xp_removerItem) ? user.getMainHandStack() : user.getOffHandStack();

        // Play sound when switching
        if (user.isSneaking()) {
            if (world.isClient) {
                user.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0F, 1.0F);
            }

            if (isRodMode(stack)) {
                stack.remove(ModComponents.XP_REMOVER_MODE.get());
            } else {
                stack.set(ModComponents.XP_REMOVER_MODE.get(), true);
            }
        }

        return new TypedActionResult<>(ActionResult.SUCCESS, user.getStackInHand(hand));
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);

        tooltip.add(Text.translatable("item.xps.more.info.tooltip"));
        if (InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow().getHandle(), XpStorage.shiftKey)) {
            tooltip.remove(Text.translatable("item.xps.more.info.tooltip"));

            tooltip.add(Text.translatable("item.tooltip.xp_remover_sneak").formatted(Formatting.RED));

            if (isRodMode(stack)) {
                tooltip.add(Text.translatable("item.tooltip.xp_rod").formatted(Formatting.AQUA));
            } else {
                tooltip.add(Text.translatable("item.tooltip.xp_remover").formatted(Formatting.AQUA));
            }
            tooltip.add(Text.translatable("item.tooltip.stack_size"));
        }
    }
}
