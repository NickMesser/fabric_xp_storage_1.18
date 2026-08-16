package com.notker.xp_storage.items;

import com.notker.xp_storage.XpFunctions;
import com.notker.xp_storage.XpStorage;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import java.util.List;
import java.util.UUID;

public class StorageBlockItem extends BlockItem {
    public StorageBlockItem(Block block, Settings settings) {
        super(block, settings);
    }

    private static NbtCompound getBlockEntityNbt(ItemStack stack) {
        NbtComponent data = stack.get(DataComponentTypes.BLOCK_ENTITY_DATA);
        return data != null ? data.copyNbt() : new NbtCompound();
    }

    @Override
    public boolean hasGlint(ItemStack stack) {
        return !getBlockEntityNbt(stack).isEmpty();
    }

    @Override
    public void appendTooltip(ItemStack itemStack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        NbtCompound comp = getBlockEntityNbt(itemStack);
        if (comp.isEmpty()) {
            return;
        }

        tooltip.add(Text.translatable("item.xps.more.info.tooltip"));
        if (InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow().getHandle(), XpStorage.shiftKey)) {
            tooltip.remove(Text.translatable("item.xps.more.info.tooltip"));

            if (comp.containsUuid("player_uuid")) {
                UUID id = comp.getUuid("player_uuid");
                if (!id.equals(Util.NIL_UUID)) {
                    String playerName = comp.getString("playerName");
                    tooltip.add(Text.translatable("item.tooltip.owner", playerName));
                }
            }
            int storedXP;

            if (comp.contains("containerExperience")) {
                storedXP = comp.getInt("containerExperience");
            } else {
                storedXP = (int) (comp.getLong("amount") / XpStorage.MB_PER_XP);
            }

            if (storedXP > 0) {
                tooltip.add(XpFunctions.xp_to_text(storedXP));
            }

            if (comp.getBoolean("vacuum")) {
                tooltip.add(Text.translatable("text.storageBlock.vacuum"));
            }
        }
    }
}
