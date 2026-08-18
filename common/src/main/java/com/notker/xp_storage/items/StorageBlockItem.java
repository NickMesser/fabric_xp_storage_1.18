package com.notker.xp_storage.items;

import com.notker.xp_storage.XpFunctions;
import com.notker.xp_storage.XpStorage;
import net.minecraft.util.Util;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.UUID;
import java.util.function.Consumer;

public class StorageBlockItem extends BlockItem {
    public StorageBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    private static CompoundTag getBlockEntityTag(ItemStack stack) {
        TypedEntityData<BlockEntityType<?>> data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        // read only view, never mutated here
        return data != null ? data.getUnsafe() : new CompoundTag();
    }

    @Override
    public void appendHoverText(ItemStack itemStack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        CompoundTag comp = getBlockEntityTag(itemStack);
        if (comp.isEmpty()) {
            return;
        }

        if (com.notker.xp_storage.XpStorageClient.hasShiftDown()) {
            UUID id = comp.read("player_uuid", UUIDUtil.CODEC).orElse(Util.NIL_UUID);
            if (!id.equals(Util.NIL_UUID)) {
                String playerName = comp.getStringOr("playerName", "");
                tooltip.accept(Component.translatable("item.tooltip.owner", playerName));
            }
            int storedXP;

            if (comp.getInt("containerExperience").isPresent()) {
                storedXP = comp.getIntOr("containerExperience", 0);
            } else {
                storedXP = (int) (comp.getLongOr("amount", 0) / XpStorage.MB_PER_XP);
            }

            if (storedXP > 0) {
                tooltip.accept(XpFunctions.xp_to_text(storedXP));
            }

            if (comp.getBooleanOr("vacuum", false)) {
                tooltip.accept(Component.translatable("text.storageBlock.vacuum"));
            }
        } else {
            tooltip.accept(Component.translatable("item.xps.more.info.tooltip"));
        }
    }
}
