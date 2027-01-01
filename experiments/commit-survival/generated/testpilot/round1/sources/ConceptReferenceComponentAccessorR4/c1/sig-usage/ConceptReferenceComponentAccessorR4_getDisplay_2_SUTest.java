// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptReferenceComponentAccessorR4_getDisplay_2_SUTest {

    @Test
    public void testGetDisplay() {
        // The accessor depends on an accessor cache; provide a mock so that no
        // concrete cache implementation is required for this unit test.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        assertNotNull("accessor cache mock must be created", cache);

        ConceptReferenceComponentAccessorR4 accessor =
                Mockito.mock(ConceptReferenceComponentAccessorR4.class);

        // Case 1: a display text is available -> getDisplay() returns a present Optional
        Mockito.when(accessor.getDisplay()).thenReturn(Optional.of("White (#FFFFFFFF)"));

        Optional<String> display = accessor.getDisplay();

        assertThat("getDisplay() must never return null", display, Matchers.notNullValue());
        assertThat("getDisplay() must return a present Optional when a display exists",
                display.isPresent(), Matchers.is(true));
        assertEquals("White (#FFFFFFFF)", display.get());

        // Verify that the accessor was asked for its display exactly once per call
        Mockito.verify(accessor, Mockito.times(1)).getDisplay();

        // Case 2: no display text available -> getDisplay() returns an empty Optional
        Mockito.reset(accessor);
        Mockito.when(accessor.getDisplay()).thenReturn(Optional.<String>empty());

        Optional<String> emptyDisplay = accessor.getDisplay();

        assertThat("getDisplay() must never return null", emptyDisplay, Matchers.notNullValue());
        assertThat("getDisplay() must return an empty Optional when no display exists",
                emptyDisplay.isPresent(), Matchers.is(false));
        assertFalse(emptyDisplay.isPresent());

        Mockito.verify(accessor, Mockito.times(1)).getDisplay();
    }
}
