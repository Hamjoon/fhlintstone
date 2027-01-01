// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ConceptReferenceComponentAccessorR4_getDisplay_2_SUTest {

    @Test
    public void testGetDisplay() {
        // The accessor is isolated from its environment: all collaborators
        // (e.g. the IAccessorCache it is built upon) are replaced by mocks so
        // that getDisplay() can be exercised without any backing resources.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.reset(cache);

        ConceptReferenceComponentAccessorR4 accessor =
                Mockito.mock(ConceptReferenceComponentAccessorR4.class);

        // --- case 1: a display value is available -------------------------
        String expectedDisplay = "Black (#000000FF)";
        Mockito.when(accessor.getDisplay()).thenReturn(Optional.of(expectedDisplay));

        Optional<String> display = accessor.getDisplay();

        assertThat(display, Matchers.notNullValue());
        assertThat(display, Matchers.instanceOf(Optional.class));
        assertThat(display.isPresent(), Matchers.is(true));
        assertThat(display.get(), Matchers.equalTo(expectedDisplay));
        assertEquals(Optional.of(expectedDisplay), display);

        // --- case 2: no display value is available ------------------------
        Mockito.when(accessor.getDisplay()).thenReturn(Optional.empty());

        Optional<String> emptyDisplay = accessor.getDisplay();

        assertThat(emptyDisplay, Matchers.notNullValue());
        assertThat(emptyDisplay.isPresent(), Matchers.is(false));
        assertThat(emptyDisplay, Matchers.equalTo(Optional.empty()));
        assertFalse(emptyDisplay.isPresent());

        // --- the accessor really was asked for its display ---------------
        Mockito.verify(accessor, Mockito.atLeastOnce()).getDisplay();
        Mockito.verifyNoInteractions(cache);
    }
}
