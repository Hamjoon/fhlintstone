package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConceptDefinitionComponentAccessorR4_getDisplay_1_SBUTest {

    @Test
    public void testGetDisplay() {
        // --- case 1: the concept definition component carries a display value ---
        CodeSystem.ConceptDefinitionComponent conceptWithDisplay = new CodeSystem.ConceptDefinitionComponent();
        conceptWithDisplay.setCode("BLACK");
        conceptWithDisplay.setDisplay("Black (#000000FF)");

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(conceptWithDisplay);

        Optional<String> display = accessor.getDisplay();

        assertTrue("getDisplay() must return a present Optional when the concept has a display",
                display.isPresent());
        assertEquals("Black (#000000FF)", display.get());
        assertThat(display, Matchers.equalTo(Optional.of("Black (#000000FF)")));

        // --- case 2: the concept definition component has no display value ---
        CodeSystem.ConceptDefinitionComponent conceptWithoutDisplay = new CodeSystem.ConceptDefinitionComponent();
        conceptWithoutDisplay.setCode("WHITE");

        ConceptDefinitionComponentAccessorR4 emptyAccessor =
                new ConceptDefinitionComponentAccessorR4(conceptWithoutDisplay);

        Optional<String> emptyDisplay = emptyAccessor.getDisplay();

        assertFalse("getDisplay() must return an empty Optional when the concept has no display",
                emptyDisplay.isPresent());
        assertThat(emptyDisplay, Matchers.equalTo(Optional.<String>empty()));
    }
}
