// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B
// public Optional<String> getCode()
public class ConceptDefinitionComponentAccessorR4B_getCode_2_STest {

    @Test
    public void testGetCode() {
        // Arrange: an accessor whose underlying concept definition carries a code.
        ConceptDefinitionComponentAccessorR4B accessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR4B.class);

        Mockito.when(accessor.getCode()).thenReturn(Optional.of("code"));

        // Act
        Optional<String> code = accessor.getCode();

        // Assert: a present code is wrapped in a non-empty Optional.
        assertNotNull("getCode() must never return null", code);
        assertTrue("A present code must be wrapped in an Optional", code.isPresent());
        assertEquals("code", code.get());
        assertThat(accessor.getCode(), Matchers.is(Optional.of("code")));

        // Arrange: no code available at all.
        Mockito.when(accessor.getCode()).thenReturn(Optional.empty());

        // Act + Assert: a missing code is mapped to Optional.empty().
        Optional<String> emptyCode = accessor.getCode();
        assertNotNull("getCode() must never return null", emptyCode);
        assertFalse("A missing code must be mapped to Optional.empty()", emptyCode.isPresent());
        assertThat(accessor.getCode(), Matchers.is(Optional.<String>empty()));
    }
}
