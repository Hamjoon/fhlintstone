// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.ElementDefinition;

import org.junit.Test;
import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<String> getMax()
public class ElementDefinitionAccessorR5_getMax_4_STest {

    @Test
    public void testGetMax() {
        // given an element definition that declares a maximum cardinality
        ElementDefinition elementDefinition = Mockito.mock(ElementDefinition.class);
        Mockito.when(elementDefinition.getMax()).thenReturn("1");

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(elementDefinition);

        // when the maximum is requested
        Optional<String> max = accessor.getMax();

        // then it is delivered as a present Optional carrying the declared value
        assertNotNull("getMax() must never return null", max);
        assertTrue("getMax() must be present when a maximum is defined", max.isPresent());
        assertEquals("1", max.get());
        assertThat(max, Matchers.equalTo(Optional.of("1")));

        // and an element definition without a maximum results in an empty Optional
        ElementDefinition withoutMax = Mockito.mock(ElementDefinition.class);
        Mockito.when(withoutMax.getMax()).thenReturn(null);

        Optional<String> emptyMax = new ElementDefinitionAccessorR5(withoutMax).getMax();

        assertNotNull("getMax() must never return null", emptyMax);
        assertFalse("getMax() must be empty when no maximum is defined", emptyMax.isPresent());
        assertEquals(Optional.empty(), emptyMax);
    }
}
