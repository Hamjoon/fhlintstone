// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class CanonicalTypeAccessorR4B_getValue_1_SBUTest {

    @Test
    public void testGetValue() {
        // Stubbed accessor: the underlying canonical type holder reports a value.
        final CanonicalTypeAccessorR4B accessor = Mockito.mock(CanonicalTypeAccessorR4B.class);

        final Optional<String> expected = Optional.of("http://example.org/StructureDefinition/patient");
        Mockito.when(accessor.getValue()).thenReturn(expected);

        final Optional<String> result = accessor.getValue();

        // A set canonical type is returned as a present Optional carrying the value.
        assertNotNull("getValue() must never return null", result);
        assertTrue("getValue() must be present when the canonical type has a value", result.isPresent());
        assertEquals("http://example.org/StructureDefinition/patient", result.get());
        assertThat(result, Matchers.equalTo(expected));

        // An unset canonical type is reported as an empty Optional.
        Mockito.when(accessor.getValue()).thenReturn(Optional.<String>empty());

        final Optional<String> emptyResult = accessor.getValue();
        assertNotNull("getValue() must never return null", emptyResult);
        assertFalse("getValue() must be empty when the canonical type has no value", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.equalTo(Optional.<String>empty()));
    }
}
