package com.notker.xp_storage.fabric;

import com.notker.xp_storage.XpStorage;
import com.notker.xp_storage.regestry.ModBlocks;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;

public final class XpStorageFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        XpStorage.init();

        // Pipes and tanks talk to the obelisk through this
        FluidStorage.SIDED.registerForBlockEntity((be, direction) -> new ObeliskFluidStorage(be), ModBlocks.STORAGE_BLOCK_ENTITY.get());
    }
}
