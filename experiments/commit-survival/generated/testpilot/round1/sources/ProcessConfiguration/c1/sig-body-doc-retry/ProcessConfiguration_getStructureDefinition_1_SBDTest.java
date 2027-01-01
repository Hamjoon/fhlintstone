// Use this package and copy the imports your test needs.
package de.fhlintstone.process.config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.process.config.ProcessConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ProcessConfiguration_getStructureDefinition_1_SBDTest {

    @Test
    public void testGetStructureDefinition() throws Exception {
        final URI patientUri = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
        final URI observationUri = URI.create("http://hl7.org/fhir/StructureDefinition/Observation");
        final URI unknownUri = URI.create("http://hl7.org/fhir/StructureDefinition/Unknown");

        // two registered StructureDefinition configurations, each answering with its own URI
        StructureDefinitionClassConfiguration patientConfig =
                Mockito.mock(StructureDefinitionClassConfiguration.class);
        Mockito.when(patientConfig.getStructureDefinition()).thenReturn(patientUri);

        StructureDefinitionClassConfiguration observationConfig =
                Mockito.mock(StructureDefinitionClassConfiguration.class);
        Mockito.when(observationConfig.getStructureDefinition()).thenReturn(observationUri);

        // create the object under test without relying on its (unknown) constructor signature
        ProcessConfiguration processConfiguration =
                Mockito.mock(ProcessConfiguration.class, Mockito.CALLS_REAL_METHODS);

        // make sure the logger used inside the method under test is available
        Field loggerField = findField(ProcessConfiguration.class, "logger");
        if (loggerField != null && !Modifier.isStatic(loggerField.getModifiers())) {
            setFieldValue(loggerField, processConfiguration, Mockito.mock(loggerField.getType()));
        }

        // inject the collection the method streams over
        Field field = findField(ProcessConfiguration.class, "structureDefinitionClasses");
        if (field == null) {
            field = findCollectionField(ProcessConfiguration.class,
                    StructureDefinitionClassConfiguration.class);
        }
        assertNotNull("ProcessConfiguration#structureDefinitionClasses not found", field);

        List<StructureDefinitionClassConfiguration> entries = new ArrayList<>();
        entries.add(observationConfig);
        entries.add(patientConfig);

        Object value = coerceCollection(entries, field.getType());
        setFieldValue(field, processConfiguration, value);

        // a configured URI is resolved to its configuration
        Optional<StructureDefinitionClassConfiguration> result =
                processConfiguration.getStructureDefinition(patientUri);
        assertNotNull("getStructureDefinition must never return null", result);
        assertTrue("a registered StructureDefinition URI must be found", result.isPresent());
        assertThat(result.get(), Matchers.sameInstance(patientConfig));

        // a second configured URI is resolved independently
        Optional<StructureDefinitionClassConfiguration> otherResult =
                processConfiguration.getStructureDefinition(observationUri);
        assertNotNull(otherResult);
        assertTrue(otherResult.isPresent());
        assertThat(otherResult.get(), Matchers.sameInstance(observationConfig));

        // an unknown URI results in an empty Optional
        Optional<StructureDefinitionClassConfiguration> missing =
                processConfiguration.getStructureDefinition(unknownUri);
        assertNotNull("getStructureDefinition must never return null", missing);
        assertFalse("an unregistered StructureDefinition URI must not be reported", missing.isPresent());
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // look in the next super class
            }
        }
        return null;
    }

    /**
     * Fallback lookup: find a field that can hold the given element type.
     */
    private static Field findCollectionField(Class<?> type, Class<?> elementType) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field candidate : current.getDeclaredFields()) {
                if (Collection.class.isAssignableFrom(candidate.getType())
                        && Modifier.isFinal(candidate.getModifiers())) {
                    return candidate;
                }
            }
        }
        return null;
    }

    /**
     * Builds a value that fits the (possibly immutable) target type of the field.
     */
    private static Object coerceCollection(Collection<?> source, Class<?> targetType) {
        if (targetType.isInstance(source)) {
            return source;
        }

        if (List.class.isAssignableFrom(targetType)) {
            Object converted = convertWithGuava("com.google.common.collect.ImmutableList",
                    "copyOf", source, targetType);
            if (converted != null) {
                return converted;
            }
            return new ArrayList<Object>(source);
        }

        if (Set.class.isAssignableFrom(targetType)) {
            Object converted = convertWithGuava("com.google.common.collect.ImmutableSet",
                    "copyOf", source, targetType);
            if (converted != null) {
                return converted;
            }
            return new LinkedHashSet<Object>(source);
        }

        return source;
    }

    private static Object convertWithGuava(String className, String methodName,
                                           Collection<?> source, Class<?> targetType) {
        try {
            Class<?> immutableClass = Class.forName(className);
            if (!immutableClass.isAssignableFrom(targetType)) {
                return null;
            }
            Method method = immutableClass.getMethod(methodName, Collection.class);
            Object converted = method.invoke(null, new ArrayList<Object>(source));
            if (targetType.isInstance(converted)) {
                return converted;
            }
        } catch (Throwable ignored) {
            // fall back to a plain mutable collection below
        }
        return null;
    }

    /**
     * Sets a field value, also working for final fields.
     */
    private static void setFieldValue(Field field, Object target, Object value) throws Exception {
        field.setAccessible(true);

        if (Modifier.isFinal(field.getModifiers())) {
            removeFinalModifier(field);
        }

        field.set(target, value);
    }

    private static void removeFinalModifier(Field field) throws Exception {
        try {
            Field modifiersField = Field.class.getDeclaredField("modifiers");
            modifiersField.setAccessible(true);
            modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);
        } catch (Exception e) {
            // On newer JVMs the modifiers trick is unavailable; the assignment below
            // still works for non-static final fields in many cases.
        }
    }
}
