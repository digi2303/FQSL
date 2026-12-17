# Migrating from QSL

FQSL keeps QSL's ideas and most of its API shape, but it's built on Fabric API and newer versions of Minecraft, so names follow Mojang mappings and anything Fabric API already covers is gone. This page maps QSL classes to their FQSL or Fabric API replacements.

## Package and class mapping

| QSL | Replacement |
|---|---|
| `org.quiltmc.qsl.recipe.api.RecipeLoadingEvents` | `com.digi.fqsl.recipe.api.RecipeLoadingEvents` |
| `org.quiltmc.qsl.recipe.api.RecipeManagerHelper.registerStaticRecipe` | `com.digi.fqsl.recipe.api.RecipeManagerHelper.registerStaticRecipe` |
| `RecipeManagerHelper.addRecipes`, `modifyRecipes`, `removeRecipes` | Register on `RecipeLoadingEvents.ADD`, `MODIFY`, `REMOVE` |
| `org.quiltmc.qsl.recipe.api.data.RecipeData` | Build `Recipe` objects with `RecipeView.registries()` |
| `org.quiltmc.qsl.registry.attachment.api.RegistryEntryAttachment` | `com.digi.fqsl.attachment.api.RegistryEntryAttachment` |
| `RegistryEntryAttachment.Side.BOTH` | `RegistryEntryAttachment.Side.COMMON` |
| `RegistryEntryAttachment.dispatchedBuilder`, `longBuilder`, `doubleBuilder` | `RegistryEntryAttachment.builder` with your own codec |
| `org.quiltmc.qsl.block.content.registry.api.BlockContentRegistries.FLAMMABLE` | `com.digi.fqsl.content.api.BlockContentRegistries.FLAMMABLE` |
| `FlammableBlockEntry.burn()`, `spread()` | `FlammableBlockEntry.igniteOdds()`, `burnOdds()` |
| `BlockContentRegistries.ENCHANTING_BOOSTERS`, `EnchantingBooster` | `BlockContentRegistries.ENCHANTING_BOOSTER` with a float |
| `BlockContentRegistries.FLATTENABLE`, `STRIPPABLE` | The `minecraft:block_transformer` registry, or Fabric's `BlockTransformerEvents` |
| `BlockContentRegistries.OXIDIZABLE`, `WAXABLE` | Fabric's `OxidizableBlocksRegistry` |
| `org.quiltmc.qsl.item.content.registry.api.ItemContentRegistries` | The `minecraft:compostable` and `minecraft:cooking_fuel` item components |
| `org.quiltmc.qsl.worldgen.surface_rule.api.SurfaceRuleEvents` | `com.digi.fqsl.surface.api.SurfaceRuleEvents` |
| `SurfaceRuleContext.identifier()`, `resourceManager()` | `SurfaceRuleContext.settings()`, `registries()` |
| `SurfaceRules.MaterialRule`, `SurfaceRules` | `MaterialRule`, `MaterialRules` |
| `SurfaceRuleEvents.MODIFY_*_DATA`, `AddMaterialRuleCallback` | The `fqsl:material_rule_addition` registry |
| `org.quiltmc.qsl.entity.multipart.api.MultipartEntity` | `com.digi.fqsl.multipart.api.MultipartEntity` |
| `MultipartEntity.qsl$getEntityParts()` | `MultipartEntity.getEntityParts()` |
| `org.quiltmc.qsl.entity.multipart.api.AbstractEntityPart` | `com.digi.fqsl.multipart.api.AbstractEntityPart` |
| Setting part ids in `onSpawnPacket` | Nothing, FQSL sets them |
| `org.quiltmc.qsl.entity.extensions.api.networking.QuiltExtendedSpawnDataEntity` | `com.digi.fqsl.spawndata.api.ExtendedSpawnDataEntity` |
| `QuiltExtendedSpawnDataEntity.createExtendedPacket` | Nothing, FQSL adds the data to every spawn bundle |
| `org.quiltmc.qsl.entity.extensions.api.networking.QuiltTrackedDataHandlerRegistry` | Fabric API's `FabricEntityDataRegistry` |
| `org.quiltmc.qsl.command.api.ServerArgumentType.register(...)` | Implement `com.digi.fqsl.command.api.ServerArgument` |
| `org.quiltmc.qsl.command.api.ArgumentTypeFallbackProvider` | `ServerArgument.fallback()` |
| `org.quiltmc.qsl.command.api.EnumArgumentType.enumConstant(Class)` | `com.digi.fqsl.command.api.EnumArgument.enumArgument(Class)` |
| `EnumArgumentType.getEnumConstant(context, name, Class)` | `EnumArgument.getEnum(context, name, Class)` |
| `org.quiltmc.qsl.command.api.CommandRegistrationCallback` | Fabric API's `CommandRegistrationCallback` |
| `org.quiltmc.qsl.command.api.EntitySelectorOptionRegistry` | Fabric API's `EntitySelectorOptionRegistry` |
| `org.quiltmc.qsl.command.api.client.ClientCommandManager` | Fabric API's `ClientCommandManager` |
| `org.quiltmc.qsl.datafixerupper.api.QuiltDataFixes` | `com.digi.fqsl.datafixer.api.ModDataFixers` |
| `QuiltDataFixes.registerClientFixer` | `ModDataFixers.registerFixer` |
| `org.quiltmc.qsl.datafixerupper.api.QuiltDataFixerBuilder` | Vanilla's `DataFixerBuilder` |
| `org.quiltmc.qsl.datafixerupper.api.SimpleFixes` | `com.digi.fqsl.datafixer.api.SimpleFixes` |
| `org.quiltmc.qsl.item.extensions.api.bow.BowShotProjectileEvents` | `com.digi.fqsl.item.api.ProjectileWeaponEvents.MODIFY_PROJECTILE` |
| `org.quiltmc.qsl.item.extensions.api.crossbow.CrossbowShotProjectileEvents` | `com.digi.fqsl.item.api.ProjectileWeaponEvents.MODIFY_PROJECTILE` |
| `ProjectileModifyingBowItem`, `ProjectileModifyingCrossbowItem` | Implement `ProjectileWeaponEvents.ModifyProjectile` on your item |
| `BOW_REPLACE_SHOT_PROJECTILE`, `CROSSBOW_REPLACE_SHOT_PROJECTILE` | Override `createProjectile` in your weapon item |
| `org.quiltmc.qsl.item.setting.api.CustomItemSetting` | `com.digi.fqsl.item.api.CustomItemSetting` |
| `org.quiltmc.qsl.item.setting.api.RecipeRemainderProvider` | `com.digi.fqsl.item.api.RecipeRemainderProvider` |
| `org.quiltmc.qsl.item.setting.api.RecipeRemainderLocation` | `com.digi.fqsl.item.api.RecipeRemainderLocation` |
| `QuiltItemSettings.customDamage`, `equipmentSlot` | Fabric API's `Item.Properties.customDamage`, `equipmentSlot` |
| `org.quiltmc.qsl.block.entity.api.QuiltBlockEntity` | `com.digi.fqsl.blockentity.api.SyncedBlockEntity` |
| `QuiltBlockEntityType.addSupportedBlock` | Fabric API's `BlockEntityType.addValidBlock` |
| `org.quiltmc.qsl.block.entity.api.QuiltBlockEntityTypeBuilder` | Vanilla's `BlockEntityType` constructor or Fabric's `FabricBlockEntityTypeBuilder` |
| `org.quiltmc.qsl.resource.loader.api.InMemoryPack`, `MutablePack` | `com.digi.fqsl.resource.api.InMemoryPackResources` |
| `ResourceLoader.getRegisterDefaultPackEvent`, `getRegisterTopPackEvent` | `com.digi.fqsl.resource.api.PackRegistrationEvents.defaultPacks`, `topPacks` |
| `org.quiltmc.qsl.resource.loader.api.ResourceLoaderEvents` | Fabric API's `ServerLifecycleEvents.START_DATA_PACK_RELOAD`, `END_DATA_PACK_RELOAD` |
| `org.quiltmc.qsl.resource.loader.api.client.ClientResourceLoaderEvents` | `com.digi.fqsl.resource.api.client.ClientResourceReloadEvents` |
| `ResourceLoader.registerBuiltinPack`, `registerReloader` | Fabric API's `ResourceLoader.registerBuiltinPack`, `registerReloadListener` |
| `org.quiltmc.qsl.entity.effect.api.StatusEffectRemovalReason` | `com.digi.fqsl.effect.api.EffectRemovalReason` |
| `QuiltLivingEntityStatusEffectExtensions.removeStatusEffect`, `clearStatusEffects` | `com.digi.fqsl.effect.api.EffectRemoval.removeEffect`, `removeAllEffects` |
| `QuiltStatusEffectExtensions.shouldRemove` | `MobEffect.shouldRemove`, from `com.digi.fqsl.effect.api.FqslMobEffect` |
| `org.quiltmc.qsl.entity.effect.api.StatusEffectEvents` | Fabric API's `ServerMobEffectEvents`, with `EffectRemoval.currentReason()` |
| `org.quiltmc.qsl.crash.api.CrashReportEvents` | `com.digi.fqsl.crash.api.CrashReportEvents` |
| `events`, `client_events`, `server_events` entrypoints | `fqsl:events`, `fqsl:client_events`, `fqsl:server_events` |
| `org.quiltmc.qsl.base.api.event.ListenerPhase` | `com.digi.fqsl.entrypoint.api.ListenerPhase` |
| `org.quiltmc.qsl.data.callback.api.CodecAware`, `CodecMap`, `DynamicEventCallbackSource` | `com.digi.fqsl.datacallback.api.CodecAware`, `CodecMap`, `DynamicEventCallbackSource` |
| `org.quiltmc.qsl.data.callback.api.predicate.*` | `com.digi.fqsl.datacallback.api.predicate.*` |
| `QuiltTagKey.of(registry, id, TagType.CLIENT_ONLY)`, `TagType.CLIENT_FALLBACK` | `com.digi.fqsl.clienttag.api.client.ClientTagKeys.clientOnly`, `clientFallback` |
| `org.quiltmc.qsl.tag.api.TagRegistry` | Fabric API's `ClientTags` |
