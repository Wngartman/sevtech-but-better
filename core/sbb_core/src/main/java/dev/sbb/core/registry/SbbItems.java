package dev.sbb.core.registry;

import dev.sbb.core.SbbCore;
import dev.sbb.core.item.BedrollItem;
import dev.sbb.core.item.CarcassItem;
import dev.sbb.core.item.FieldJournalItem;
import dev.sbb.core.item.FirestarterItem;
import dev.sbb.core.item.FiredVesselItem;
import dev.sbb.core.item.HandstoneItem;
import dev.sbb.core.item.KnappingStoneItem;
import dev.sbb.core.item.MilestoneCraftItem;
import dev.sbb.core.item.PrimitiveAxeItem;
import dev.sbb.core.item.StoneHammerItem;
import dev.sbb.core.item.WildRootsItem;
import dev.sbb.core.state.Milestone;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class SbbItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SbbCore.MOD_ID);

    public static final DeferredItem<Item> LOOSE_STONE = simple("loose_stone");
    public static final DeferredItem<Item> LOOSE_FLINT = ITEMS.register("loose_flint", () -> new KnappingStoneItem(new Item.Properties()));
    public static final DeferredItem<Item> PLANT_FIBER = simple("plant_fiber");
    public static final DeferredItem<Item> CORDAGE = ITEMS.register("cordage",
            () -> new MilestoneCraftItem(new Item.Properties(), Milestone.TWIST_AND_BIND));
    public static final DeferredItem<Item> SHARP_FLAKE = simple("sharp_flake");
    public static final DeferredItem<Item> WOOD_BILLET = simple("wood_billet");
    public static final DeferredItem<Item> BARK = simple("bark");
    public static final DeferredItem<Item> FIREWOOD = simple("firewood");
    public static final DeferredItem<FirestarterItem> FIRESTARTER = ITEMS.register("firestarter",
            () -> new FirestarterItem(new Item.Properties().durability(32)));
    public static final DeferredItem<Item> HAFTED_KNIFE = ITEMS.register("hafted_knife",
            () -> new MilestoneCraftItem(new Item.Properties().durability(48), Milestone.PRIMITIVE_KNIFE));
    public static final DeferredItem<Item> PRIMITIVE_AXE = ITEMS.register("primitive_axe",
            () -> new PrimitiveAxeItem(new Item.Properties().durability(64)));
    public static final DeferredItem<StoneHammerItem> STONE_HAMMER = ITEMS.register("stone_hammer",
            () -> new StoneHammerItem(new Item.Properties().durability(96)));
    public static final DeferredItem<Item> STONE_ADZE = ITEMS.register("stone_adze",
            () -> new MilestoneCraftItem(new Item.Properties().durability(96), Milestone.STONE_TOOLS));
    public static final DeferredItem<HandstoneItem> HANDSTONE = ITEMS.register("handstone",
            () -> new HandstoneItem(new Item.Properties().durability(128)));
    public static final DeferredItem<CarcassItem> CARCASS = ITEMS.register("carcass", () -> new CarcassItem(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> RAW_CUT_MEAT = ITEMS.registerSimpleItem("raw_cut_meat",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.1F).build()));
    public static final DeferredItem<Item> COOKED_MEAT = ITEMS.registerSimpleItem("cooked_meat",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).build()));
    public static final DeferredItem<Item> PREPARED_FISH = ITEMS.registerSimpleItem("prepared_fish",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.5F).build()));
    public static final DeferredItem<WildRootsItem> WILD_ROOTS = ITEMS.register("wild_roots",
            () -> new WildRootsItem(new Item.Properties().food(
                    new FoodProperties.Builder().nutrition(2).saturationModifier(0.2F).build())));
    public static final DeferredItem<Item> PREPARED_ROOTS = ITEMS.registerSimpleItem("prepared_roots",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.45F).build()));
    public static final DeferredItem<Item> ROASTED_ROOTS = ITEMS.registerSimpleItem("roasted_roots",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).build()));
    public static final DeferredItem<Item> DRIED_MEAT = ITEMS.registerSimpleItem("dried_meat",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.55F).build()));
    public static final DeferredItem<Item> TREATED_HIDE = simple("treated_hide");
    public static final DeferredItem<BedrollItem> BEDROLL = ITEMS.register("bedroll", () -> new BedrollItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<FieldJournalItem> FIELD_JOURNAL = ITEMS.register("field_journal", () -> new FieldJournalItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> UNFIRED_VESSEL = ITEMS.register("unfired_vessel",
            () -> new MilestoneCraftItem(new Item.Properties(), Milestone.UNFIRED_VESSEL));
    public static final DeferredItem<FiredVesselItem> FIRED_VESSEL = ITEMS.register("fired_vessel",
            () -> new FiredVesselItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> UNFIRED_CRUCIBLE = simple("unfired_crucible");
    public static final DeferredItem<Item> FIRED_CRUCIBLE = simple("fired_crucible");
    public static final DeferredItem<Item> UNFIRED_MOLD = simple("unfired_mold");
    public static final DeferredItem<Item> CASTING_MOLD = simple("casting_mold");
    public static final DeferredItem<Item> COPPER_SAMPLE = simple("copper_sample");
    public static final DeferredItem<Item> PREPARED_COPPER = simple("prepared_copper");
    public static final DeferredItem<Item> COPPER_BEAD = simple("copper_bead");

    public static final DeferredItem<BlockItem> PIT_KILN = ITEMS.register("pit_kiln",
            () -> new BlockItem(SbbBlocks.PIT_KILN.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> FISH_TRAP = ITEMS.register("fish_trap",
            () -> new BlockItem(SbbBlocks.FISH_TRAP.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> WOVEN_BASKET = ITEMS.register("woven_basket",
            () -> new BlockItem(SbbBlocks.WOVEN_BASKET.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> HIGH_HEAT_KILN = ITEMS.register("high_heat_kiln",
            () -> new BlockItem(SbbBlocks.HIGH_HEAT_KILN.get(), new Item.Properties()));

    private static DeferredItem<Item> simple(String name) {
        return ITEMS.registerSimpleItem(name, new Item.Properties());
    }

    private SbbItems() {}
}
