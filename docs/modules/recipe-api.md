# Recipe API

`fqsl-recipe-api` lets you add, replace and remove recipes from code every time data packs load. You'd use it when a recipe depends on configuration or on other mods, or when you need to change a vanilla recipe without shipping a data pack that overrides the whole file.

```kotlin
dependencies {
	implementation("com.digi.fqsl:fqsl-recipe-api:1.0.0+26.4")
}
```

## Minimal example

```java
public static final ResourceKey<Recipe<?>> EMERALD_FROM_STICKS =
		ResourceKey.create(Registries.RECIPE, Identifier.fromNamespaceAndPath("example", "emerald_from_sticks"));

@Override
public void onInitialize() {
	RecipeLoadingEvents.ADD.register(context -> context.add(EMERALD_FROM_STICKS, new ShapelessRecipe(
			new Recipe.CommonInfo(true),
			new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, ""),
			new ItemStackTemplate(Items.EMERALD, 1),
			List.of(Ingredient.of(Items.STICK), Ingredient.of(Items.STICK)))));
}
```

Two sticks in a crafting grid now make an emerald, on startup and after every `/reload`.

## Concepts

Each load runs three phases, in this order:

1. Data pack recipes are parsed.
2. `RecipeLoadingEvents.ADD` adds recipes. Static recipes from `RecipeManagerHelper.registerStaticRecipe` are added first.
3. `RecipeLoadingEvents.MODIFY` replaces recipes.
4. `RecipeLoadingEvents.REMOVE` removes recipes.

Every phase sees the result of the ones before it, so a `MODIFY` listener can replace a recipe that an `ADD` listener added, and a `REMOVE` listener sees modified recipes.

All three contexts are a `RecipeView`: `contains`, `get`, `recipes()` and `recipes(RecipeType)` show the recipes as they stand in that phase. `registries()` gives you the registries of the load, which you need for anything that refers to data, like item tags in an ingredient.

Listeners run on a worker thread during the reload, not on the server thread. Don't touch the world or players from them.

## More examples

The examples below use a small helper:

```java
private static ShapelessRecipe shapeless(Item result, int count, Ingredient... ingredients) {
	return new ShapelessRecipe(
			new Recipe.CommonInfo(true),
			new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, ""),
			new ItemStackTemplate(result, count),
			List.of(ingredients));
}
```

### Replacing a vanilla recipe

```java
RecipeLoadingEvents.MODIFY.register(context -> {
	Ingredient oakLogs = Ingredient.of(context.registries().lookupOrThrow(Registries.ITEM).getOrThrow(ItemTags.OAK_LOGS));
	context.replace(OAK_PLANKS, shapeless(Items.OAK_PLANKS, 8, oakLogs));
});
```

`replace` throws `IllegalArgumentException` if there's no recipe with that key, so a typo or a recipe that another mod removed fails loudly instead of doing nothing.

### Removing recipes

```java
RecipeLoadingEvents.REMOVE.register(context -> context.remove(DIAMOND_BLOCK));
```

`removeIf` removes everything that matches a predicate, optionally limited to one recipe type:

```java
RecipeLoadingEvents.REMOVE.register(context ->
		context.removeIf(RecipeType.SMELTING, holder -> holder.id().identifier().getNamespace().equals("example")));
```

### Static recipes

A static recipe is built on every load, like a recipe file that ships with your mod:

```java
RecipeManagerHelper.registerStaticRecipe(DIAMOND_FROM_DIRT, registries -> shapeless(Items.DIAMOND, 1, Ingredient.of(Items.DIRT)));
```

The factory gets the registries of each load, so it can use tags.

## Data formats

This module reads no files of its own. Recipes you add are normal recipes and can be overridden by a data pack recipe file with the same key.

## Gotchas

- A data pack recipe with the same key as one you add wins, and your `add` call does nothing. This lets data packs override code, the same way they override built-in recipes.
- Adding the same key twice from code in one load throws `IllegalStateException`.
- Removed recipes stay in the `minecraft:recipe` registry. They're only taken out of the recipe manager, which is what crafting, the recipe book, giving recipes to players and recipe syncing use. Advancements point at recipes through the registry, and every vanilla recipe has an advancement that gives it to players, so taking the entry out of the registry would make the reload fail. The visible effect: `/recipe give` still suggests and accepts a removed recipe's key, but the player can't craft it.
- `registries()` in the `REMOVE` phase is the finished registry set of the server, while in `ADD` and `MODIFY` it's the set still being loaded. Both can look up tags.

## Differences from QSL

- Recipe keys are `ResourceKey<Recipe<?>>`, not `Identifier`, matching newer versions of Minecraft.
- `RecipeData` and the codec-based helpers are gone. In newer versions of Minecraft you get the registries directly, so you build normal `Recipe` objects.
- `RecipeManagerHelper.addRecipes`, `modifyRecipes` and `removeRecipes` are gone. Register on `RecipeLoadingEvents` instead.
- Events are Fabric `Event`s.
- Removed recipes stay in the recipe registry, see the gotchas above.
