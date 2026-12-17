# Crash Reports

`fqsl-crash-reports` lets you add your own details to crash reports.

When the game crashes in your code, the report shows vanilla's view of what happened: the level, the entity or block being ticked, and the system. Your mod's state, like a config mode or which machine was running, isn't there unless you add it.

```kotlin
dependencies {
	implementation("com.digi.fqsl:fqsl-crash-reports:1.0.0+26.4")
}
```

## Minimal example

A line in the system details of every crash report:

```java
CrashReportEvents.SYSTEM_DETAILS.register(report -> report.setDetail("Example Mod Mode", "testing"));
```

Every crash report now ends with:

```
-- System Details --
Details:
	...
	Example Mod Mode: testing
```

## Concepts

### Events

Each event runs while vanilla fills one part of a report. Add details with `setDetail`.

| Event | Runs when vanilla writes | You get |
|---|---|---|
| `SYSTEM_DETAILS` | The system details at the end of every report | `SystemReport` |
| `REPORT_DETAILS` | Any crash report, before its sections | `CrashReport` |
| `LEVEL_DETAILS` | The "Affected level" section | `Level`, `CrashReportCategory` |
| `ENTITY_DETAILS` | A section about an entity | `Entity`, `CrashReportCategory` |
| `BLOCK_ENTITY_DETAILS` | A section about a block entity | `BlockEntity`, `CrashReportCategory` |
| `BLOCK_DETAILS` | A section about a block | `LevelHeightAccessor`, `BlockPos`, `BlockState`, `CrashReportCategory` |

### Adding a section

`REPORT_DETAILS` can add sections of its own:

```java
CrashReportEvents.REPORT_DETAILS.register(report -> report.addCategory("Example Mod").setDetail("Loaded widgets", 3));
```

```
-- Example Mod --
Details:
	Loaded widgets: 3
```

It runs once per report, even when the report is written more than once.

## More examples

Details about the thing that crashed:

```java
CrashReportEvents.LEVEL_DETAILS.register((level, category) -> category.setDetail("Example Level Data", level.dimension().identifier()));
CrashReportEvents.ENTITY_DETAILS.register((entity, category) -> category.setDetail("Example Entity Data", entity.tickCount));
CrashReportEvents.BLOCK_ENTITY_DETAILS.register((blockEntity, category) -> category.setDetail("Example Block Entity Data", blockEntity.getType().builtInRegistryHolder().getRegisteredName()));
CrashReportEvents.BLOCK_DETAILS.register((level, pos, state, category) -> category.setDetail("Example Block Data", state.getBlock().getDescriptionId()));
```

Check the type yourself to add details only for your own entities or blocks.

## Gotchas

- The game is already crashing when these events run. Keep listeners simple, and don't touch state that might be what broke.
- A listener that throws doesn't stop the report. Its error is written in as a `Failed listener <class>` detail, and the other listeners still run.
- `CrashReportCategory.setDetail` also takes a `CrashReportDetail`, a lambda that runs when the line is written. If it throws, vanilla writes the error in that line.
- Subclasses that override `fillCrashReportCategory` add their own lines after yours.

## Differences from QSL

- Package `com.digi.fqsl.crash.api` instead of `org.quiltmc.qsl.crash.api`.
- `WORLD_DETAILS` is now `LEVEL_DETAILS`, and `BLOCKENTITY_DETAILS` is now `BLOCK_ENTITY_DETAILS`.
- `CRASH_REPORT_CREATION` is now `REPORT_DETAILS`. It runs at the same point, before the report's sections are written.
- A listener that throws is written into the report instead of breaking it.
- QSL's fix for broken stack traces in mod sections is gone, because vanilla now handles that case.
- The list of mods in the system details comes from Fabric API.
