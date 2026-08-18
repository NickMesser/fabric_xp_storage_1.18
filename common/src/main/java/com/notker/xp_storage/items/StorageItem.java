package com.notker.xp_storage.items;

import com.notker.xp_storage.regestry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class StorageItem extends Item {
    public StorageItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack itemStack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        if (com.notker.xp_storage.XpStorageClient.hasShiftDown()) {
            if (this.equals(ModItems.INSPECTOR.get())) {
                tooltip.accept(Component.translatable("item.tooltip.inspector").withStyle(ChatFormatting.AQUA));
            }

            if (this.equals(ModItems.LOCK.get())) {
                tooltip.accept(Component.translatable("item.tooltip.lock").withStyle(ChatFormatting.AQUA));
            }

            if (this.equals(ModItems.KEY.get())) {
                tooltip.accept(Component.translatable("item.tooltip.key").withStyle(ChatFormatting.AQUA));
            }
        } else {
            tooltip.accept(Component.translatable("item.xps.more.info.tooltip"));
        }
    }
}
