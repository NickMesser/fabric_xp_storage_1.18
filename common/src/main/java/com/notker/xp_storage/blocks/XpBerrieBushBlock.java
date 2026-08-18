package com.notker.xp_storage.blocks;

import com.mojang.serialization.MapCodec;
import com.notker.xp_storage.regestry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class XpBerrieBushBlock extends CropBlock {
    public static final MapCodec<XpBerrieBushBlock> CODEC = simpleCodec(XpBerrieBushBlock::new);

    private static final VoxelShape[] AGE_TO_SHAPE = new VoxelShape[]{
            Block.box(4.0D, 0.0D, 4.0D, 12.0D, 5.0D, 12.0D),
            Block.box(4.0D, 0.0D, 4.0D, 12.0D, 7.0D, 12.0D),
            Block.box(3.0D, 0.0D, 3.0D, 13.0D, 9.0D, 13.0D),
            Block.box(2.0D, 0.0D, 2.0D, 14.0D, 12.0D, 14.0D),
            Block.box(1.0D, 0.0D, 1.0D, 15.0D, 15.0D, 15.0D),
            Block.box(1.0D, 0.0D, 1.0D, 15.0D, 16.0D, 15.0D),
            Block.box(1.0D, 0.0D, 1.0D, 15.0D, 16.0D, 15.0D),
            Block.box(1.0D, 0.0D, 1.0D, 15.0D, 16.0D, 15.0D)
    };

    public static final int max_age = 7;

    public XpBerrieBushBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<XpBerrieBushBlock> codec() {
        return CODEC;
    }

    @Override
    public int getMaxAge() {
        return max_age;
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return ModItems.XP_BERRIES_SEEDS.get();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return AGE_TO_SHAPE[state.getValue(this.getAgeProperty())];
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader world, BlockPos pos, BlockState state) {
        return state.getValue(AGE) <= max_age;
    }

    @Override
    protected boolean mayPlaceOn(BlockState floor, BlockGetter world, BlockPos pos) {
        return floor.is(Blocks.SOUL_SOIL);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(AGE) < max_age;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        int i = state.getValue(AGE);
        if (i < max_age && random.nextInt(10) == 0) {
            state = state.setValue(AGE, i + 1);
            world.setBlock(pos, state, 2);
        }
    }

    @Override
    public boolean isBonemealSuccess(Level world, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    public boolean isFullGrown(BlockState state) {
        return state.getValue(AGE) == max_age;
    }

    public boolean isRipe(BlockState state) {
        return state.getValue(AGE) > max_age - 2;
    }

    @Override
    public void performBonemeal(ServerLevel world, RandomSource random, BlockPos pos, BlockState state) {
        int i = Math.min(max_age, state.getValue(AGE) + 1);
        world.setBlock(pos, state.setValue(AGE, i), 2);
    }

    private InteractionResult harvest(BlockState state, Level world, BlockPos pos) {
        int bonusDrops = 2 + world.getRandom().nextInt(4);
        popResource(world, pos, new ItemStack(ModItems.XP_BERRIES.get(), (isFullGrown(state) ? bonusDrops : world.getRandom().nextInt(3))));
        world.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 0.8F + world.getRandom().nextFloat() * 0.4F);
        world.setBlock(pos, state.setValue(AGE, max_age - 3), 2);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!isFullGrown(state) && stack.is(Items.BONE_MEAL)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        } else if (isRipe(state)) {
            return harvest(state, world, pos);
        }
        return super.useItemOn(stack, state, world, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        if (isRipe(state)) {
            return harvest(state, world, pos);
        }
        return super.useWithoutItem(state, world, pos, player, hit);
    }

    @Override
    public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
        super.animateTick(state, world, pos, random);
        if (isFullGrown(state) && random.nextInt(20) == 0) {

            double targetX = pos.getX() + 0.5D;
            double targetY = pos.getY() + 1.1D;
            double targetZ = pos.getZ() + 0.5D;

            world.addParticle(ParticleTypes.SCRAPE, targetX, targetY, targetZ, 0.1, 1.3, 0.1);
        }
    }
}
