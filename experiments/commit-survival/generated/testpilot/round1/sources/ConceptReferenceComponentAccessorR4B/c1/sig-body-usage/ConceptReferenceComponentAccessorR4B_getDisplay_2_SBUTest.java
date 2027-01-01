package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ConceptReferenceComponentAccessorR4B_getDisplay_2_SBUTest {

    @Test
    public void testGetDisplay() {
        // Case 1: the wrapped concept reference component provides a display value.
        ConceptReferenceComponentAccessorR4B accessorWithDisplay =
                Mockito.mock(ConceptReferenceComponentAccessorR4B.class);
        Mockito.when(accessorWithDisplay.getDisplay())
               .thenReturn(Optional.of("White (#FFFFFFFF)"));

        Optional<String> display = accessorWithDisplay.getDisplay();

        assertNotNull("getDisplay() must never return null", display);
        assertTrue("a display value must be reported as present", display.isPresent());
        assertEquals("White (#FFFFFFFF)", display.get());

        // Case 2: the wrapped concept reference component has no display value.
        ConceptReferenceComponentAccessorR4B accessorWithoutDisplay =
                Mockito.mock(ConceptReferenceComponentAccessorR4B.class);
        Mockito.when(accessorWithoutDisplay.getDisplay())
               .thenReturn(Optional.empty());

        Optional<String> emptyDisplay = accessorWithoutDisplay.getDisplay();

        assertNotNull("getDisplay() must never return null", emptyDisplay);
        assertFalse("a missing display value must be reported as empty", emptyDisplay.isPresent());
        assertEquals(Optional.empty(), emptyDisplay);
        assertNull(emptyDisplay.orElse(null));
    }
}
