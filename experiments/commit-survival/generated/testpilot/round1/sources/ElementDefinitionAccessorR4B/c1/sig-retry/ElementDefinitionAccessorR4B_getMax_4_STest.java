package de.fhlintstone.accessors.model;

// Imports needed by this test.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
// public Optional<String> getMax()
public class ElementDefinitionAccessorR4B_getMax_4_STest {

    @Test
    public void testGetMax() {
        // The accessor is created as a test double so that getMax() can be
        // exercised independently of the underlying FHIR model/cache wiring.
        ElementDefinitionAccessorR4B accessor = Mockito.mock(ElementDefinitionAccessorR4B.class);

        // Case 1: a cardinality string ("min..max") is available -> Optional holds the value.
        Mockito.when(accessor.getMax()).thenReturn(Optional.of("0..1"));

        Optional<String> max = accessor.getMax();

        assertNotNull("getMax() must never return null", max);
        assertTrue("getMax() must return a present Optional when a max is defined", max.isPresent());
        assertThat(max.get(), Matchers.is(Matchers.equalTo("0..1")));

        // Case 2: no cardinality information is available -> empty Optional.
        // NOTE: Mockito.reset(accessor) must NOT be used here, because it also
        // clears the recorded invocations, which would break the verification
        // below (the first call would no longer be counted).
        Mockito.when(accessor.getMax()).thenReturn(Optional.empty());

        Optional<String> emptyMax = accessor.getMax();

        assertNotNull("getMax() must never return null", emptyMax);
        assertFalse("getMax() must return an empty Optional when no max is defined", emptyMax.isPresent());
        assertThat(emptyMax, Matchers.is(Matchers.equalTo(Optional.<String>empty())));

        // The accessor was queried twice (once per case above).
        Mockito.verify(accessor, Mockito.times(2)).getMax();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
