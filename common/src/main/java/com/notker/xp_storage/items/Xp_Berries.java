package com.notker.xp_storage.items;

import com.notker.xp_storage.XpStorage;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class Xp_Berries extends Item {
    public Xp_Berries(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        ServerLevel sw = level instanceof ServerLevel ? (ServerLevel) level : null;
        Player pe = user instanceof Player ? (Player) user : null;
        if (sw != null && pe != null) {
            if (pe.isShiftKeyDown()) {
                level.addFreshEntity(new ExperienceOrb(level, user.getX(), user.getY(), user.getZ(), XpStorage.XP_PER_BERRIE));
            } else {
                pe.giveExperiencePoints(XpStorage.XP_PER_BERRIE);
            }
        }

        return super.finishUsingItem(stack, level, user);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);

        if (com.notker.xp_storage.XpStorageClient.hasShiftDown()) {
            tooltip.accept(Component.translatable("item.tooltip.xp_berrie", XpStorage.XP_PER_BERRIE).withStyle(ChatFormatting.WHITE));
            tooltip.accept(Component.translatable("item.tooltip.xp_berrie_sneak").withStyle(ChatFormatting.AQUA));
        } else {
            tooltip.accept(Component.translatable("item.xps.more.info.tooltip"));
        }
    }
}
