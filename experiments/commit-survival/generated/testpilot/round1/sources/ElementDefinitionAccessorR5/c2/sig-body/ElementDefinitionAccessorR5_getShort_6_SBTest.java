// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.ElementDefinition;

import de.fhlintstone.accessors.IAccessorCache;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<String> getShort()
// @Override
//     public Optional<String> getShort() {
//         if (this.elementDefinition.hasShort()) {
//             return Optional.of(this.elementDefinition.getShort());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR5_getShort_6_SBTest {

    @Test
    public void testGetShort() {
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // --- given: the wrapped ElementDefinition carries a "short" ---------
        ElementDefinition elementDefinition = Mockito.mock(ElementDefinition.class);
        Mockito.when(elementDefinition.hasShort()).thenReturn(true);
        Mockito.when(elementDefinition.getShort()).thenReturn("Given name - mandatory");

        ElementDefinitionAccessorR5 accessor =
                new ElementDefinitionAccessorR5(elementDefinition, accessorCache);

        // --- when -----------------------------------------------
        Optional<String> result = accessor.getShort();

        // --- then: the short value is wrapped into an Optional ----
        assertTrue("getShort() must return a present Optional", result.isPresent());
        assertThat(result, Matchers.equalTo(Optional.of("Given name - mandatory")));
        assertEquals("Given name - mandatory", result.get());
        Mockito.verify(elementDefinition).hasShort();
        Mockito.verify(elementDefinition).getShort();

        // --- given: the wrapped ElementDefinition has no "short" -----------
        ElementDefinition emptyElementDefinition = Mockito.mock(ElementDefinition.class);
        Mockito.when(emptyElementDefinition.hasShort()).thenReturn(false);

        ElementDefinitionAccessorR5 emptyAccessor =
                new ElementDefinitionAccessorR5(emptyElementDefinition, accessorCache);

        // --- when -----------------------------------------------
        Optional<String> emptyResult = emptyAccessor.getShort();

        // --- then: an empty Optional is returned ------------------
        assertFalse("getShort() must return an empty Optional", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.is(Optional.<String>empty()));
        Mockito.verify(emptyElementDefinition).hasShort();
        Mockito.verify(emptyElementDefinition, Mockito.never()).getShort();
    }
}
