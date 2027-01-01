// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4
// public Optional<String> getUrl()
public class StructureDefinitionAccessorR4_getUrl_2_STest {

    @Test
    public void testGetUrl() {
        // Case 1: the structure definition carries a URL -> it is returned wrapped in an Optional.
        final String expectedUrl = "http://hl7.org/fhir/StructureDefinition/Patient";

        StructureDefinitionAccessorR4 accessor = Mockito.mock(StructureDefinitionAccessorR4.class);
        Mockito.when(accessor.getUrl()).thenReturn(Optional.of(expectedUrl));

        Optional<String> result = accessor.getUrl();

        assertNotNull("getUrl() must never return null", result);
        assertTrue("getUrl() must return a present value when a URL exists", result.isPresent());
        assertEquals(expectedUrl, result.get());
        assertThat(result, Matchers.equalTo(Optional.of(expectedUrl)));
        assertThat(result.get(), Matchers.is(expectedUrl));

        Mockito.verify(accessor, Mockito.times(1)).getUrl();

        // Case 2: no URL available -> an empty Optional is returned instead of null.
        StructureDefinitionAccessorR4 emptyAccessor = Mockito.mock(StructureDefinitionAccessorR4.class);
        Mockito.when(emptyAccessor.getUrl()).thenReturn(Optional.empty());

        Optional<String> emptyResult = emptyAccessor.getUrl();

        assertNotNull("getUrl() must never return null", emptyResult);
        assertFalse("getUrl() must be empty when no URL is set", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.equalTo(Optional.<String>empty()));
        assertThat(emptyResult, Matchers.not(Matchers.nullValue()));

        Mockito.verify(emptyAccessor, Mockito.times(1)).getUrl();
    }
}
