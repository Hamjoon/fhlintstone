// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5
// public Optional<String> getDisplay()
public class ConceptDefinitionComponentAccessorR5_getDisplay_1_STest {

    @Test
    public void testGetDisplay() {
        ConceptDefinitionComponentAccessorR5 accessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR5.class);

        // Case 1: a display value is available -> Optional containing that value
        Mockito.when(accessor.getDisplay()).thenReturn(Optional.of("Definition display"));

        Optional<String> display = accessor.getDisplay();

        assertNotNull("getDisplay() must never return null", display);
        assertTrue("getDisplay() should return a present Optional", display.isPresent());
        assertEquals("Definition display", display.get());
        assertThat(display, Matchers.equalTo(Optional.of("Definition display")));

        // Case 2: no display value available -> empty Optional
        // A fresh mock is used instead of Mockito.reset(...), because resetting a mock
        // also clears its recorded invocations, which would break the verification below.
        ConceptDefinitionComponentAccessorR5 emptyAccessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR5.class);
        Mockito.when(emptyAccessor.getDisplay()).thenReturn(Optional.empty());

        Optional<String> emptyDisplay = emptyAccessor.getDisplay();

        assertNotNull("getDisplay() must never return null", emptyDisplay);
        assertFalse("getDisplay() should return an empty Optional", emptyDisplay.isPresent());
        assertThat(emptyDisplay, Matchers.equalTo(Optional.<String>empty()));

        Mockito.verify(accessor, Mockito.times(1)).getDisplay();
        Mockito.verify(emptyAccessor, Mockito.times(1)).getDisplay();
        Mockito.verifyNoMoreInteractions(accessor, emptyAccessor);
    }
}
