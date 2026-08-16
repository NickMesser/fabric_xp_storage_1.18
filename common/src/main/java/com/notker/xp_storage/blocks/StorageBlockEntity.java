package com.notker.xp_storage.blocks;

import com.notker.xp_storage.XpStorage;
import com.notker.xp_storage.regestry.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

import static com.notker.xp_storage.blocks.StorageBlock.CHARGED;

public class StorageBlockEntity extends BlockEntity {

    public static final long CAPACITY = XpStorage.BUCKET * Integer.MAX_VALUE;

    public UUID player_uuid = Util.NIL_UUID;
    public Text playerName = Text.of("");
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
        if (world != null && !world.isClient) {
            BlockState state = getCachedState();
            boolean charged = xpDroplets != 0;
            if (state.contains(CHARGED) && state.get(CHARGED) != charged) {
                world.setBlockState(pos, state.with(CHARGED, charged));
            }
        }
        isAuthPlayer = false;
        markDirty();
        sync();
    }

    // Ask the server to resend this block entity to clients (flushUpdates -> toUpdatePacket).
    // Keeps the hovering xp text in sync. Never call this from writeNbt!
    public void sync() {
        if (world != null && !world.isClient) {
            world.updateListeners(pos, getCachedState(), getCachedState(), Block.NOTIFY_LISTENERS);
        }
    }

    public void setUuidAndNameTo() {
        setUuidAndNameTo(Util.NIL_UUID, Text.of(""));
    }

    public void setUuidAndNameTo(UUID id, Text name) {
        this.player_uuid = id;
        this.playerName = name;
        this.markDirty();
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
    public void writeNbt(NbtCompound tag, RegistryWrapper.WrapperLookup registries) {
        super.writeNbt(tag, registries);
        tag.putLong("amount", this.xpDroplets);
        tag.putUuid("player_uuid", this.player_uuid);
        tag.putString("playerName", this.playerName.getString());
        tag.putBoolean("vacuum", this.vacuum);
    }

    @Override
    public void readNbt(NbtCompound tag, RegistryWrapper.WrapperLookup registries) {
        super.readNbt(tag, registries);
        if (tag.contains("containerExperience")) {
            // pre 0.4 worlds stored plain xp
            this.xpDroplets = (long) tag.getInt("containerExperience") * XpStorage.MB_PER_XP;
        } else {
            this.xpDroplets = tag.getLong("amount");
        }

        if (tag.containsUuid("player_uuid")) {
            this.player_uuid = tag.getUuid("player_uuid");
        }
        this.playerName = Text.of(tag.getString("playerName"));
        this.vacuum = tag.getBoolean("vacuum");
    }

    /** Nbt attached to the dropped item so the obelisk keeps its content. */
    public NbtCompound getNbtData() {
        NbtCompound stackTag = new NbtCompound();
        stackTag.putUuid("player_uuid", this.player_uuid);
        stackTag.putString("playerName", this.playerName.getString());
        stackTag.putLong("amount", this.xpDroplets);
        stackTag.putBoolean("vacuum", this.vacuum);
        return stackTag;
    }

    public void toggleVacuum() {
        this.vacuum = !this.vacuum;
        this.markDirty();
        this.sync();
    }

    @Nullable
    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    @Override
    public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup registries) {
        return this.createNbt(registries);
    }

    public static void tick(World world, BlockPos pos, BlockState state, StorageBlockEntity sbe) {
        if (sbe.vacuum && world != null) {

            Vec3d center = new Vec3d(pos.getX(), pos.getY() + 2.5D, pos.getZ());
            List<ExperienceOrbEntity> validEntitys = world.getEntitiesByClass(ExperienceOrbEntity.class, Box.of(center, 9D, 5D, 9D), EntityPredicates.VALID_ENTITY);

            validEntitys.forEach(experienceOrbEntity -> {
                int xp = experienceOrbEntity.getExperienceAmount();
                if (xp > 0) {
                    sbe.insertDroplets((long) xp * XpStorage.MB_PER_XP, false);
                }
                experienceOrbEntity.discard();
            });
        }
    }
}
