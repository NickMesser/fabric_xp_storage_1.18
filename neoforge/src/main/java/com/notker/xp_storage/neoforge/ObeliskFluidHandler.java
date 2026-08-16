package com.notker.xp_storage.neoforge;

import com.notker.xp_storage.blocks.StorageBlockEntity;
import com.notker.xp_storage.regestry.ModFluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.NotNull;

/**
 * NeoForge fluid capability view over the block entity's xp tank.
 * NeoForge works in millibuckets (1000 per bucket) while the tank stores
 * droplets (81000 per bucket), so amounts convert with a factor of 81 and
 * are floored to whole millibuckets so nothing is silently lost.
 */
public class ObeliskFluidHandler implements IFluidHandler {

    private static final long DROPLETS_PER_MB = 81L;

    private final StorageBlockEntity be;

    public ObeliskFluidHandler(StorageBlockEntity be) {
        this.be = be;
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public @NotNull FluidStack getFluidInTank(int tank) {
        int mb = (int) Math.min(be.xpDroplets / DROPLETS_PER_MB, Integer.MAX_VALUE);
        return mb <= 0 ? FluidStack.EMPTY : new FluidStack(ModFluids.LIQUID_XP.get(), mb);
    }

    @Override
    public int getTankCapacity(int tank) {
        return (int) Math.min(be.getCapacity() / DROPLETS_PER_MB, Integer.MAX_VALUE);
    }

    @Override
    public boolean isFluidValid(int tank, @NotNull FluidStack stack) {
        return ModFluids.isXpLikeFluid(stack.getFluid());
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (resource.isEmpty() || !isFluidValid(0, resource)) {
            return 0;
        }
        long free = be.getCapacity() - be.xpDroplets;
        long wanted = Math.min((long) resource.getAmount() * DROPLETS_PER_MB, free);
        long exact = (wanted / DROPLETS_PER_MB) * DROPLETS_PER_MB;
        long inserted = be.insertDroplets(exact, action.simulate());
        return (int) (inserted / DROPLETS_PER_MB);
    }

    @Override
    public @NotNull FluidStack drain(FluidStack resource, FluidAction action) {
        if (resource.isEmpty() || !isFluidValid(0, resource)) {
            return FluidStack.EMPTY;
        }
        return drain(resource.getAmount(), action);
    }

    @Override
    public @NotNull FluidStack drain(int maxDrain, FluidAction action) {
        long wanted = Math.min((long) maxDrain * DROPLETS_PER_MB, be.xpDroplets);
        long exact = (wanted / DROPLETS_PER_MB) * DROPLETS_PER_MB;
        long extracted = be.extractDroplets(exact, action.simulate());
        int mb = (int) (extracted / DROPLETS_PER_MB);
        return mb <= 0 ? FluidStack.EMPTY : new FluidStack(ModFluids.LIQUID_XP.get(), mb);
    }
}
