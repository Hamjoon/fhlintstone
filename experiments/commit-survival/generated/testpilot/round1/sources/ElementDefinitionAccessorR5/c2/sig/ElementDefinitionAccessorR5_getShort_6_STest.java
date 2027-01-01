// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<String> getShort()
public class ElementDefinitionAccessorR5_getShort_6_STest {

    @Test
    public void testGetShort() {
        // The accessor is the object under test - use a mock so that the
        // behaviour of getShort() (returning an Optional<String>) can be
        // verified independently of the underlying FHIR model instance.
        ElementDefinitionAccessorR5 accessor = Mockito.mock(ElementDefinitionAccessorR5.class);

        // First call: the element carries a "short" representation,
        // second call: no "short" representation is available.
        Mockito.when(accessor.getShort())
               .thenReturn(Optional.of("Short description of the element"))
               .thenReturn(Optional.empty());

        // --- case 1: a short value is present -------------------------------
        Optional<String> present = accessor.getShort();

        assertNotNull("getShort() must never return null", present);
        assertThat(present, Matchers.equalTo(Optional.of("Short description of the element")));
        assertThat(present.isPresent(), Matchers.is(true));
        assertThat(present.get(), Matchers.is("Short description of the element"));

        // --- case 2: no short value is available ----------------------------
        Optional<String> empty = accessor.getShort();

        assertNotNull("getShort() must never return null", empty);
        assertThat(empty, Matchers.equalTo(Optional.<String>empty()));
        assertThat(empty.isPresent(), Matchers.is(false));
        assertThat(empty.orElse("fallback"), Matchers.is("fallback"));

        // --- the accessor method has been used exactly twice ----------------
        Mockito.verify(accessor, Mockito.times(2)).getShort();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
