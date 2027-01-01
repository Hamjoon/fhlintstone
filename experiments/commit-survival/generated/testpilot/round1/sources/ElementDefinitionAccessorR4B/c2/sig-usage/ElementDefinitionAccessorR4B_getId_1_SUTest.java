// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Optional;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
// public Optional<String> getId()
public class ElementDefinitionAccessorR4B_getId_1_SUTest {

    private static final String ELEMENT_DEFINITION_ID = "StructureDefinition.demo-element";

    @Test
    public void testGetId() throws Exception {
        // given an element definition carrying an id
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId(ELEMENT_DEFINITION_ID);

        final ElementDefinitionAccessorR4B sut = newAccessor(elementDefinition);

        // then the accessor exposes exactly that id
        assertThat(
                "getId() must return the id of the wrapped element definition",
                sut.getId(),
                Matchers.equalTo(Optional.of(ELEMENT_DEFINITION_ID)));

        // and an element definition without id results in an empty optional
        final ElementDefinitionAccessorR4B sutWithoutId = newAccessor(new ElementDefinition());

        assertEquals(
                "getId() must be empty if the element definition has no id",
                Optional.empty(),
                sutWithoutId.getId());
    }

    /**
     * Creates the system under test for the given element definition by using the
     * constructor with the least amount of parameters that can be supplied
     * (the element definition itself plus mocked collaborators such as the
     * {@link IAccessorCache}).
     */
    private static ElementDefinitionAccessorR4B newAccessor(final ElementDefinition elementDefinition)
            throws Exception {
        final Constructor<?>[] constructors =
                ElementDefinitionAccessorR4B.class.getDeclaredConstructors();
        Arrays.sort(constructors, Comparator.comparingInt(Constructor::getParameterCount));

        for (final Constructor<?> constructor : constructors) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length && usable; i++) {
                final Class<?> parameterType = parameterTypes[i];
                if (parameterType.isAssignableFrom(ElementDefinition.class)) {
                    arguments[i] = elementDefinition;
                } else if (parameterType.isAssignableFrom(IAccessorCache.class)) {
                    arguments[i] = Mockito.mock(IAccessorCache.class);
                } else if (!parameterType.isPrimitive() && !Modifier.isFinal(parameterType.getModifiers())) {
                    try {
                        arguments[i] = Mockito.mock(parameterType);
                    } catch (final Throwable throwable) {
                        usable = false;
                    }
                } else {
                    usable = false;
                }
            }

            if (!usable) {
                continue;
            }

            try {
                constructor.setAccessible(true);
                return (ElementDefinitionAccessorR4B) constructor.newInstance(arguments);
            } catch (final Throwable throwable) {
                // try the next candidate constructor
            }
        }

        throw new IllegalStateException(
                "Unable to instantiate " + ElementDefinitionAccessorR4B.class.getName());
    }
}
