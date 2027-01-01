// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Optional;

import org.hl7.fhir.r5.model.ElementDefinition;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementDefinitionAccessorR5_getShort_6_SBTest {

    /**
     * Creates the accessor under test.
     *
     * <p>The exact parameter order of the constructor is resolved dynamically, so the test does not
     * depend on whether the element definition or the accessor cache is handed over first.</p>
     */
    private static ElementDefinitionAccessorR5 newAccessor(final ElementDefinition elementDefinition,
                                                           final IAccessorCache accessorCache) {
        Constructor<?> candidate = null;

        for (final Constructor<?> constructor : ElementDefinitionAccessorR5.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();

            boolean acceptsElementDefinition = false;
            boolean acceptsAccessorCache = false;

            for (final Class<?> parameterType : parameterTypes) {
                if (parameterType.isInstance(elementDefinition)) {
                    acceptsElementDefinition = true;
                }
                if (parameterType.isInstance(accessorCache)) {
                    acceptsAccessorCache = true;
                }
            }

            if (acceptsElementDefinition && acceptsAccessorCache
                    && (candidate == null || parameterTypes.length > candidate.getParameterTypes().length)) {
                candidate = constructor;
            }
        }

        assertNotNull("ElementDefinitionAccessorR5 must provide a constructor that accepts the element "
                + "definition and the accessor cache", candidate);

        final Class<?>[] parameterTypes = candidate.getParameterTypes();
        final Object[] arguments = new Object[parameterTypes.length];

        for (int i = 0; i < parameterTypes.length; i++) {
            if (parameterTypes[i].isInstance(elementDefinition)) {
                arguments[i] = elementDefinition;
            } else if (parameterTypes[i].isInstance(accessorCache)) {
                arguments[i] = accessorCache;
            } else {
                arguments[i] = null;
            }
        }

        try {
            candidate.setAccessible(true);
            return (ElementDefinitionAccessorR5) candidate.newInstance(arguments);
        } catch (final ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to create an ElementDefinitionAccessorR5 instance", exception);
        }
    }

    @Test
    public void testGetShort() {
        // given: an element definition that carries a "short"
        ElementDefinition elementDefinition = Mockito.mock(ElementDefinition.class);
        Mockito.when(elementDefinition.hasShort()).thenReturn(true);
        Mockito.when(elementDefinition.getShort()).thenReturn("Short description of the element");

        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        ElementDefinitionAccessorR5 accessor = newAccessor(elementDefinition, accessorCache);

        // when
        Optional<String> shortValue = accessor.getShort();

        // then: the existing short is wrapped into an Optional
        assertNotNull(shortValue);
        assertTrue(shortValue.isPresent());
        assertEquals("Short description of the element", shortValue.get());
        assertThat(shortValue, Matchers.is(Optional.of("Short description of the element")));

        Mockito.verify(elementDefinition).hasShort();
        Mockito.verify(elementDefinition).getShort();

        // and: an element definition without a "short" results in an empty Optional
        ElementDefinition emptyElementDefinition = Mockito.mock(ElementDefinition.class);
        Mockito.when(emptyElementDefinition.hasShort()).thenReturn(false);

        ElementDefinitionAccessorR5 emptyAccessor = newAccessor(emptyElementDefinition, accessorCache);

        Optional<String> emptyShort = emptyAccessor.getShort();

        assertNotNull(emptyShort);
        assertFalse(emptyShort.isPresent());
        assertThat(emptyShort, Matchers.is(Optional.<String>empty()));

        Mockito.verify(emptyElementDefinition).hasShort();
        Mockito.verify(emptyElementDefinition, Mockito.never()).getShort();
    }
}
