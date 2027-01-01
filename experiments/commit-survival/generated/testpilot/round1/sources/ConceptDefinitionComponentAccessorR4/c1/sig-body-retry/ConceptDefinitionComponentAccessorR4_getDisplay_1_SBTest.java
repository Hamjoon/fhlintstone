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

public class ConceptDefinitionComponentAccessorR4_getDisplay_1_SBTest {

    @Test
    public void testGetDisplay() {
        // --- case 1: the wrapped concept carries a display -> Optional.of(display) ---
        CodeSystem.ConceptDefinitionComponent concept =
                Mockito.mock(CodeSystem.ConceptDefinitionComponent.class);
        Mockito.when(concept.hasDisplay()).thenReturn(true);
        Mockito.when(concept.getDisplay()).thenReturn("Code display");

        ConceptDefinitionComponentAccessorR4 accessor = new ConceptDefinitionComponentAccessorR4(concept);

        Optional<String> display = accessor.getDisplay();

        assertNotNull("getDisplay() must never return null", display);
        assertTrue("getDisplay() must return a present Optional when the concept has a display",
                display.isPresent());
        assertEquals("Code display", display.get());
        assertThat(display, Matchers.is(Matchers.equalTo(Optional.of("Code display"))));

        // --- case 2: the wrapped concept has no display -> Optional.empty() ---
        CodeSystem.ConceptDefinitionComponent conceptWithoutDisplay =
                Mockito.mock(CodeSystem.ConceptDefinitionComponent.class);
        Mockito.when(conceptWithoutDisplay.hasDisplay()).thenReturn(false);

        ConceptDefinitionComponentAccessorR4 accessorWithoutDisplay =
                new ConceptDefinitionComponentAccessorR4(conceptWithoutDisplay);

        Optional<String> emptyDisplay = accessorWithoutDisplay.getDisplay();

        assertNotNull("getDisplay() must never return null", emptyDisplay);
        assertFalse("getDisplay() must return an empty Optional when the concept has no display",
                emptyDisplay.isPresent());
        assertThat(emptyDisplay, Matchers.is(Matchers.equalTo(Optional.<String>empty())));

        // the accessor must not modify the wrapped concept
        Mockito.verify(conceptWithoutDisplay, Mockito.never()).getDisplay();
    }
}
