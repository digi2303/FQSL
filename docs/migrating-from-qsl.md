# Migrating from QSL

FQSL keeps QSL's ideas and most of its API shape, but it's built on Fabric API and newer versions of Minecraft, so names follow Mojang mappings and anything Fabric API already covers is gone. This page maps QSL classes to their FQSL or Fabric API replacements, one section per FQSL module. Each module's page has a longer "Differences from QSL" list.

## Swapping the dependency

Replace QSL's dependencies with the matching FQSL modules, or with `com.digi.fqsl:fqsl` for all of them. Then change `org.quiltmc.qsl` imports using the tables below, and move `quilt.mod.json` metadata to `fabric.mod.json`. QSL's `init`, `client_init` and `server_init` entrypoints are Fabric's `main`, `client` and `server` entrypoints.

## Block Entities

See [Block Entities](modules/block-entities.md).

| QSL | Replacement |
|---|---|
| `org.quiltmc.qsl.block.entity.api.QuiltBlockEntity` | `com.digi.fqsl.blockentity.api.SyncedBlockEntity` |
| `QuiltBlockEntityType.addSupportedBlock` | Fabric API's `BlockEntityType.addValidBlock` |
| `org.quiltmc.qsl.block.entity.api.QuiltBlockEntityTypeBuilder` | Vanilla's `BlockEntityType` constructor or Fabric's `FabricBlockEntityTypeBuilder` |

## Client Tags

See [Client Tags](modules/client-tags.md).

| QSL | Replacement |
|---|---|
| `QuiltTagKey.of(registry, id, TagType.CLIENT_ONLY)`, `TagType.CLIENT_FALLBACK` | `com.digi.fqsl.clienttag.api.client.ClientTagKeys.clientOnly`, `clientFallback` |
| `org.quiltmc.qsl.tag.api.TagRegistry` | Fabric API's `ClientTags` |

## Command Extensions

See [Command Extensions](modules/command-extensions.md).

| QSL | Replacement |
|---|---|
| `org.quiltmc.qsl.command.api.ServerArgumentType.register(...)` | Implement `com.digi.fqsl.command.api.ServerArgument` |
| `org.quiltmc.qsl.command.api.ArgumentTypeFallbackProvider` | `ServerArgument.fallback()` |
| `org.quiltmc.qsl.command.api.EnumArgumentType.enumConstant(Class)` | `com.digi.fqsl.command.api.EnumArgument.enumArgument(Class)` |
| `EnumArgumentType.getEnumConstant(context, name, Class)` | `EnumArgument.getEnum(context, name, Class)` |
| `org.quiltmc.qsl.command.api.CommandRegistrationCallback` | Fabric API's `CommandRegistrationCallback` |
| `org.quiltmc.qsl.command.api.EntitySelectorOptionRegistry` | Fabric API's `EntitySelectorOptionRegistry` |
| `org.quiltmc.qsl.command.api.client.ClientCommandManager` | Fabric API's `ClientCommandManager` |

## Content Registries

See [Content Registries](modules/content-registries.md).

| QSL | Replacement |
|---|---|
| `org.quiltmc.qsl.block.content.registry.api.BlockContentRegistries.FLAMMABLE` | `com.digi.fqsl.content.api.BlockContentRegistries.FLAMMABLE` |
| `FlammableBlockEntry.burn()`, `spread()` | `FlammableBlockEntry.igniteOdds()`, `burnOdds()` |
| `BlockContentRegistries.ENCHANTING_BOOSTERS`, `EnchantingBooster` | `BlockContentRegistries.ENCHANTING_BOOSTER` with a float |
| `BlockContentRegistries.FLATTENABLE`, `STRIPPABLE` | The `minecraft:block_transformer` registry, or Fabric's `BlockTransformerEvents` |
| `BlockContentRegistries.OXIDIZABLE`, `WAXABLE` | Fabric's `OxidizableBlocksRegistry` |
| `org.quiltmc.qsl.item.content.registry.api.ItemContentRegistries` | The `minecraft:compostable` and `minecraft:cooking_fuel` item components |

## Crash Reports

See [Crash Reports](modules/crash-reports.md).

| QSL | Replacement |
|---|---|
| `org.quiltmc.qsl.crash.api.CrashReportEvents` | `com.digi.fqsl.crash.api.CrashReportEvents` |

## Data Callbacks

See [Data Callbacks](modules/data-callbacks.md).

| QSL | Replacement |
|---|---|
| `org.quiltmc.qsl.data.callback.api.CodecAware`, `CodecMap`, `DynamicEventCallbackSource` | `com.digi.fqsl.datacallback.api.CodecAware`, `CodecMap`, `DynamicEventCallbackSource` |
| `org.quiltmc.qsl.data.callback.api.predicate.*` | `com.digi.fqsl.datacallback.api.predicate.*` |

## Data Fixers

See [Data Fixers](modules/datafixers.md).

