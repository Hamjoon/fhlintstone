package de.fhlintstone.process.config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

public class ProcessConfiguration_getStructureDefinition_1_SBDTest {

    private static final URI PATIENT_URI = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
    private static final URI ENCOUNTER_URI = URI.create("http://hl7.org/fhir/StructureDefinition/Encounter");
    private static final URI UNKNOWN_URI = URI.create("http://hl7.org/fhir/StructureDefinition/Observation");

    @Test
    public void testGetStructureDefinition() throws Exception {
        StructureDefinitionClassConfiguration patientConfiguration = mockConfiguration(PATIENT_URI);
        StructureDefinitionClassConfiguration encounterConfiguration = mockConfiguration(ENCOUNTER_URI);

        ProcessConfiguration processConfiguration =
                processConfiguration(patientConfiguration, encounterConfiguration);

        // a known StructureDefinition URI must be resolved to its configuration
        Optional<StructureDefinitionClassConfiguration> result =
                processConfiguration.getStructureDefinition(PATIENT_URI);
        assertTrue("A configuration should be returned for a known StructureDefinition URI.",
                result.isPresent());
        assertThat(result.get(), Matchers.sameInstance(patientConfiguration));

        result = processConfiguration.getStructureDefinition(ENCOUNTER_URI);
        assertTrue("A configuration should be returned for a known StructureDefinition URI.",
                result.isPresent());
        assertThat(result.get(), Matchers.sameInstance(encounterConfiguration));

        // an unknown StructureDefinition URI must not be resolved
        result = processConfiguration.getStructureDefinition(UNKNOWN_URI);
        assertFalse("No configuration should be returned for an unknown StructureDefinition URI.",
                result.isPresent());
    }

    private static StructureDefinitionClassConfiguration mockConfiguration(URI structureDefinitionURI) {
        StructureDefinitionClassConfiguration configuration =
                Mockito.mock(StructureDefinitionClassConfiguration.class);
        Mockito.when(configuration.getStructureDefinition()).thenReturn(structureDefinitionURI);
        return configuration;
    }

    private static ProcessConfiguration processConfiguration(
            StructureDefinitionClassConfiguration... configurations) throws Exception {
        List<StructureDefinitionClassConfiguration> structureDefinitionClasses =
                immutableCopyOf(Arrays.asList(configurations));
        ProcessConfiguration processConfiguration =
                Mockito.mock(ProcessConfiguration.class, Mockito.CALLS_REAL_METHODS);
        setField(processConfiguration, "structureDefinitionClasses", structureDefinitionClasses);
        initializeLogger(processConfiguration);
        return processConfiguration;
    }

    /**
     * Creates an immutable copy of the given list if Guava is available on the classpath,
     * otherwise the given list is used unchanged.
     */
    @SuppressWarnings("unchecked")
    private static List<StructureDefinitionClassConfiguration> immutableCopyOf(
            List<StructureDefinitionClassConfiguration> source) {
        try {
            Class<?> immutableListClass = Class.forName("com.google.common.collect.ImmutableList");
            Method copyOf = immutableListClass.getMethod("copyOf", Collection.class);
            return (List<StructureDefinitionClassConfiguration>) copyOf.invoke(null, source);
        } catch (Throwable ignored) {
            return source;
        }
    }

    private static void initializeLogger(Object target) {
        Field field = findField(target.getClass(), "logger");
        if (field == null) {
            return;
        }
        try {
            field.setAccessible(true);
            Object current = Modifier.isStatic(field.getModifiers()) ? field.get(null) : field.get(target);
            if (current != null) {
                return;
            }
            setFieldValue(field, target, Mockito.mock(field.getType(), echoFirstArgument()));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not initialize the logger of the process configuration.", e);
        }
    }

    private static void setField(Object target, String name, Object value) throws Exception {
        Field field = findField(target.getClass(), name);
        if (field == null) {
            throw new NoSuchFieldException("Field '" + name + "' not found on " + target.getClass());
        }
        setFieldValue(field, target, value);
    }

    /**
     * Sets the value of a field. Final fields cannot be set with {@link Field#set(Object, Object)},
     * therefore several strategies are used to write such fields.
     */
    private static void setFieldValue(Field field, Object target, Object value) throws Exception {
        field.setAccessible(true);

        if (!Modifier.isFinal(field.getModifiers())) {
            field.set(target, value);
            return;
        }

        // strategy 1: remove the final modifier (possible on some JVM versions)
        if (clearFinalModifier(field)) {
            try {
                field.set(target, value);
                return;
            } catch (Throwable ignored) {
                // continue with the next strategy
            }
        }

        // strategy 2: write the field using sun.misc.Unsafe
        if (setViaUnsafe(field, target, value)) {
            return;
        }

        // strategy 3: last resort, some JVMs allow writing final fields directly
        try {
            field.set(target, value);
        } catch (Throwable ignored) {
            throw new IllegalStateException("Could not set the field '" + field.getName()
                    + "' of type " + field.getType() + ".", ignored);
        }
    }

    private static boolean clearFinalModifier(Field field) {
        try {
            Field modifiersField = Field.class.getDeclaredField("modifiers");
            modifiersField.setAccessible(true);
            modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean setViaUnsafe(Field field, Object target, Object value) {
        try {
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field theUnsafeField = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafeField.setAccessible(true);
            Object unsafe = theUnsafeField.get(null);

            Method objectFieldOffset = unsafeClass.getMethod("objectFieldOffset", Field.class);
            Method putObject = unsafeClass.getMethod("putObject", Object.class, long.class, Object.class);

            long offset = ((Long) objectFieldOffset.invoke(unsafe, field)).longValue();
            putObject.invoke(unsafe, target, Long.valueOf(offset), value);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // continue with the next class of the hierarchy
            }
        }
        return null;
    }

    private static Answer<Object> echoFirstArgument() {
        return invocation -> {
            Object[] arguments = invocation.getArguments();
            return arguments.length > 0 ? arguments[0] : null;
        };
    }
}
