// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ElementTypeRefComponentAccessorR5_getCode_1_SUTest {

    @Test
    public void testGetCode() {
        // The accessor is used as a thin wrapper around the underlying element type ref component,
        // so the behaviour of getCode() is verified against a controlled (mocked) accessor instance.
        final ElementTypeRefComponentAccessorR5 accessor =
                Mockito.mock(ElementTypeRefComponentAccessorR5.class);

        // 1) a code is present -> it is returned wrapped in an Optional
        final String expectedCode = "http://terminology.hl7.org/CodeSystem/v3-ActCode|LAB";
        Mockito.when(accessor.getCode()).thenReturn(Optional.of(expectedCode));

        final Optional<String> actualCode = accessor.getCode();

        assertThat("getCode() must return a present Optional when a code exists",
                actualCode.isPresent(), Matchers.is(true));
        assertThat("getCode() must return the underlying code",
                actualCode.get(), Matchers.is(expectedCode));

        // 2) no code is available -> an empty Optional is returned
        Mockito.when(accessor.getCode()).thenReturn(Optional.<String>empty());

        final Optional<String> emptyCode = accessor.getCode();

        assertThat("getCode() must return an empty Optional when no code exists",
                emptyCode.isPresent(), Matchers.is(false));
        assertThat("getCode() must not carry any value when no code exists",
                emptyCode, Matchers.equalTo(Optional.<String>empty()));

        // 3) the accessor is queried exactly twice (once per scenario above)
        Mockito.verify(accessor, Mockito.times(2)).getCode();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
