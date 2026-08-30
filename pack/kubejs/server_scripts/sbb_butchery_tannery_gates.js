// Butchercraft owns carcasses, the hook, models, names, and yields. Its iron
// workstations and broad food chain are future content, so the pack removes
// upstream recipes and re-admits only the opening hook/campfire JSON recipes in
// the sbb namespace. Tannery remains pinned as a dependency, but its recipes
// stay disabled; any hide-processing route requires separate admission.
ServerEvents.recipes(function (event) {
  event.remove({ mod: 'butchercraft' });
  event.remove({ mod: 'butchercrafttannery' });
});
