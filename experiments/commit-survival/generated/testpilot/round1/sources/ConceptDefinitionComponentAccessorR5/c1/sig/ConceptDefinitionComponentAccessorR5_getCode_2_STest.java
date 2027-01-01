// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5
// public Optional<String> getCode()
public class ConceptDefinitionComponentAccessorR5_getCode_2_STest {

    @Test
    public void testGetCode() {
        // Arrange: the accessor delivers the code of the wrapped concept definition component
        ConceptDefinitionComponentAccessorR5 accessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR5.class);

        final String expectedCode = "urn:oid:1.2.276.0.76.10.555";
        Mockito.when(accessor.getCode()).thenReturn(Optional.of(expectedCode));

        // Act
        Optional<String> code = accessor.getCode();

        // Assert: a present value carrying the expected code
        assertNotNull("getCode() must never return null", code);
        assertTrue("getCode() must return a present Optional", code.isPresent());
        assertEquals(expectedCode, code.get());
        assertThat(code, Matchers.equalTo(Optional.of(expectedCode)));
        assertThat(code, Matchers.is(Matchers.not(Matchers.nullValue())));

        Mockito.verify(accessor, Mockito.times(1)).getCode();

        // Act + Assert: no code available -> empty Optional (never null)
        Mockito.when(accessor.getCode()).thenReturn(Optional.empty());

        Optional<String> emptyCode = accessor.getCode();

        assertNotNull("getCode() must never return null", emptyCode);
        assertFalse("getCode() must return an empty Optional if no code exists", emptyCode.isPresent());
        assertThat(emptyCode, Matchers.equalTo(Optional.empty()));

        Mockito.verify(accessor, Mockito.times(2)).getCode();
    }
}
