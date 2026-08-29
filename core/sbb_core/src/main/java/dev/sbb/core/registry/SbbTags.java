package dev.sbb.core.registry;

import dev.sbb.core.SbbCore;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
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

        private Blocks() {}
    }

    private SbbTags() {}
}
