package com.notker.xp_storage.blocks;

import com.notker.xp_storage.XpStorage;
import com.notker.xp_storage.regestry.ModBlocks;
import net.minecraft.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

import static com.notker.xp_storage.blocks.StorageBlock.CHARGED;

public class StorageBlockEntity extends BlockEntity {

    public static final long CAPACITY = XpStorage.BUCKET * Integer.MAX_VALUE;

    public UUID player_uuid = Util.NIL_UUID;
    public Component playerName = Component.empty();
    public boolean vacuum = false;
    public boolean isAuthPlayer = false;

    /** Stored xp as fluid units (droplets, 810 per xp point). Loader specific fluid handlers wrap this. */
    public long xpDroplets = 0;

    public StorageBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.STORAGE_BLOCK_ENTITY.get(), pos, state);
    }

    // --- xp tank, used by the block interactions and the per loader fluid adapters ---

    public long getCapacity() {
        return CAPACITY;
    }

    /** @return the amount actually inserted */
    public long insertDroplets(long maxAmount, boolean simulate) {
        if (maxAmount <= 0) {
            return 0;
        }
        long inserted = Math.min(maxAmount, CAPACITY - xpDroplets);
        if (inserted > 0 && !simulate) {
            xpDroplets += inserted;
            onContentsChanged();
        }
        return inserted;
    }

    /** @return the amount actually extracted, honoring the lock */
    public long extractDroplets(long maxAmount, boolean simulate) {
        if (maxAmount <= 0 || !canExtract()) {
            return 0;
        }
        long extracted = Math.min(maxAmount, xpDroplets);
        if (extracted > 0 && !simulate) {
            xpDroplets -= extracted;
            onContentsChanged();
        }
        return extracted;
    }

    /** Extraction is blocked for everyone but the owner while locked. */
    public boolean canExtract() {
        return player_uuid.equals(Util.NIL_UUID) || isAuthPlayer;
    }

    public void onContentsChanged() {
        if (level != null && !level.isClientSide()) {
            BlockState state = getBlockState();
            boolean charged = xpDroplets != 0;
            if (state.hasProperty(CHARGED) && state.getValue(CHARGED) != charged) {
                level.setBlock(worldPosition, state.setValue(CHARGED, charged), Block.UPDATE_ALL);
            }
        }
        isAuthPlayer = false;
        setChanged();
        sync();
    }

    // Ask the server to resend this block entity to clients (getUpdatePacket path).
    // Keeps the hovering xp text in sync. Never call this from saveAdditional!
    public void sync() {
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    public void setUuidAndNameTo() {
        setUuidAndNameTo(Util.NIL_UUID, Component.empty());
    }

    public void setUuidAndNameTo(UUID id, Component name) {
        this.player_uuid = id;
        this.playerName = name;
        this.setChanged();
        this.sync();
    }

    public String getContainerFillPercentage() {
        float container_progress = (float) ((100.0 / CAPACITY) * this.xpDroplets);
        return String.format(java.util.Locale.US, "%.7f", container_progress) + "%";
    }

    public int getContainerExperience() {
        return (int) (this.xpDroplets / XpStorage.MB_PER_XP);
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.putLong("amount", this.xpDroplets);
        out.store("player_uuid", UUIDUtil.CODEC, this.player_uuid);
        out.putString("playerName", this.playerName.getString());
        out.putBoolean("vacuum", this.vacuum);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        if (input.getInt("containerExperience").isPresent()) {
            // pre 0.4 worlds stored plain xp
            this.xpDroplets = (long) input.getIntOr("containerExperience", 0) * XpStorage.MB_PER_XP;
        } else {
            this.xpDroplets = input.getLongOr("amount", 0);
        }

        this.player_uuid = input.read("player_uuid", UUIDUtil.CODEC).orElse(Util.NIL_UUID);
        this.playerName = Component.literal(input.getStringOr("playerName", ""));
        this.vacuum = input.getBooleanOr("vacuum", false);
    }

    /** Data attached to the dropped item so the obelisk keeps its content. */
    public TagValueOutput buildItemData() {
        TagValueOutput out = TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING);
        out.store("player_uuid", UUIDUtil.CODEC, this.player_uuid);
        out.putString("playerName", this.playerName.getString());
        out.putLong("amount", this.xpDroplets);
        out.putBoolean("vacuum", this.vacuum);
        return out;
    }

    public void toggleVacuum() {
        this.vacuum = !this.vacuum;
        this.setChanged();
        this.sync();
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, StorageBlockEntity sbe) {
        if (sbe.vacuum && level != null) {

            Vec3 center = new Vec3(pos.getX(), pos.getY() + 2.5D, pos.getZ());
            List<ExperienceOrb> validEntitys = level.getEntitiesOfClass(ExperienceOrb.class, AABB.ofSize(center, 9D, 5D, 9D), EntitySelector.ENTITY_STILL_ALIVE);

            validEntitys.forEach(experienceOrb -> {
                int xp = experienceOrb.getValue();
                if (xp > 0) {
                    sbe.insertDroplets((long) xp * XpStorage.MB_PER_XP, false);
                }
                experienceOrb.discard();
            });
        }
    }
}
