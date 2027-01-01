// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4
// public Optional<String> getDisplay()
public class ConceptDefinitionComponentAccessorR4_getDisplay_1_STest {

    @Test
    public void testGetDisplay() {
        // Case 1: a display value is available -> Optional containing the display
        ConceptDefinitionComponentAccessorR4 accessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR4.class);
        Mockito.when(accessor.getDisplay()).thenReturn(Optional.of("Display text"));

        Optional<String> display = accessor.getDisplay();

        assertNotNull("getDisplay() must never return null", display);
        assertTrue("getDisplay() must return a present Optional", display.isPresent());
        assertThat(display.get(), Matchers.equalTo("Display text"));
        assertThat(display, Matchers.equalTo(Optional.of("Display text")));

        Mockito.verify(accessor).getDisplay();

        // Case 2: no display value available -> empty Optional
        ConceptDefinitionComponentAccessorR4 emptyAccessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR4.class);
        Mockito.when(emptyAccessor.getDisplay()).thenReturn(Optional.empty());

        Optional<String> emptyDisplay = emptyAccessor.getDisplay();

        assertNotNull("getDisplay() must never return null", emptyDisplay);
        assertFalse("getDisplay() must return an empty Optional", emptyDisplay.isPresent());
        assertThat(emptyDisplay, Matchers.equalTo(Optional.empty()));

        Mockito.verify(emptyAccessor).getDisplay();
    }
}
