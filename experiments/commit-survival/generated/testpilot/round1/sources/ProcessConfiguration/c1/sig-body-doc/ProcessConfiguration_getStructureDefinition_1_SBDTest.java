// Use this package and copy the imports your test needs.
package de.fhlintstone.process.config;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;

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
            loggerField.setAccessible(true);
            if (loggerField.get(processConfiguration) == null) {
                loggerField.set(processConfiguration, Mockito.mock(loggerField.getType()));
            }
        }

        // inject the collection the method streams over
        Field field = findField(ProcessConfiguration.class, "structureDefinitionClasses");
        assertNotNull("ProcessConfiguration#structureDefinitionClasses not found", field);
        field.setAccessible(true);

        List<StructureDefinitionClassConfiguration> entries = new ArrayList<>();
        entries.add(observationConfig);
        entries.add(patientConfig);

        if (Collection.class.isAssignableFrom(field.getType())
                && !List.class.isAssignableFrom(field.getType())) {
            field.set(processConfiguration, new LinkedHashSet<StructureDefinitionClassConfiguration>(entries));
        } else {
            field.set(processConfiguration, entries);
        }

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
}
