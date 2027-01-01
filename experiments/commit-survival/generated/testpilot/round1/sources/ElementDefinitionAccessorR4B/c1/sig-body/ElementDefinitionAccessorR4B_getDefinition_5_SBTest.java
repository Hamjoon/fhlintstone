// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Optional;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;

import org.hl7.fhir.r4b.model.ElementDefinition;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementDefinitionAccessorR4B_getDefinition_5_SBTest {

    @Test
    public void testGetDefinition() throws Exception {
        // given an element definition that carries a definition
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setDefinition("The minimum required number of elements is 1.");

        final ElementDefinitionAccessorR4B accessor = newAccessor(elementDefinition);

        // when the definition is requested
        final Optional<String> definition = accessor.getDefinition();

        // then the definition is returned wrapped in an Optional
        assertNotNull(definition);
        assertTrue(definition.isPresent());
        assertEquals("The minimum required number of elements is 1.", definition.get());
        assertThat(definition, Matchers.equalTo(Optional.of("The minimum required number of elements is 1.")));

        // and given an element definition without any definition
        final ElementDefinition emptyElementDefinition = new ElementDefinition();
        final ElementDefinitionAccessorR4B emptyAccessor = newAccessor(emptyElementDefinition);

        // when the definition is requested
        final Optional<String> emptyDefinition = emptyAccessor.getDefinition();

        // then an empty Optional is returned
        assertNotNull(emptyDefinition);
        assertFalse(emptyDefinition.isPresent());
        assertEquals(Optional.empty(), emptyDefinition);
        assertThat(emptyDefinition, Matchers.equalTo(Optional.empty()));
    }

    /**
     * Creates an accessor for the given element definition, supplying a mocked accessor cache
     * for every cache parameter of the accessor's constructor.
     */
    private static ElementDefinitionAccessorR4B newAccessor(final ElementDefinition elementDefinition) throws Exception {
        for (final Constructor<?> constructor : ElementDefinitionAccessorR4B.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                    arguments[i] = Mockito.mock(IAccessorCache.class);
                } else if (parameterTypes[i].isInstance(elementDefinition)) {
                    arguments[i] = elementDefinition;
                } else {
                    usable = false;
                    break;
                }
            }
            if (usable) {
                constructor.setAccessible(true);
                return (ElementDefinitionAccessorR4B) constructor.newInstance(arguments);
            }
        }
        throw new IllegalStateException("ElementDefinitionAccessorR4B exposes no usable constructor.");
    }
}
