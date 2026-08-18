package com.notker.xp_storage.items;

import com.notker.xp_storage.XpStorage;
import dev.architectury.platform.Platform;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class HandBookItem extends Item {
    private final boolean isPatchouliLoaded = Platform.isModLoaded("patchouli");

    public HandBookItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player user, InteractionHand hand) {
        if (!level.isClientSide() && isPatchouliLoaded && user instanceof ServerPlayer serverPlayer) {
            // Patchouli has no 26.x build yet, keep the integration reflective so
            // nothing here needs its jar. Works again the moment they port.
            try {
                Class<?> api = Class.forName("vazkii.patchouli.api.PatchouliAPI");
                Object instance = api.getMethod("get").invoke(null);
                instance.getClass().getMethod("openBookGUI", ServerPlayer.class, Identifier.class)
                        .invoke(instance, serverPlayer, Identifier.fromNamespaceAndPath(XpStorage.MOD_ID, "xps_lexica"));
            } catch (ReflectiveOperationException e) {
                XpStorage.LOGGER.warn("Failed to open the Patchouli handbook", e);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.FAIL;
    }

    @Override
    public void appendHoverText(ItemStack itemStack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        if (!isPatchouliLoaded) {
            tooltip.accept(Component.translatable("item.xps.patchouli_book.tooltip"));
        }
    }
}
