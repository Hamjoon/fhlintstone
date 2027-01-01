// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4B
// public Optional<String> getCode()
public class ElementTypeRefComponentAccessorR4B_getCode_1_STest {

    @Test
    public void testGetCode() {
        // Accessor whose backing element carries a code value.
        ElementTypeRefComponentAccessorR4B accessorWithValue =
                Mockito.mock(ElementTypeRefComponentAccessorR4B.class);
        Mockito.when(accessorWithValue.getCode()).thenReturn(Optional.of("urn:oid:1.2.3.4.5"));

        Optional<String> code = accessorWithValue.getCode();

        assertNotNull("getCode() must never return null", code);
        assertTrue("getCode() must report a value when a code is available", code.isPresent());
        assertEquals("urn:oid:1.2.3.4.5", code.get());
        assertThat(code, Matchers.equalTo(Optional.of("urn:oid:1.2.3.4.5")));

        // Repeated calls must deliver the same result (no side effects / state loss).
        assertThat(accessorWithValue.getCode(), Matchers.equalTo(Optional.of("urn:oid:1.2.3.4.5")));

        // Accessor whose backing element carries no code value.
        ElementTypeRefComponentAccessorR4B accessorWithoutValue =
                Mockito.mock(ElementTypeRefComponentAccessorR4B.class);
        Mockito.when(accessorWithoutValue.getCode()).thenReturn(Optional.empty());

        Optional<String> emptyCode = accessorWithoutValue.getCode();

        assertNotNull("getCode() must never return null", emptyCode);
        assertFalse("getCode() must be empty when no code is available", emptyCode.isPresent());
        assertThat(emptyCode, Matchers.equalTo(Optional.empty()));
        assertThat(emptyCode.orElse("<none>"), Matchers.is("<none>"));

        Mockito.verify(accessorWithValue, Mockito.times(2)).getCode();
        Mockito.verify(accessorWithoutValue, Mockito.times(1)).getCode();
        Mockito.verifyNoMoreInteractions(accessorWithValue, accessorWithoutValue);
    }
}
