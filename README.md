# Fabricated Quilt Standard Libraries

FQSL brings the parts of the [Quilt Standard Libraries](https://github.com/QuiltMC/quilt-standard-libraries) that Fabric API doesn't have to Fabric on newer versions of Minecraft. Every module is built on top of Fabric API instead of next to it: events are Fabric events, networking is Fabric networking, and anything Fabric already does is left to Fabric.

FQSL isn't affiliated with or endorsed by QuiltMC.

## Installing

```kotlin
repositories {
	maven("https://maven.egek.dev")
}

dependencies {
	implementation("com.digi.fqsl:fqsl:1.1.0+26.4")
}
```

`com.digi.fqsl:fqsl` pulls in every module. Each module is also published on its own as `com.digi.fqsl:fqsl-<module>`, so you can depend on just the ones you use. See [Getting started](docs/getting-started.md).

## Documentation

Start at the [documentation index](docs/README.md). It lists every module with a page for each.

## Building

FQSL needs JDK 25. Build every module and run the server game tests with:

```
./gradlew build runGameTest
```

Each module with client tests also has a `runClientGameTest` task, which opens a game window:

```
./gradlew :fqsl-resource-loader:runClientGameTest
```

The build uses Minecraft 26.4.1. To build and test against 26.4 instead, pass its Minecraft and Fabric API versions:

```
./gradlew build runGameTest -Pfqsl.minecraft=26.4 -Pfqsl.fabricApi=0.169.4+26.4
```

## License

Apache-2.0. FQSL contains code derived from QSL; see [NOTICE](NOTICE).
