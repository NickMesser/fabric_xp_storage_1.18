package com.notker.xp_storage;

import com.mojang.blaze3d.platform.InputConstants;
import com.notker.xp_storage.blocks.StorageBlockEntityRenderer;
import com.notker.xp_storage.regestry.ModBlocks;
import dev.architectury.registry.client.rendering.BlockEntityRendererRegistry;
import net.minecraft.client.Minecraft;

public final class XpStorageClient {

    private XpStorageClient() {
    }

    /**
     * Call when registries are ready: directly from the fabric client entrypoint,
     * from FMLClientSetupEvent on neoforge.
     * Render layers are declared in the block model jsons ("render_type") since 1.21+.
     */
    public static void init() {
        BlockEntityRendererRegistry.register(ModBlocks.STORAGE_BLOCK_ENTITY.get(), StorageBlockEntityRenderer::new);
    }

    /** Screen.hasShiftDown is gone in 26.1, tooltips ask the window directly. */
    public static boolean hasShiftDown() {
        return InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), InputConstants.KEY_LSHIFT);
    }
}
