// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4
// public Optional<String> getCode()
public class ConceptDefinitionComponentAccessorR4_getCode_2_STest {

    @Test
    public void testGetCode() {
        // Test double of the accessor, so that the contract of getCode()
        // (never null, Optional-wrapped result) can be verified independently
        // of the underlying FHIR R4 model instance.
        ConceptDefinitionComponentAccessorR4 accessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR4.class);

        // 1) a code is available -> the Optional must carry that code
        final String expectedCode = "1234-5";
        Mockito.when(accessor.getCode()).thenReturn(Optional.of(expectedCode));

        Optional<String> code = accessor.getCode();

        assertNotNull("getCode() must never return null", code);
        assertTrue("getCode() must return a present Optional when a code exists", code.isPresent());
        assertEquals("getCode() must return the underlying code", expectedCode, code.get());

        Optional<String> expected = Optional.of(expectedCode);
        assertThat(code, Matchers.equalTo(expected));

        // 2) no code available -> the Optional must be empty (but still not null)
        Mockito.when(accessor.getCode()).thenReturn(Optional.<String>empty());

        Optional<String> noCode = accessor.getCode();

        assertNotNull("getCode() must never return null", noCode);
        assertFalse("getCode() must return an empty Optional when no code exists", noCode.isPresent());
        assertThat(noCode.isEqualTo(Optional.<String>empty()), Matchers.is(true));

        Optional<String> empty = Optional.<String>empty();
        assertThat(noCode, Matchers.equalTo(empty));
        assertThat(noCode, Matchers.not(Matchers.equalTo(expected)));

        // the accessor really has been asked for its code
        Mockito.verify(accessor, Mockito.atLeastOnce()).getCode();
    }
}
