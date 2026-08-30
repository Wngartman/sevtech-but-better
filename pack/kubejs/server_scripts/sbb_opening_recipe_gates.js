// Opening-only recipe seam. Focused mods own the interactions; this script
// removes vanilla/future shortcuts and connects their canonical outputs.
ServerEvents.recipes(function (event) {
  var blockedVanillaRecipes = [
    'minecraft:oak_planks',
    'minecraft:spruce_planks',
    'minecraft:birch_planks',
    'minecraft:jungle_planks',
    'minecraft:acacia_planks',
    'minecraft:dark_oak_planks',
    'minecraft:mangrove_planks',
    'minecraft:cherry_planks',
    'minecraft:bamboo_planks',
    'minecraft:crimson_planks',
    'minecraft:warped_planks',
    'minecraft:crafting_table',
    'minecraft:wooden_sword',
    'minecraft:wooden_shovel',
    'minecraft:wooden_pickaxe',
    'minecraft:wooden_axe',
    'minecraft:wooden_hoe',
    'minecraft:stone_sword',
    'minecraft:stone_shovel',
    'minecraft:stone_pickaxe',
    'minecraft:stone_axe',
    'minecraft:stone_hoe',
    'minecraft:fishing_rod',
    'minecraft:campfire',
    'minecraft:soul_campfire',
    'minecraft:furnace',
    'minecraft:smoker',
    'minecraft:blast_furnace',
    'minecraft:charcoal',
    'minecraft:charcoal_from_smelting',
    'minecraft:charcoal_from_blasting',
    'minecraft:white_bed',
    'minecraft:orange_bed',
    'minecraft:magenta_bed',
    'minecraft:light_blue_bed',
    'minecraft:yellow_bed',
    'minecraft:lime_bed',
    'minecraft:pink_bed',
    'minecraft:gray_bed',
    'minecraft:light_gray_bed',
    'minecraft:cyan_bed',
    'minecraft:purple_bed',
    'minecraft:blue_bed',
    'minecraft:brown_bed',
    'minecraft:green_bed',
    'minecraft:red_bed',
    'minecraft:black_bed',
    'minecraft:shield',
    'minecraft:bucket',
    'minecraft:iron_block',
    'minecraft:iron_ingot_from_iron_block',
    'minecraft:iron_ingot_from_nuggets',
    'minecraft:iron_nugget_from_ingot',
    'minecraft:raw_iron',
    'minecraft:raw_iron_block',
    'minecraft:iron_ingot_from_smelting_iron_ore',
    'minecraft:iron_ingot_from_blasting_iron_ore',
    'minecraft:iron_ingot_from_smelting_deepslate_iron_ore',
    'minecraft:iron_ingot_from_blasting_deepslate_iron_ore',
    'minecraft:iron_ingot_from_smelting_raw_iron',
    'minecraft:iron_ingot_from_blasting_raw_iron',
    // Smelting and smoking stay unavailable. The matching campfire-cooking
    // recipes are intentionally retained as the first-fire food path.
    'minecraft:cooked_cod',
    'minecraft:cooked_cod_from_smoking',
    'minecraft:cooked_salmon',
    'minecraft:cooked_salmon_from_smoking',
    'minecraft:cooked_beef',
    'minecraft:cooked_beef_from_smoking',
    'minecraft:cooked_chicken',
    'minecraft:cooked_chicken_from_smoking',
    'minecraft:cooked_mutton',
    'minecraft:cooked_mutton_from_smoking',
    'minecraft:cooked_porkchop',
    'minecraft:cooked_porkchop_from_smoking',
    'minecraft:cooked_rabbit',
    'minecraft:cooked_rabbit_from_smoking'
  ];

  blockedVanillaRecipes.forEach(function (id) {
    event.remove({ id: id });
  });

  // Primitive Start's bundled recipes bypass physical knapping, so only the
  // two pack-authored hand-crafting seams remain.
  event.remove({ output: 'primitivestart:flint_knife' });
  event.remove({ output: 'primitivestart:flint_hatchet' });

  [
    'simpleknapping:flint_knapping_tool',
    'simpleknapping:flint_knife',
    'simpleknapping:flint_axe',
    'simpleknapping:flint_hoe',
    'simpleknapping:flint_pickaxe',
    'simpleknapping:flint_shovel',
    'simpleknapping:plant_fiber',
    'simpleknapping:plant_fiber_bundle',
    'better_campfires:new_campfire_recipe',
    'better_campfires:new_soul_campfire_recipe'
  ].forEach(function (id) {
    event.remove({ id: id });
  });

  event.shapeless('primitivestart:flint_knife', [
    'simpleknapping:flint_knife_blade',
    'minecraft:stick'
  ]).id('sbb:primitive_flint_knife');

  event.shapeless('primitivestart:flint_hatchet', [
    'simpleknapping:flint_axe_head',
    'minecraft:stick',
    'primitivestart:twine'
  ]).id('sbb:primitive_flint_hatchet');
});
