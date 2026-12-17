/*
 * Copyright 2021 The Quilt Project
 * Copyright 2026 digi
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.digi.fqsl.entrypoint.impl;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import net.minecraft.resources.Identifier;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.EntrypointContainer;

import com.digi.fqsl.entrypoint.api.ListenerPhase;

@ApiStatus.Internal
public final class EventListenerRegistration {
	private static final Map<Class<?>, List<NamedEvent>> EVENTS_BY_LISTENER_TYPE = new ConcurrentHashMap<>();

	private EventListenerRegistration() {
	}

	public static void registerEntrypoints(String key) {
		for (EntrypointContainer<Object> container : FabricLoader.getInstance().getEntrypointContainers(key, Object.class)) {
			Object listener = container.getEntrypoint();

			try {
				register(listener);
			} catch (IllegalArgumentException e) {
				throw new IllegalStateException("Mod " + container.getProvider().getMetadata().getId() + " has an invalid " + key + " entrypoint", e);
			}
		}
	}

	// Validates everything first, so a listener is registered to all of its events or to none.
	@SuppressWarnings({"unchecked", "rawtypes"})
	public static void register(Object listener) {
		Class<?> listenerClass = listener.getClass();
		Map<Class<?>, Event<?>> events = new LinkedHashMap<>();

		for (Class<?> type : listenerTypes(listenerClass)) {
			List<NamedEvent> found = eventsFor(type);

			if (found.size() > 1) {
				throw new IllegalArgumentException(listenerClass.getName() + " implements " + type.getName() + ", which is used by more than one event: "
						+ found.stream().map(NamedEvent::name).toList() + ". Register it to the one you want in code.");
			}

			if (found.size() == 1) {
				events.put(type, found.getFirst().event());
			}
		}

		if (events.isEmpty()) {
			throw new IllegalArgumentException(listenerClass.getName() + " doesn't implement the listener interface of any event");
		}

		Map<Class<?>, Identifier> phases = new IdentityHashMap<>();

		for (ListenerPhase phase : listenerClass.getAnnotationsByType(ListenerPhase.class)) {
			if (!events.containsKey(phase.listener())) {
				throw new IllegalArgumentException(listenerClass.getName() + " sets a phase for " + phase.listener().getName() + ", which isn't one of its events");
			}

			phases.put(phase.listener(), Identifier.parse(phase.phase()));
		}

		events.forEach((type, event) -> {
			Identifier phase = phases.get(type);

			if (phase != null) {
				((Event) event).register(phase, listener);
			} else {
				((Event) event).register(listener);
			}
		});
	}

	private static Set<Class<?>> listenerTypes(Class<?> listenerClass) {
		Set<Class<?>> types = new LinkedHashSet<>();

		for (Class<?> current = listenerClass; current != null; current = current.getSuperclass()) {
			addInterfaces(current, types);
		}

		return types;
	}

	private static void addInterfaces(Class<?> type, Set<Class<?>> types) {
		for (Class<?> implemented : type.getInterfaces()) {
			if (types.add(implemented)) {
				addInterfaces(implemented, types);
			}
		}
	}

	// Fabric's convention: an event is a public static final field in its listener interface, or in the class the interface is declared in.
	private static List<NamedEvent> eventsFor(Class<?> type) {
		return EVENTS_BY_LISTENER_TYPE.computeIfAbsent(type, key -> {
			Map<Event<?>, NamedEvent> found = new IdentityHashMap<>();
			List<Class<?>> holders = new ArrayList<>();
			holders.add(key);

			if (key.getEnclosingClass() != null) {
				holders.add(key.getEnclosingClass());
			}

			for (Class<?> holder : holders) {
				for (Field field : holder.getDeclaredFields()) {
					Event<?> event = eventField(field, key);

					if (event != null) {
						found.putIfAbsent(event, new NamedEvent(holder.getName() + "." + field.getName(), event));
					}
				}
			}

			return Collections.unmodifiableList(new ArrayList<>(found.values()));
		});
	}

	private static @Nullable Event<?> eventField(Field field, Class<?> listenerType) {
		int modifiers = field.getModifiers();

		if (!Modifier.isPublic(modifiers) || !Modifier.isStatic(modifiers) || !Modifier.isFinal(modifiers) || field.getType() != Event.class) {
			return null;
		}

		if (!(field.getGenericType() instanceof ParameterizedType eventType) || rawType(eventType.getActualTypeArguments()[0]) != listenerType) {
			return null;
		}

		try {
			return (Event<?>) field.get(null);
		} catch (IllegalAccessException e) {
			throw new IllegalStateException("Couldn't read " + field, e);
		}
	}

	private static @Nullable Class<?> rawType(Type type) {
		if (type instanceof Class<?> c) {
			return c;
		}

		return type instanceof ParameterizedType parameterized ? rawType(parameterized.getRawType()) : null;
	}

	private record NamedEvent(String name, Event<?> event) {
	}
}
