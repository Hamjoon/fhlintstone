// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4
// public Optional<String> getDisplay()
// @Override
//     public Optional<String> getDisplay() {
//         if (this.concept.hasDisplay()) {
//             return Optional.of(this.concept.getDisplay());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptDefinitionComponentAccessorR4_getDisplay_1_SBTest {

    @Test
    public void testGetDisplay() {
        // Case 1: the wrapped concept carries a display -> Optional must contain it
        CodeSystem.ConceptDefinitionComponent conceptWithDisplay =
                Mockito.mock(CodeSystem.ConceptDefinitionComponent.class);
        Mockito.when(conceptWithDisplay.hasDisplay()).thenReturn(true);
        Mockito.when(conceptWithDisplay.getDisplay()).thenReturn("Example concept display");

        ConceptDefinitionComponentAccessorR4 accessorWithDisplay =
                new ConceptDefinitionComponentAccessorR4(conceptWithDisplay);

        Optional<String> display = accessorWithDisplay.getDisplay();

        assertNotNull("getDisplay() must never return null", display);
        assertTrue("getDisplay() must be present when the concept has a display", display.isPresent());
        assertEquals("Example concept display", display.get());
        assertThat(display, Matchers.equalTo(Optional.of("Example concept display")));
        Mockito.verify(conceptWithDisplay).hasDisplay();
        Mockito.verify(conceptWithDisplay).getDisplay();

        // Case 2: the wrapped concept has no display -> Optional must be empty
        CodeSystem.ConceptDefinitionComponent conceptWithoutDisplay =
                Mockito.mock(CodeSystem.ConceptDefinitionComponent.class);
        Mockito.when(conceptWithoutDisplay.hasDisplay()).thenReturn(false);

        ConceptDefinitionComponentAccessorR4 accessorWithoutDisplay =
                new ConceptDefinitionComponentAccessorR4(conceptWithoutDisplay);

        Optional<String> emptyDisplay = accessorWithoutDisplay.getDisplay();

        assertNotNull("getDisplay() must never return null", emptyDisplay);
        assertFalse("getDisplay() must be empty when the concept has no display", emptyDisplay.isPresent());
        assertThat(emptyDisplay, Matchers.equalTo(Optional.empty()));
        Mockito.verify(conceptWithoutDisplay).hasDisplay();
        Mockito.verify(conceptWithoutDisplay, Mockito.never()).getDisplay();
    }
}
