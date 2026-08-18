package com.notker.xp_storage;

import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.BiFunction;

public final class XpsPlatform {

    private XpsPlatform() {
    }

    /**
     * BlockEntityType.Builder no longer exists in 26.1 (private constructor),
     * each loader has its own way to make one.
     */
    @ExpectPlatform
    public static <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(BiFunction<BlockPos, BlockState, T> factory, Block... blocks) {
        throw new AssertionError();
    }
}
