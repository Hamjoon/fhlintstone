// Use this package and copy the imports your test needs.
package de.fhlintstone.process.config;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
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
     */
    private static void injectStructureDefinitionClasses(ProcessConfiguration configuration,
                                                         List<StructureDefinitionClassConfiguration> classes) {
        Field field = findField(configuration.getClass(), "structureDefinitionClasses");
        assertNotNull("ProcessConfiguration#structureDefinitionClasses", field);
        field.setAccessible(true);

        Class<?> fieldType = field.getType();
        Object value = classes;
        if (!fieldType.isAssignableFrom(classes.getClass())) {
            if (Set.class.isAssignableFrom(fieldType)) {
                value = new LinkedHashSet<>(classes);
            } else if (List.class.isAssignableFrom(fieldType)
                    || Collection.class.isAssignableFrom(fieldType)) {
                value = new ArrayList<>(classes);
            }
        }

        try {
            field.set(configuration, value);
        } catch (IllegalAccessException e) {
            throw new AssertionError("unable to register the structure definition classes", e);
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
