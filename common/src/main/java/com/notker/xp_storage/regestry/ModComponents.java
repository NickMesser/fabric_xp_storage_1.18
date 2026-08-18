package com.notker.xp_storage.regestry;

import com.mojang.serialization.Codec;
import com.notker.xp_storage.XpStorage;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;

public class ModComponents {

    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(XpStorage.MOD_ID, Registries.DATA_COMPONENT_TYPE);

    /** Replaces the pre-1.20.5 "Mode" nbt flag on the xp remover. */
    public static final RegistrySupplier<DataComponentType<Boolean>> XP_REMOVER_MODE =
            DATA_COMPONENTS.register("xp_remover_mode", () -> DataComponentType.<Boolean>builder()
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL)
                    .build());

    public static void register() {
        DATA_COMPONENTS.register();
    }
}
