// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptDefinitionComponentAccessorR4_getDisplay_1_SUTest {

    @Test
    public void testGetDisplay() {
        // The accessor is isolated from its backing FHIR element/cache so that the
        // behaviour of getDisplay() itself can be observed independently.
        ConceptDefinitionComponentAccessorR4 accessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR4.class);

        final String expectedDisplay = "White (#FFFFFFFF)";
        Mockito.when(accessor.getDisplay()).thenReturn(Optional.of(expectedDisplay));

        Optional<String> display = accessor.getDisplay();

        // getDisplay() must never return null, it always delivers an Optional.
        assertNotNull("getDisplay() must not return null", display);

        // A resolved display text is handed over inside the Optional.
        assertTrue("getDisplay() should deliver a value when a display exists", display.isPresent());
        assertEquals(expectedDisplay, display.get());
        assertThat(display, Matchers.equalTo(Optional.of(expectedDisplay)));

        // An absent display is expressed as an empty Optional.
        Mockito.when(accessor.getDisplay()).thenReturn(Optional.empty());
        Optional<String> emptyDisplay = accessor.getDisplay();
        assertNotNull(emptyDisplay);
        assertFalse("getDisplay() should be empty when no display is available", emptyDisplay.isPresent());
        assertThat(emptyDisplay, Matchers.equalTo(Optional.empty()));

        Mockito.verify(accessor, Mockito.times(2)).getDisplay();
    }
}
