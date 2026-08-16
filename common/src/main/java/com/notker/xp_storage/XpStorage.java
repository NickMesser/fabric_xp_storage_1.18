package com.notker.xp_storage;

import com.notker.xp_storage.regestry.ModBlocks;
import com.notker.xp_storage.regestry.ModComponents;
import com.notker.xp_storage.regestry.ModFluids;
import com.notker.xp_storage.regestry.ModItems;
import dev.architectury.event.events.common.LifecycleEvent;
import net.minecraft.block.ComposterBlock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class XpStorage {

    public static final String MOD_ID = "xps";

    // Fluid units: 81000 droplets per bucket, one bucket holds 100 xp
    public static final long BUCKET = 81000L;
    public static final long BOTTLE = BUCKET / 3;
    public static final long MB_PER_XP = BUCKET / 100;
    public static final int XP_PER_BERRIE = 3;
    public static final long MB_PER_BERRIE = XP_PER_BERRIE * MB_PER_XP;

    public static final int shiftKey = 340;

    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private XpStorage() {
    }

    public static void init() {
        ModComponents.register();
        ModFluids.register();
        ModBlocks.register();
        ModItems.register();

        // Runs after registries are frozen on both loaders
        LifecycleEvent.SETUP.register(XpStorage::setup);
    }

    private static void setup() {
        ComposterBlock.ITEM_TO_LEVEL_INCREASE_CHANCE.put(ModItems.XP_BERRIES.get(), 0.75f);
        ComposterBlock.ITEM_TO_LEVEL_INCREASE_CHANCE.put(ModItems.XP_BERRIES_SEEDS.get(), 0.65f);
    }
}
