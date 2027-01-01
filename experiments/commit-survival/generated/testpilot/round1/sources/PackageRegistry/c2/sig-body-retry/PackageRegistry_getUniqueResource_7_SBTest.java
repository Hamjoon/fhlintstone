// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import de.fhlintstone.packages.PackageRegistry;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.util.Collections;
import java.util.Locale;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.packages.PackageRegistry
// public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException
public class PackageRegistry_getUniqueResource_7_SBTest {

    @Test
    public void testGetUniqueResource() throws Exception {
        // Build a PackageRegistry instance without relying on its (unknown) constructor
        // signature and let every invoked method fall through to the real implementation.
        PackageRegistry registry = Mockito.mock(PackageRegistry.class, Mockito.CALLS_REAL_METHODS);
        assertNotNull("A PackageRegistry instance is required for this test.", registry);

        // A mocked instance never runs the initialisers, therefore instance level loggers
        // would stay null and blow up inside the real implementation.
        installLoggers(registry);

        // Locate the internal lookup table ('resourcesByURI'), possibly declared in a super class.
        Field resourcesByURIField = findField(PackageRegistry.class, "resourcesByURI");
        assertNotNull("PackageRegistry must expose a 'resourcesByURI' lookup table.", resourcesByURIField);
        resourcesByURIField.setAccessible(true);

        // Provide an empty lookup table so that no resource is registered at all.
        // The field is a (Guava) Multimap, hence a plain HashMap cannot be assigned to it.
        Class<?> mapType = resourcesByURIField.getType();
        Object emptyLookupTable = createEmptyLookupTable(mapType);
        assertNotNull("Could not create an empty lookup table of type " + mapType.getName(), emptyLookupTable);
        assertTrue("The lookup table must be assignable to " + mapType.getName(),
                mapType.isInstance(emptyLookupTable));

        resourcesByURIField.set(registry, emptyLookupTable);

        final URI patientURI = URI.create("http://example.org/fhir/Patient/4711");
        final URI encounterURI = URI.create("http://example.org/fhir/Encounter/1");

        // Case 0: nothing is registered for the requested URI -> an empty Optional is returned.
        Optional<?> result = registry.getUniqueResource(patientURI);
        assertNotNull("getUniqueResource must never return null.", result);
        assertTrue("An unregistered URI must not resolve to any resource.", result.isEmpty());
        assertThat(result, Matchers.equalTo(Optional.empty()));

        // The behaviour is stable for further URIs and repeated lookups (no exception is thrown).
        assertThat(registry.getUniqueResource(encounterURI), Matchers.equalTo(Optional.empty()));
        assertThat(registry.getUniqueResource(patientURI), Matchers.equalTo(Optional.empty()));
    }

    /**
     * Searches the whole hierarchy for the given field.
     */
    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // keep searching in the super class hierarchy
            }
        }
        return null;
    }

    /**
     * Creates an empty lookup table that matches the declared field type.
     * Guava's HashMultimap is preferred, a stub is used as a last resort.
     */
    private static Object createEmptyLookupTable(Class<?> mapType) {
        // 1) Guava's HashMultimap.create() (the field type normally is com.google.common.collect.Multimap)
        try {
            Class<?> hashMultimap = Class.forName("com.google.common.collect.HashMultimap");
            Method create = hashMultimap.getMethod("create");
            Object candidate = create.invoke(null);
            if (mapType.isInstance(candidate)) {
                return candidate;
            }
        } catch (Throwable ignored) {
            // Guava not reachable - fall through
        }

        // 2) Any usable no-argument constructor of the declared (concrete) type
        if (!mapType.isInterface()) {
            try {
                Constructor<?> ctor = mapType.getDeclaredConstructor();
                ctor.setAccessible(true);
                Object candidate = ctor.newInstance();
                if (mapType.isInstance(candidate)) {
                    return candidate;
                }
            } catch (Throwable ignored) {
                // fall through
            }
        }

        // 3) A stub reporting "no entries" for every key
        Answer<Object> emptyEntries = invocation -> {
            if ("get".equals(invocation.getMethod().getName()) && invocation.getArguments().length == 1) {
                return Collections.emptyList();
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        };
        try {
            return Mockito.mock(mapType, emptyEntries);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Replaces null logger instances of a mocked object with working stand-ins.
     */
    private static void installLoggers(Object target) {
        for (Class<?> current = target.getClass(); current != null; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                int modifiers = field.getModifiers();
                if (Modifier.isStatic(modifiers)) {
                    continue; // static loggers are initialised by the class loader
                }
                if (!field.getName().toLowerCase(Locale.ROOT).contains("logger")) {
                    continue;
                }
                Class<?> fieldType = field.getType();
                if (fieldType.isPrimitive() || String.class.equals(fieldType)) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (field.get(target) != null) {
                        continue;
                    }
                    Object logger = createLogger(fieldType, current);
                    if (logger != null) {
                        field.set(target, logger);
                    }
                } catch (Throwable ignored) {
                    // ignore - the test continues with whatever the instance provides
                }
            }
        }
    }

    /**
     * Builds a logger instance: a real one if possible, otherwise a pass-through stub
     * whose exit()/throwing() calls simply return their first argument.
     */
    private static Object createLogger(Class<?> loggerType, Class<?> owner) {
        try {
            Constructor<?> ctor = loggerType.getDeclaredConstructor();
            ctor.setAccessible(true);
            return ctor.newInstance();
        } catch (Throwable ignored) {
            // try the next strategy
        }
        try {
            Constructor<?> ctor = loggerType.getDeclaredConstructor(Class.class);
            ctor.setAccessible(true);
            return ctor.newInstance(owner);
        } catch (Throwable ignored) {
            // try the next strategy
        }
        Answer<Object> passThrough = invocation -> {
            String name = invocation.getMethod().getName();
            Object[] args = invocation.getArguments();
            if (("exit".equals(name) || "throwing".equals(name)) && args.length > 0) {
                return args[0];
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        };
        try {
            return Mockito.mock(loggerType, passThrough);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
