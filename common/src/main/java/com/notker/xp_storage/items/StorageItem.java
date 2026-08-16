package com.notker.xp_storage.items;

import com.notker.xp_storage.XpStorage;
import com.notker.xp_storage.regestry.ModItems;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

public class StorageItem extends Item {
    public StorageItem(Settings settings) {
        super(settings);
    }

    @Override
    public void appendTooltip(ItemStack itemStack, TooltipContext context, List<Text> tooltip, TooltipType type) {

        tooltip.add(Text.translatable("item.xps.more.info.tooltip"));
        if (InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow().getHandle(), XpStorage.shiftKey)) {

            tooltip.remove(Text.translatable("item.xps.more.info.tooltip"));
            if (this.equals(ModItems.INSPECTOR.get())) {
                tooltip.add(Text.translatable("item.tooltip.inspector").formatted(Formatting.AQUA));
            }

            if (this.equals(ModItems.LOCK.get())) {
                tooltip.add(Text.translatable("item.tooltip.lock").formatted(Formatting.AQUA));
            }

            if (this.equals(ModItems.KEY.get())) {
                tooltip.add(Text.translatable("item.tooltip.key").formatted(Formatting.AQUA));
            }
        }
    }
}
