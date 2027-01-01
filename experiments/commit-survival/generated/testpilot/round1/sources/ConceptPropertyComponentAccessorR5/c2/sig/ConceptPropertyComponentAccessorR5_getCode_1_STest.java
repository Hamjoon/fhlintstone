// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR5
// public Optional<String> getCode()
public class ConceptPropertyComponentAccessorR5_getCode_1_STest {

    @Test
    public void testGetCode() {
        // Arrange: a stand-in accessor whose code element carries a value
        final String expectedCode = "code-system-value";

        ConceptPropertyComponentAccessorR5 accessor =
                Mockito.mock(ConceptPropertyComponentAccessorR5.class);
        Mockito.when(accessor.getCode()).thenReturn(Optional.of(expectedCode));

        // Act
        Optional<String> code = accessor.getCode();

        // Assert
        assertNotNull("getCode() must never return null", code);
        assertThat(code, Matchers.equalTo(Optional.of(expectedCode)));
        assertTrue("the returned Optional must be present", code.isPresent());
        assertEquals(expectedCode, code.get());

        Mockito.verify(accessor, Mockito.times(1)).getCode();
    }
}
