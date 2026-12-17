# Compatibility

## Versions

FQSL follows new Minecraft releases. The part of the version after `+` is the Minecraft version line a release supports: `+26.4` works on 26.4 and 26.4.1.

| FQSL | Minecraft | Fabric Loader | Fabric API | Java |
|---|---|---|---|---|
| 1.1.0+26.4 | 26.4 and 26.4.1 | 0.20.1 or newer | 0.169.4+26.4 or newer on 26.4, 0.169.5+26.4.1 or newer on 26.4.1 | 25 or newer |
| 1.0.0+26.4 | 26.4.x | 0.20.1 or newer | 0.169.4+26.4 or newer | 25 or newer |

## Other mods

Every FQSL mixin adds to vanilla code instead of replacing it: there are no `@Overwrite`s or `@Redirect`s, so other mods' mixins on the same methods keep working. Every mixin is also required, so if a game update or another mod moves a target, the game stops at startup with an error naming the mixin instead of running with a feature that silently does nothing.

These modules have no mixins at all: Block Entities, Data Callbacks, Entrypoint Events and Registry Entry Attachments.

Where the others touch code that other mods often change too:

| Module | Changes | Look out for |
|---|---|---|
| Client Tags | `Holder.Reference.is(TagKey)` on the client | Mods that replace how tags are checked. Unmarked tags cost one map lookup per check. |
| Data Fixers | How chunks, entities, players, stats and level data are loaded | Other data fixer libraries. FQSL only adds fixes for mods that register them, and keeps its version data next to vanilla's. |
| Item Extensions | Bow, crossbow and trident AI of skeletons, piglins, pillagers and drowned, trident throws and rendering, and the furnace, brewing stand, smithing table, stonecutter and loom result slots | Mods that replace those mob goals, menus or the thrown trident renderer. Their code won't fire FQSL's events or draw trident appearances. |
| Multipart Entities | Entity lookups in levels, the ender dragon's parts, and player and spear attacks | Mods that add their own multipart entities without `MultipartEntity`. |
| Resource Loader | The pack list of every resource manager | Mods that also add packs while resource managers are built. Fabric API's own pack handling is left as it is. |
| Status Effects | Effect removal, on top of Fabric API's effect events | FQSL fixes Fabric API reporting effects as removed when a listener kept them while all effects were cleared. |
| Surface Rules | The material rule of noise generated dimensions | Worldgen mods that rebuild surface rules themselves, like TerraBlender and Lithostitched. FQSL hasn't been tested next to them. |

If you find a conflict, please open an issue with both mods' versions and the log.

