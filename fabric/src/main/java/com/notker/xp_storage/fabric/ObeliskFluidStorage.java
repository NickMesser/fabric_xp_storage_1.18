package com.notker.xp_storage.fabric;

import com.notker.xp_storage.blocks.StorageBlockEntity;
import com.notker.xp_storage.regestry.ModFluids;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;

/**
 * Fabric transfer api view over the block entity's xp tank.
 * Mirrors the old SingleVariantStorage behavior including the lock check.
 */
public class ObeliskFluidStorage extends SnapshotParticipant<Long> implements SingleSlotStorage<FluidVariant> {

    private final StorageBlockEntity be;

    public ObeliskFluidStorage(StorageBlockEntity be) {
        this.be = be;
    }

    @Override
    public long insert(FluidVariant insertedVariant, long maxAmount, TransactionContext transaction) {
        StoragePreconditions.notBlankNotNegative(insertedVariant, maxAmount);
        if (!ModFluids.isXpLikeFluid(insertedVariant.getFluid())) {
            return 0;
        }

        long inserted = Math.min(maxAmount, be.getCapacity() - be.xpDroplets);
        if (inserted > 0) {
            updateSnapshots(transaction);
            be.xpDroplets += inserted;
        }
        return inserted;
    }

    @Override
    public long extract(FluidVariant extractedVariant, long maxAmount, TransactionContext transaction) {
        StoragePreconditions.notBlankNotNegative(extractedVariant, maxAmount);
        if (!be.canExtract() || !ModFluids.isXpLikeFluid(extractedVariant.getFluid())) {
            return 0;
        }

        long extracted = Math.min(maxAmount, be.xpDroplets);
        if (extracted > 0) {
            updateSnapshots(transaction);
            be.xpDroplets -= extracted;
        }
        return extracted;
    }

    @Override
    public boolean isResourceBlank() {
        return be.xpDroplets == 0;
    }

    @Override
    public FluidVariant getResource() {
        return be.xpDroplets == 0 ? FluidVariant.blank() : FluidVariant.of(ModFluids.LIQUID_XP.get());
    }

    @Override
    public long getAmount() {
        return be.xpDroplets;
    }

    @Override
    public long getCapacity() {
        return be.getCapacity();
    }

    @Override
    protected Long createSnapshot() {
        return be.xpDroplets;
    }

    @Override
    protected void readSnapshot(Long snapshot) {
        be.xpDroplets = snapshot;
    }

    @Override
    protected void onFinalCommit() {
        be.onContentsChanged();
    }
}
