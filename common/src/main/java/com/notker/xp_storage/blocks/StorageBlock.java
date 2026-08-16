package com.notker.xp_storage.blocks;

import com.mojang.serialization.MapCodec;
import com.notker.xp_storage.XpFunctions;
import com.notker.xp_storage.XpStorage;
import com.notker.xp_storage.regestry.ModBlocks;
import com.notker.xp_storage.regestry.ModComponents;
import com.notker.xp_storage.regestry.ModFluids;
import com.notker.xp_storage.regestry.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.Waterloggable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.Util;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public class StorageBlock extends BlockWithEntity implements Waterloggable {
    public static final MapCodec<StorageBlock> CODEC = createCodec(StorageBlock::new);
    public static final BooleanProperty CHARGED = BooleanProperty.of("charged");

    public StorageBlock(Settings settings) {
        super(settings.nonOpaque());
        setDefaultState(getStateManager().getDefaultState()
                .with(Properties.HORIZONTAL_FACING, Direction.NORTH)
                .with(CHARGED, false)
                .with(Properties.WATERLOGGED, false));
    }

    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() {
        return CODEC;
    }

    @Override
    protected BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Nullable
    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        FluidState fluidState = ctx.getWorld().getFluidState(ctx.getBlockPos());
        boolean bl = fluidState.getFluid() == Fluids.WATER;
        // Place Block the same Direction as the Player when sneaking
        if (Objects.requireNonNull(ctx.getPlayer()).isSneaking()) {
            return this.getDefaultState().with(Properties.HORIZONTAL_FACING, ctx.getHorizontalPlayerFacing()).with(Properties.WATERLOGGED, bl);
        }
        // Place Block the opposite Direction as the Player
        return this.getDefaultState().with(Properties.HORIZONTAL_FACING, ctx.getHorizontalPlayerFacing().getOpposite()).with(Properties.WATERLOGGED, bl);
    }

    @Override
    protected BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState, WorldAccess world, BlockPos pos, BlockPos neighborPos) {
        if (state.get(Properties.WATERLOGGED)) {
            world.scheduleFluidTick(pos, Fluids.WATER, Fluids.WATER.getTickRate(world));
        }

        return super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.get(Properties.WATERLOGGED) ? Fluids.WATER.getStill(false) : super.getFluidState(state);
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView view, BlockPos pos, ShapeContext ctx) {
        VoxelShape bottom = Block.createCuboidShape(1D, 0D, 1D, 15D, 2D, 15D);
        VoxelShape top = Block.createCuboidShape(2D, 2D, 2D, 14D, 14D, 14D);

        return VoxelShapes.union(bottom, top);
    }

    @Override
    public BlockState onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) {
        final StorageBlockEntity tile = (StorageBlockEntity) world.getBlockEntity(pos);
        if (tile == null) {
            return super.onBreak(world, pos, state, player);
        }

        ItemStack drop = new ItemStack(asItem());

        if (tile.xpDroplets > 0 || !tile.player_uuid.equals(Util.NIL_UUID)) {
            BlockItem.setBlockEntityData(drop, ModBlocks.STORAGE_BLOCK_ENTITY.get(), tile.getNbtData());
        }

        dropStack(world, pos, drop);

        return super.onBreak(world, pos, state, player);
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> stateManager) {
        stateManager.add(Properties.HORIZONTAL_FACING);
        stateManager.add(CHARGED);
        stateManager.add(Properties.WATERLOGGED);
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
        final StorageBlockEntity tile = (StorageBlockEntity) world.getBlockEntity(pos);
        if (tile == null) {
            return;
        }

        if (tile.xpDroplets != 0) {
            world.setBlockState(pos, state.with(CHARGED, true));
        }
        super.onPlaced(world, pos, state, placer, itemStack);
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        super.randomDisplayTick(state, world, pos, random);
        final StorageBlockEntity tile = (StorageBlockEntity) world.getBlockEntity(pos);
        if (tile != null && tile.vacuum) {

            double targetX = pos.getX() + 0.5D;
            double targetY = pos.getY() + 0.5D;
            double targetZ = pos.getZ() + 0.5D;

            double offsetX = 1D - (double) random.nextInt(3);
            double offsetZ = 1D - (double) random.nextInt(3);

            world.addParticle(ParticleTypes.PORTAL, targetX, targetY, targetZ, offsetX, 0.1, offsetZ);
        }
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        // Interactions all need an item in hand, an empty hand just gets consumed like before
        return ActionResult.CONSUME;
    }

    @Override
    protected ItemActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!world.isClient) {

            final StorageBlockEntity tile = (StorageBlockEntity) world.getBlockEntity(pos);

            if (tile == null) {
                return ItemActionResult.FAIL;
            }

            ItemStack mainHand = player.getStackInHand(Hand.MAIN_HAND);
            int itemCountInHand = player.getStackInHand(hand).getCount();
            boolean tileIsLocked = !tile.player_uuid.equals(Util.NIL_UUID);
            boolean isTileOwner = tile.player_uuid.equals(player.getUuid());
            boolean isSurvival = !player.isCreative() && !player.isSpectator();

            // Inspector
            if (mainHand.isOf(ModItems.INSPECTOR.get())) {
                return displayContainerInfo(world, pos, player, tile);
            }

            // Check if Player is Authorized
            if (tileIsLocked && !isTileOwner && !player.isCreative()) {
                return containerAccessDenied(world, pos, player);
            }

            // Key
            if (mainHand.isOf(ModItems.KEY.get()) && (isTileOwner || player.isCreative())) {
                return unlockContainer(world, pos, player, hand, isSurvival, itemCountInHand, tile);
            }

            // Redstone Torch
            if (mainHand.isOf(Items.REDSTONE_TORCH)) {
                return toggleVacuum(world, pos, tile);
            }

            // XP Berries
            if (mainHand.isOf(ModItems.XP_BERRIES.get())) {
                return insertXpBerries(itemCountInHand, world, pos, player, hand, tile);
            }

            // Sculk Block
            if (mainHand.isOf(Items.SCULK)) {
                return insertSculkBlock(itemCountInHand, world, pos, player, hand, tile);
            }

            // Lock
            if (mainHand.isOf(ModItems.LOCK.get())) {
                if (tileIsLocked) {
                    return containerIsAlreadyLocked(world, pos, player);
                }
                return lockContainer(world, pos, player, hand, itemCountInHand, tile);
            }

            // XP Tool
            if (mainHand.isOf(ModItems.XP_REMOVER.get())) {
                if (mainHand.getOrDefault(ModComponents.XP_REMOVER_MODE.get(), false)) {
                    return containerXpToPlayer(itemCountInHand, world, pos, player, tile);
                }

                return playerXpToContainer(itemCountInHand, world, pos, player, tile);
            }

            // GlassBottle
            if (mainHand.isOf(Items.GLASS_BOTTLE)) {
                return fillGlassBottle(world, pos, player, hand, tile);
            }

            // EP Flask
            if (mainHand.isOf(Items.EXPERIENCE_BOTTLE)) {
                return insertBottleXP(itemCountInHand, world, pos, player, hand, tile);
            }

            // Empty Bucket
            if (mainHand.isOf(Items.BUCKET)) {
                return fillBucketOnContainer(world, pos, player, hand, tile);
            }

            // Experience Bucket
            if (mainHand.isOf(ModItems.XP_BUCKET.get())) {
                return emptyBucketOnContainer(world, pos, player, hand, tile);
            }

            // Mending Item Repair
            if (mainHand.isDamaged() && EnchantmentHelper.getLevel(getMending(world), mainHand) > 0) {
                return repairItem(world, pos, tile, mainHand);
            }
        }

        return ItemActionResult.CONSUME;
    }

    private static RegistryEntry<Enchantment> getMending(World world) {
        return world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).entryOf(Enchantments.MENDING);
    }

    private ItemActionResult repairItem(World world, BlockPos pos, StorageBlockEntity tile, ItemStack mainHand) {
        if (tile.getContainerExperience() > 0) {
            tile.isAuthPlayer = true;
            int xpCostToRepair = mainHand.getDamage() / 2;

            // Enough Xp to repair Item complete
            if (tile.getContainerExperience() >= xpCostToRepair) {
                mainHand.setDamage(0);

                // Not enough xp, calculate new Damage level
            } else {
                int maxDamageWithXp = tile.getContainerExperience() * 2;
                xpCostToRepair = tile.getContainerExperience();
                mainHand.setDamage(mainHand.getDamage() - maxDamageWithXp);
            }

            tile.extractDroplets(xpCostToRepair * XpStorage.MB_PER_XP, false);

            world.playSound(null, pos, SoundEvents.BLOCK_REDSTONE_TORCH_BURNOUT, SoundCategory.BLOCKS, 1f, 1f);
            tile.isAuthPlayer = false;
        }
        return ItemActionResult.SUCCESS;
    }

    private ItemActionResult toggleVacuum(World world, BlockPos pos, StorageBlockEntity tile) {
        tile.toggleVacuum();

        world.playSound(null, pos, SoundEvents.BLOCK_LEVER_CLICK, SoundCategory.BLOCKS, 1f, 1f);
        return ItemActionResult.SUCCESS;
    }

    private ItemActionResult containerIsAlreadyLocked(World world, BlockPos pos, PlayerEntity player) {
        player.sendMessage(Text.translatable("text.storageBlock.isLocked"), true);

        world.playSound(null, pos, SoundEvents.BLOCK_SCULK_SENSOR_CLICKING, SoundCategory.BLOCKS, 1f, 1f);

        return ItemActionResult.SUCCESS;
    }

    private ItemActionResult containerAccessDenied(World world, BlockPos pos, PlayerEntity player) {
        player.sendMessage(Text.translatable("text.storageBlock.denied"), true);

        world.playSound(null, pos, SoundEvents.BLOCK_SCULK_SENSOR_CLICKING, SoundCategory.BLOCKS, 1f, 1f);

        return ItemActionResult.SUCCESS;
    }

    private ItemActionResult emptyBucketOnContainer(World world, BlockPos pos, PlayerEntity player, Hand hand, StorageBlockEntity tile) {
        tile.insertDroplets(XpStorage.BUCKET, false);
        player.getStackInHand(hand).setCount(0);
        player.getInventory().offerOrDrop(new ItemStack(Items.BUCKET));

        world.playSound(null, pos, SoundEvents.ITEM_BUCKET_EMPTY, SoundCategory.BLOCKS, 1f, 1f);

        return ItemActionResult.SUCCESS;
    }

    private ItemActionResult fillBucketOnContainer(World world, BlockPos pos, PlayerEntity player, Hand hand, StorageBlockEntity tile) {
        if (tile.xpDroplets >= XpStorage.BUCKET) {
            tile.isAuthPlayer = true;
            if (tile.extractDroplets(XpStorage.BUCKET, false) == XpStorage.BUCKET) {
                player.getStackInHand(hand).decrement(1);
                player.getInventory().offerOrDrop(new ItemStack(ModItems.XP_BUCKET.get()));

                world.playSound(null, pos, SoundEvents.ITEM_BUCKET_FILL, SoundCategory.BLOCKS, 1f, 1f);
            }
            tile.isAuthPlayer = false;
        }

        return ItemActionResult.SUCCESS;
    }

    private ItemActionResult fillGlassBottle(World world, BlockPos pos, PlayerEntity player, Hand hand, StorageBlockEntity tile) {
        if (tile.xpDroplets >= XpStorage.BOTTLE) {
            tile.isAuthPlayer = true;
            if (tile.extractDroplets(XpStorage.BOTTLE, false) == XpStorage.BOTTLE) {
                ItemStack fullBottle = new ItemStack(Items.EXPERIENCE_BOTTLE);
                fullBottle.setCount(1);

                world.playSound(null, pos, SoundEvents.BLOCK_BREWING_STAND_BREW, SoundCategory.BLOCKS, 0.125f, 1f);

                player.getStackInHand(hand).decrement(1);

                player.getInventory().offerOrDrop(fullBottle);
            }
            tile.isAuthPlayer = false;
        }

        return ItemActionResult.SUCCESS;
    }

    private ItemActionResult insertXpBerries(int itemCount, World world, BlockPos pos, PlayerEntity player, Hand hand, StorageBlockEntity tile) {
        tile.insertDroplets(itemCount * XpStorage.MB_PER_BERRIE, false);
        world.playSound(null, pos, SoundEvents.BLOCK_SWEET_BERRY_BUSH_PICK_BERRIES, SoundCategory.BLOCKS, 1f, 1f);

        player.getStackInHand(hand).setCount(0);

        return ItemActionResult.SUCCESS;
    }

    private ItemActionResult insertSculkBlock(int itemCount, World world, BlockPos pos, PlayerEntity player, Hand hand, StorageBlockEntity tile) {
        tile.insertDroplets(itemCount * XpStorage.MB_PER_XP, false);
        world.playSound(null, pos, SoundEvents.BLOCK_SCULK_BREAK, SoundCategory.BLOCKS, 1f, 1f);

        player.getStackInHand(hand).setCount(0);

        return ItemActionResult.SUCCESS;
    }

    private ItemActionResult insertBottleXP(int itemCount, World world, BlockPos pos, PlayerEntity player, Hand hand, StorageBlockEntity tile) {
        ItemStack emptyBottles = new ItemStack(Items.GLASS_BOTTLE);
        emptyBottles.setCount(itemCount);

        long xpToInsert = XpStorage.BOTTLE * itemCount;

        tile.insertDroplets(xpToInsert, false);
        world.playSound(null, pos, SoundEvents.BLOCK_BREWING_STAND_BREW, SoundCategory.BLOCKS, 1f, 1f);

        player.getStackInHand(hand).setCount(0);

        dropStack(world, pos, player.getHorizontalFacing().getOpposite(), emptyBottles);

        return ItemActionResult.SUCCESS;
    }

    private ItemActionResult containerXpToPlayer(int itemCount, World world, BlockPos pos, PlayerEntity player, StorageBlockEntity tile) {
        if (tile.xpDroplets > 0) {
            for (int i = 0; i < itemCount; i++) {
                tile.isAuthPlayer = true;
                int xpToNextLevel = XpFunctions.exp_to_reach_next_lvl(player.getNextLevelExperience(), player.experienceProgress);
                int storageXP = tile.getContainerExperience();

                if (storageXP == 0) {
                    break;
                }

                if (storageXP >= xpToNextLevel) {
                    tile.extractDroplets(xpToNextLevel * XpStorage.MB_PER_XP, false);
                    player.addExperience(xpToNextLevel);
                } else {
                    tile.isAuthPlayer = true;
                    tile.extractDroplets(tile.xpDroplets, false);
                    player.addExperience(storageXP);
                }
            }

            world.playSound(null, pos, SoundEvents.BLOCK_RESPAWN_ANCHOR_DEPLETE.value(), SoundCategory.BLOCKS, 0.125f, 1f);
        }
        tile.isAuthPlayer = false;
        return ItemActionResult.SUCCESS;
    }

    private ItemActionResult playerXpToContainer(int itemCount, World world, BlockPos pos, PlayerEntity player, StorageBlockEntity tile) {
        if (XpFunctions.get_total_xp(player.experienceLevel, player.getNextLevelExperience(), player.experienceProgress) > 0) {

            int xpToInsert = 0;

            for (int i = 0; i < itemCount; i++) {
                int totalPlayerXp = XpFunctions.get_total_xp(player.experienceLevel, player.getNextLevelExperience(), player.experienceProgress);
                int xpExchange = XpFunctions.xp_value_from_bar(player.getNextLevelExperience(), player.experienceProgress);
                if (xpExchange == 0) {
                    xpExchange = XpFunctions.getToNextLowerExperienceLevel(player.experienceLevel);
                    player.experienceProgress = 0f;
                }

                if (totalPlayerXp >= xpExchange) {
                    player.addExperience(-xpExchange);
                    xpToInsert += xpExchange;
                } else {
                    player.addExperience(-totalPlayerXp);
                    xpToInsert += totalPlayerXp;
                }
            }

            tile.insertDroplets((long) xpToInsert * XpStorage.MB_PER_XP, false);

            world.playSound(null, pos, SoundEvents.BLOCK_RESPAWN_ANCHOR_CHARGE, SoundCategory.BLOCKS, 0.125f, 1f);
        }
        return ItemActionResult.SUCCESS;
    }

    private ItemActionResult unlockContainer(World world, BlockPos pos, PlayerEntity player, Hand hand, boolean isSurvival, int itemCountInHand, StorageBlockEntity tile) {
        tile.setUuidAndNameTo();

        player.sendMessage(Text.translatable("text.storageBlock.isOpen"), true);
        world.playSound(null, pos, SoundEvents.BLOCK_SMITHING_TABLE_USE, SoundCategory.BLOCKS, 1f, 1f);

        if (isSurvival) {
            player.getStackInHand(hand).setCount(itemCountInHand > 1 ? itemCountInHand - 1 : 0);
        }
        return ItemActionResult.SUCCESS;
    }

    private ItemActionResult lockContainer(World world, BlockPos pos, PlayerEntity player, Hand hand, int itemCountInHand, StorageBlockEntity tile) {
        tile.setUuidAndNameTo(player.getUuid(), player.getName());

        player.sendMessage(Text.translatable("text.storageBlock.locked"), true);
        world.playSound(null, pos, SoundEvents.BLOCK_SMITHING_TABLE_USE, SoundCategory.BLOCKS, 1f, 1f);

        player.getStackInHand(hand).setCount(itemCountInHand > 1 ? itemCountInHand - 1 : 0);

        return ItemActionResult.SUCCESS;
    }

    private ItemActionResult displayContainerInfo(World world, BlockPos pos, PlayerEntity player, StorageBlockEntity tile) {
        int totalXp = XpFunctions.get_total_xp(player.experienceLevel, player.getNextLevelExperience(), player.experienceProgress);
        UUID noUUid = Util.NIL_UUID;

        if (!tile.player_uuid.equals(noUUid)) {
            player.sendMessage(Text.translatable("item.tooltip.owner", tile.playerName.getString()), false);
            player.sendMessage(Text.literal("UUid: " + tile.player_uuid), false);
        } else {
            player.sendMessage(Text.translatable("item.debug_info.xp.container_no_owner"), false);
        }
        String xp = String.format(Locale.GERMAN, "%,d", tile.getContainerExperience());
        String playerXp = String.format(Locale.GERMAN, "%,d", totalXp);
        player.sendMessage(Text.translatable("item.debug_info.xp.container_info", xp, Integer.MAX_VALUE), false);
        player.sendMessage(Text.translatable("item.debug_info.xp.container_fill", tile.getContainerFillPercentage()), false);
        player.sendMessage(Text.translatable("item.debug_info.xp.player_info", playerXp), false);

        if (tile.vacuum) {
            player.sendMessage(Text.translatable("text.storageBlock.vacuum"), false);
        }

        world.playSound(null, pos, SoundEvents.ITEM_BOOK_PUT, SoundCategory.BLOCKS, 0.5f, 1f);

        return ItemActionResult.SUCCESS;
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new StorageBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return validateTicker(type, ModBlocks.STORAGE_BLOCK_ENTITY.get(), StorageBlockEntity::tick);
    }
}
