# Getting started

FQSL runs on newer versions of Minecraft with Fabric Loader and Fabric API. [Compatibility](compatibility.md) lists the exact versions each release needs.

## Adding the repository

```kotlin
repositories {
	maven("https://maven.egek.dev")
}
```

## Everything or single modules

The `fqsl` artifact nests every module, the same way `fabric-api` does:

```kotlin
dependencies {
	implementation("com.digi.fqsl:fqsl:1.0.0+26.4")
}
```

If you only need one or two modules, depend on them directly. Each module brings the FQSL and Fabric API modules it needs with it:

```kotlin
dependencies {
	implementation("com.digi.fqsl:fqsl-recipe-api:1.0.0+26.4")
}
```

Your mod should declare the FQSL modules it uses in its own `fabric.mod.json`, so players get a clear message when one is missing:

```json
"depends": {
	"fqsl-recipe-api": "*"
}
```

## Shipping FQSL inside your mod

If you'd rather not make players install FQSL themselves, nest the modules you use with Loom's `include`:

```kotlin
dependencies {
	implementation("com.digi.fqsl:fqsl-recipe-api:1.0.0+26.4")
	include("com.digi.fqsl:fqsl-recipe-api:1.0.0+26.4")
}
```

Fabric Loader picks the newest copy when several mods nest the same module.

## Public API and internals

Classes in a module's `api` package are the public API. Anything in `impl` or `mixin` is internal, marked `@ApiStatus.Internal`, and can change in any release without notice.
