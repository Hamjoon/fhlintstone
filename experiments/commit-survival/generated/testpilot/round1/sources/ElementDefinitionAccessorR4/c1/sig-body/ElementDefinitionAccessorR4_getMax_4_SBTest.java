// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementDefinitionAccessorR4_getMax_4_SBTest {

    @Test
    public void testGetMax() {
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the element definition carries a max value ---
        ElementDefinition elementDefinitionWithMax = Mockito.mock(ElementDefinition.class);
        Mockito.when(elementDefinitionWithMax.hasMax()).thenReturn(true);
        Mockito.when(elementDefinitionWithMax.getMax()).thenReturn("42");

        ElementDefinitionAccessorR4 accessorWithMax =
                new ElementDefinitionAccessorR4(elementDefinitionWithMax, accessorCache);

        Optional<String> maxWithMax = accessorWithMax.getMax();

        assertNotNull("getMax() must never return null", maxWithMax);
        assertTrue("getMax() must return a value when hasMax() is true", maxWithMax.isPresent());
        assertEquals("42", maxWithMax.get());
        assertThat(maxWithMax.get(), Matchers.equalTo(elementDefinitionWithMax.getMax()));

        // --- case 2: the element definition does not carry a max value ---
        ElementDefinition elementDefinitionWithoutMax = Mockito.mock(ElementDefinition.class);
        Mockito.when(elementDefinitionWithoutMax.hasMax()).thenReturn(false);

        ElementDefinitionAccessorR4 accessorWithoutMax =
                new ElementDefinitionAccessorR4(elementDefinitionWithoutMax, accessorCache);

        Optional<String> maxWithoutMax = accessorWithoutMax.getMax();

        assertNotNull("getMax() must never return null", maxWithoutMax);
        assertFalse("getMax() must be empty when hasMax() is false", maxWithoutMax.isPresent());

        // the accessor must not have touched getMax() of the model in that case
        Mockito.verify(elementDefinitionWithoutMax, Mockito.never()).getMax();
    }
}
