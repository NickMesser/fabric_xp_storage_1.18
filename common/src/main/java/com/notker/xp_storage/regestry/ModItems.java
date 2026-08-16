package com.notker.xp_storage.regestry;

import com.notker.xp_storage.XpStorage;
import com.notker.xp_storage.items.*;
import dev.architectury.core.item.ArchitecturyBucketItem;
import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.item.AliasedBlockItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.Rarity;

public class ModItems {

    public static final DeferredRegister<ItemGroup> TABS = DeferredRegister.create(XpStorage.MOD_ID, RegistryKeys.ITEM_GROUP);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(XpStorage.MOD_ID, RegistryKeys.ITEM);

    public static final RegistrySupplier<ItemGroup> XP_TAB = TABS.register("general", () ->
            CreativeTabRegistry.create(Text.translatable("block.xps.block_xp_obelisk"),
                    () -> new ItemStack(ModItems.BLOCK_XP_OBELISK.get())));

    // Registration order == creative tab order (mirrors the old fabric tab)
    public static final RegistrySupplier<StorageBlockItem> BLOCK_XP_OBELISK = ITEMS.register("block_xp_obelisk",
            () -> new StorageBlockItem(ModBlocks.BLOCK_XP_OBELISK.get(), new Item.Settings().maxCount(16).rarity(Rarity.RARE).arch$tab(XP_TAB)));

    public static final RegistrySupplier<Xp_Berries> XP_BERRIES = ITEMS.register("xp_berries",
            () -> new Xp_Berries(new Item.Settings().arch$tab(XP_TAB)
                    .food(new FoodComponent.Builder().nutrition(2).saturationModifier(1f).snack().alwaysEdible().build())));

    public static final RegistrySupplier<Item> XP_ROD = ITEMS.register("xp_rod",
            () -> new Item(new Item.Settings().arch$tab(XP_TAB)));

    public static final RegistrySupplier<Item> SOUL_COPPER_BLEND = ITEMS.register("soul_copper_blend",
            () -> new Item(new Item.Settings().arch$tab(XP_TAB)));

    public static final RegistrySupplier<Item> SOUL_COPPER_INGOT = ITEMS.register("soul_copper_ingot",
            () -> new Item(new Item.Settings().arch$tab(XP_TAB)));

    public static final RegistrySupplier<Item> SOUL_COPPER_NUGGET = ITEMS.register("soul_copper_nugget",
            () -> new Item(new Item.Settings().arch$tab(XP_TAB)));

    public static final RegistrySupplier<Xp_removerItem> XP_REMOVER = ITEMS.register("xp_remover",
            () -> new Xp_removerItem(new Item.Settings().arch$tab(XP_TAB)));

    public static final RegistrySupplier<StorageItem> INSPECTOR = ITEMS.register("inspector",
            () -> new StorageItem(new Item.Settings().maxCount(1).rarity(Rarity.EPIC).arch$tab(XP_TAB)));

    public static final RegistrySupplier<StorageItem> LOCK = ITEMS.register("lock",
            () -> new StorageItem(new Item.Settings().maxCount(16).rarity(Rarity.UNCOMMON).arch$tab(XP_TAB)));

    public static final RegistrySupplier<Xp_dust> XP_DUST = ITEMS.register("xp_dust",
            () -> new Xp_dust(new Item.Settings().arch$tab(XP_TAB)));

    public static final RegistrySupplier<StorageItem> KEY = ITEMS.register("key",
            () -> new StorageItem(new Item.Settings().maxCount(16).rarity(Rarity.UNCOMMON).arch$tab(XP_TAB)));

    public static final RegistrySupplier<Item> HANDBOOK = ITEMS.register("handbook",
            () -> new HandBookItem(new Item.Settings().arch$tab(XP_TAB)));

    public static final RegistrySupplier<BlockItem> BLOCK_SOUL_COPPER = ITEMS.register("block_soul_copper",
            () -> new BlockItem(ModBlocks.BLOCK_SOUL_COPPER.get(), new Item.Settings().maxCount(64).arch$tab(XP_TAB)));

    public static final RegistrySupplier<Item> XP_BERRIES_SEEDS = ITEMS.register("xp_berries_seeds",
            () -> new AliasedBlockItem(ModBlocks.XP_BERRIE_BUSH_BLOCK.get(), new Item.Settings().rarity(Rarity.UNCOMMON).arch$tab(XP_TAB)));

    public static final RegistrySupplier<Item> XP_BUCKET = ITEMS.register("xp_bucket",
            () -> new ArchitecturyBucketItem(ModFluids.LIQUID_XP, new Item.Settings()
                    .recipeRemainder(Items.BUCKET)
                    .maxCount(1)
                    .arch$tab(XP_TAB)));

    public static void register() {
        TABS.register();
        ITEMS.register();
    }
}
