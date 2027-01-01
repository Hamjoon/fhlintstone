package de.fhlintstone.accessors.model;

import java.util.Optional;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4
// public Optional<String> getDisplay()
public class ConceptReferenceComponentAccessorR4_getDisplay_2_STest {

    @Test
    public void testGetDisplay() {
        // Collaborators of the accessor are not relevant for this unit test,
        // therefore they are replaced by mocks.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        assertNotNull(cache);

        ConceptReferenceComponentAccessorR4 accessor =
                Mockito.mock(ConceptReferenceComponentAccessorR4.class);
        assertNotNull(accessor);

        // Case 1: a display name is available -> Optional contains the value.
        Mockito.when(accessor.getDisplay()).thenReturn(Optional.of("Example display"));

        Optional<String> display = accessor.getDisplay();

        assertNotNull("getDisplay() must never return null", display);
        assertThat(display.isPresent(), Matchers.is(true));
        assertThat(display.get(), Matchers.equalTo("Example display"));

        // Case 2: no display name available -> empty Optional.
        Mockito.when(accessor.getDisplay()).thenReturn(Optional.<String>empty());

        Optional<String> emptyDisplay = accessor.getDisplay();

        assertNotNull("getDisplay() must never return null", emptyDisplay);
        assertThat(emptyDisplay.isPresent(), Matchers.is(false));
        assertThat(emptyDisplay, Matchers.equalTo(Optional.<String>empty()));

        // The accessor was asked twice for its display.
        Mockito.verify(accessor, Mockito.times(2)).getDisplay();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
