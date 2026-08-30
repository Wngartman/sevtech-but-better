package dev.sbb.core.registry;

import dev.sbb.core.SbbCore;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class SbbTags {
    public static final class Blocks {
        /**
         * Extension point for admitted logs that do not correctly join {@code #minecraft:logs}.
         * The shipped tag includes the vanilla tag, so either route is protected.
         */
        public static final TagKey<Block> ADMITTED_LOGS = TagKey.create(Registries.BLOCK,
                ResourceLocation.fromNamespaceAndPath(SbbCore.MOD_ID, "admitted_logs"));

        /** Extension point for modded tree canopies used by the bounded deliberate-felling classifier. */
        public static final TagKey<Block> ADMITTED_CANOPIES = TagKey.create(Registries.BLOCK,
                ResourceLocation.fromNamespaceAndPath(SbbCore.MOD_ID, "admitted_canopies"));

        /** Vegetation that can be gathered empty-handed into the pack's canonical plant fiber. */
        public static final TagKey<Block> FIBER_PLANTS = TagKey.create(Registries.BLOCK,
                ResourceLocation.fromNamespaceAndPath(SbbCore.MOD_ID, "fiber_plants"));

        private Blocks() {}
    }

    public static final class Items {
        /** Legitimate early handles and deadfall equivalents; deliberately excludes generic wooden rods. */
        public static final TagKey<Item> FALLEN_BRANCHES = TagKey.create(Registries.ITEM,
                ResourceLocation.fromNamespaceAndPath(SbbCore.MOD_ID, "fallen_branches"));

        /** Canonical recipe and milestone extension point for gathered plant fiber. */
        public static final TagKey<Item> PLANT_FIBERS = TagKey.create(Registries.ITEM,
                ResourceLocation.fromNamespaceAndPath(SbbCore.MOD_ID, "plant_fibers"));

        private Items() {}
    }

    private SbbTags() {}
}
