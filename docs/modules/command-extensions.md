# Command Extensions

`fqsl-command-extensions` lets you write command arguments that only the server understands. Clients see a vanilla argument in their place and ask the server for suggestions, so players can use your commands without having your mod installed.

In vanilla, every argument type is sent to clients as part of the command tree. A custom argument type has to be registered, and a client that doesn't know it can't join. Server arguments are never registered and never sent.

```kotlin
dependencies {
	implementation("com.digi.fqsl:fqsl-command-extensions:1.0.0+26.4")
}
```

## Minimal example

A `/paint` command that takes a dye color:

```java
CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) -> {
	dispatcher.register(Commands.literal("paint")
			.then(Commands.argument("color", EnumArgument.enumArgument(DyeColor.class))
					.executes(context -> {
						DyeColor color = EnumArgument.getEnum(context, "color", DyeColor.class);
						context.getSource().sendSuccess(() -> Component.literal("Painted it " + color.getSerializedName()), false);
						return 1;
					})));
});
```

Players type `/paint light_blue`, and typing `/paint li` suggests `light_blue`, `light_gray` and `lime`, with or without FQSL on their side.

## Concepts

### Enum arguments

`EnumArgument.enumArgument(Class)` accepts the names of an enum's constants. Enums that implement `StringRepresentable`, like `DyeColor`, use `getSerializedName()`. Other enums use the constant's name in lower case, so `Mood.GRUMPY` is typed as `grumpy`.

```java
public enum Mood {
	HAPPY,
	GRUMPY
}

Commands.argument("mood", EnumArgument.enumArgument(Mood.class))
```

Read the value with `EnumArgument.getEnum(context, name, Mood.class)`. An unknown value fails with vanilla's "Invalid value" error.

### Writing your own server argument

Implement `ServerArgument.ContextFree` for an argument that only needs the text, or `ServerArgument` for one that needs the parse context, the way vanilla's `SerializableArgument` works. `fallback()` returns the vanilla argument clients get instead:

```java
public final class RomanNumeralArgument implements ServerArgument.ContextFree<Integer> {
	private static final List<String> NUMERALS = List.of("i", "ii", "iii", "iv", "v");
	private static final DynamicCommandExceptionType NOT_A_NUMERAL = new DynamicCommandExceptionType(value -> Component.literal(value + " isn't a numeral from i to v"));

	@Override
	public Integer parse(StringReader reader) throws CommandSyntaxException {
		int start = reader.getCursor();
		String text = reader.readUnquotedString();
		int index = NUMERALS.indexOf(text);

		if (index == -1) {
			reader.setCursor(start);
			throw NOT_A_NUMERAL.createWithContext(reader, text);
		}

		return index + 1;
	}

	@Override
	public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
		return SuggestionContext.suggest(NUMERALS, builder);
	}

	@Override
	public ArgumentType<?> fallback() {
		return StringArgument.word();
	}
}
```

Pass it to `Commands.argument` with `toBrigadier()`:

```java
Commands.argument("level", new RomanNumeralArgument().toBrigadier())
```

Read the value with `context.getArgument("level", Integer.class)`, as with any other argument.

### What clients see

When the server sends its command tree, FQSL replaces each server argument with its fallback. If the argument has no custom suggestions, FQSL also tells clients to ask the server for them. The server then suggests with your argument's `listSuggestions`.

Everything else happens on the server: parsing, error messages, functions in data packs and `/help` all use your argument.

## Gotchas

- Clients check what players type against the fallback. Pick one that accepts every valid value, or players see red text for input that would work. A single word fits names like `light_blue`; use `StringArgument.greedyString()` for input with spaces.
- The client's red-text errors come from the fallback, not your argument. Your argument's errors show up after the player sends the command.
- Every enum constant needs a different name that can be typed as one unquoted word: letters, digits, `_`, `-`, `.` and `+`. `enumArgument` throws an `IllegalArgumentException` otherwise.
- `fallback()` must return a vanilla argument, or another registered one. Returning a server argument throws when you call `toBrigadier()`.
- Modded clients get the fallback too. There is no way to give them the real argument.
- Server arguments have no `type()`. Code that serializes a command tree without going through vanilla's packet or report gets an `UnsupportedOperationException` that says so.

## Differences from QSL

- Package `com.digi.fqsl.command.api` instead of `org.quiltmc.qsl.command.api`.
- `ServerArgumentType.register` and `ArgumentTypeFallbackProvider` are replaced by `ServerArgument`. Nothing is registered: the argument says what its fallback is.
- QSL sent the real argument to clients that had the mod. FQSL always sends the fallback, so there's no handshake and nothing to keep in sync.
- `EnumArgumentType` is now `EnumArgument`. It returns the enum constant directly instead of a string, and it uses `StringRepresentable` names when the enum has them.
- QSL's `EnumArgumentType(String...)` for fixed string choices is gone. Use an enum.
- `CommandRegistrationCallback`, `EntitySelectorOptionRegistry` and client commands aren't part of this module. Fabric API has them in `fabric-command-api-v2`.
