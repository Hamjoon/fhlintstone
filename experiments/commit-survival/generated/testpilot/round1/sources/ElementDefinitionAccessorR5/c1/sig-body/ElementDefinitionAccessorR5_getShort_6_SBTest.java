// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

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

    @Test
    public void testGetShort() {
        // given: an element definition that carries a "short"
        ElementDefinition elementDefinition = Mockito.mock(ElementDefinition.class);
        Mockito.when(elementDefinition.hasShort()).thenReturn(true);
        Mockito.when(elementDefinition.getShort()).thenReturn("Short description of the element");

        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        ElementDefinitionAccessorR5 accessor =
                new ElementDefinitionAccessorR5(elementDefinition, accessorCache);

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

        ElementDefinitionAccessorR5 emptyAccessor =
                new ElementDefinitionAccessorR5(emptyElementDefinition, accessorCache);

        Optional<String> emptyShort = emptyAccessor.getShort();

        assertNotNull(emptyShort);
        assertFalse(emptyShort.isPresent());
        assertThat(emptyShort, Matchers.is(Optional.<String>empty()));

        Mockito.verify(emptyElementDefinition).hasShort();
        Mockito.verify(emptyElementDefinition, Mockito.never()).getShort();
    }
}
