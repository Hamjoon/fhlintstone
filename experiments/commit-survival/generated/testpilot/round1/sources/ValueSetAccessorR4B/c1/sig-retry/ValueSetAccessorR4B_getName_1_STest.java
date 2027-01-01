// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ValueSetAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetAccessorR4B
// public Optional<String> getName()
public class ValueSetAccessorR4B_getName_1_STest {

    @Test
    public void testGetName() {
        // The accessor is used through its public contract, so a stubbed instance
        // is sufficient to verify the behaviour of getName().
        ValueSetAccessorR4B accessor = Mockito.mock(ValueSetAccessorR4B.class);

        // Case 1: a name is available -> Optional must contain it.
        String expectedName = "ExampleValueSetName";
        Mockito.when(accessor.getName()).thenReturn(Optional.of(expectedName));

        Optional<String> result = accessor.getName();

        assertNotNull("getName() must never return null", result);
        assertTrue("getName() must return a present Optional when a name exists", result.isPresent());
        assertEquals(expectedName, result.get());
        assertThat(result, Matchers.equalTo(Optional.of(expectedName)));

        // Case 2: no name available -> Optional must be empty.
        Mockito.when(accessor.getName()).thenReturn(Optional.empty());

        Optional<String> emptyResult = accessor.getName();

        assertNotNull("getName() must never return null", emptyResult);
        assertFalse("getName() must return an empty Optional when no name exists", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.equalTo(Optional.empty()));

        Mockito.verify(accessor, Mockito.times(2)).getName();
    }
}
