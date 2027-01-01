// Use this package and copy the imports your test needs.
package de.fhlintstone.process.config;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.process.config.ProcessConfiguration
// public Optional<StructureDefinitionClassConfiguration> getStructureDefinition(URI structureDefinitionURI)
public class ProcessConfiguration_getStructureDefinition_1_SBTest {

    private static final URI MATCHING_URI =
            URI.create("http://www.example.com/process/structureDefinition");
    private static final URI OTHER_URI =
            URI.create("http://www.example.com/process/anotherStructureDefinition");
    private static final URI UNKNOWN_URI =
            URI.create("http://www.example.com/process/unknownStructureDefinition");

    @Test
    public void testGetStructureDefinition() {
        // two registered structure definitions, the second one is the one we look up later
        StructureDefinitionClassConfiguration other = structureDefinition(OTHER_URI);
        StructureDefinitionClassConfiguration matching = structureDefinition(MATCHING_URI);

        ProcessConfiguration configuration = newProcessConfiguration();
        injectStructureDefinitionClasses(configuration, Arrays.asList(other, matching));

        Optional<StructureDefinitionClassConfiguration> result =
                configuration.getStructureDefinition(MATCHING_URI);

        // the configured structure definition is returned ...
        assertTrue("the registered structure definition must be found", result.isPresent());
        assertSame("exactly the registered configuration must be returned", matching, result.get());

        // ... and an unregistered one leads to an empty result
        assertFalse("an unregistered structure definition must not be reported",
                configuration.getStructureDefinition(UNKNOWN_URI).isPresent());
    }

    /**
     * Creates a {@link StructureDefinitionClassConfiguration} which reports the given URI.
     */
    private static StructureDefinitionClassConfiguration structureDefinition(URI uri) {
        StructureDefinitionClassConfiguration configuration =
                Mockito.mock(StructureDefinitionClassConfiguration.class);
        // doReturn(...) keeps this independent of the concrete return type of the getter
        Mockito.doReturn(uri).when(configuration).getStructureDefinition();
        return configuration;
    }

    /**
     * Creates the object under test without depending on a concrete constructor signature.
     */
    private static ProcessConfiguration newProcessConfiguration() {
        try {
            Constructor<ProcessConfiguration> constructor =
                    ProcessConfiguration.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (ReflectiveOperationException e) {
            // fall back to an instance whose real methods are executed
            return Mockito.mock(ProcessConfiguration.class, Mockito.CALLS_REAL_METHODS);
        }
    }

    /**
     * Registers the given structure definition classes inside the configuration.
     *
     * <p>The backing field is {@code private final} and typed as an immutable collection
     * (e.g. {@code ImmutableList}), therefore the replacement value has to match the declared
     * field type and the {@code final} restriction has to be lifted before writing.</p>
     */
    private static void injectStructureDefinitionClasses(ProcessConfiguration configuration,
                                                         List<StructureDefinitionClassConfiguration> classes) {
        Field field = findField(configuration.getClass(), "structureDefinitionClasses");
        assertNotNull("ProcessConfiguration#structureDefinitionClasses", field);
        field.setAccessible(true);

        Object value = compatibleValue(classes, field.getType());

        try {
            makeNonFinal(field);
            field.set(configuration, value);
        } catch (IllegalArgumentException | IllegalAccessException e) {
            // last resort: write the field bypassing the regular access checks
            if (!writeWithUnsafe(field, configuration, value)) {
                throw new AssertionError("unable to register the structure definition classes", e);
            }
        }
    }

    /**
     * Builds a value which can safely be assigned to a field of the given type.
     */
    private static Object compatibleValue(List<StructureDefinitionClassConfiguration> classes,
                                          Class<?> fieldType) {
        if (fieldType.isInstance(classes)) {
            return classes;
        }
        if (Set.class.isAssignableFrom(fieldType)) {
            return new LinkedHashSet<>(classes);
        }
        if (Collection.class.isAssignableFrom(fieldType)) {
            return new ArrayList<>(classes);
        }

        // immutable collection types such as guava's ImmutableList / ImmutableSet
        Object immutable = immutableCopy(classes, fieldType);
        if (immutable != null) {
            return immutable;
        }
        return new ArrayList<>(classes);
    }

    private static Object immutableCopy(List<StructureDefinitionClassConfiguration> classes,
                                        Class<?> fieldType) {
        Object result = copyOfStaticFactory("com.google.common.collect.ImmutableList", fieldType, classes);
        if (result != null) {
            return result;
        }
        return copyOfStaticFactory("com.google.common.collect.ImmutableSet", fieldType, classes);
    }

    private static Object copyOfStaticFactory(String className, Class<?> fieldType, Collection<?> values) {
        try {
            Class<?> type = Class.forName(className);
            if (!type.isAssignableFrom(fieldType)) {
                return null;
            }
            Method copyOf = type.getMethod("copyOf", Collection.class);
            return copyOf.invoke(null, new ArrayList<Object>(values));
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    /**
     * Removes the {@code final} modifier so that the field can be written reflectively.
     */
    private static void makeNonFinal(Field field) {
        try {
            Field modifiersField = Field.class.getDeclaredField("modifiers");
            modifiersField.setAccessible(true);
            modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // not supported on every JVM - the unsafe fallback below takes over
        }
    }

    private static boolean writeWithUnsafe(Field field, Object target, Object value) {
        try {
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            Object unsafe = theUnsafe.get(null);

            Long offset = (Long) unsafeClass.getMethod("objectFieldOffset", Field.class)
                    .invoke(unsafe, field);
            unsafeClass.getMethod("putObject", Object.class, long.class, Object.class)
                    .invoke(unsafe, target, offset, value);
            return true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Object.class;
             current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // continue with the next entry of the hierarchy
            }
        }
        return null;
    }
}
