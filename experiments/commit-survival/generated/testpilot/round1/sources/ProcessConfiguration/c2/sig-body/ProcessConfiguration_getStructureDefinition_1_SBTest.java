package de.fhlintstone.process.config;

import java.lang.reflect.Field;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.process.config.ProcessConfiguration
// public Optional<StructureDefinitionClassConfiguration> getStructureDefinition(URI structureDefinitionURI)
public class ProcessConfiguration_getStructureDefinition_1_SBTest {

    private static final String STRUCTURE_DEFINITION_CLASSES_FIELD = "structureDefinitionClasses";

    @Test
    public void testGetStructureDefinition() throws Exception {
        ProcessConfiguration configuration = new ProcessConfiguration();

        URI matchingUri = URI.create("http://www.example.com/structures/matching.bpmn");
        URI otherUri = URI.create("http://www.example.com/structures/other.bpmn");
        URI unknownUri = URI.create("http://www.example.com/structures/unknown.bpmn");

        StructureDefinitionClassConfiguration matching =
                Mockito.mock(StructureDefinitionClassConfiguration.class);
        Mockito.when(matching.getStructureDefinition()).thenReturn(matchingUri);

        StructureDefinitionClassConfiguration other =
                Mockito.mock(StructureDefinitionClassConfiguration.class);
        Mockito.when(other.getStructureDefinition()).thenReturn(otherUri);

        addStructureDefinitionClass(configuration, matching);
        addStructureDefinitionClass(configuration, other);

        // the configured structure definition must be found by its URI
        Optional<StructureDefinitionClassConfiguration> result =
                configuration.getStructureDefinition(matchingUri);

        assertThat(result.isPresent(), Matchers.is(true));
        assertSame(matching, result.get());

        // the second configured structure definition is resolved independently
        Optional<StructureDefinitionClassConfiguration> otherResult =
                configuration.getStructureDefinition(otherUri);

        assertThat(otherResult.isPresent(), Matchers.is(true));
        assertSame(other, otherResult.get());

        // an unknown URI must not be matched
        Optional<StructureDefinitionClassConfiguration> notFound =
                configuration.getStructureDefinition(unknownUri);

        assertNotNull(notFound);
        assertFalse(notFound.isPresent());
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void addStructureDefinitionClass(ProcessConfiguration configuration,
            StructureDefinitionClassConfiguration structureDefinitionClass) throws Exception {
        Field field = findField(configuration.getClass(), STRUCTURE_DEFINITION_CLASSES_FIELD);
        field.setAccessible(true);

        Object current = field.get(configuration);
        Collection target;
        if (current instanceof Collection) {
            target = (Collection) current;
        } else if (Set.class.isAssignableFrom(field.getType())) {
            target = new HashSet();
            field.set(configuration, target);
        } else {
            target = new ArrayList();
            field.set(configuration, target);
        }
        target.add(structureDefinitionClass);
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }
}
