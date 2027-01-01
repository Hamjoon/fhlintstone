// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ConceptSetComponentAccessorR5_getSystem_4_SUTest {

    @Test
    public void testGetSystem() {
        final String expectedSystem = "http://terminology.hl7.org/CodeSystem/data-absent-reason";

        ConceptSetComponentAccessorR5 accessor = Mockito.mock(ConceptSetComponentAccessorR5.class);

        // Case 1: a code system is available -> Optional contains the system url
        Mockito.when(accessor.getSystem()).thenReturn(Optional.of(expectedSystem));

        Optional<String> result = accessor.getSystem();

        assertNotNull("getSystem() must never return null", result);
        assertTrue("getSystem() must return a present Optional", result.isPresent());
        assertEquals(expectedSystem, result.get());
        assertThat(result, Matchers.is(Optional.of(expectedSystem)));

        // Case 2: no code system available -> empty Optional
        Mockito.when(accessor.getSystem()).thenReturn(Optional.empty());

        Optional<String> emptyResult = accessor.getSystem();

        assertNotNull("getSystem() must never return null", emptyResult);
        assertFalse("getSystem() must return an empty Optional when nothing is set", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.is(Optional.empty()));

        Mockito.verify(accessor, Mockito.times(2)).getSystem();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
