// LootJS 1.21+ API. Remove only vanilla direct carcass products; do not clear
// whole loot pools, so sbb_core can add its owned carcass/provenance object.
LootJS.modifiers(function (event) {
  var animalDrops = {
    'minecraft:cow': ['minecraft:beef', 'minecraft:leather'],
    'minecraft:mooshroom': ['minecraft:beef', 'minecraft:leather'],
    'minecraft:pig': ['minecraft:porkchop'],
    'minecraft:hoglin': ['minecraft:porkchop', 'minecraft:leather'],
    'minecraft:chicken': ['minecraft:chicken', 'minecraft:feather'],
    'minecraft:sheep': ['minecraft:mutton', 'minecraft:white_wool'],
    'minecraft:rabbit': ['minecraft:rabbit', 'minecraft:rabbit_hide', 'minecraft:rabbit_foot'],
    'minecraft:horse': ['minecraft:leather'],
    'minecraft:donkey': ['minecraft:leather'],
    'minecraft:mule': ['minecraft:leather'],
    'minecraft:llama': ['minecraft:leather'],
    'minecraft:trader_llama': ['minecraft:leather']
  };

  Object.keys(animalDrops).forEach(function (entity) {
    var modifier = event.addEntityModifier(entity);
    animalDrops[entity].forEach(function (drop) {
      modifier.removeLoot(drop);
    });
  });
});
