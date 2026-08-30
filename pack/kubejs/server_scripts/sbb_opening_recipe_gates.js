// Narrow pack-layer adapter. sbb_core remains authoritative for stage state,
// direct interaction, inventory transfer, loot, villages, and automation.
// These removals target exact vanilla recipe IDs so later authored recipes can
// reintroduce outputs through explicit SBB processes without broad output filters.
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
    'minecraft:cooked_cod',
    'minecraft:cooked_cod_from_smoking',
    'minecraft:cooked_cod_from_campfire_cooking',
    'minecraft:cooked_salmon',
    'minecraft:cooked_salmon_from_smoking',
    'minecraft:cooked_salmon_from_campfire_cooking',
    'minecraft:cooked_beef',
    'minecraft:cooked_beef_from_smoking',
    'minecraft:cooked_beef_from_campfire_cooking',
    'minecraft:cooked_chicken',
    'minecraft:cooked_chicken_from_smoking',
    'minecraft:cooked_chicken_from_campfire_cooking',
    'minecraft:cooked_mutton',
    'minecraft:cooked_mutton_from_smoking',
    'minecraft:cooked_mutton_from_campfire_cooking',
    'minecraft:cooked_porkchop',
    'minecraft:cooked_porkchop_from_smoking',
    'minecraft:cooked_porkchop_from_campfire_cooking',
    'minecraft:cooked_rabbit',
    'minecraft:cooked_rabbit_from_smoking',
    'minecraft:cooked_rabbit_from_campfire_cooking'
  ];

  blockedVanillaRecipes.forEach(function (id) {
    event.remove({ id: id });
  });

  // These deliberately reintroduce only the settlement outputs that core can
  // enforce server-side. The settlement state is reached after the complete
  // causal prologue and the first successful pit firing; premature outputs are
  // rejected by sbb_core even if another recipe or inventory path appears.
  event.shaped(Item.of('minecraft:oak_planks', 4), [
    'BB',
    'BB'
  ], {
    B: 'sbb_core:wood_billet'
  }).id('sbb:settlement_oak_planks');

  event.shaped('minecraft:crafting_table', [
    'PP',
    'PP'
  ], {
    P: 'minecraft:oak_planks'
  }).id('sbb:settlement_crafting_table');

  event.shaped('minecraft:white_bed', [
    'HHH',
    'CVC',
    'PPP'
  ], {
    H: 'sbb_core:treated_hide',
    C: 'sbb_core:cordage',
    V: 'sbb_core:fired_vessel',
    P: 'minecraft:oak_planks'
  }).id('sbb:settlement_proper_bed');
});
