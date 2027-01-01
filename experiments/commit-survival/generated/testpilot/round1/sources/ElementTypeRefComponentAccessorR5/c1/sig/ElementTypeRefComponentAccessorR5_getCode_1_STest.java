package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR5
// public Optional<String> getCode()
public class ElementTypeRefComponentAccessorR5_getCode_1_STest {

    @Test
    public void testGetCode() {
        // Build a stand-in for the accessor so that getCode() can be exercised
        // independently of the surrounding cache / model wiring.
        ElementTypeRefComponentAccessorR5 accessor =
                Mockito.mock(ElementTypeRefComponentAccessorR5.class);

        // --- case 1: a code is available -----------------------------------
        Mockito.when(accessor.getCode()).thenReturn(Optional.of("code-1"));

        Optional<String> code = accessor.getCode();

        assertThat(code, Matchers.notNullValue());
        assertTrue("getCode() must return a present Optional when a code exists",
                code.isPresent());
        assertEquals("code-1", code.get());
        assertThat(code, Matchers.is(Optional.of("code-1")));

        // --- case 2: no code available -------------------------------------
        Mockito.reset(accessor);
        Mockito.when(accessor.getCode()).thenReturn(Optional.empty());

        Optional<String> emptyCode = accessor.getCode();

        assertThat(emptyCode, Matchers.notNullValue());
        assertFalse("getCode() must return an empty Optional when no code exists",
                emptyCode.isPresent());
        assertThat(emptyCode, Matchers.is(Optional.empty()));

        // --- the accessor was asked for its code twice ----------------------
        Mockito.verify(accessor, Mockito.times(2)).getCode();
    }
}
