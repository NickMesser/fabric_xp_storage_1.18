package com.notker.xp_storage.neoforge;

import com.notker.xp_storage.XpStorage;
import com.notker.xp_storage.XpStorageClient;
import com.notker.xp_storage.regestry.ModBlocks;
import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@Mod(XpStorage.MOD_ID)
public final class XpStorageNeoForge {

    public XpStorageNeoForge(IEventBus modBus) {
        XpStorage.init();

        modBus.addListener(XpStorageNeoForge::registerCapabilities);

        if (Platform.getEnvironment() == Env.CLIENT) {
            XpStorageClient.init();
            modBus.addListener(XpStorageNeoForgeClient::onClientSetup);
        }
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // Pipes and tanks talk to the obelisk through this
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlocks.STORAGE_BLOCK_ENTITY.get(),
                (be, side) -> new ObeliskFluidHandler(be));
    }
}
