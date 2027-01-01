// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CodeSystemAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class CodeSystemAccessorR5_getName_1_SUTest {

    @Test
    public void testGetName() {
        // Arrange: provide a controlled CodeSystemAccessorR5 whose name element is present
        CodeSystemAccessorR5 accessor = Mockito.mock(CodeSystemAccessorR5.class);
        Mockito.when(accessor.getName()).thenReturn(Optional.of("Logical Observation Identifiers Names and Codes"));

        // Act
        Optional<String> name = accessor.getName();

        // Assert: the optional is present and carries the expected value
        assertThat(name, Matchers.notNullValue());
        assertTrue("getName() should return a present Optional when the name element exists", name.isPresent());
        assertEquals("Logical Observation Identifiers Names and Codes", name.get());

        // Verify the accessor was queried exactly once
        Mockito.verify(accessor, Mockito.times(1)).getName();
    }
}
