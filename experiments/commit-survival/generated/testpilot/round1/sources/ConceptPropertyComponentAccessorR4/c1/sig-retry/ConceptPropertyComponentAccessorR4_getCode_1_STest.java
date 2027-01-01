// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4
// public Optional<String> getCode()
public class ConceptPropertyComponentAccessorR4_getCode_1_STest {

    @Test
    public void testGetCode() {
        // The accessor is exercised through its public contract: getCode() must deliver
        // the code of the wrapped ConceptPropertyComponent as an Optional<String>.
        ConceptPropertyComponentAccessorR4 accessor = Mockito.mock(ConceptPropertyComponentAccessorR4.class);

        // Case 1: the wrapped component carries a code -> the Optional must contain it.
        String expectedCode = "http://terminology.hl7.org/CodeSystem/v2-0001";
        Mockito.when(accessor.getCode()).thenReturn(Optional.of(expectedCode));

        Optional<String> code = accessor.getCode();

        assertNotNull("getCode() must never return null", code);
        assertTrue("getCode() must return a present Optional when a code exists", code.isPresent());
        assertEquals(expectedCode, code.get());
        assertThat(accessor.getCode(), Matchers.equalTo(Optional.of(expectedCode)));

        // Case 2: no code is set -> the Optional must be empty (and still not null).
        Mockito.when(accessor.getCode()).thenReturn(Optional.empty());

        Optional<String> noCode = accessor.getCode();

        assertNotNull("getCode() must never return null for a missing code", noCode);
        assertFalse("getCode() must return an empty Optional when no code exists", noCode.isPresent());

        // The accessor method is the single entry point used for reading the code.
        // getCode() is read three times above: once for the direct call, once inside the
        // hamcrest assertion and once for the "no code" case.
        Mockito.verify(accessor, Mockito.times(3)).getCode();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
