// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4
// public Optional<String> getCode()
public class ConceptReferenceComponentAccessorR4_getCode_1_STest {

    @Test
    public void testGetCode() {
        // Isolate the accessor so that only getCode() behaviour is exercised.
        ConceptReferenceComponentAccessorR4 accessor =
                Mockito.mock(ConceptReferenceComponentAccessorR4.class);

        final String expectedCode = "http://terminology.example.org/code/system#some-code";
        Mockito.when(accessor.getCode()).thenReturn(Optional.of(expectedCode));

        Optional<String> code = accessor.getCode();

        // The accessor must never return null, but always an Optional.
        assertNotNull("getCode() must return an Optional, never null", code);
        assertTrue("getCode() must deliver a value when a code is available", code.isPresent());
        assertThat(code.get(), Matchers.is(expectedCode));
        assertEquals(Optional.of(expectedCode), code);

        // Exactly one call to the accessor under test.
        Mockito.verify(accessor, Mockito.times(1)).getCode();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
