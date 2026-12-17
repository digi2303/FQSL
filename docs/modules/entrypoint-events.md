# Entrypoint Events

`fqsl-entrypoint-events` registers Fabric event listeners that you list in `fabric.mod.json`, so you don't write the code that registers them.

A mod with many listeners usually has an initializer full of `EVENT.register(...)` calls. With this module, a class that implements an event's listener interface is enough.

```kotlin
dependencies {
	implementation("com.digi.fqsl:fqsl-entrypoint-events:1.1.0+26.4")
}
```

## Minimal example

A listener class:

```java
public class ExampleListeners implements ServerLifecycleEvents.ServerStarted, ServerTickEvents.EndTick {
	public static boolean started;
	public static int ticks;

	@Override
	public void onServerStarted(MinecraftServer server) {
		started = true;
	}

	@Override
	public void onEndTick(MinecraftServer server) {
		ticks++;
	}
}
```

Listed in `fabric.mod.json`:

```json
"entrypoints": {
	"fqsl:events": [
		"com.example.ExampleListeners"
	]
}
```

One instance of `ExampleListeners` is now registered to `ServerLifecycleEvents.SERVER_STARTED` and `ServerTickEvents.END_SERVER_TICK`.

## Concepts

### Entrypoints

| Entrypoint | Registered on |
|---|---|
| `fqsl:events` | Clients and servers |
| `fqsl:client_events` | Clients only |
| `fqsl:server_events` | Dedicated servers only |

Listeners are registered while mods initialize: common ones with the `main` entrypoints, the others with the `client` and `server` entrypoints. Fabric API's events don't fire before then.

### Finding the event

For each interface a listener implements, FQSL looks for a `public static final Event` field of that interface's type, in the interface itself or in the class the interface is declared in. That's where Fabric API and most mods put their events:

- `ServerTickEvents.EndTick` is the type of `ServerTickEvents.END_SERVER_TICK`.
- `UseBlockCallback` is the type of `UseBlockCallback.EVENT`.

Interfaces with no such field are ignored, so a listener can also implement interfaces that aren't events.

### Phases

`@ListenerPhase` registers the listener to a phase of one of its events:

```java
@ListenerPhase(listener = ServerTickEvents.EndTick.class, phase = "example:early")
public class EarlyTickListener implements ServerTickEvents.EndTick {
	public static int ticks;

	@Override
	public void onEndTick(MinecraftServer server) {
		ticks++;
	}
}
```

The phase only changes the order if someone gives it one, with `addPhaseOrdering`:

```java
ServerTickEvents.END_SERVER_TICK.addPhaseOrdering(EARLY, Event.DEFAULT_PHASE);
```

Put more than one `@ListenerPhase` on a class to pick phases for several events.

## Gotchas

- A listener class must have a public constructor with no parameters.
- The game stops at startup with an error naming your mod when a listed class implements no event's listener interface, when an interface is used by more than one event, or when `@ListenerPhase` names an interface that isn't one of the class's events.
- An interface used by more than one event can't be listed. In Fabric API, that's `ServerConfigurationConnectionEvents.Configure`, used by `BEFORE_CONFIGURE` and `CONFIGURE`. Register it in code.
- Events you get from a method, like `ScreenEvents.afterRender(screen)`, or that live in an unrelated class, aren't found. Register those in code too.

## Differences from QSL

- Package `com.digi.fqsl.entrypoint.api` instead of `org.quiltmc.qsl.base.api.event`.
- The entrypoints are `fqsl:events`, `fqsl:client_events` and `fqsl:server_events` instead of `events`, `client_events` and `server_events`.
- Listener interfaces don't need to extend `EventAwareListener`. Any Fabric API event, and most mods' events, work as they are.
- `@ListenerPhase(callbackTarget = X.class, namespace = "example", path = "early")` is now `@ListenerPhase(listener = X.class, phase = "example:early")`.
- `Event.listenAll` is gone. Register to each event in code, or list the class as an entrypoint.
