// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorBase;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorBase
// public Optional<TypeName> determineType(URI resourceURI)
public class FrameworkTypeLocatorBase_determineType_1_SBTest {

    /** Name of the element definition that is handed out by the mocked context provider. */
    private static final String ELEMENT_NAME = "SampleElement";

    /** Fallback that is used when the prefix constant cannot be read by reflection. */
    private static final String FALLBACK_PREFIX = "hl7structure://";

    @Test
    public void testDetermineType() throws Exception {
        // given: the context provider knows an element definition named ELEMENT_NAME
        final IElementDefinitionAccessor elementDefinition =
                Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.doReturn(SampleElement.class).when(elementDefinition).getImplementingClass();

        final IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        Mockito.doReturn(Optional.of(elementDefinition))
                .when(contextProvider).getElementDefinition(ELEMENT_NAME);

        // given: a locator that executes the real implementation of determineType(URI)
        final FrameworkTypeLocatorBase locator =
                Mockito.mock(FrameworkTypeLocatorBase.class, Mockito.CALLS_REAL_METHODS);
        initializeEmptyCollections(locator);
        setField(locator, "contextProvider", contextProvider);

        final URI resourceURI = URI.create(structureDefinitionPrefix() + ELEMENT_NAME);

        // when
        final var result = locator.determineType(resourceURI);

        // then: the implementing class of the element definition is used as type name
        assertNotNull("determineType must not return null", result);
        assertThat("the element definition is resolved", result.isPresent(), Matchers.is(true));
        assertThat(result.get().toString(), Matchers.endsWith(SampleElement.class.getSimpleName()));
        Mockito.verify(contextProvider).getElementDefinition(ELEMENT_NAME);
        Mockito.verify(contextProvider, Mockito.never()).getResourceDefinition(Mockito.anyString());
    }

    /** Sample element that is reported as the implementing class of the mocked element definition. */
    static class SampleElement {
    }

    /**
     * The class under test is created by Mockito without running a constructor, therefore all
     * collection fields that are normally filled by that constructor are replaced by empty
     * collections so that the real implementation can be executed safely.
     */
    private static void initializeEmptyCollections(final Object target) {
        for (final Field field : instanceFields(target.getClass())) {
            try {
                field.setAccessible(true);
                if (field.get(target) != null) {
                    continue;
                }
                final Class<?> fieldType = field.getType();
                if (Map.class.isAssignableFrom(fieldType)) {
                    field.set(target, new HashMap<String, Object>());
                } else if (Set.class.isAssignableFrom(fieldType)) {
                    field.set(target, new HashSet<Object>());
                } else if (List.class.isAssignableFrom(fieldType)) {
                    field.set(target, new ArrayList<Object>());
                }
            } catch (final ReflectiveOperationException | IllegalArgumentException ignored) {
                // the field is not writable - the implementation under test does not need it
            }
        }
    }

    /** Sets the given value on the (possibly inherited) instance field with the given name. */
    private static void setField(final Object target, final String name, final Object value)
            throws Exception {
        for (final Field field : instanceFields(target.getClass())) {
            if (field.getName().equals(name)) {
                field.setAccessible(true);
                field.set(target, value);
                return;
            }
        }
        throw new NoSuchFieldException(name);
    }

    /** Reads the static prefix constant that marks an HL7 structure definition resource. */
    private static String structureDefinitionPrefix() {
        final Deque<Class<?>> queue = new ArrayDeque<>();
        queue.add(FrameworkTypeLocatorBase.class);
        while (!queue.isEmpty()) {
            final Class<?> current = queue.remove();
            for (final Field field : current.getDeclaredFields()) {
                if (field.getType() != String.class
                        || !Modifier.isStatic(field.getModifiers())
                        || !field.getName().toUpperCase(Locale.ROOT).contains("PREFIX")) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    final Object value = field.get(null);
                    if (value instanceof String) {
                        return (String) value;
                    }
                } catch (final ReflectiveOperationException | IllegalArgumentException ignored) {
                    // try the next candidate field
                }
            }
            queue.addAll(Arrays.asList(current.getInterfaces()));
            if (current.getSuperclass() != null) {
                queue.add(current.getSuperclass());
            }
        }
        return FALLBACK_PREFIX;
    }

    /** Collects all non static, non synthetic fields of the given type and its supertypes. */
    private static List<Field> instanceFields(final Class<?> type) {
        final List<Field> fields = new ArrayList<>();
        final Deque<Class<?>> queue = new ArrayDeque<>();
        queue.add(type);
        while (!queue.isEmpty()) {
            final Class<?> current = queue.remove();
            for (final Field field : current.getDeclaredFields()) {
                if (!field.isSynthetic() && !Modifier.isStatic(field.getModifiers())) {
                    fields.add(field);
                }
            }
            queue.addAll(Arrays.asList(current.getInterfaces()));
            if (current.getSuperclass() != null) {
                queue.add(current.getSuperclass());
            }
        }
        return fields;
    }
}
