package dev.sbb.core.integration;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Exact provider identifiers admitted for the v0.0.4 primitive foundation. */
public final class PrimitiveFoundationIds {
    public static final ResourceLocation PRIMITIVE_KNIFE = id("primitivestart", "flint_knife");
    public static final ResourceLocation PRIMITIVE_HATCHET = id("primitivestart", "flint_hatchet");
    public static final ResourceLocation PLANT_FIBER = id("primitivestart", "plant_fiber");
    public static final ResourceLocation TWINE = id("primitivestart", "twine");

    public static final ResourceLocation KNAPPED_KNIFE_BLADE = id("simpleknapping", "flint_knife_blade");
    public static final ResourceLocation KNAPPED_AXE_HEAD = id("simpleknapping", "flint_axe_head");
    public static final ResourceLocation ROCK_SPLITTER = id("rocks", "cobblestone_splitter");
    public static final ResourceLocation FIREWOOD = id("better_campfires", "firewood");
    public static final ResourceLocation BUTCHER_KNIFE = id("butchercraft", "butcher_knife");

    private PrimitiveFoundationIds() {}

    public static boolean is(ItemStack stack, ResourceLocation id) {
        return !stack.isEmpty() && BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(id);
    }

    public static ResourceLocation itemId(ItemStack stack) {
        return stack.isEmpty() ? ResourceLocation.withDefaultNamespace("air")
                : BuiltInRegistries.ITEM.getKey(stack.getItem());
    }

    public static ResourceLocation blockId(BlockState state) {
        return BuiltInRegistries.BLOCK.getKey(state.getBlock());
    }

    public static boolean isThisRocksStone(BlockState state) {
        ResourceLocation id = blockId(state);
        return id.getNamespace().equals("rocks")
                && (id.getPath().equals("rock") || id.getPath().equals("gravel_rock")
                || id.getPath().equals("sand_rock") || id.getPath().equals("red_sand_rock")
                || id.getPath().equals("granite_rock") || id.getPath().equals("diorite_rock")
                || id.getPath().equals("andesite_rock"));
    }

    public static boolean isThisRocksStick(BlockState state) {
        ResourceLocation id = blockId(state);
        return id.getNamespace().equals("rocks") && id.getPath().endsWith("_stick");
    }

    public static boolean isButchercraftCarcass(ItemStack stack) {
        ResourceLocation id = itemId(stack);
        return id.getNamespace().equals("butchercraft") && id.getPath().endsWith("_carcass");
    }

    /** Native cuts that can only appear after a species carcass has been worked. */
    public static boolean isButchercraftProcessedCut(ItemStack stack) {
        ResourceLocation id = itemId(stack);
        if (!id.getNamespace().equals("butchercraft")) return false;
        String path = id.getPath();
        return path.contains("ribs") || path.contains("roast") || path.contains("chop")
                || path.contains("breast") || path.contains("leg") || path.contains("thigh")
                || path.contains("wing") || path.contains("scraps") || path.contains("stewmeat")
                || path.startsWith("cubed_");
    }

    private static ResourceLocation id(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }
}
