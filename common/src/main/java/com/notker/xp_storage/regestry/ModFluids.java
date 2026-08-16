package com.notker.xp_storage.regestry;

import com.notker.xp_storage.XpStorage;
import dev.architectury.core.block.ArchitecturyLiquidBlock;
import dev.architectury.core.fluid.ArchitecturyFlowingFluid;
import dev.architectury.core.fluid.ArchitecturyFluidAttributes;
import dev.architectury.core.fluid.SimpleArchitecturyFluidAttributes;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.fluid.FlowableFluid;
import net.minecraft.fluid.Fluid;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public class ModFluids {

    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(XpStorage.MOD_ID, RegistryKeys.FLUID);
    public static final DeferredRegister<Block> FLUID_BLOCKS = DeferredRegister.create(XpStorage.MOD_ID, RegistryKeys.BLOCK);

    public static final ArchitecturyFluidAttributes XP_FLUID_ATTRIBUTES = SimpleArchitecturyFluidAttributes
            .ofSupplier(() -> ModFluids.LIQUID_XP_FLOWING, () -> ModFluids.LIQUID_XP)
            .convertToSource(false)
            .slopeFindDistance(3)
            .dropOff(2)
            .tickDelay(15)
            .explosionResistance(100f)
            .luminosity(10)
            .color(0xFFCCFF00)
            .sourceTexture(Identifier.of(XpStorage.MOD_ID, "block/xp_still"))
            .flowingTexture(Identifier.of(XpStorage.MOD_ID, "block/xp_flow"))
            .blockSupplier(() -> ModFluids.XP_FLUID)
            .bucketItemSupplier(() -> ModItems.XP_BUCKET);

    // Ids kept from the fabric-only versions for world/inventory compat
    public static final RegistrySupplier<FlowableFluid> LIQUID_XP =
            FLUIDS.register("xp_fluid", () -> new ArchitecturyFlowingFluid.Source(XP_FLUID_ATTRIBUTES));
    public static final RegistrySupplier<FlowableFluid> LIQUID_XP_FLOWING =
            FLUIDS.register("flowing_xp", () -> new ArchitecturyFlowingFluid.Flowing(XP_FLUID_ATTRIBUTES));

    public static final RegistrySupplier<ArchitecturyLiquidBlock> XP_FLUID =
            FLUID_BLOCKS.register("xp_fluid", () -> new ArchitecturyLiquidBlock(LIQUID_XP, AbstractBlock.Settings.create()
                    .liquid()
                    .noCollision()
                    .replaceable()
                    .dropsNothing()
                    .pistonBehavior(PistonBehavior.DESTROY)
                    .luminance(state -> 10)));

    public static void register() {
        FLUIDS.register();
        FLUID_BLOCKS.register();
    }

    /** Cross-mod friendly check kept from the fabric version: accept anything that looks like liquid xp. */
    public static boolean isXpLikeFluid(Fluid fluid) {
        if (fluid == LIQUID_XP.get() || fluid == LIQUID_XP_FLOWING.get()) {
            return true;
        }
        Identifier id = Registries.FLUID.getId(fluid);
        return id.getPath().contains("liquid_xp") || id.getPath().contains("xp_fluid");
    }
}
