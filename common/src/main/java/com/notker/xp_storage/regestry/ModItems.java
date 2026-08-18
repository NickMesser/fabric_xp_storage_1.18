package com.notker.xp_storage.regestry;

import com.notker.xp_storage.XpStorage;
import com.notker.xp_storage.items.*;
import dev.architectury.core.item.ArchitecturyBucketItem;
import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;

import java.util.function.Function;

public class ModItems {

    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(XpStorage.MOD_ID, Registries.CREATIVE_MODE_TAB);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(XpStorage.MOD_ID, Registries.ITEM);

    public static final RegistrySupplier<CreativeModeTab> XP_TAB = TABS.register("general", () ->
            CreativeTabRegistry.create(Component.translatable("block.xps.block_xp_obelisk"),
                    () -> new ItemStack(ModItems.BLOCK_XP_OBELISK.get())));

    // 26.x: item properties must carry their registry id
    private static <T extends Item> RegistrySupplier<T> registerItem(String name, Function<Item.Properties, T> factory) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(XpStorage.MOD_ID, name));
        return ITEMS.register(name, () -> factory.apply(new Item.Properties().setId(key).arch$tab(XP_TAB)));
    }

    // Registration order == creative tab order (mirrors the old fabric tab)
    public static final RegistrySupplier<StorageBlockItem> BLOCK_XP_OBELISK = registerItem("block_xp_obelisk",
            props -> new StorageBlockItem(ModBlocks.BLOCK_XP_OBELISK.get(), props.stacksTo(16).rarity(Rarity.RARE).useBlockDescriptionPrefix()));

    public static final RegistrySupplier<Xp_Berries> XP_BERRIES = registerItem("xp_berries",
            props -> new Xp_Berries(props
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
                    .food(new FoodProperties.Builder().nutrition(2).saturationModifier(1f).alwaysEdible().build())));

    public static final RegistrySupplier<Item> XP_ROD = registerItem("xp_rod", Item::new);

    public static final RegistrySupplier<Item> SOUL_COPPER_BLEND = registerItem("soul_copper_blend", Item::new);

    public static final RegistrySupplier<Item> SOUL_COPPER_INGOT = registerItem("soul_copper_ingot", Item::new);

    public static final RegistrySupplier<Item> SOUL_COPPER_NUGGET = registerItem("soul_copper_nugget", Item::new);

    public static final RegistrySupplier<Xp_removerItem> XP_REMOVER = registerItem("xp_remover", Xp_removerItem::new);

    public static final RegistrySupplier<StorageItem> INSPECTOR = registerItem("inspector",
            props -> new StorageItem(props.stacksTo(1).rarity(Rarity.EPIC)));

    public static final RegistrySupplier<StorageItem> LOCK = registerItem("lock",
            props -> new StorageItem(props.stacksTo(16).rarity(Rarity.UNCOMMON)));

    public static final RegistrySupplier<Item> XP_DUST = registerItem("xp_dust",
            props -> new Item(props.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)));

    public static final RegistrySupplier<StorageItem> KEY = registerItem("key",
            props -> new StorageItem(props.stacksTo(16).rarity(Rarity.UNCOMMON)));

    public static final RegistrySupplier<Item> HANDBOOK = registerItem("handbook",
            props -> new HandBookItem(props.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)));

    public static final RegistrySupplier<BlockItem> BLOCK_SOUL_COPPER = registerItem("block_soul_copper",
            props -> new BlockItem(ModBlocks.BLOCK_SOUL_COPPER.get(), props.stacksTo(64).useBlockDescriptionPrefix()));

    public static final RegistrySupplier<Item> XP_BERRIES_SEEDS = registerItem("xp_berries_seeds",
            // plain BlockItem without the block description prefix = the old ItemNameBlockItem behavior
            props -> new BlockItem(ModBlocks.XP_BERRIE_BUSH_BLOCK.get(), props.rarity(Rarity.UNCOMMON)));

    public static final RegistrySupplier<Item> XP_BUCKET = registerItem("xp_bucket",
            props -> new ArchitecturyBucketItem(ModFluids.LIQUID_XP, props
                    .craftRemainder(Items.BUCKET)
                    .stacksTo(1)));

    public static void register() {
        TABS.register();
        ITEMS.register();
    }
}
