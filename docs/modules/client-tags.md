# Client Tags

`fqsl-client-tags` makes ordinary tag checks on the client, like `state.is(tag)` and `stack.is(tag)`, read a tag from your mod's own tag files instead of the server's.

The client gets its tags from the server. When your mod is client side only, or the player joins a server without it, the server never sends your tags and every check of them is false. Fabric API's `ClientTags` can read your local tag files, but only when you call it, so vanilla code and your existing `is` checks don't use it.

```kotlin
dependencies {
	implementation("com.digi.fqsl:fqsl-client-tags:1.1.0+26.4")
}
```

## Minimal example

Mark the tag once, on the client:

```java
public static final TagKey<Block> CLIENT_ONLY = ClientTagKeys.clientOnly(tag("client_only"));
```

Put the tag in your mod's `data/example/tags/block/client_only.json`, as usual:

```json
{"values": ["minecraft:stone"]}
```

On the client, `Blocks.STONE.defaultBlockState().is(CLIENT_ONLY)` is now true on every server, with or without your mod.

## Concepts

### Client only and fallback

| Mark | On the client, a check uses |
|---|---|
| `ClientTagKeys.clientOnly(tag)` | Your mod's tag files, always. Whatever the server has for the tag is ignored. |
| `ClientTagKeys.clientFallback(tag)` | The server's tag when the server has one, and your mod's tag files when it doesn't. |

Use client only for tags that only matter to the client, like render or sound settings. Use fallback for tags your server side code also reads, so a server with your mod and its data packs still decides, and a server without it falls back to your defaults.

```java
public static final TagKey<Block> FALLBACK_ON_SERVER = ClientTagKeys.clientFallback(tag("fallback_on_server"));
```

`ClientTagKeys.isClientOnly(tag)` and `isClientFallback(tag)` tell you how a tag is marked.

### Where local tags come from

Local tags are read by Fabric API's `ClientTags`, from the `data/<namespace>/tags/` folder of every mod jar, including Minecraft's. Tags can include other tags, and `replace` works as in data packs. Data packs, built-in packs and resource packs aren't read.

## Gotchas

- Mark tags while the client starts, before they're checked.
- A tag can only be marked one way. Marking it both ways throws.
- Only `is(TagKey)` checks change. Code that lists a tag's entries, like `Registry.getTagOrEmpty` or `HolderLookup.get(tag)`, still sees the server's tag.
- In singleplayer the client and the server inside it share block and item tag data. Your server side code then sees the marked behavior too, which for fallback tags gives the same result.
- Local tag files are read once and cached. Changing them needs a restart.
- Unmarked tags cost one map lookup per check.

## Differences from QSL

- Package `com.digi.fqsl.clienttag.api.client` instead of `org.quiltmc.qsl.tag.api`.
- `QuiltTagKey.of(registry, id, TagType.CLIENT_ONLY)` is now `ClientTagKeys.clientOnly(TagKey.create(registry, id))`, and `TagType.CLIENT_FALLBACK` is now `ClientTagKeys.clientFallback`.
- A fallback tag uses the server's tag whenever the server has one. QSL also returned true when only the local tag had the entry.
- QSL read local tags from resource packs, in `assets/<namespace>/tags/`, and reloaded them with the resources. FQSL uses Fabric API's local tags, read once from the mod jars' `data/<namespace>/tags/`. Move your client tag files there; resource packs can no longer change them.
- `TagRegistry` is gone. List local tag entries with Fabric API's `ClientTags.getOrCreateLocalTag`.
