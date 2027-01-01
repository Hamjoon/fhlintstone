package de.fhlintstone.process.config;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import de.fhlintstone.process.config.ProcessConfiguration;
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
        List<StructureDefinitionClassConfiguration> structureDefinitionClasses = Arrays.asList(configurations);
        ProcessConfiguration processConfiguration =
                Mockito.mock(ProcessConfiguration.class, Mockito.CALLS_REAL_METHODS);
        setField(processConfiguration, "structureDefinitionClasses", structureDefinitionClasses);
        initializeLogger(processConfiguration);
        return processConfiguration;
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
            field.set(target, Mockito.mock(field.getType(), echoFirstArgument()));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not initialize the logger of the process configuration.", e);
        }
    }

    private static void setField(Object target, String name, Object value) throws Exception {
        Field field = findField(target.getClass(), name);
        if (field == null) {
            throw new NoSuchFieldException("Field '" + name + "' not found on " + target.getClass());
        }
        field.setAccessible(true);
        field.set(target, value);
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
