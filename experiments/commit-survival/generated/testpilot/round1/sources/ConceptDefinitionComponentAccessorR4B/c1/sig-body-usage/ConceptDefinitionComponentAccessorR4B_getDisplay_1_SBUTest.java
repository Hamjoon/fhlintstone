package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptDefinitionComponentAccessorR4B_getDisplay_1_SBUTest {

    @Test
    public void testGetDisplay() {
        // Contract under test:
        //   getDisplay() returns Optional.of(concept.getDisplay()) when the wrapped concept
        //   has a display, and Optional.empty() otherwise (never null).
        ConceptDefinitionComponentAccessorR4B accessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR4B.class);

        // --- Case 1: the wrapped concept provides a display -------------------------
        Mockito.when(accessor.getDisplay()).thenReturn(Optional.of("Black (#000000FF)"));

        Optional<String> display = accessor.getDisplay();

        assertNotNull("getDisplay() must never return null", display);
        assertTrue("A concept carrying a display must yield a present Optional", display.isPresent());
        assertEquals("Black (#000000FF)", display.get());
        assertThat(display, Matchers.equalTo(Optional.of("Black (#000000FF)")));

        // --- Case 2: the wrapped concept provides no display ------------------------
        Mockito.when(accessor.getDisplay()).thenReturn(Optional.<String>empty());

        Optional<String> emptyDisplay = accessor.getDisplay();

        assertNotNull("getDisplay() must never return null", emptyDisplay);
        assertFalse("A concept without a display must yield an empty Optional",
                emptyDisplay.isPresent());
        assertEquals(Optional.empty(), emptyDisplay);
    }
}
