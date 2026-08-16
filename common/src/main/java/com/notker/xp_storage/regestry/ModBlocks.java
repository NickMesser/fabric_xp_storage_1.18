package com.notker.xp_storage.regestry;

import com.notker.xp_storage.XpStorage;
import com.notker.xp_storage.blocks.StorageBlock;
import com.notker.xp_storage.blocks.StorageBlockEntity;
import com.notker.xp_storage.blocks.XpBerrieBushBlock;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.BlockSoundGroup;

public class ModBlocks {

    public static final String TAG_ID = "BlockEntityTag";

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(XpStorage.MOD_ID, RegistryKeys.BLOCK);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(XpStorage.MOD_ID, RegistryKeys.BLOCK_ENTITY_TYPE);

    public static final RegistrySupplier<StorageBlock> BLOCK_XP_OBELISK = BLOCKS.register("block_xp_obelisk",
            () -> new StorageBlock(AbstractBlock.Settings.create()
                    .sounds(BlockSoundGroup.METAL)
                    .strength(0.25f, 1000.0f)
                    .requiresTool()
                    .luminance(state -> 10)));

    public static final RegistrySupplier<Block> BLOCK_SOUL_COPPER = BLOCKS.register("block_soul_copper",
            () -> new Block(AbstractBlock.Settings.create()
                    .sounds(BlockSoundGroup.METAL)
                    .strength(0.25f, 1000f)
                    .requiresTool()));

    public static final RegistrySupplier<XpBerrieBushBlock> XP_BERRIE_BUSH_BLOCK = BLOCKS.register("xp_berrie_bush_block",
            () -> new XpBerrieBushBlock(AbstractBlock.Settings.create()
                    .nonOpaque()
                    .noCollision()
                    .ticksRandomly()
                    .breakInstantly()
                    .sounds(BlockSoundGroup.CROP)
                    .emissiveLighting((state, world, pos) -> true)));

    public static final RegistrySupplier<BlockEntityType<StorageBlockEntity>> STORAGE_BLOCK_ENTITY =
            BLOCK_ENTITY_TYPES.register("entity_xp_obelisk",
                    () -> BlockEntityType.Builder.create(StorageBlockEntity::new, BLOCK_XP_OBELISK.get()).build(null));

    public static void register() {
        BLOCKS.register();
        BLOCK_ENTITY_TYPES.register();
    }
}
