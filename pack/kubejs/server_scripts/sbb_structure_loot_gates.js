// Defense-in-depth for container and generated loot. Chest transfer bypasses
// an ItemEntity pickup hook, so named opening structures are filtered at loot
// generation time. Do not clear pools: every forbidden roll becomes a useful
// primitive material and ordinary maps, books, seeds, pottery, and curios stay.
//
// This prototype filter is deliberately static for the whole pre-alpha slice.
// sbb_core remains authoritative for dynamic stage/use/transfer decisions; a
// future stage-aware adapter must pass owner tests before post-stage restoration.
LootJS.modifiers(function (event) {
  var openingChestTables = [
    'minecraft:chests/shipwreck_map',
    'minecraft:chests/shipwreck_supply',
    'minecraft:chests/shipwreck_treasure',
    'minecraft:chests/ruined_portal',
    'minecraft:chests/buried_treasure',
    'minecraft:chests/simple_dungeon',
    'minecraft:chests/abandoned_mineshaft',
    'minecraft:chests/village/village_armorer',
    'minecraft:chests/village/village_butcher',
    'minecraft:chests/village/village_cartographer',
    'minecraft:chests/village/village_desert_house',
    'minecraft:chests/village/village_fisher',
    'minecraft:chests/village/village_fletcher',
    'minecraft:chests/village/village_mason',
    'minecraft:chests/village/village_plains_house',
    'minecraft:chests/village/village_savanna_house',
    'minecraft:chests/village/village_shepherd',
    'minecraft:chests/village/village_snowy_house',
    'minecraft:chests/village/village_tannery',
    'minecraft:chests/village/village_taiga_house',
    'minecraft:chests/village/village_temple',
    'minecraft:chests/village/village_toolsmith',
    'minecraft:chests/village/village_weaponsmith'
  ];

  var earlyMetalAndUtilities = [
    'minecraft:shield',
    'minecraft:bucket',
    'minecraft:water_bucket',
    'minecraft:lava_bucket',
    'minecraft:milk_bucket',
    'minecraft:powder_snow_bucket',
    'minecraft:cod_bucket',
    'minecraft:salmon_bucket',
    'minecraft:pufferfish_bucket',
    'minecraft:tropical_fish_bucket',
    'minecraft:axolotl_bucket',
    'minecraft:tadpole_bucket',
    'minecraft:iron_nugget',
    'minecraft:iron_ingot',
    'minecraft:iron_block',
    'minecraft:raw_iron',
    'minecraft:raw_iron_block'
  ];

  var vanillaEquipment = [
    'minecraft:wooden_sword', 'minecraft:wooden_shovel', 'minecraft:wooden_pickaxe', 'minecraft:wooden_axe', 'minecraft:wooden_hoe',
    'minecraft:stone_sword', 'minecraft:stone_shovel', 'minecraft:stone_pickaxe', 'minecraft:stone_axe', 'minecraft:stone_hoe',
    'minecraft:iron_sword', 'minecraft:iron_shovel', 'minecraft:iron_pickaxe', 'minecraft:iron_axe', 'minecraft:iron_hoe',
    'minecraft:golden_sword', 'minecraft:golden_shovel', 'minecraft:golden_pickaxe', 'minecraft:golden_axe', 'minecraft:golden_hoe',
    'minecraft:diamond_sword', 'minecraft:diamond_shovel', 'minecraft:diamond_pickaxe', 'minecraft:diamond_axe', 'minecraft:diamond_hoe',
    'minecraft:netherite_sword', 'minecraft:netherite_shovel', 'minecraft:netherite_pickaxe', 'minecraft:netherite_axe', 'minecraft:netherite_hoe',
    'minecraft:iron_helmet', 'minecraft:iron_chestplate', 'minecraft:iron_leggings', 'minecraft:iron_boots',
    'minecraft:golden_helmet', 'minecraft:golden_chestplate', 'minecraft:golden_leggings', 'minecraft:golden_boots',
    'minecraft:diamond_helmet', 'minecraft:diamond_chestplate', 'minecraft:diamond_leggings', 'minecraft:diamond_boots',
    'minecraft:netherite_helmet', 'minecraft:netherite_chestplate', 'minecraft:netherite_leggings', 'minecraft:netherite_boots',
    'minecraft:iron_horse_armor', 'minecraft:golden_horse_armor', 'minecraft:diamond_horse_armor'
  ];

  var highTierResources = [
    'minecraft:coal', 'minecraft:charcoal',
    'minecraft:raw_copper', 'minecraft:raw_copper_block', 'minecraft:copper_ingot', 'minecraft:copper_block',
    'minecraft:raw_gold', 'minecraft:raw_gold_block', 'minecraft:gold_nugget', 'minecraft:gold_ingot', 'minecraft:gold_block',
    'minecraft:diamond', 'minecraft:diamond_block', 'minecraft:emerald', 'minecraft:emerald_block',
    'minecraft:obsidian', 'minecraft:crying_obsidian', 'minecraft:ancient_debris',
    'minecraft:netherite_scrap', 'minecraft:netherite_ingot', 'minecraft:netherite_block',
    'minecraft:ender_pearl', 'minecraft:blaze_rod', 'minecraft:enchanted_book', 'minecraft:experience_bottle'
  ];

  var highTierFood = [
    'minecraft:golden_apple',
    'minecraft:enchanted_golden_apple',
    'minecraft:golden_carrot',
    'minecraft:cooked_beef',
    'minecraft:cooked_porkchop',
    'minecraft:cooked_chicken',
    'minecraft:cooked_mutton',
    'minecraft:cooked_rabbit',
    'minecraft:cooked_cod',
    'minecraft:cooked_salmon',
    'minecraft:bread',
    'minecraft:baked_potato',
    'minecraft:beetroot_soup',
    'minecraft:mushroom_stew',
    'minecraft:suspicious_stew',
    'minecraft:rabbit_stew',
    'minecraft:pumpkin_pie',
    'minecraft:cake',
    'minecraft:cookie'
  ];

  function constrainOpeningLoot(modifier) {
    earlyMetalAndUtilities.forEach(function (item) {
      modifier.replaceLoot(item, 'sbb_core:loose_stone');
    });
    vanillaEquipment.forEach(function (item) {
      modifier.replaceLoot(item, 'sbb_core:wood_billet');
    });
    highTierResources.forEach(function (item) {
      modifier.replaceLoot(item, 'sbb_core:plant_fiber');
    });
    highTierFood.forEach(function (item) {
      modifier.replaceLoot(item, 'sbb_core:wild_roots');
    });
  }

  openingChestTables.forEach(function (table) {
    constrainOpeningLoot(event.addTableModifier(table));
  });
  constrainOpeningLoot(event.addTableModifier(/^minecraft:chests\/trial_chambers\//));
  constrainOpeningLoot(event.addTableModifier(LootType.ARCHAEOLOGY));
  constrainOpeningLoot(event.addTableModifier(LootType.FISHING));
});
