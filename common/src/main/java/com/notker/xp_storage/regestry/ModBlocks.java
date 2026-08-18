package com.notker.xp_storage.regestry;

import com.notker.xp_storage.XpStorage;
import com.notker.xp_storage.XpsPlatform;
import com.notker.xp_storage.blocks.StorageBlock;
import com.notker.xp_storage.blocks.StorageBlockEntity;
import com.notker.xp_storage.blocks.XpBerrieBushBlock;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

public class ModBlocks {

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(XpStorage.MOD_ID, Registries.BLOCK);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(XpStorage.MOD_ID, Registries.BLOCK_ENTITY_TYPE);

    // 26.x: block properties must carry their registry id
    private static <T extends Block> RegistrySupplier<T> registerBlock(String name, Function<BlockBehaviour.Properties, T> factory) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(XpStorage.MOD_ID, name));
        return BLOCKS.register(name, () -> factory.apply(BlockBehaviour.Properties.of().setId(key)));
    }

    public static final RegistrySupplier<StorageBlock> BLOCK_XP_OBELISK = registerBlock("block_xp_obelisk",
            props -> new StorageBlock(props
                    .sound(SoundType.METAL)
                    .strength(0.25f, 1000.0f)
                    .requiresCorrectToolForDrops()
                    .lightLevel(state -> 10)));

    public static final RegistrySupplier<Block> BLOCK_SOUL_COPPER = registerBlock("block_soul_copper",
            props -> new Block(props
                    .sound(SoundType.METAL)
                    .strength(0.25f, 1000f)
                    .requiresCorrectToolForDrops()));

    public static final RegistrySupplier<XpBerrieBushBlock> XP_BERRIE_BUSH_BLOCK = registerBlock("xp_berrie_bush_block",
            props -> new XpBerrieBushBlock(props
                    .noOcclusion()
                    .noCollision()
                    .randomTicks()
                    .instabreak()
                    .sound(SoundType.CROP)
                    .emissiveRendering((state, world, pos) -> true)));

    public static final RegistrySupplier<BlockEntityType<StorageBlockEntity>> STORAGE_BLOCK_ENTITY =
            BLOCK_ENTITY_TYPES.register("entity_xp_obelisk",
                    () -> XpsPlatform.createBlockEntityType(StorageBlockEntity::new, BLOCK_XP_OBELISK.get()));

    public static void register() {
        BLOCKS.register();
        BLOCK_ENTITY_TYPES.register();
    }
}
