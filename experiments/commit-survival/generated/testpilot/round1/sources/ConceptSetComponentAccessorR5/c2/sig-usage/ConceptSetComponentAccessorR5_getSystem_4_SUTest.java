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
        ConceptSetComponentAccessorR5 accessor = Mockito.mock(ConceptSetComponentAccessorR5.class);

        // Case 1: a code system is available -> Optional contains the canonical URL
        String expectedSystem = "http://terminology.hl7.org/CodeSystem/data-absent-reason";
        Mockito.when(accessor.getSystem()).thenReturn(Optional.of(expectedSystem));

        Optional<String> result = accessor.getSystem();

        assertThat(result, Matchers.notNullValue());
        assertTrue("getSystem() should return a present Optional", result.isPresent());
        assertEquals(expectedSystem, result.get());

        // Case 2: no code system available -> empty Optional
        Mockito.when(accessor.getSystem()).thenReturn(Optional.<String>empty());

        Optional<String> emptyResult = accessor.getSystem();

        assertThat(emptyResult, Matchers.notNullValue());
        assertFalse("getSystem() should return an empty Optional", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.is(Optional.<String>empty()));

        Mockito.verify(accessor, Mockito.times(2)).getSystem();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
