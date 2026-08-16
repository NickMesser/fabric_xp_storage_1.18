package com.notker.xp_storage;

import com.notker.xp_storage.blocks.StorageBlockEntityRenderer;
import com.notker.xp_storage.regestry.ModBlocks;
import com.notker.xp_storage.regestry.ModFluids;
import dev.architectury.event.events.client.ClientLifecycleEvent;
import dev.architectury.registry.client.rendering.BlockEntityRendererRegistry;
import dev.architectury.registry.client.rendering.RenderTypeRegistry;
import net.minecraft.client.render.RenderLayer;

public final class XpStorageClient {

    private XpStorageClient() {
    }

    public static void init() {
        // Runs after registries are ready on both loaders
        ClientLifecycleEvent.CLIENT_SETUP.register(mc -> {
            BlockEntityRendererRegistry.register(ModBlocks.STORAGE_BLOCK_ENTITY.get(), StorageBlockEntityRenderer::new);

            RenderTypeRegistry.register(RenderLayer.getCutout(), ModBlocks.BLOCK_XP_OBELISK.get(), ModBlocks.XP_BERRIE_BUSH_BLOCK.get());
            RenderTypeRegistry.register(RenderLayer.getTranslucent(), ModFluids.LIQUID_XP.get(), ModFluids.LIQUID_XP_FLOWING.get());
        });
    }

    // The "active" model predicate for the xp remover is registered per loader:
    // there is no registration method that is public on both. The shared provider lives here.
    public static float xpRemoverActivePredicate(net.minecraft.item.ItemStack itemStack, net.minecraft.entity.LivingEntity livingEntity) {
        if (livingEntity == null) {
            return 0.0F;
        }
        return itemStack.hasGlint() ? 0.0F : 1.0F;
    }
}
