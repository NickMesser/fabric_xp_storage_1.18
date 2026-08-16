package com.notker.xp_storage.regestry;

import com.mojang.serialization.Codec;
import com.notker.xp_storage.XpStorage;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.component.ComponentType;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.RegistryKeys;

public class ModComponents {

    public static final DeferredRegister<ComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(XpStorage.MOD_ID, RegistryKeys.DATA_COMPONENT_TYPE);

    /** Replaces the pre-1.20.5 "Mode" nbt flag on the xp remover. */
    public static final RegistrySupplier<ComponentType<Boolean>> XP_REMOVER_MODE =
            DATA_COMPONENTS.register("xp_remover_mode", () -> ComponentType.<Boolean>builder()
                    .codec(Codec.BOOL)
                    .packetCodec(PacketCodecs.BOOL)
                    .build());

    public static void register() {
        DATA_COMPONENTS.register();
    }
}
