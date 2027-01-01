// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4b.model.ElementDefinition;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;

import org.junit.Test;

import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

public class ElementDefinitionAccessorR4B_getShort_6_SBTest {

    @Test
    public void testGetShort() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the element definition carries a short description ---
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setShort("The short description of the element.");

        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(elementDefinition, cache);

        Optional<String> result = accessor.getShort();

        assertTrue("getShort() must return a non-empty Optional when a short exists", result.isPresent());
        assertEquals("The short description of the element.", result.get());
        assertThat(accessor.getShort(), equalTo(Optional.of("The short description of the element.")));

        // --- case 2: the element definition has no short description ---
        ElementDefinition emptyElementDefinition = new ElementDefinition();
        ElementDefinitionAccessorR4B emptyAccessor = new ElementDefinitionAccessorR4B(emptyElementDefinition, cache);

        Optional<String> emptyResult = emptyAccessor.getShort();

        assertTrue("getShort() must return an empty Optional when no short exists", emptyResult.isEmpty());
        assertEquals(Optional.empty(), emptyResult);
    }
}