| QSL | Replacement |
|---|---|
| `org.quiltmc.qsl.datafixerupper.api.QuiltDataFixes` | `com.digi.fqsl.datafixer.api.ModDataFixers` |
| `QuiltDataFixes.registerClientFixer` | `ModDataFixers.registerFixer` |
| `org.quiltmc.qsl.datafixerupper.api.QuiltDataFixerBuilder` | Vanilla's `DataFixerBuilder` |
| `org.quiltmc.qsl.datafixerupper.api.SimpleFixes` | `com.digi.fqsl.datafixer.api.SimpleFixes` |

## Entity Spawn Data

See [Entity Spawn Data](modules/entity-spawn-data.md).

| QSL | Replacement |
|---|---|
| `org.quiltmc.qsl.entity.extensions.api.networking.QuiltExtendedSpawnDataEntity` | `com.digi.fqsl.spawndata.api.ExtendedSpawnDataEntity` |
| `QuiltExtendedSpawnDataEntity.createExtendedPacket` | Nothing, FQSL adds the data to every spawn bundle |
| `org.quiltmc.qsl.entity.extensions.api.networking.QuiltTrackedDataHandlerRegistry` | Fabric API's `FabricEntityDataRegistry` |

## Entrypoint Events

See [Entrypoint Events](modules/entrypoint-events.md).

| QSL | Replacement |
|---|---|
| `events`, `client_events`, `server_events` entrypoints | `fqsl:events`, `fqsl:client_events`, `fqsl:server_events` |
| `org.quiltmc.qsl.base.api.event.ListenerPhase` | `com.digi.fqsl.entrypoint.api.ListenerPhase` |

## Item Extensions

See [Item Extensions](modules/item-extensions.md).

| QSL | Replacement |
|---|---|
| `org.quiltmc.qsl.item.extensions.api.bow.BowShotProjectileEvents` | `com.digi.fqsl.item.api.ProjectileWeaponEvents.MODIFY_PROJECTILE` |
| `org.quiltmc.qsl.item.extensions.api.crossbow.CrossbowShotProjectileEvents` | `com.digi.fqsl.item.api.ProjectileWeaponEvents.MODIFY_PROJECTILE` |
| `ProjectileModifyingBowItem`, `ProjectileModifyingCrossbowItem` | Implement `ProjectileWeaponEvents.ModifyProjectile` on your item |
| `BOW_REPLACE_SHOT_PROJECTILE`, `CROSSBOW_REPLACE_SHOT_PROJECTILE` | Override `createProjectile` in your weapon item |
| `org.quiltmc.qsl.item.setting.api.CustomItemSetting` | `com.digi.fqsl.item.api.CustomItemSetting` |
| `org.quiltmc.qsl.item.setting.api.RecipeRemainderProvider` | `com.digi.fqsl.item.api.RecipeRemainderProvider` |
| `org.quiltmc.qsl.item.setting.api.RecipeRemainderLocation` | `com.digi.fqsl.item.api.RecipeRemainderLocation` |
| `QuiltItemSettings.customDamage`, `equipmentSlot` | Fabric API's `Item.Properties.customDamage`, `equipmentSlot` |

## Multipart Entities

See [Multipart Entities](modules/multipart-entities.md).

| QSL | Replacement |
|---|---|
| `org.quiltmc.qsl.entity.multipart.api.MultipartEntity` | `com.digi.fqsl.multipart.api.MultipartEntity` |
| `MultipartEntity.qsl$getEntityParts()` | `MultipartEntity.getEntityParts()` |
| `org.quiltmc.qsl.entity.multipart.api.AbstractEntityPart` | `com.digi.fqsl.multipart.api.AbstractEntityPart` |
| Setting part ids in `onSpawnPacket` | Nothing, FQSL sets them |

## Recipe API

See [Recipe API](modules/recipe-api.md).

| QSL | Replacement |
|---|---|
| `org.quiltmc.qsl.recipe.api.RecipeLoadingEvents` | `com.digi.fqsl.recipe.api.RecipeLoadingEvents` |
| `org.quiltmc.qsl.recipe.api.RecipeManagerHelper.registerStaticRecipe` | `com.digi.fqsl.recipe.api.RecipeManagerHelper.registerStaticRecipe` |
| `RecipeManagerHelper.addRecipes`, `modifyRecipes`, `removeRecipes` | Register on `RecipeLoadingEvents.ADD`, `MODIFY`, `REMOVE` |
| `org.quiltmc.qsl.recipe.api.data.RecipeData` | Build `Recipe` objects with `RecipeView.registries()` |

## Registry Entry Attachments

See [Registry Entry Attachments](modules/registry-entry-attachments.md).

| QSL | Replacement |
|---|---|
| `org.quiltmc.qsl.registry.attachment.api.RegistryEntryAttachment` | `com.digi.fqsl.attachment.api.RegistryEntryAttachment` |
| `RegistryEntryAttachment.Side.BOTH` | `RegistryEntryAttachment.Side.COMMON` |
| `RegistryEntryAttachment.dispatchedBuilder`, `longBuilder`, `doubleBuilder` | `RegistryEntryAttachment.builder` with your own codec |

## Resource Loader

