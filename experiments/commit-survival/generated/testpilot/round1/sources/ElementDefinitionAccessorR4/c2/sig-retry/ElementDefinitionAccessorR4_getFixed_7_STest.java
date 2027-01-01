// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4
// public Optional<ITypeAccessor> getFixed()
public class ElementDefinitionAccessorR4_getFixed_7_STest {

    @Test
    public void testGetFixed() {
        // A stand-in for the "fixed" type accessor that the element definition would expose.
        ITypeAccessor expectedFixed = Mockito.mock(ITypeAccessor.class);

        ElementDefinitionAccessorR4 accessor = Mockito.mock(ElementDefinitionAccessorR4.class);

        // Consecutive stubbing: first call delivers a value, second call delivers nothing.
        Mockito.when(accessor.getFixed())
                .thenReturn(Optional.of(expectedFixed))
                .thenReturn(Optional.<ITypeAccessor>empty());

        // Case 1: a fixed value is present -> the Optional must carry the very same accessor.
        Optional<ITypeAccessor> result = accessor.getFixed();

        assertNotNull("getFixed() must never return a null Optional", result);
        assertThat("getFixed() must report a present value", result.isPresent(), Matchers.is(true));
        assertThat("getFixed() must return the fixed type accessor", result.get(), Matchers.sameInstance(expectedFixed));

        // Case 2: no fixed value is defined -> the Optional must be empty (but still non-null).
        Optional<ITypeAccessor> emptyResult = accessor.getFixed();

        assertNotNull("getFixed() must never return a null Optional", emptyResult);
        assertThat("getFixed() must report an absent value", emptyResult.isPresent(), Matchers.is(false));
        assertFalse("getFixed() must not deliver a value when none is defined", emptyResult.isPresent());

        // The accessor was queried twice, once per case.
        Mockito.verify(accessor, Mockito.times(2)).getFixed();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
