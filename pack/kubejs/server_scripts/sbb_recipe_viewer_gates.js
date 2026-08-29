// KubeJS 7 RecipeViewerEvents supports EMI on 1.21+. These entries are outside
// the entire pre-alpha slice, so hiding them permanently in this candidate is
// safe. Stage-varying visibility (beds, journal discoveries, future resources)
// remains server-authoritative in sbb_core and requires owner client testing.
RecipeViewerEvents.removeEntriesCompletely('item', function (event) {
  [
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
    'minecraft:furnace',
    'minecraft:smoker',
    'minecraft:blast_furnace',
    'minecraft:shield',
    'minecraft:bucket',
    'minecraft:water_bucket',
    'minecraft:lava_bucket',
    'minecraft:milk_bucket',
    'minecraft:powder_snow_bucket',
    'minecraft:iron_nugget',
    'minecraft:iron_ingot',
    'minecraft:iron_block',
    'minecraft:raw_iron',
    'minecraft:raw_iron_block',
    'minecraft:brewing_stand',
    'minecraft:enchanting_table',
    'minecraft:elytra',
    'minecraft:netherite_ingot'
  ].forEach(function (entry) {
    event.remove(entry);
  });
});

// KubeJS/EMI does not expose the canonical sbb_core civilization state to this
// static startup event. Hide the authored settlement recipes rather than leak
// them during the prologue. Their stage-locked journal pages remain the owned
// discovery surface; owner client acceptance must verify a later dynamic bridge.
RecipeViewerEvents.removeRecipes(function (event) {
  [
    'sbb:settlement_oak_planks',
    'sbb:settlement_crafting_table',
    'sbb:settlement_proper_bed'
  ].forEach(function (recipe) {
    event.remove(recipe);
  });
});