See [Resource Loader](modules/resource-loader.md).

| QSL | Replacement |
|---|---|
| `org.quiltmc.qsl.resource.loader.api.InMemoryPack`, `MutablePack` | `com.digi.fqsl.resource.api.InMemoryPackResources` |
| `ResourceLoader.getRegisterDefaultPackEvent`, `getRegisterTopPackEvent` | `com.digi.fqsl.resource.api.PackRegistrationEvents.defaultPacks`, `topPacks` |
| `org.quiltmc.qsl.resource.loader.api.ResourceLoaderEvents` | Fabric API's `ServerLifecycleEvents.START_DATA_PACK_RELOAD`, `END_DATA_PACK_RELOAD` |
| `org.quiltmc.qsl.resource.loader.api.client.ClientResourceLoaderEvents` | `com.digi.fqsl.resource.api.client.ClientResourceReloadEvents` |
| `ResourceLoader.registerBuiltinPack`, `registerReloader` | Fabric API's `ResourceLoader.registerBuiltinPack`, `registerReloadListener` |

## Status Effects

See [Status Effects](modules/status-effects.md).

| QSL | Replacement |
|---|---|
| `org.quiltmc.qsl.entity.effect.api.StatusEffectRemovalReason` | `com.digi.fqsl.effect.api.EffectRemovalReason` |
| `QuiltLivingEntityStatusEffectExtensions.removeStatusEffect`, `clearStatusEffects` | `com.digi.fqsl.effect.api.EffectRemoval.removeEffect`, `removeAllEffects` |
| `QuiltStatusEffectExtensions.shouldRemove` | `MobEffect.shouldRemove`, from `com.digi.fqsl.effect.api.FqslMobEffect` |
| `org.quiltmc.qsl.entity.effect.api.StatusEffectEvents` | Fabric API's `ServerMobEffectEvents`, with `EffectRemoval.currentReason()` |

## Surface Rules

See [Surface Rules](modules/surface-rules.md).

| QSL | Replacement |
|---|---|
| `org.quiltmc.qsl.worldgen.surface_rule.api.SurfaceRuleEvents` | `com.digi.fqsl.surface.api.SurfaceRuleEvents` |
| `SurfaceRuleContext.identifier()`, `resourceManager()` | `SurfaceRuleContext.settings()`, `registries()` |
| `SurfaceRules.MaterialRule`, `SurfaceRules` | `MaterialRule`, `MaterialRules` |
| `SurfaceRuleEvents.MODIFY_*_DATA`, `AddMaterialRuleCallback` | The `fqsl:material_rule_addition` registry |

## Features from unmerged QSL pull requests

These features were written for QSL but never merged, so no QSL release has them. FQSL includes work based on them, with its own API.

| QSL pull request | FQSL |
|---|---|
| [#213](https://github.com/QuiltMC/quilt-standard-libraries/pull/213), entity renames, by xanderstuff | `SimpleFixes.addEntityRenameFix` and `ModDataFixers.createBaseSchema(builder, entities)`. See [Data Fixers](modules/datafixers.md#entity-renames). |
| [#260](https://github.com/QuiltMC/quilt-standard-libraries/pull/260), attachment entry validators, by OroArmor | `RegistryEntryAttachment.Builder.validator` and the `<namespace>:filter/<path>` filter tags. See [Registry Entry Attachments](modules/registry-entry-attachments.md#filtering-entries). |
| [#159](https://github.com/QuiltMC/quilt-standard-libraries/pull/159), trident API, by OroArmor | `TridentItem` support in `ProjectileWeaponEvents` and drowned, and `ThrownTridentAppearance` with the `fqsl:trident` special model. See [Item Extensions](modules/item-extensions.md#modded-tridents). |

## QSL modules with no FQSL module

Fabric API already covers these QSL modules, so FQSL doesn't port them.

| QSL module | Use instead |
|---|---|
| `qsl_base` entrypoints | Fabric's `main`, `client` and `server` entrypoints. For QSL's event entrypoints, see [Entrypoint Events](modules/entrypoint-events.md). |
| `lifecycle_events` | Fabric API's `ServerLifecycleEvents`, `ServerTickEvents` and the client versions |
| `networking` | Fabric API's networking API |
| `registry` | Fabric API's registry sync and `RegistryEntryAddedCallback` |
| `testing` | Fabric API's game test API |
| `block_extensions` | Vanilla's `BlockBehaviour.Properties.ofFullCopy` instead of `QuiltBlockSettings.copyOf` |
| `entity_events` | Fabric API's entity events |
| `item_group` | Fabric API's creative tab API |
| `screen` | Fabric API's `ScreenEvents` |
| `tooltip` | Fabric API's `ItemTooltipCallback` and `ClientTooltipComponentCallback` |
| `chat` | Fabric API's `ServerMessageEvents` and the client message events |
| `client_command` | Fabric API's `ClientCommandManager` |
| `entity_rendering` | Fabric API's rendering API |
| `biome` | Fabric API's `BiomeModifications` |
| `dimension` | Fabric API's dimension API |
