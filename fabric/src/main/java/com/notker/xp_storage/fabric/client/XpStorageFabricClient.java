package com.notker.xp_storage.fabric.client;

import com.notker.xp_storage.XpStorage;
import com.notker.xp_storage.XpStorageClient;
import com.notker.xp_storage.regestry.ModFluids;
import com.notker.xp_storage.regestry.ModItems;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.util.Identifier;

public final class XpStorageFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        XpStorageClient.init();

        // Fabric api widens the per item register, so it is usable here
        ModelPredicateProviderRegistry.register(ModItems.XP_REMOVER.get(), Identifier.of("active"),
                (itemStack, clientWorld, livingEntity, count) -> XpStorageClient.xpRemoverActivePredicate(itemStack, livingEntity));

        FluidRenderHandlerRegistry.INSTANCE.register(ModFluids.LIQUID_XP.get(), ModFluids.LIQUID_XP_FLOWING.get(), new SimpleFluidRenderHandler(
                Identifier.of(XpStorage.MOD_ID, "block/xp_still"),
                Identifier.of(XpStorage.MOD_ID, "block/xp_flow"),
                0xCCFF00
        ));
    }
}
