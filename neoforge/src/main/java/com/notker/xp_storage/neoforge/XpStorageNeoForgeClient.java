package com.notker.xp_storage.neoforge;

import com.notker.xp_storage.XpStorageClient;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

public final class XpStorageNeoForgeClient {

    private XpStorageNeoForgeClient() {
    }

    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(XpStorageClient::init);
    }
}
