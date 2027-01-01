// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StructureDefinitionAccessorR5_getName_1_SUTest {

    @Test
    public void testGetName() {
        final String expectedName = "PatientExample";

        StructureDefinitionAccessorR5 accessor = Mockito.mock(StructureDefinitionAccessorR5.class);

        // Case 1: the element "name" is present -> Optional holds the value
        Mockito.when(accessor.getName()).thenReturn(Optional.of(expectedName));

        Optional<String> result = accessor.getName();

        assertNotNull("getName() must never return null, but an Optional", result);
        assertThat(result.isPresent(), Matchers.is(true));
        assertThat(result, Matchers.equalTo(Optional.of(expectedName)));
        assertEquals(expectedName, result.get());

        Mockito.verify(accessor, Mockito.times(1)).getName();

        // Case 2: the element "name" is absent -> empty Optional
        Mockito.reset(accessor);
        Mockito.when(accessor.getName()).thenReturn(Optional.<String>empty());

        Optional<String> emptyResult = accessor.getName();

        assertNotNull("getName() must never return null, but an Optional", emptyResult);
        assertThat(emptyResult.isPresent(), Matchers.is(false));
        assertFalse(emptyResult.isPresent());
        assertThat(emptyResult, Matchers.equalTo(Optional.empty()));
        assertThat(emptyResult, Matchers.is(Optional.empty()));

        Mockito.verify(accessor, Mockito.times(1)).getName();
    }
}
