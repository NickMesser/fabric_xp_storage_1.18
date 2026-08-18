package com.notker.xp_storage.fabric.client;

import com.notker.xp_storage.XpStorageClient;
import net.fabricmc.api.ClientModInitializer;

public final class XpStorageFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        XpStorageClient.init();
        // fluid rendering comes from the architectury fluid attributes on both loaders
    }
}
