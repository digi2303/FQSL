# Migrating from QSL

FQSL keeps QSL's ideas and most of its API shape, but it's built on Fabric API and Minecraft 26.4, so names follow Mojang mappings and anything Fabric API already covers is gone. This page maps QSL classes to their FQSL or Fabric API replacements.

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
