// Admit only the pack-owned primitive seam. The upstream recipe namespaces
// include iron workstations, specialized knives, grinders, decorative/fantasy
// gear, and high-yield food chains that are outside this pre-alpha milestone.
ServerEvents.recipes(function (event) {
  event.remove({ mod: 'butchercraft' });
  event.remove({ mod: 'butchercrafttannery' });
});
