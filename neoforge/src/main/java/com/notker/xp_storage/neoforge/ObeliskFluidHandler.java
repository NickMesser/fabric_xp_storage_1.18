package com.notker.xp_storage.neoforge;

import com.notker.xp_storage.blocks.StorageBlockEntity;
import com.notker.xp_storage.regestry.ModFluids;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * NeoForge fluid capability view over the block entity's xp tank, on the 26.1
 * transactional ResourceHandler model. NeoForge works in millibuckets (1000 per
 * bucket) while the tank stores droplets (81000 per bucket), so amounts convert
 * with a factor of 81 and are floored to whole millibuckets so nothing is lost.
 */
public class ObeliskFluidHandler extends SnapshotJournal<Long> implements ResourceHandler<FluidResource> {

    private static final long DROPLETS_PER_MB = 81L;

    private final StorageBlockEntity be;

    public ObeliskFluidHandler(StorageBlockEntity be) {
        this.be = be;
    }

    @Override
    public int size() {
        return 1;
    }

    @Override
    public FluidResource getResource(int index) {
        return be.xpDroplets <= 0 ? FluidResource.EMPTY : FluidResource.of(ModFluids.LIQUID_XP.get());
    }

    @Override
    public long getAmountAsLong(int index) {
        return be.xpDroplets / DROPLETS_PER_MB;
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource) {
        return be.getCapacity() / DROPLETS_PER_MB;
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        return !resource.isEmpty() && ModFluids.isXpLikeFluid(resource.getFluid());
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
        if (amount <= 0 || !isValid(index, resource)) {
            return 0;
        }
        long free = be.getCapacity() - be.xpDroplets;
        long wanted = Math.min((long) amount * DROPLETS_PER_MB, free);
        long exact = (wanted / DROPLETS_PER_MB) * DROPLETS_PER_MB;
        if (exact <= 0) {
            return 0;
        }
        updateSnapshots(transaction);
        be.xpDroplets += exact;
        return (int) (exact / DROPLETS_PER_MB);
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
        if (amount <= 0 || !isValid(index, resource) || !be.canExtract()) {
            return 0;
        }
        long wanted = Math.min((long) amount * DROPLETS_PER_MB, be.xpDroplets);
        long exact = (wanted / DROPLETS_PER_MB) * DROPLETS_PER_MB;
        if (exact <= 0) {
            return 0;
        }
        updateSnapshots(transaction);
        be.xpDroplets -= exact;
        return (int) (exact / DROPLETS_PER_MB);
    }

    @Override
    protected Long createSnapshot() {
        return be.xpDroplets;
    }

    @Override
    protected void revertToSnapshot(Long snapshot) {
        be.xpDroplets = snapshot;
    }

    @Override
    protected void onRootCommit(Long initialSnapshot) {
        be.onContentsChanged();
    }
}
