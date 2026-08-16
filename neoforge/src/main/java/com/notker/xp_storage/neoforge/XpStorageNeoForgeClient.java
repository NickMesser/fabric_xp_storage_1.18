package com.notker.xp_storage.neoforge;

import com.notker.xp_storage.XpStorageClient;
import com.notker.xp_storage.regestry.ModItems;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.util.Identifier;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

public final class XpStorageNeoForgeClient {

    private XpStorageNeoForgeClient() {
    }

    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            XpStorageClient.init();

            // NeoForge patches in a public per item register overload
            ModelPredicateProviderRegistry.register(ModItems.XP_REMOVER.get(), Identifier.of("active"),
                    (itemStack, clientWorld, livingEntity, count) -> XpStorageClient.xpRemoverActivePredicate(itemStack, livingEntity));
        });
    }
}
