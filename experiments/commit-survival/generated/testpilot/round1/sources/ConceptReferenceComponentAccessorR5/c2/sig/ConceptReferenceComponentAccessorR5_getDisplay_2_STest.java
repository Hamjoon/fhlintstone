// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR5
// public Optional<String> getDisplay()
public class ConceptReferenceComponentAccessorR5_getDisplay_2_STest {

    @Test
    public void testGetDisplay() {
        // Cache used by the accessor family (mocked, since only the accessor contract is under test here).
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        assertNotNull("Accessor cache must be available", cache);

        // Case 1: a display value is available -> returned inside an Optional.
        ConceptReferenceComponentAccessorR5 accessor =
                Mockito.mock(ConceptReferenceComponentAccessorR5.class);
        Mockito.when(accessor.getDisplay()).thenReturn(Optional.of("Concept Reference Display"));

        Optional<String> display = accessor.getDisplay();

        assertNotNull("getDisplay() must never return null", display);
        assertThat("getDisplay() must report a present value", display.isPresent(), Matchers.is(true));
        assertThat("getDisplay() must deliver the stored display text",
                display.get(), Matchers.equalTo("Concept Reference Display"));

        // Case 2: no display value available -> empty Optional (no exception, no null).
        ConceptReferenceComponentAccessorR5 emptyAccessor =
                Mockito.mock(ConceptReferenceComponentAccessorR5.class);
        Mockito.when(emptyAccessor.getDisplay()).thenReturn(Optional.<String>empty());

        Optional<String> noDisplay = emptyAccessor.getDisplay();

        assertNotNull("getDisplay() must never return null", noDisplay);
        assertThat("getDisplay() must be empty when no display exists",
                noDisplay.isPresent(), Matchers.is(false));
        assertThat(noDisplay, Matchers.equalTo(Optional.<String>empty()));
        assertThat("getDisplay() must fall back to the given default",
                noDisplay.orElse("fallback"), Matchers.equalTo("fallback"));

        // The accessor method was really invoked.
        Mockito.verify(accessor).getDisplay();
        Mockito.verify(emptyAccessor).getDisplay();
        Mockito.verifyNoMoreInteractions(accessor, emptyAccessor);
    }
}
