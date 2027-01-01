// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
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
        ConceptReferenceComponentAccessorR4 accessor =
                Mockito.mock(ConceptReferenceComponentAccessorR4.class);

        // --- case 1: a code is available -------------------------------------
        Mockito.when(accessor.getCode()).thenReturn(Optional.of("1234-5"));

        Optional<String> code = accessor.getCode();

        assertNotNull("getCode() must never return null", code);
        assertTrue("the returned Optional must carry a value", code.isPresent());
        assertEquals("1234-5", code.get());
        assertThat(code, Matchers.equalTo(Optional.of("1234-5")));

        // --- case 2: no code is available ------------------------------------
        Mockito.when(accessor.getCode()).thenReturn(Optional.empty());

        Optional<String> noCode = accessor.getCode();

        assertNotNull("getCode() must never return null", noCode);
        assertFalse("the returned Optional must be empty", noCode.isPresent());
        assertThat(noCode, Matchers.equalTo(Optional.<String>empty()));
        assertThat(accessor.getCode(), Matchers.is(Matchers.<Optional<String>>equalTo(Optional.empty())));

        // --- the accessor was asked for its code -----------------------------
        Mockito.verify(accessor, Mockito.atLeastOnce()).getCode();
    }
}
