package com.notker.xp_storage.blocks;

import com.mojang.serialization.MapCodec;
import com.notker.xp_storage.XpFunctions;
import com.notker.xp_storage.XpStorage;
import com.notker.xp_storage.regestry.ModBlocks;
import com.notker.xp_storage.regestry.ModComponents;
import com.notker.xp_storage.regestry.ModItems;
import net.minecraft.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.BlockGetter;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public class StorageBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
    public static final MapCodec<StorageBlock> CODEC = simpleCodec(StorageBlock::new);
    public static final BooleanProperty CHARGED = BooleanProperty.create("charged");

    public StorageBlock(Properties properties) {
        super(properties.noOcclusion());
        registerDefaultState(getStateDefinition().any()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH)
                .setValue(CHARGED, false)
                .setValue(BlockStateProperties.WATERLOGGED, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        FluidState fluidState = ctx.getLevel().getFluidState(ctx.getClickedPos());
        boolean bl = fluidState.getType() == Fluids.WATER;
        // Place Block the same Direction as the Player when sneaking
        if (Objects.requireNonNull(ctx.getPlayer()).isShiftKeyDown()) {
            return this.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, ctx.getHorizontalDirection()).setValue(BlockStateProperties.WATERLOGGED, bl);
        }
        // Place Block the opposite Direction as the Player
        return this.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, ctx.getHorizontalDirection().getOpposite()).setValue(BlockStateProperties.WATERLOGGED, bl);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess tickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (state.getValue(BlockStateProperties.WATERLOGGED)) {
            tickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }

        return super.updateShape(state, level, tickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(BlockStateProperties.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter view, BlockPos pos, CollisionContext ctx) {
        VoxelShape bottom = Block.box(1D, 0D, 1D, 15D, 2D, 15D);
        VoxelShape top = Block.box(2D, 2D, 2D, 14D, 14D, 14D);

        return Shapes.or(bottom, top);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        final StorageBlockEntity tile = (StorageBlockEntity) level.getBlockEntity(pos);
        if (tile == null) {
            return super.playerWillDestroy(level, pos, state, player);
        }

        ItemStack drop = new ItemStack(asItem());

        if (tile.xpDroplets > 0 || !tile.player_uuid.equals(Util.NIL_UUID)) {
            BlockItem.setBlockEntityData(drop, ModBlocks.STORAGE_BLOCK_ENTITY.get(), tile.buildItemData());
            // hasGlint is gone in 26.1, glint is data: filled obelisk drops sparkle
            drop.set(net.minecraft.core.component.DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        }

        popResource(level, pos, drop);

        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.HORIZONTAL_FACING);
        builder.add(CHARGED);
        builder.add(BlockStateProperties.WATERLOGGED);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
        final StorageBlockEntity tile = (StorageBlockEntity) level.getBlockEntity(pos);
        if (tile == null) {
            return;
        }

        if (tile.xpDroplets != 0) {
            level.setBlock(pos, state.setValue(CHARGED, true), Block.UPDATE_ALL);
        }
        super.setPlacedBy(level, pos, state, placer, itemStack);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        final StorageBlockEntity tile = (StorageBlockEntity) level.getBlockEntity(pos);
        if (tile != null && tile.vacuum) {

            double targetX = pos.getX() + 0.5D;
            double targetY = pos.getY() + 0.5D;
            double targetZ = pos.getZ() + 0.5D;

            double offsetX = 1D - (double) random.nextInt(3);
            double offsetZ = 1D - (double) random.nextInt(3);

            level.addParticle(ParticleTypes.PORTAL, targetX, targetY, targetZ, offsetX, 0.1, offsetZ);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        // Interactions all need an item in hand, an empty hand just gets consumed like before
        return InteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide()) {

            final StorageBlockEntity tile = (StorageBlockEntity) level.getBlockEntity(pos);

            if (tile == null) {
                return InteractionResult.FAIL;
            }

            ItemStack mainHand = player.getItemInHand(InteractionHand.MAIN_HAND);
            int itemCountInHand = player.getItemInHand(hand).getCount();
            boolean tileIsLocked = !tile.player_uuid.equals(Util.NIL_UUID);
            boolean isTileOwner = tile.player_uuid.equals(player.getUUID());
            boolean isSurvival = !player.isCreative() && !player.isSpectator();

            // Inspector
            if (mainHand.is(ModItems.INSPECTOR.get())) {
                return displayContainerInfo(level, pos, player, tile);
            }

            // Check if Player is Authorized
            if (tileIsLocked && !isTileOwner && !player.isCreative()) {
                return containerAccessDenied(level, pos, player);
            }

            // Key
            if (mainHand.is(ModItems.KEY.get()) && (isTileOwner || player.isCreative())) {
                return unlockContainer(level, pos, player, hand, isSurvival, itemCountInHand, tile);
            }

            // Redstone Torch
            if (mainHand.is(Items.REDSTONE_TORCH)) {
                return toggleVacuum(level, pos, tile);
            }

            // XP Berries
            if (mainHand.is(ModItems.XP_BERRIES.get())) {
                return insertXpBerries(itemCountInHand, level, pos, player, hand, tile);
            }

            // Sculk Block
            if (mainHand.is(Items.SCULK)) {
                return insertSculkBlock(itemCountInHand, level, pos, player, hand, tile);
            }

            // Lock
            if (mainHand.is(ModItems.LOCK.get())) {
                if (tileIsLocked) {
                    return containerIsAlreadyLocked(level, pos, player);
                }
                return lockContainer(level, pos, player, hand, itemCountInHand, tile);
            }

            // XP Tool
            if (mainHand.is(ModItems.XP_REMOVER.get())) {
                if (mainHand.getOrDefault(ModComponents.XP_REMOVER_MODE.get(), false)) {
                    return containerXpToPlayer(itemCountInHand, level, pos, player, tile);
                }

                return playerXpToContainer(itemCountInHand, level, pos, player, tile);
            }

            // GlassBottle
            if (mainHand.is(Items.GLASS_BOTTLE)) {
                return fillGlassBottle(level, pos, player, hand, tile);
            }

            // EP Flask
            if (mainHand.is(Items.EXPERIENCE_BOTTLE)) {
                return insertBottleXP(itemCountInHand, level, pos, player, hand, tile);
            }

            // Empty Bucket
            if (mainHand.is(Items.BUCKET)) {
                return fillBucketOnContainer(level, pos, player, hand, tile);
            }

            // Experience Bucket
            if (mainHand.is(ModItems.XP_BUCKET.get())) {
                return emptyBucketOnContainer(level, pos, player, hand, tile);
            }

            // Mending Item Repair
            if (mainHand.isDamaged() && EnchantmentHelper.getItemEnchantmentLevel(getMending(level), mainHand) > 0) {
                return repairItem(level, pos, tile, mainHand);
            }
        }

        return InteractionResult.CONSUME;
    }

    private static Holder<Enchantment> getMending(Level level) {
        return level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.MENDING);
    }

    private InteractionResult repairItem(Level level, BlockPos pos, StorageBlockEntity tile, ItemStack mainHand) {
        if (tile.getContainerExperience() > 0) {
            tile.isAuthPlayer = true;
            int xpCostToRepair = mainHand.getDamageValue() / 2;

            // Enough Xp to repair Item complete
            if (tile.getContainerExperience() >= xpCostToRepair) {
                mainHand.setDamageValue(0);

                // Not enough xp, calculate new Damage level
            } else {
                int maxDamageWithXp = tile.getContainerExperience() * 2;
                xpCostToRepair = tile.getContainerExperience();
                mainHand.setDamageValue(mainHand.getDamageValue() - maxDamageWithXp);
            }

            tile.extractDroplets(xpCostToRepair * XpStorage.MB_PER_XP, false);

            level.playSound(null, pos, SoundEvents.REDSTONE_TORCH_BURNOUT, SoundSource.BLOCKS, 1f, 1f);
            tile.isAuthPlayer = false;
        }
        return InteractionResult.SUCCESS;
    }

    private InteractionResult toggleVacuum(Level level, BlockPos pos, StorageBlockEntity tile) {
        tile.toggleVacuum();

        level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 1f, 1f);
        return InteractionResult.SUCCESS;
    }

    private InteractionResult containerIsAlreadyLocked(Level level, BlockPos pos, Player player) {
        player.sendOverlayMessage(Component.translatable("text.storageBlock.isLocked"));

        level.playSound(null, pos, SoundEvents.SCULK_CLICKING, SoundSource.BLOCKS, 1f, 1f);

        return InteractionResult.SUCCESS;
    }

    private InteractionResult containerAccessDenied(Level level, BlockPos pos, Player player) {
        player.sendOverlayMessage(Component.translatable("text.storageBlock.denied"));

        level.playSound(null, pos, SoundEvents.SCULK_CLICKING, SoundSource.BLOCKS, 1f, 1f);

        return InteractionResult.SUCCESS;
    }

    private InteractionResult emptyBucketOnContainer(Level level, BlockPos pos, Player player, InteractionHand hand, StorageBlockEntity tile) {
        tile.insertDroplets(XpStorage.BUCKET, false);
        player.getItemInHand(hand).setCount(0);
        player.getInventory().placeItemBackInInventory(new ItemStack(Items.BUCKET));

        level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1f, 1f);

        return InteractionResult.SUCCESS;
    }

    private InteractionResult fillBucketOnContainer(Level level, BlockPos pos, Player player, InteractionHand hand, StorageBlockEntity tile) {
        if (tile.xpDroplets >= XpStorage.BUCKET) {
            tile.isAuthPlayer = true;
            if (tile.extractDroplets(XpStorage.BUCKET, false) == XpStorage.BUCKET) {
                player.getItemInHand(hand).shrink(1);
                player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.XP_BUCKET.get()));

                level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1f, 1f);
            }
            tile.isAuthPlayer = false;
        }

        return InteractionResult.SUCCESS;
    }

    private InteractionResult fillGlassBottle(Level level, BlockPos pos, Player player, InteractionHand hand, StorageBlockEntity tile) {
        if (tile.xpDroplets >= XpStorage.BOTTLE) {
            tile.isAuthPlayer = true;
            if (tile.extractDroplets(XpStorage.BOTTLE, false) == XpStorage.BOTTLE) {
                ItemStack fullBottle = new ItemStack(Items.EXPERIENCE_BOTTLE);
                fullBottle.setCount(1);

                level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.125f, 1f);

                player.getItemInHand(hand).shrink(1);

                player.getInventory().placeItemBackInInventory(fullBottle);
            }
            tile.isAuthPlayer = false;
        }

        return InteractionResult.SUCCESS;
    }

    private InteractionResult insertXpBerries(int itemCount, Level level, BlockPos pos, Player player, InteractionHand hand, StorageBlockEntity tile) {
        tile.insertDroplets(itemCount * XpStorage.MB_PER_BERRIE, false);
        level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1f, 1f);

        player.getItemInHand(hand).setCount(0);

        return InteractionResult.SUCCESS;
    }

    private InteractionResult insertSculkBlock(int itemCount, Level level, BlockPos pos, Player player, InteractionHand hand, StorageBlockEntity tile) {
        tile.insertDroplets(itemCount * XpStorage.MB_PER_XP, false);
        level.playSound(null, pos, SoundEvents.SCULK_BLOCK_BREAK, SoundSource.BLOCKS, 1f, 1f);

        player.getItemInHand(hand).setCount(0);

        return InteractionResult.SUCCESS;
    }

    private InteractionResult insertBottleXP(int itemCount, Level level, BlockPos pos, Player player, InteractionHand hand, StorageBlockEntity tile) {
        ItemStack emptyBottles = new ItemStack(Items.GLASS_BOTTLE);
        emptyBottles.setCount(itemCount);

        long xpToInsert = XpStorage.BOTTLE * itemCount;

        tile.insertDroplets(xpToInsert, false);
        level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1f, 1f);

        player.getItemInHand(hand).setCount(0);

        popResourceFromFace(level, pos, player.getDirection().getOpposite(), emptyBottles);

        return InteractionResult.SUCCESS;
    }

    private InteractionResult containerXpToPlayer(int itemCount, Level level, BlockPos pos, Player player, StorageBlockEntity tile) {
        if (tile.xpDroplets > 0) {
            for (int i = 0; i < itemCount; i++) {
                tile.isAuthPlayer = true;
                int xpToNextLevel = XpFunctions.exp_to_reach_next_lvl(player.getXpNeededForNextLevel(), player.experienceProgress);
                int storageXP = tile.getContainerExperience();

                if (storageXP == 0) {
                    break;
                }

                if (storageXP >= xpToNextLevel) {
                    tile.extractDroplets(xpToNextLevel * XpStorage.MB_PER_XP, false);
                    player.giveExperiencePoints(xpToNextLevel);
                } else {
                    tile.isAuthPlayer = true;
                    tile.extractDroplets(tile.xpDroplets, false);
                    player.giveExperiencePoints(storageXP);
                }
            }

            level.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.BLOCKS, 0.125f, 1f);
        }
        tile.isAuthPlayer = false;
        return InteractionResult.SUCCESS;
    }

    private InteractionResult playerXpToContainer(int itemCount, Level level, BlockPos pos, Player player, StorageBlockEntity tile) {
        if (XpFunctions.get_total_xp(player.experienceLevel, player.getXpNeededForNextLevel(), player.experienceProgress) > 0) {

            int xpToInsert = 0;

            for (int i = 0; i < itemCount; i++) {
                int totalPlayerXp = XpFunctions.get_total_xp(player.experienceLevel, player.getXpNeededForNextLevel(), player.experienceProgress);
                int xpExchange = XpFunctions.xp_value_from_bar(player.getXpNeededForNextLevel(), player.experienceProgress);
                if (xpExchange == 0) {
                    xpExchange = XpFunctions.getToNextLowerExperienceLevel(player.experienceLevel);
                    player.experienceProgress = 0f;
                }

                if (totalPlayerXp >= xpExchange) {
                    player.giveExperiencePoints(-xpExchange);
                    xpToInsert += xpExchange;
                } else {
                    player.giveExperiencePoints(-totalPlayerXp);
                    xpToInsert += totalPlayerXp;
                }
            }

            tile.insertDroplets((long) xpToInsert * XpStorage.MB_PER_XP, false);

            level.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 0.125f, 1f);
        }
        return InteractionResult.SUCCESS;
    }

    private InteractionResult unlockContainer(Level level, BlockPos pos, Player player, InteractionHand hand, boolean isSurvival, int itemCountInHand, StorageBlockEntity tile) {
        tile.setUuidAndNameTo();

        player.sendOverlayMessage(Component.translatable("text.storageBlock.isOpen"));
        level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1f, 1f);

        if (isSurvival) {
            player.getItemInHand(hand).setCount(itemCountInHand > 1 ? itemCountInHand - 1 : 0);
        }
        return InteractionResult.SUCCESS;
    }

    private InteractionResult lockContainer(Level level, BlockPos pos, Player player, InteractionHand hand, int itemCountInHand, StorageBlockEntity tile) {
        tile.setUuidAndNameTo(player.getUUID(), player.getName());

        player.sendOverlayMessage(Component.translatable("text.storageBlock.locked"));
        level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1f, 1f);

        player.getItemInHand(hand).setCount(itemCountInHand > 1 ? itemCountInHand - 1 : 0);

        return InteractionResult.SUCCESS;
    }

    private InteractionResult displayContainerInfo(Level level, BlockPos pos, Player player, StorageBlockEntity tile) {
        int totalXp = XpFunctions.get_total_xp(player.experienceLevel, player.getXpNeededForNextLevel(), player.experienceProgress);
        UUID noUUid = Util.NIL_UUID;

        if (!tile.player_uuid.equals(noUUid)) {
            player.sendSystemMessage(Component.translatable("item.tooltip.owner", tile.playerName.getString()));
            player.sendSystemMessage(Component.literal("UUid: " + tile.player_uuid));
        } else {
            player.sendSystemMessage(Component.translatable("item.debug_info.xp.container_no_owner"));
        }
        String xp = String.format(Locale.GERMAN, "%,d", tile.getContainerExperience());
        String playerXp = String.format(Locale.GERMAN, "%,d", totalXp);
        player.sendSystemMessage(Component.translatable("item.debug_info.xp.container_info", xp, Integer.MAX_VALUE));
        player.sendSystemMessage(Component.translatable("item.debug_info.xp.container_fill", tile.getContainerFillPercentage()));
        player.sendSystemMessage(Component.translatable("item.debug_info.xp.player_info", playerXp));

        if (tile.vacuum) {
            player.sendSystemMessage(Component.translatable("text.storageBlock.vacuum"));
        }

        level.playSound(null, pos, SoundEvents.BOOK_PUT, SoundSource.BLOCKS, 0.5f, 1f);

        return InteractionResult.SUCCESS;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new StorageBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, ModBlocks.STORAGE_BLOCK_ENTITY.get(), StorageBlockEntity::tick);
    }
}
