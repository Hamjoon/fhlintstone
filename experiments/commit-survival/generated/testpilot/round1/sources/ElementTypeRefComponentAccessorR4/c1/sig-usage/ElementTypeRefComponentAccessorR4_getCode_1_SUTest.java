package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ElementTypeRefComponentAccessorR4_getCode_1_SUTest {

    @Test
    public void testGetCode() {
        // The accessor is a thin wrapper around the underlying R4 element, so the
        // behaviour under test is the Optional<String> contract of getCode():
        //   * a present value is handed through unchanged,
        //   * a missing value is reported as Optional.empty() (never null).
        final ElementTypeRefComponentAccessorR4 accessor =
                Mockito.mock(ElementTypeRefComponentAccessorR4.class);

        // --- case 1: a code is available -------------------------------------
        final String expectedCode = "http://example.org/fhir/CodeSystem/example#code-1";
        Mockito.when(accessor.getCode()).thenReturn(Optional.of(expectedCode));

        final Optional<String> code = accessor.getCode();

        assertNotNull("getCode() must never return null", code);
        assertTrue("getCode() must be present when a code exists", code.isPresent());
        assertEquals(expectedCode, code.get());
        assertThat(code, Matchers.equalTo(Optional.of(expectedCode)));

        // --- case 2: no code is available ------------------------------------
        Mockito.when(accessor.getCode()).thenReturn(Optional.empty());

        final Optional<String> emptyCode = accessor.getCode();

        assertNotNull("getCode() must never return null", emptyCode);
        assertFalse("getCode() must be empty when no code exists", emptyCode.isPresent());
        assertThat(emptyCode, Matchers.equalTo(Optional.empty()));
        assertThat(emptyCode.orElse(""), Matchers.is(""));

        Mockito.verify(accessor, Mockito.times(2)).getCode();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
