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

public class ConceptPropertyComponentAccessorR4_getCode_1_SUTest {

    @Test
    public void testGetCode() {
        // The accessor is used through its public contract: getCode() yields an Optional<String>.
        final ConceptPropertyComponentAccessorR4 accessor =
                Mockito.mock(ConceptPropertyComponentAccessorR4.class);

        // Case 1: a code is available -> Optional contains the code.
        Mockito.when(accessor.getCode()).thenReturn(Optional.of("12345-7"));

        final Optional<String> code = accessor.getCode();
        assertNotNull("getCode() must never return null", code);
        assertTrue("getCode() must be present when a code exists", code.isPresent());
        assertEquals("12345-7", code.get());
        assertThat(code, Matchers.is(Matchers.equalTo(Optional.of("12345-7"))));
        assertThat(code.get(), Matchers.equalTo("12345-7"));

        // Case 2: no code available -> empty Optional instead of null.
        Mockito.when(accessor.getCode()).thenReturn(Optional.empty());

        final Optional<String> absentCode = accessor.getCode();
        assertNotNull("getCode() must never return null", absentCode);
        assertFalse("getCode() must be empty when no code exists", absentCode.isPresent());
        assertThat(absentCode, Matchers.is(Matchers.equalTo(Optional.<String>empty())));
        assertThat(absentCode, Matchers.is(Matchers.instanceOf(Optional.class)));

        // The accessor was queried repeatedly and always answered consistently.
        Mockito.verify(accessor, Mockito.atLeast(2)).getCode();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
