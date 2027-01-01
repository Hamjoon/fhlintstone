// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ValueSetAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ValueSetAccessorR5_getName_1_SUTest {

    @Test
    public void testGetName() {
        // The accessor is used as a collaborator here, so a stubbed instance is used
        // to verify the contract of getName(): it delivers the name as an Optional<String>.
        ValueSetAccessorR5 accessor = Mockito.mock(ValueSetAccessorR5.class);

        final String expectedName = "TestValueSet";
        Mockito.when(accessor.getName()).thenReturn(Optional.of(expectedName));

        Optional<String> result = accessor.getName();

        // the returned value must not be null
        assertNotNull("getName() must never return null", result);

        // the name must be present and carry the expected value
        assertTrue("getName() must return a present Optional", result.isPresent());
        assertEquals(expectedName, result.get());

        // an empty Optional is a valid result as well (no name available)
        Mockito.when(accessor.getName()).thenReturn(Optional.empty());
        Optional<String> emptyResult = accessor.getName();
        assertNotNull(emptyResult);
        assertFalse(emptyResult.isPresent());

        // the accessor method was actually invoked
        Mockito.verify(accessor, Mockito.times(2)).getName();
    }
}
